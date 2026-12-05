package health

import (
	"time"

	"github.com/dgcm/provider-agent/internal/discovery"
)

type GPUHealthStatus string

const (
	GPUHealthHealthy   GPUHealthStatus = "HEALTHY"
	GPUHealthDegraded  GPUHealthStatus = "DEGRADED"
	GPUHealthUnhealthy GPUHealthStatus = "UNHEALTHY"
)

type GPUDeviceHealth struct {
	Index          int             `json:"index"`
	UUID           string          `json:"uuid"`
	Name           string          `json:"name"`
	Status         GPUHealthStatus `json:"status"`
	HealthScore    float64         `json:"health_score"`
	TemperatureC   float64         `json:"temperature_c"`
	ECCErrors      int64           `json:"ecc_errors"`
	MemoryFreeMB   int64           `json:"memory_free_mb"`
	MemoryTotalMB  int64           `json:"memory_total_mb"`
	Issues         []string        `json:"issues"`
}

type GPUHealthReport struct {
	CheckedAt      time.Time         `json:"checked_at"`
	OverallStatus  GPUHealthStatus   `json:"overall_status"`
	HealthyCount   int               `json:"healthy_count"`
	DegradedCount  int               `json:"degraded_count"`
	UnhealthyCount int               `json:"unhealthy_count"`
	Devices        []GPUDeviceHealth `json:"devices"`
}

type GPUHealthChecker struct {
	TempWarnC      float64
	TempCritC      float64
	ECCWarnCount   int64
	ECCCritCount   int64
	MinFreeMemMB   int64
}

func NewGPUHealthChecker() *GPUHealthChecker {
	return &GPUHealthChecker{
		TempWarnC:    80.0,
		TempCritC:    88.0,
		ECCWarnCount: 1,
		ECCCritCount: 5,
		MinFreeMemMB: 512,
	}
}

func (c *GPUHealthChecker) Evaluate(inventory *discovery.GPUInventory) *GPUHealthReport {
	now := time.Now().UTC()
	if inventory == nil || len(inventory.Devices) == 0 {
		return &GPUHealthReport{
			CheckedAt:     now,
			OverallStatus: GPUHealthHealthy,
			Devices:       []GPUDeviceHealth{},
		}
	}

	devices := make([]GPUDeviceHealth, 0, len(inventory.Devices))
	var healthy, degraded, unhealthy int

	for _, dev := range inventory.Devices {
		dh := c.evaluateDevice(dev)
		devices = append(devices, dh)
		switch dh.Status {
		case GPUHealthHealthy:
			healthy++
		case GPUHealthDegraded:
			degraded++
		case GPUHealthUnhealthy:
			unhealthy++
		}
	}

	overall := GPUHealthHealthy
	if unhealthy > 0 {
		overall = GPUHealthUnhealthy
	} else if degraded > 0 {
		overall = GPUHealthDegraded
	}

	return &GPUHealthReport{
		CheckedAt:      now,
		OverallStatus:  overall,
		HealthyCount:   healthy,
		DegradedCount:  degraded,
		UnhealthyCount: unhealthy,
		Devices:        devices,
	}
}

func (c *GPUHealthChecker) evaluateDevice(dev discovery.GPUDevice) GPUDeviceHealth {
	score := 100.0
	status := GPUHealthHealthy
	issues := make([]string, 0)

	if dev.ECCErrors >= c.ECCCritCount {
		score -= 55.0
		status = GPUHealthUnhealthy
		issues = append(issues, "critical_ecc_errors")
	} else if dev.ECCErrors >= c.ECCWarnCount {
		score -= 20.0
		if status != GPUHealthUnhealthy {
			status = GPUHealthDegraded
		}
		issues = append(issues, "elevated_ecc_errors")
	}

	if dev.TemperatureC >= c.TempCritC {
		score -= 45.0
		status = GPUHealthUnhealthy
		issues = append(issues, "critical_temperature")
	} else if dev.TemperatureC >= c.TempWarnC {
		score -= 15.0
		if status != GPUHealthUnhealthy {
			status = GPUHealthDegraded
		}
		issues = append(issues, "high_temperature")
	}

	if dev.MemoryTotalMB > 0 && dev.MemoryFreeMB < c.MinFreeMemMB {
		score -= 25.0
		if status != GPUHealthUnhealthy {
			status = GPUHealthDegraded
		}
		issues = append(issues, "low_free_memory")
	}

	if score < 0 {
		score = 0
	}

	return GPUDeviceHealth{
		Index:         dev.Index,
		UUID:          dev.UUID,
		Name:          dev.Name,
		Status:        status,
		HealthScore:   score,
		TemperatureC:  dev.TemperatureC,
		ECCErrors:     dev.ECCErrors,
		MemoryFreeMB:  dev.MemoryFreeMB,
		MemoryTotalMB: dev.MemoryTotalMB,
		Issues:        issues,
	}
}