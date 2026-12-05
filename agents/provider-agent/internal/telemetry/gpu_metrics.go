package telemetry

import (
	"fmt"
	"sync"

	"github.com/dgcm/provider-agent/internal/discovery"
	"github.com/dgcm/provider-agent/internal/health"
	"github.com/prometheus/client_golang/prometheus"
)

type GPUMetrics struct {
	mu             sync.Mutex
	lastSignatures map[string]float64
	DeviceCount    *prometheus.GaugeVec
	MemoryTotalMB  *prometheus.GaugeVec
	MemoryFreeMB   *prometheus.GaugeVec
	UtilizationPct *prometheus.GaugeVec
	TemperatureC   *prometheus.GaugeVec
	PowerDrawWatts *prometheus.GaugeVec
	ECCErrorsTotal *prometheus.GaugeVec
	HealthScore    *prometheus.GaugeVec
}

func NewGPUMetrics() *GPUMetrics {
	return &GPUMetrics{
		lastSignatures: make(map[string]float64),
		DeviceCount: prometheus.NewGaugeVec(
			prometheus.GaugeOpts{
				Namespace: "dgcm",
				Subsystem: "provider_gpu",
				Name:      "devices_total",
				Help:      "Number of discovered GPU devices on the provider node",
			},
			[]string{"gpu_model", "driver"},
		),
		MemoryTotalMB: prometheus.NewGaugeVec(
			prometheus.GaugeOpts{
				Namespace: "dgcm",
				Subsystem: "provider_gpu",
				Name:      "memory_total_mb",
				Help:      "Total GPU memory in megabytes",
			},
			[]string{"gpu_index", "gpu_uuid", "gpu_model"},
		),
		MemoryFreeMB: prometheus.NewGaugeVec(
			prometheus.GaugeOpts{
				Namespace: "dgcm",
				Subsystem: "provider_gpu",
				Name:      "memory_free_mb",
				Help:      "Free GPU memory in megabytes",
			},
			[]string{"gpu_index", "gpu_uuid", "gpu_model"},
		),
		UtilizationPct: prometheus.NewGaugeVec(
			prometheus.GaugeOpts{
				Namespace: "dgcm",
				Subsystem: "provider_gpu",
				Name:      "utilization_pct",
				Help:      "GPU compute utilization percentage",
			},
			[]string{"gpu_index", "gpu_uuid", "gpu_model"},
		),
		TemperatureC: prometheus.NewGaugeVec(
			prometheus.GaugeOpts{
				Namespace: "dgcm",
				Subsystem: "provider_gpu",
				Name:      "temperature_celsius",
				Help:      "GPU core temperature in Celsius",
			},
			[]string{"gpu_index", "gpu_uuid", "gpu_model"},
		),
		PowerDrawWatts: prometheus.NewGaugeVec(
			prometheus.GaugeOpts{
				Namespace: "dgcm",
				Subsystem: "provider_gpu",
				Name:      "power_draw_watts",
				Help:      "GPU power draw in watts",
			},
			[]string{"gpu_index", "gpu_uuid", "gpu_model"},
		),
		ECCErrorsTotal: prometheus.NewGaugeVec(
			prometheus.GaugeOpts{
				Namespace: "dgcm",
				Subsystem: "provider_gpu",
				Name:      "ecc_errors_total",
				Help:      "Uncorrected volatile ECC error count per GPU",
			},
			[]string{"gpu_index", "gpu_uuid", "gpu_model"},
		),
		HealthScore: prometheus.NewGaugeVec(
			prometheus.GaugeOpts{
				Namespace: "dgcm",
				Subsystem: "provider_gpu",
				Name:      "health_score",
				Help:      "Computed GPU health score from 0 to 100",
			},
			[]string{"gpu_index", "gpu_uuid", "gpu_model", "status"},
		),
	}
}

func (m *GPUMetrics) Register(reg prometheus.Registerer) {
	if reg == nil {
		return
	}
	reg.MustRegister(
		m.DeviceCount,
		m.MemoryTotalMB,
		m.MemoryFreeMB,
		m.UtilizationPct,
		m.TemperatureC,
		m.PowerDrawWatts,
		m.ECCErrorsTotal,
		m.HealthScore,
	)
}

func (m *GPUMetrics) setIfChanged(key string, val float64, setter func(float64)) {
	if prev, ok := m.lastSignatures[key]; ok && prev == val {
		return
	}
	m.lastSignatures[key] = val
	setter(val)
}

func (m *GPUMetrics) Record(inv *discovery.GPUInventory, healthReport *health.GPUHealthReport) {
	if inv == nil {
		return
	}

	m.mu.Lock()
	defer m.mu.Unlock()

	modelCounts := make(map[string]int)
	healthByIndex := make(map[int]health.GPUDeviceHealth)
	if healthReport != nil {
		for _, dh := range healthReport.Devices {
			healthByIndex[dh.Index] = dh
		}
	}

	for _, dev := range inv.Devices {
		modelCounts[dev.Name]++
		idxStr := fmt.Sprintf("%d", dev.Index)
		devPrefix := fmt.Sprintf("dev:%d:%s:%s", dev.Index, dev.UUID, dev.Name)

		m.setIfChanged(devPrefix+":mem_total", float64(dev.MemoryTotalMB), func(v float64) {
			m.MemoryTotalMB.WithLabelValues(idxStr, dev.UUID, dev.Name).Set(v)
		})
		m.setIfChanged(devPrefix+":mem_free", float64(dev.MemoryFreeMB), func(v float64) {
			m.MemoryFreeMB.WithLabelValues(idxStr, dev.UUID, dev.Name).Set(v)
		})
		m.setIfChanged(devPrefix+":util", dev.UtilizationPct, func(v float64) {
			m.UtilizationPct.WithLabelValues(idxStr, dev.UUID, dev.Name).Set(v)
		})
		m.setIfChanged(devPrefix+":temp", dev.TemperatureC, func(v float64) {
			m.TemperatureC.WithLabelValues(idxStr, dev.UUID, dev.Name).Set(v)
		})
		m.setIfChanged(devPrefix+":power", dev.PowerDrawWatts, func(v float64) {
			m.PowerDrawWatts.WithLabelValues(idxStr, dev.UUID, dev.Name).Set(v)
		})
		m.setIfChanged(devPrefix+":ecc", float64(dev.ECCErrors), func(v float64) {
			m.ECCErrorsTotal.WithLabelValues(idxStr, dev.UUID, dev.Name).Set(v)
		})

		score := 100.0
		status := string(health.GPUHealthHealthy)
		if dh, ok := healthByIndex[dev.Index]; ok {
			score = dh.HealthScore
			status = string(dh.Status)
		}
		m.setIfChanged(devPrefix+":health:"+status, score, func(v float64) {
			m.HealthScore.WithLabelValues(idxStr, dev.UUID, dev.Name, status).Set(v)
		})
	}

	for model, count := range modelCounts {
		m.setIfChanged(fmt.Sprintf("count:%s:%s", model, inv.Driver), float64(count), func(v float64) {
			m.DeviceCount.WithLabelValues(model, inv.Driver).Set(v)
		})
	}
}