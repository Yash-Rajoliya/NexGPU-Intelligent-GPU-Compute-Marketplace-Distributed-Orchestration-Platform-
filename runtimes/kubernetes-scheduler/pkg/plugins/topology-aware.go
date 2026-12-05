package topologyaware

import "github.com/dgcm/kubernetes-scheduler/pkg/scheduler"

type Plugin struct {
	PreferNVLinkAffinity bool
}

func (p *Plugin) Name() string {
	return "topology-aware"
}

func (p *Plugin) Score(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) float64 {
	if wl.GPUCount <= 1 {
		return 100.0
	}

	groups := make(map[string]int)
	available := 0
	for _, g := range node.GPUs {
		if g.Allocated || g.VRAMFreeMB < wl.MinVRAMPerGPUMB {
			continue
		}
		available++
		grp := g.NVLinkGroup
		if grp == "" {
			grp = "default"
		}
		groups[grp]++
	}

	maxSameGroup := 0
	for _, cnt := range groups {
		if cnt > maxSameGroup {
			maxSameGroup = cnt
		}
	}

	needed := wl.GPUCount
	if maxSameGroup >= needed {
		return 100.0
	}
	if available < needed {
		return 0.0
	}

	affinityRatio := float64(maxSameGroup) / float64(needed)
	if !p.PreferNVLinkAffinity {
		affinityRatio = 0.5 + (0.5 * affinityRatio)
	}
	return clampScore(affinityRatio * 100.0)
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