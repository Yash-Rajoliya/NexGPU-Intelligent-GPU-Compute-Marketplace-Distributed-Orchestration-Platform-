
package main

import (
	"context"
	"errors"
	"os"
	"os/signal"
	"syscall"
	"time"

	"dgcm/provider-agent/internal/agent"
	"dgcm/provider-agent/internal/capacity"
	"dgcm/provider-agent/internal/client"
	"dgcm/provider-agent/internal/logging"
	"dgcm/provider-agent/internal/metrics"
	"dgcm/provider-agent/internal/security"
	"dgcm/provider-agent/internal/workload"
)

func main() {
	logger := logging.New("provider-agent")
	cfg, err := agent.LoadConfig()
	if err != nil {
		logger.Error("configuration_invalid", "error", err)
		os.Exit(2)
	}

	ctx, stop := signal.NotifyContext(
		context.Background(),
		os.Interrupt,
		syscall.SIGTERM,
	)
	defer stop()

	registry := metrics.NewRegistry()
	capacityClient := client.NewCapacityClient(cfg, logger)
	workloadClient := client.NewWorkloadClient(cfg, logger)
	checkpointClient := client.NewCheckpointClient(cfg, logger)
	identityClient := client.NewIdentityClient(cfg, logger)

	securityManager := security.NewManager(cfg, logger)
	gpuDiscovery := capacity.NewGPUDiscovery(cfg, logger)
	nodeDiscovery := capacity.NewNodeDiscovery(cfg, logger)
	healthChecker := capacity.NewGPUHealthChecker(cfg, logger)
	capacityManager := capacity.NewManager(
		cfg,
		gpuDiscovery,
		nodeDiscovery,
		healthChecker,
		capacityClient,
		logger,
	)

	workloadManager := workload.NewManager(
		cfg,
		workloadClient,
		logger,
	)

	checkpointManager := workload.NewCheckpointAdapter(
		cfg,
		checkpointClient,
		logger,
	)

	runtimeAgent := agent.New(
		cfg,
		identityClient,
		capacityManager,
		workloadManager,
		checkpointManager,
		securityManager,
		registry,
		logger,
	)

	metricsServer := metrics.NewServer(cfg.MetricsAddress, registry, logger)
	go func() {
		if err := metricsServer.Start(ctx); err != nil &&
			!errors.Is(err, context.Canceled) {
			logger.Error("metrics_server_failed", "error", err)
		}
	}()

	if err := runtimeAgent.Run(ctx); err != nil && !errors.Is(err, context.Canceled) {
		logger.Error("agent_stopped_with_error", "error", err)
		stop()
	}

	shutdownCtx, cancel := context.WithTimeout(
		context.Background(),
		15*time.Second,
	)
	defer cancel()

	if err := runtimeAgent.Shutdown(shutdownCtx); err != nil {
		logger.Error("agent_shutdown_failed", "error", err)
	}
	if err := metricsServer.Shutdown(shutdownCtx); err != nil {
		logger.Error("metrics_shutdown_failed", "error", err)
	}
}
