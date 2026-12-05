package reliabilityaware

import "github.com/dgcm/kubernetes-scheduler/pkg/scheduler"

type Plugin struct {
	MaxECCErrors   int64
	MinHealthScore float64
}

func (p *Plugin) Name() string {
	return "reliability-aware"
}

func (p *Plugin) Score(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) float64 {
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
	var evaluated int
	for _, g := range node.GPUs {
		if g.Allocated {
			continue
		}
		evaluated++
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

	if evaluated == 0 {
		return 0
	}
	return clampScore((sum / float64(evaluated)) * 100.0)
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