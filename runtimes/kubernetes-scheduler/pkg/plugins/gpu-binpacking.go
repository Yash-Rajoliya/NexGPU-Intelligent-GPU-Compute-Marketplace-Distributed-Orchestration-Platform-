package plugins

import (
	"sort"

	"github.com/dgcm/kubernetes-scheduler/pkg/scheduler"
)

type GPUBinpackingPlugin struct {
	PreferHighUtilization bool
}

func (p *GPUBinpackingPlugin) Score(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) float64 {
	if len(node.GPUs) == 0 {
		return 0
	}

	var totalVRAM, freeVRAM int64
	var utilSum float64
	for _, g := range node.GPUs {
		totalVRAM += g.VRAMTotalMB
		freeVRAM += g.VRAMFreeMB
		utilSum += g.UtilizationPct
	}

	if totalVRAM <= 0 {
		return 0
	}

	usedRatio := float64(totalVRAM-freeVRAM) / float64(totalVRAM)
	if usedRatio < 0 {
		usedRatio = 0
	} else if usedRatio > 1 {
		usedRatio = 1
	}

	avgUtil := (utilSum / float64(len(node.GPUs))) / 100.0
	if avgUtil < 0 {
		avgUtil = 0
	} else if avgUtil > 1 {
		avgUtil = 1
	}

	score := (usedRatio * 0.75) + (avgUtil * 0.25)
	if !p.PreferHighUtilization {
		score = 1.0 - score
	}
	return clampScore(score * 100.0)
}

func SelectBinpackedGPUs(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) []scheduler.GPUCandidate {
	eligible := make([]scheduler.GPUCandidate, 0, len(node.GPUs))
	for _, g := range node.GPUs {
		if !g.Allocated && g.VRAMFreeMB >= wl.MinVRAMPerGPUMB {
			eligible = append(eligible, g)
		}
	}
	sort.Slice(eligible, func(i, j int) bool {
		if eligible[i].VRAMFreeMB == eligible[j].VRAMFreeMB {
			return eligible[i].Index < eligible[j].Index
		}
		return eligible[i].VRAMFreeMB < eligible[j].VRAMFreeMB
	})
	if wl.GPUCount > len(eligible) {
		return eligible
	}
	return eligible[:wl.GPUCount]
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