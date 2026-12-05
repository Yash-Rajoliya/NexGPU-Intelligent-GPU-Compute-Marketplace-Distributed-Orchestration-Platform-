package plugins

import "github.com/dgcm/kubernetes-scheduler/pkg/scheduler"

type ReliabilityAwarePlugin struct {
	MaxECCErrors   int64
	MinHealthScore float64
}

func (p *ReliabilityAwarePlugin) Score(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) float64 {
	_ = wl
	if len(node.GPUs) == 0 {
		return 0
	}

	maxECC := p.MaxECCErrors
	if maxECC <= 0 {
		maxECC = 2
	}
	minHealth := p.MinHealthScore
	if minHealth <= 0 {
		minHealth = 0.70
	}

	var sum float64
	for _, g := range node.GPUs {
		h := g.HealthScore
		if h <= 0 && g.ECCErrors == 0 && g.TemperatureC < 85 {
			h = 1.0
		}
		if h > 1.0 {
			h = h / 100.0
		}
		if h < minHealth {
			h *= 0.5
		}
		if g.ECCErrors > maxECC {
			h *= 0.4
		}
		if h < 0 {
			h = 0
		}
		if h > 1 {
			h = 1
		}
		sum += h
	}

	return clampScore((sum / float64(len(node.GPUs))) * 100.0)
}