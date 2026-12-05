
package capacity

import (
	"math"
	"time"
)

type CapacityMetrics struct {
	TotalGPUs      int       `json:"totalGpus"`
	ReadyGPUs      int       `json:"readyGpus"`
	HealthyGPUs    int       `json:"healthyGpus"`
	AverageUtilization float64 `json:"averageUtilization"`
	AverageTemperature float64 `json:"averageTemperatureC"`
	ObservedAt     time.Time `json:"observedAt"`
}

func BuildMetrics(snapshot Snapshot) CapacityMetrics {
	result := CapacityMetrics{
		TotalGPUs:   snapshot.TotalGPUCount,
		ReadyGPUs:   snapshot.ReadyGPUCount,
		HealthyGPUs: snapshot.HealthyGPUCount,
		ObservedAt:  snapshot.ObservedAt,
	}
	var utilization, temperature float64
	var count int

	for _, gpu := range snapshot.GPUs {
		if math.IsNaN(gpu.Utilization) || math.IsInf(gpu.Utilization, 0) {
			continue
		}
		utilization += gpu.Utilization
		if !math.IsNaN(gpu.TemperatureC) && !math.IsInf(gpu.TemperatureC, 0) {
			temperature += gpu.TemperatureC
		}
		count++
	}
	if count > 0 {
		result.AverageUtilization = utilization / float64(count)
		result.AverageTemperature = temperature / float64(count)
	}
	return result
}
