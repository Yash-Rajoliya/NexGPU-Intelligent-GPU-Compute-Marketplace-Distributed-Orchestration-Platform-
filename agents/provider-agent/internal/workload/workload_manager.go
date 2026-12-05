
package workload

import (
	"context"
	"errors"
	"fmt"
	"sync"

	"dgcm/provider-agent/internal/agent"
	"dgcm/provider-agent/internal/client"
	"dgcm/provider-agent/internal/logging"
)

type Task struct {
	ID          string            `json:"workloadId"`
	TenantID    string            `json:"tenantId"`
	ClusterID   string            `json:"clusterId"`
	Image       string            `json:"image"`
	Command     []string          `json:"command,omitempty"`
	Environment map[string]string `json:"environment,omitempty"`
	GPUCount    int               `json:"gpuCount"`
	MemoryMiB   int64             `json:"memoryMiB"`
	CPUCount    int               `json:"cpuCount"`
}

type Runtime interface {
	Launch(context.Context, Task) (string, error)
	Inspect(context.Context, string) (RuntimeStatus, error)
	Terminate(context.Context, string) error
}

type RuntimeStatus struct {
	Phase       string `json:"phase"`
	ExitCode    *int   `json:"exitCode,omitempty"`
	Message     string `json:"message,omitempty"`
}

type Manager struct {
	cfg    agent.Config
	client *client.WorkloadClient
	runtime Runtime
	logger *logging.Logger

	mu      sync.RWMutex
	running map[string]string // workload ID -> runtime handle
}

func NewManager(
	cfg agent.Config,
	workloadClient *client.WorkloadClient,
	logger *logging.Logger,
) *Manager {
	return &Manager{
		cfg:     cfg,
		client:  workloadClient,
		runtime: NewCommandRuntime(cfg, logger),
		logger:  logger,
		running: make(map[string]string),
	}
}

func (m *Manager) Run(ctx context.Context) error {
	if err := m.client.PollAndExecute(ctx, m); err != nil && !errors.Is(err, context.Canceled) {
		return fmt.Errorf("workload polling stopped: %w", err)
	}
	return nil
}

func (m *Manager) Launch(ctx context.Context, task Task) error {
	if task.ID == "" || task.TenantID == "" {
		return errors.New("workload ID and tenant ID are required")
	}
	if task.GPUCount < 0 || task.CPUCount < 0 || task.MemoryMiB < 0 {
		return errors.New("resource requests cannot be negative")
	}
	if task.GPUCount == 0 && task.CPUCount == 0 {
		return errors.New("workload must request CPU or GPU resources")
	}
	if task.Image == "" {
		return errors.New("container image is required")
	}

	m.mu.RLock()
	_, exists := m.running[task.ID]
	m.mu.RUnlock()
	if exists {
		return fmt.Errorf("workload %s is already running", task.ID)
	}

	handle, err := m.runtime.Launch(ctx, task)
	if err != nil {
		return err
	}

	m.mu.Lock()
	if _, raced := m.running[task.ID]; raced {
		m.mu.Unlock()
		_ = m.runtime.Terminate(ctx, handle)
		return fmt.Errorf("workload %s was launched concurrently", task.ID)
	}
	m.running[task.ID] = handle
	m.mu.Unlock()

	if err := m.client.ReportStarted(ctx, task.ID, handle); err != nil {
		m.logger.Warn("workload_started_report_failed",
			"workload_id", task.ID,
			"error", err,
		)
	}
	return nil
}

func (m *Manager) HandleTask(ctx context.Context, task Task) error {
	return m.Launch(ctx, task)
}

func (m *Manager) HandleTermination(ctx context.Context, workloadID string) error {
	m.mu.RLock()
	handle, exists := m.running[workloadID]
	m.mu.RUnlock()
	if !exists {
		return fmt.Errorf("workload %s is not running", workloadID)
	}
	if err := m.runtime.Terminate(ctx, handle); err != nil {
		return err
	}

	m.mu.Lock()
	delete(m.running, workloadID)
	m.mu.Unlock()
	return m.client.ReportTerminated(ctx, workloadID)
}

func (m *Manager) RunningHandles() map[string]string {
	m.mu.RLock()
	defer m.mu.RUnlock()

	result := make(map[string]string, len(m.running))
	for id, handle := range m.running {
		result[id] = handle
	}
	return result
}

func (m *Manager) Shutdown(ctx context.Context) error {
	m.mu.RLock()
	items := make(map[string]string, len(m.running))
	for id, handle := range m.running {
		items[id] = handle
	}
	m.mu.RUnlock()

	var failures []error
	for workloadID, handle := range items {
		if err := ctx.Err(); err != nil {
			failures = append(failures, err)
			break
		}
		if err := m.runtime.Terminate(ctx, handle); err != nil {
			failures = append(failures, fmt.Errorf("%s: %w", workloadID, err))
			continue
		}
		m.mu.Lock()
		delete(m.running, workloadID)
		m.mu.Unlock()
	}
	return errors.Join(failures...)
}

type CheckpointAdapter struct {
	client *client.CheckpointClient
	logger *logging.Logger
}

func NewCheckpointAdapter(
	_ agent.Config,
	checkpointClient *client.CheckpointClient,
	logger *logging.Logger,
) *CheckpointAdapter {
	return &CheckpointAdapter{
		client: checkpointClient,
		logger: logger,
	}
}

func (a *CheckpointAdapter) RecoverInterrupted(ctx context.Context) error {
	if err := ctx.Err(); err != nil {
		return err
	}

	// Recovery is intentionally a no-op until the control plane exposes
	// a durable list of interrupted workloads and their checkpoint IDs.
	a.logger.Info("checkpoint_recovery_scan_skipped",
		"reason", "durable recovery inventory is not yet integrated",
	)
	return nil
}
