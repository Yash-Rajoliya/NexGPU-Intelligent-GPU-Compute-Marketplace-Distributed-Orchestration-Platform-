package agent

import (
	"context"
	"log/slog"
	"sync"
	"time"

	"github.com/dgcm/provider-agent/internal/capacity"
	"github.com/dgcm/provider-agent/internal/client"
	"github.com/dgcm/provider-agent/internal/config"
	"github.com/dgcm/provider-agent/internal/discovery"
	"github.com/dgcm/provider-agent/internal/health"
	"github.com/dgcm/provider-agent/internal/logging"
	"github.com/dgcm/provider-agent/internal/telemetry"
)

type Agent struct {
	mu              sync.RWMutex
	cfg             config.Config
	logger          *slog.Logger
	nodeDisc        *discovery.NodeDiscoverer
	gpuDisc         *discovery.GPUDiscoverer
	rtDisc          *discovery.RuntimeDiscoverer
	nodeHealth      *health.NodeHealthChecker
	gpuHealth       *health.GPUHealthChecker
	capacityMgr     *capacity.Manager
	registrar       *Registrar
	heartbeat       *HeartbeatRunner
	capacityClient  *client.CapacityClient
	telemetry       *telemetry.ProviderTelemetry
	lastCapacity    capacity.AllocatableCapacity
	lastDiagnostics *health.DiagnosticBundle
}

func NewAgent(cfg config.Config, logger *slog.Logger) *Agent {
	if logger == nil {
		logger = logging.NewLogger(cfg.LogLevel)
	}
	ctx := logging.WithNodeID(context.Background(), cfg.NodeID)
	scopedLogger := logging.FromContext(ctx, logger)

	nodeHealth := health.NewNodeHealthChecker()
	if cfg.StaleHealthThreshold > 0 {
		nodeHealth.MaxStaleAge = cfg.StaleHealthThreshold
	}

	reg := NewRegistrar(cfg, nil)
	schedClient := client.NewSchedulerClient(cfg.SchedulerURL)
	hb := NewHeartbeatRunner(cfg, schedClient, reg)

	return &Agent{
		cfg:            cfg,
		logger:         scopedLogger,
		nodeDisc:       discovery.NewNodeDiscoverer(),
		gpuDisc:        discovery.NewGPUDiscoverer(),
		rtDisc:         discovery.NewRuntimeDiscoverer(),
		nodeHealth:     nodeHealth,
		gpuHealth:      health.NewGPUHealthChecker(),
		capacityMgr:    capacity.NewManager(),
		registrar:      reg,
		heartbeat:      hb,
		capacityClient: client.NewCapacityClient(cfg.CapacityURL),
		telemetry:      telemetry.NewProviderTelemetry(),
	}
}

func (a *Agent) ReconcileOnce(ctx context.Context) (capacity.AllocatableCapacity, error) {
	start := time.Now()
	if ctx != nil && ctx.Err() != nil {
		a.telemetry.RecordDiagnostics(nil, time.Since(start), ctx.Err())
		return capacity.AllocatableCapacity{}, ctx.Err()
	}

	nodeProfile, err := a.nodeDisc.Discover(ctx)
	if err != nil {
		a.telemetry.RecordDiagnostics(nil, time.Since(start), err)
		return capacity.AllocatableCapacity{}, err
	}

	rtInfo, err := a.rtDisc.Discover(ctx)
	if err != nil {
		a.telemetry.RecordDiagnostics(nil, time.Since(start), err)
		return capacity.AllocatableCapacity{}, err
	}

	gpuInv, err := a.gpuDisc.Discover(ctx)
	if err != nil {
		a.telemetry.RecordDiagnostics(nil, time.Since(start), err)
		return capacity.AllocatableCapacity{}, err
	}

	if _, registered := a.registrar.SessionToken(); !registered {
		if _, regErr := a.registrar.RegisterWithRetry(ctx, nodeProfile, gpuInv); regErr != nil {
			a.logger.Warn("registration retry exhausted during reconcile", "error", regErr)
		}
	}

	now := time.Now().UTC()
	nodeRep := a.nodeHealth.EvaluateAt(nodeProfile, rtInfo, now)
	gpuRep := a.gpuHealth.Evaluate(gpuInv)

	schedulable := nodeRep.Status != health.NodeHealthNotReady &&
		nodeRep.Status != health.NodeHealthStale &&
		gpuRep.OverallStatus != health.GPUHealthUnhealthy

	diag := &health.DiagnosticBundle{
		GeneratedAt:  now,
		Schedulable:  schedulable,
		NodeHealth:   nodeRep,
		GPUHealth:    gpuRep,
		Node:         nodeProfile,
		Runtime:      rtInfo,
		GPUInventory: gpuInv,
	}

	capSnap := a.capacityMgr.Refresh(ctx, nodeProfile, gpuInv, diag)
	capSnap.Schedulable = capSnap.Schedulable && schedulable

	if err := a.heartbeat.BeatOnce(ctx, nodeProfile, capSnap); err != nil {
		a.logger.Warn("heartbeat failed, re-evaluating registration session",
			"error", err,
			"backoff", a.heartbeat.CurrentBackoff(),
		)
		if a.heartbeat.Status().ConsecutiveFail >= 2 {
			a.registrar.InvalidateSession()
			if _, reRegErr := a.registrar.RegisterWithRetry(ctx, nodeProfile, gpuInv); reRegErr != nil {
				a.logger.Warn("re-registration after heartbeat failures failed", "error", reRegErr)
			} else if retryErr := a.heartbeat.BeatOnce(ctx, nodeProfile, capSnap); retryErr != nil {
				a.logger.Warn("heartbeat retry after re-registration failed", "error", retryErr)
			}
		}
	}

	if capErr := a.capacityClient.ReportCapacity(ctx, capSnap); capErr != nil {
		a.logger.Warn("capacity report failed", "error", capErr)
	}

	a.telemetry.RecordDiagnostics(diag, time.Since(start), nil)

	a.mu.Lock()
	a.lastCapacity = capSnap
	a.lastDiagnostics = diag
	a.mu.Unlock()

	return capSnap, nil
}

func (a *Agent) Run(ctx context.Context) error {
	interval := a.cfg.HeartbeatInterval
	if interval <= 0 {
		interval = 5 * time.Second
	}

	if _, err := a.ReconcileOnce(ctx); err != nil && ctx.Err() != nil {
		return ctx.Err()
	}

	ticker := time.NewTicker(interval)
	defer ticker.Stop()

	for {
		select {
		case <-ctx.Done():
			return ctx.Err()
		case <-ticker.C:
			delay := a.heartbeat.CurrentBackoff()
			if delay > 0 {
				if err := sleepWithContext(ctx, delay); err != nil {
					return err
				}
			}
			if _, err := a.ReconcileOnce(ctx); err != nil && ctx.Err() != nil {
				return ctx.Err()
			}
		}
	}
}

func (a *Agent) LastCapacity() capacity.AllocatableCapacity {
	a.mu.RLock()
	defer a.mu.RUnlock()
	return a.lastCapacity
}