package plugins

import "github.com/dgcm/kubernetes-scheduler/pkg/scheduler"

type CostAwarePlugin struct {
	DefaultHourlyRateUSD float64
}

func EstimateWorkloadHourlyCost(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate, defaultRate float64) float64 {
	if wl.GPUCount <= 0 {
		return 0
	}
	rate := defaultRate
	if rate <= 0 {
		rate = 2.50
	}

	var total float64
	count := 0
	for _, g := range node.GPUs {
		if g.Allocated {
			continue
		}
		gpuRate := g.HourlyCostUSD
		if gpuRate <= 0 {
			gpuRate = rate
		}
		total += gpuRate
		count++
		if count == wl.GPUCount {
			break
		}
	}
	for count < wl.GPUCount {
		total += rate
		count++
	}
	return total
}

func (p *CostAwarePlugin) Score(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) float64 {
	cost := EstimateWorkloadHourlyCost(wl, node, p.DefaultHourlyRateUSD)
	maxBudget := wl.MaxHourlyCostUSD
	if maxBudget <= 0 {
		maxBudget = float64(maxInt(1, wl.GPUCount)) * 5.0
	}
	if cost > maxBudget {
		return 10.0
	}
	savings := 1.0 - (cost / maxBudget)
	return clampScore(20.0 + (savings * 80.0))
}

func maxInt(a, b int) int {
	if a > b {
		return a
	}
	return b
}