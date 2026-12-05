package telemetry

import (
	"fmt"
	"sync"
	"time"

	"github.com/dgcm/provider-agent/internal/health"
	"github.com/prometheus/client_golang/prometheus"
)

type ProviderTelemetry struct {
	mu                  sync.Mutex
	lastSnapshotKey     string
	Registry            *prometheus.Registry
	GPU                 *GPUMetrics
	System              *SystemMetrics
	DiagnosticRunsTotal *prometheus.CounterVec
	DiagnosticDuration  prometheus.Histogram
}

func NewProviderTelemetry() *ProviderTelemetry {
	reg := prometheus.NewRegistry()
	gpuMetrics := NewGPUMetrics()
	sysMetrics := NewSystemMetrics()

	gpuMetrics.Register(reg)
	sysMetrics.Register(reg)

	diagRuns := prometheus.NewCounterVec(
		prometheus.CounterOpts{
			Namespace: "dgcm",
			Subsystem: "provider_diagnostics",
			Name:      "runs_total",
			Help:      "Total diagnostic collection runs executed by the provider agent",
		},
		[]string{"outcome"},
	)

	diagDuration := prometheus.NewHistogram(
		prometheus.HistogramOpts{
			Namespace: "dgcm",
			Subsystem: "provider_diagnostics",
			Name:      "duration_seconds",
			Help:      "Duration of provider health and telemetry diagnostic runs in seconds",
			Buckets:   []float64{0.01, 0.05, 0.1, 0.25, 0.5, 1.0, 2.5, 5.0},
		},
	)

	reg.MustRegister(diagRuns, diagDuration)

	return &ProviderTelemetry{
		Registry:            reg,
		GPU:                 gpuMetrics,
		System:              sysMetrics,
		DiagnosticRunsTotal: diagRuns,
		DiagnosticDuration:  diagDuration,
	}
}

func (t *ProviderTelemetry) RecordDiagnostics(bundle *health.DiagnosticBundle, elapsed time.Duration, runErr error) {
	if elapsed < 0 {
		elapsed = 0
	}
	t.DiagnosticDuration.Observe(elapsed.Seconds())

	if runErr != nil || bundle == nil {
		t.DiagnosticRunsTotal.WithLabelValues("error").Inc()
		return
	}

	outcome := "healthy"
	if !bundle.Schedulable {
		outcome = "unhealthy"
	} else if bundle.GPUHealth != nil && bundle.GPUHealth.OverallStatus == health.GPUHealthDegraded {
		outcome = "degraded"
	} else if bundle.NodeHealth != nil && (bundle.NodeHealth.Status == health.NodeHealthDegraded || bundle.NodeHealth.Status == health.NodeHealthStale) {
		outcome = "degraded"
	}

	t.DiagnosticRunsTotal.WithLabelValues(outcome).Inc()

	t.mu.Lock()
	defer t.mu.Unlock()

	sig := t.buildSnapshotSignature(bundle, outcome)
	if sig == t.lastSnapshotKey {
		return
	}
	t.lastSnapshotKey = sig

	t.GPU.Record(bundle.GPUInventory, bundle.GPUHealth)
	t.System.Record(bundle.Node, bundle.Runtime, bundle)
}

func (t *ProviderTelemetry) buildSnapshotSignature(bundle *health.DiagnosticBundle, outcome string) string {
	var host string
	if bundle.Node != nil {
		host = bundle.Node.Hostname
	}
	var devCount int
	var freeMem int64
	if bundle.GPUInventory != nil {
		devCount = len(bundle.GPUInventory.Devices)
		for _, d := range bundle.GPUInventory.Devices {
			freeMem += d.MemoryFreeMB
		}
	}
	return fmt.Sprintf("%s|%s|%t|%d|%d", outcome, host, bundle.Schedulable, devCount, freeMem)
}