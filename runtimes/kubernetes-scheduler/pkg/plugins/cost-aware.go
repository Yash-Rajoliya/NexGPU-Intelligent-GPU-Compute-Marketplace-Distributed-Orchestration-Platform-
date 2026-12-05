package costaware

import "github.com/dgcm/kubernetes-scheduler/pkg/scheduler"

type Plugin struct {
	DefaultHourlyRateUSD float64
}

func (p *Plugin) Name() string {
	return "cost-aware"
}

func EstimateHourlyCost(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate, defaultRate float64) float64 {
	if wl.GPUCount <= 0 {
		return 0
	}
	rate := defaultRate
	if rate <= 0 {
		rate = 2.50
	}

	var total float64
	selected := 0
	for _, g := range node.GPUs {
		if g.Allocated || g.VRAMFreeMB < wl.MinVRAMPerGPUMB {
			continue
		}
		gpuRate := g.HourlyCostUSD
		if gpuRate <= 0 {
			gpuRate = rate
		}
		total += gpuRate
		selected++
		if selected == wl.GPUCount {
			break
		}
	}
	for selected < wl.GPUCount {
		total += rate
		selected++
	}
	return total
}

func (p *Plugin) Score(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) float64 {
	cost := EstimateHourlyCost(wl, node, p.DefaultHourlyRateUSD)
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

func clampScore(v float64) float64 {
	if v < 0 {
		return 0
	}
	if v > 100 {
		return 100
	}
	return v
}

func maxInt(a, b int) int {
	if a > b {
		return a
	}
	return b
}