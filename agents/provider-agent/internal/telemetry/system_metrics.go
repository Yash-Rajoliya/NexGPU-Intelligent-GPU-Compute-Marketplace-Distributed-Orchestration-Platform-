package telemetry

import (
	"sync"

	"github.com/dgcm/provider-agent/internal/discovery"
	"github.com/dgcm/provider-agent/internal/health"
	"github.com/prometheus/client_golang/prometheus"
)

type SystemMetrics struct {
	mu             sync.Mutex
	lastSignatures map[string]float64
	CPUCores       *prometheus.GaugeVec
	MemoryTotalMB  *prometheus.GaugeVec
	Schedulable    *prometheus.GaugeVec
	RuntimeReady   *prometheus.GaugeVec
}

func NewSystemMetrics() *SystemMetrics {
	return &SystemMetrics{
		lastSignatures: make(map[string]float64),
		CPUCores: prometheus.NewGaugeVec(
			prometheus.GaugeOpts{
				Namespace: "dgcm",
				Subsystem: "provider_node",
				Name:      "cpu_cores",
				Help:      "Available CPU cores on the provider node",
			},
			[]string{"hostname", "arch"},
		),
		MemoryTotalMB: prometheus.NewGaugeVec(
			prometheus.GaugeOpts{
				Namespace: "dgcm",
				Subsystem: "provider_node",
				Name:      "memory_total_mb",
				Help:      "Total host RAM in megabytes on the provider node",
			},
			[]string{"hostname", "arch"},
		),
		Schedulable: prometheus.NewGaugeVec(
			prometheus.GaugeOpts{
				Namespace: "dgcm",
				Subsystem: "provider_node",
				Name:      "schedulable",
				Help:      "Whether the provider node is eligible to schedule GPU workloads (1=yes, 0=no)",
			},
			[]string{"hostname", "status"},
		),
		RuntimeReady: prometheus.NewGaugeVec(
			prometheus.GaugeOpts{
				Namespace: "dgcm",
				Subsystem: "provider_node",
				Name:      "runtime_ready",
				Help:      "Whether a supported container runtime is available (1=yes, 0=no)",
			},
			[]string{"hostname", "runtime"},
		),
	}
}

func (m *SystemMetrics) Register(reg prometheus.Registerer) {
	if reg == nil {
		return
	}
	reg.MustRegister(
		m.CPUCores,
		m.MemoryTotalMB,
		m.Schedulable,
		m.RuntimeReady,
	)
}

func (m *SystemMetrics) setIfChanged(key string, val float64, setter func(float64)) {
	if prev, ok := m.lastSignatures[key]; ok && prev == val {
		return
	}
	m.lastSignatures[key] = val
	setter(val)
}

func (m *SystemMetrics) Record(
	node *discovery.NodeProfile,
	runtimeInfo *discovery.RuntimeInfo,
	bundle *health.DiagnosticBundle,
) {
	m.mu.Lock()
	defer m.mu.Unlock()

	if node != nil {
		m.setIfChanged("cpu:"+node.Hostname+":"+node.Architecture, float64(node.CPUCores), func(v float64) {
			m.CPUCores.WithLabelValues(node.Hostname, node.Architecture).Set(v)
		})
		m.setIfChanged("mem:"+node.Hostname+":"+node.Architecture, float64(node.MemoryTotalMB), func(v float64) {
			m.MemoryTotalMB.WithLabelValues(node.Hostname, node.Architecture).Set(v)
		})
	}

	hostname := "unknown-node"
	if node != nil && node.Hostname != "" {
		hostname = node.Hostname
	}

	rtName := "none"
	rtVal := 0.0
	if runtimeInfo != nil {
		rtName = runtimeInfo.ContainerRuntime
		if runtimeInfo.ContainerdAvail || runtimeInfo.DockerAvailable {
			rtVal = 1.0
		}
	}
	m.setIfChanged("rt:"+hostname+":"+rtName, rtVal, func(v float64) {
		m.RuntimeReady.WithLabelValues(hostname, rtName).Set(v)
	})

	if bundle != nil {
		schedVal := 0.0
		if bundle.Schedulable {
			schedVal = 1.0
		}
		status := string(health.NodeHealthReady)
		if bundle.NodeHealth != nil {
			status = string(bundle.NodeHealth.Status)
		}
		m.setIfChanged("sched:"+hostname+":"+status, schedVal, func(v float64) {
			m.Schedulable.WithLabelValues(hostname, status).Set(v)
		})
	}
}