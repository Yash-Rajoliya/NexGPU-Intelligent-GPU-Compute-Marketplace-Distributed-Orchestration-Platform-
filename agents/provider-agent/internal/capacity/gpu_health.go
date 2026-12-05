
package capacity

import (
	"context"
	"fmt"
	"math"
	"time"
)

type GPUHealthChecker struct {
	maxTemperatureC float64
	maxUtilization  float64
}

func NewGPUHealthChecker(_ interface{}, _ interface{}) *GPUHealthChecker {
	return &GPUHealthChecker{
		maxTemperatureC: 90,
		maxUtilization:  1.0,
	}
}

func (c *GPUHealthChecker) Check(ctx context.Context, gpus []GPU) ([]GPU, error) {
	if err := ctx.Err(); err != nil {
		return nil, err
	}

	result := append([]GPU(nil), gpus...)
	for i := range result {
		gpu := &result[i]
		if gpu.ID == "" || gpu.MemoryMiB <= 0 {
			return nil, fmt.Errorf("GPU identity or memory is invalid")
		}
		if math.IsNaN(gpu.Utilization) || math.IsInf(gpu.Utilization, 0) ||
			gpu.Utilization < 0 || gpu.Utilization > c.maxUtilization {
			gpu.Healthy = false
		}
		if math.IsNaN(gpu.TemperatureC) || math.IsInf(gpu.TemperatureC, 0) ||
			gpu.TemperatureC >= c.maxTemperatureC {
			gpu.Healthy = false
		}
		gpu.Ready = gpu.Healthy && gpu.Utilization < 0.98
		gpu.LastObservedAt = time.Now().UTC()
	}
	return result, nil
}
