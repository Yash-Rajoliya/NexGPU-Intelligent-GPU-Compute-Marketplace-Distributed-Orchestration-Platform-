package telemetry

import (
	"time"

	"github.com/dgcm/provider-agent/internal/health"
	"github.com/prometheus/client_golang/prometheus"
)

type ProviderTelemetry struct {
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
	} else if bundle.NodeHealth != nil && bundle.NodeHealth.Status == health.NodeHealthDegraded {
		outcome = "degraded"
	}

	t.DiagnosticRunsTotal.WithLabelValues(outcome).Inc()
	t.GPU.Record(bundle.GPUInventory, bundle.GPUHealth)
	t.System.Record(bundle.Node, bundle.Runtime, bundle)
}