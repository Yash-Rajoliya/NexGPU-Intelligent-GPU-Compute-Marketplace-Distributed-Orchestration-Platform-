
package capacity

import (
	"context"
	"fmt"
	"sync"
	"time"

	"dgcm/provider-agent/internal/logging"
)

type GPU struct {
	ID             string            `json:"gpuId"`
	NodeID         string            `json:"nodeId"`
	Model          string            `json:"model"`
	Vendor         string            `json:"vendor"`
	MemoryMiB      int64             `json:"memoryMiB"`
	ComputeUnits   int               `json:"computeUnits"`
	Utilization    float64           `json:"utilization"`
	TemperatureC   float64           `json:"temperatureC"`
	Healthy        bool              `json:"healthy"`
	Ready          bool              `json:"ready"`
	Labels          map[string]string `json:"labels,omitempty"`
	LastObservedAt time.Time         `json:"lastObservedAt"`
}

type Node struct {
	ID             string            `json:"nodeId"`
	Name           string            `json:"name"`
	OperatingSystem string           `json:"operatingSystem"`
	Architecture   string            `json:"architecture"`
	CPUCores       int               `json:"cpuCores"`
	MemoryBytes    uint64            `json:"memoryBytes"`
	Healthy        bool              `json:"healthy"`
	Labels         map[string]string `json:"labels,omitempty"`
	LastObservedAt time.Time         `json:"lastObservedAt"`
}

type Snapshot struct {
	ObservedAt     time.Time `json:"observedAt"`
	TotalGPUCount  int       `json:"totalGpuCount"`
	ReadyGPUCount  int       `json:"readyGpuCount"`
	HealthyGPUCount int      `json:"healthyGpuCount"`
	Healthy        bool      `json:"healthy"`
	Nodes          []Node    `json:"nodes"`
	GPUs           []GPU     `json:"gpus"`
}

type GPUDiscoverer interface {
	Discover(context.Context) ([]GPU, error)
}

type NodeDiscoverer interface {
	Discover(context.Context) ([]Node, error)
}

type GPUHealthChecker interface {
	Check(context.Context, []GPU) ([]GPU, error)
}

type Reporter interface {
	ReportCapacity(context.Context, Snapshot) error
}

type Manager struct {
	gpus    GPUDiscoverer
	nodes   NodeDiscoverer
	health  GPUHealthChecker
	reporter Reporter
	logger  *logging.Logger

	mu       sync.RWMutex
	snapshot Snapshot
}

func NewManager(
	_ interface{ /* config intentionally not coupled to capacity */ },
	gpus GPUDiscoverer,
	nodes NodeDiscoverer,
	health GPUHealthChecker,
	reporter Reporter,
	logger *logging.Logger,
) *Manager {
	return &Manager{
		gpus:     gpus,
		nodes:    nodes,
		health:   health,
		reporter: reporter,
		logger:   logger,
		snapshot: Snapshot{ObservedAt: time.Now().UTC(), Healthy: false},
	}
}

func (m *Manager) DiscoverAndReport(ctx context.Context) error {
	nodes, err := m.nodes.Discover(ctx)
	if err != nil {
		return fmt.Errorf("discover nodes: %w", err)
	}
	gpus, err := m.gpus.Discover(ctx)
	if err != nil {
		return fmt.Errorf("discover GPUs: %w", err)
	}
	gpus, err = m.health.Check(ctx, gpus)
	if err != nil {
		return fmt.Errorf("check GPU health: %w", err)
	}

	nodeHealthy := make(map[string]bool, len(nodes))
	for _, node := range nodes {
		nodeHealthy[node.ID] = node.Healthy
	}
	for i := range gpus {
		if !nodeHealthy[gpus[i].NodeID] {
			gpus[i].Healthy = false
			gpus[i].Ready = false
		}
	}

	snapshot := Snapshot{
		ObservedAt: time.Now().UTC(),
		Nodes:      nodes,
		GPUs:       gpus,
		Healthy:    len(nodes) > 0,
	}
	for _, node := range nodes {
		if !node.Healthy {
			snapshot.Healthy = false
		}
	}
	for _, gpu := range gpus {
		snapshot.TotalGPUCount++
		if gpu.Healthy {
			snapshot.HealthyGPUCount++
		}
		if gpu.Healthy && gpu.Ready {
			snapshot.ReadyGPUCount++
		}
	}

	m.mu.Lock()
	m.snapshot = snapshot
	m.mu.Unlock()

	if err := m.reporter.ReportCapacity(ctx, snapshot); err != nil {
		return fmt.Errorf("report capacity: %w", err)
	}
	m.logger.Info(
		"capacity_discovered",
		"nodes", len(nodes),
		"gpus", snapshot.TotalGPUCount,
		"ready_gpus", snapshot.ReadyGPUCount,
	)
	return nil
}

func (m *Manager) Snapshot() Snapshot {
	m.mu.RLock()
	defer m.mu.RUnlock()

	copyOf := m.snapshot
	copyOf.Nodes = append([]Node(nil), m.snapshot.Nodes...)
	copyOf.GPUs = append([]GPU(nil), m.snapshot.GPUs...)
	return copyOf
}

func (m *Manager) HealthLoop(ctx context.Context) error {
	ticker := time.NewTicker(30 * time.Second)
	defer ticker.Stop()

	for {
		select {
		case <-ctx.Done():
			return ctx.Err()
		case <-ticker.C:
			if err := m.DiscoverAndReport(ctx); err != nil {
				m.logger.Warn("periodic_capacity_check_failed", "error", err)
			}
		}
	}
}
