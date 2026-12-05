
package agent

import (
	"context"
	"fmt"
	"sync"
	"time"

	"dgcm/provider-agent/internal/capacity"
	"dgcm/provider-agent/internal/logging"
	"dgcm/provider-agent/internal/metrics"
	"dgcm/provider-agent/internal/security"
	"dgcm/provider-agent/internal/workload"
)

type IdentityClient interface {
	Register(context.Context, RegistrationRequest) error
}

type CapacityManager interface {
	DiscoverAndReport(context.Context) error
	HealthLoop(context.Context) error
	Snapshot() capacity.Snapshot
}

type WorkloadManager interface {
	Run(context.Context) error
	Shutdown(context.Context) error
}

type CheckpointManager interface {
	RecoverInterrupted(context.Context) error
}

type SecurityManager interface {
	VerifyStartup(context.Context) error
}

type Agent struct {
	cfg        Config
	identity   IdentityClient
	capacity   CapacityManager
	workloads  WorkloadManager
	checkpoint CheckpointManager
	security   SecurityManager
	metrics    *metrics.Registry
	logger     *logging.Logger

	mu         sync.Mutex
	started    bool
	shutdown   bool
	cancel     context.CancelFunc
	done       chan struct{}
}

func New(
	cfg Config,
	identity IdentityClient,
	capacityManager CapacityManager,
	workloadManager WorkloadManager,
	checkpointManager CheckpointManager,
	securityManager SecurityManager,
	registry *metrics.Registry,
	logger *logging.Logger,
) *Agent {
	return &Agent{
		cfg:        cfg,
		identity:   identity,
		capacity:   capacityManager,
		workloads:  workloadManager,
		checkpoint: checkpointManager,
		security:   securityManager,
		metrics:    registry,
		logger:     logger,
		done:       make(chan struct{}),
	}
}

func (a *Agent) Run(parent context.Context) error {
	a.mu.Lock()
	if a.started {
		a.mu.Unlock()
		return fmt.Errorf("agent already started")
	}
	if a.shutdown {
		a.mu.Unlock()
		return fmt.Errorf("agent has already shut down")
	}
	ctx, cancel := context.WithCancel(parent)
	a.cancel = cancel
	a.started = true
	a.mu.Unlock()

	defer close(a.done)

	if err := a.security.VerifyStartup(ctx); err != nil {
		return fmt.Errorf("startup security verification: %w", err)
	}
	if err := a.identity.Register(ctx, a.registrationRequest()); err != nil {
		return fmt.Errorf("register agent: %w", err)
	}
	if err := a.checkpoint.RecoverInterrupted(ctx); err != nil {
		a.logger.Warn("checkpoint_recovery_incomplete", "error", err)
	}

	if err := a.capacity.DiscoverAndReport(ctx); err != nil {
		a.logger.Warn("initial_capacity_report_failed", "error", err)
	}

	go a.capacity.HealthLoop(ctx)
	go a.workloads.Run(ctx)
	go a.heartbeatLoop(ctx)
	go a.discoveryLoop(ctx)

	<-ctx.Done()
	return ctx.Err()
}

func (a *Agent) registrationRequest() RegistrationRequest {
	return RegistrationRequest{
		AgentID:    a.cfg.AgentID,
		ProviderID: a.cfg.ProviderID,
		ClusterID:  a.cfg.ClusterID,
		NodeName:   a.cfg.NodeName,
		Region:     a.cfg.Region,
		Version:    "1.0.0",
	}
}

func (a *Agent) heartbeatLoop(ctx context.Context) {
	ticker := time.NewTicker(a.cfg.HeartbeatInterval)
	defer ticker.Stop()

	for {
		select {
		case <-ctx.Done():
			return
		case <-ticker.C:
			snapshot := a.capacity.Snapshot()
			a.metrics.SetConnected(snapshot.ReadyGPUCount)
			a.logger.Debug(
				"heartbeat_tick",
				"ready_gpus", snapshot.ReadyGPUCount,
				"node", a.cfg.NodeName,
			)
		}
	}
}

func (a *Agent) discoveryLoop(ctx context.Context) {
	ticker := time.NewTicker(a.cfg.DiscoveryInterval)
	defer ticker.Stop()

	for {
		select {
		case <-ctx.Done():
			return
		case <-ticker.C:
			if err := a.capacity.DiscoverAndReport(ctx); err != nil {
				a.logger.Warn("capacity_discovery_failed", "error", err)
			}
		}
	}
}

func (a *Agent) Shutdown(ctx context.Context) error {
	a.mu.Lock()
	if a.shutdown {
		a.mu.Unlock()
		return nil
	}
	a.shutdown = true
	cancel := a.cancel
	started := a.started
	a.mu.Unlock()

	if cancel != nil {
		cancel()
	}

	var errs []error
	if started {
		select {
		case <-a.done:
		case <-ctx.Done():
			errs = append(errs, ctx.Err())
		}
	}
	if err := a.workloads.Shutdown(ctx); err != nil {
		errs = append(errs, err)
	}
	return errorsJoin(errs)
}

func errorsJoin(errs []error) error {
	switch len(errs) {
	case 0:
		return nil
	case 1:
		return errs[0]
	default:
		return fmt.Errorf("shutdown errors: %v", errs)
	}
}

// Compile-time references ensure the intended interfaces remain explicit.
var (
	_ = (*workload.Manager)(nil)
	_ = (*security.Manager)(nil)
)
