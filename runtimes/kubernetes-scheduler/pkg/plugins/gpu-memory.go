package gpumemory

import "github.com/dgcm/kubernetes-scheduler/pkg/scheduler"

type Plugin struct {
	HeadroomRatio float64
}

func (p *Plugin) Name() string {
	return "gpu-memory"
}

func (p *Plugin) Score(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) float64 {
	if wl.GPUCount <= 0 {
		return 100.0
	}
	neededPerGPU := wl.MinVRAMPerGPUMB
	if neededPerGPU <= 0 {
		neededPerGPU = 1024
	}
	headroom := p.HeadroomRatio
	if headroom < 0 {
		headroom = 0
	}
	targetPerGPU := float64(neededPerGPU) * (1.0 + headroom)

	var matching, eligible int
	for _, g := range node.GPUs {
		if g.Allocated || g.VRAMFreeMB < neededPerGPU {
			continue
		}
		eligible++
		if float64(g.VRAMFreeMB) >= targetPerGPU {
			matching++
		}
	}
	if eligible < wl.GPUCount {
		return 0
	}
	cappedMatching := matching
	if cappedMatching > wl.GPUCount {
		cappedMatching = wl.GPUCount
	}
	ratio := float64(cappedMatching) / float64(wl.GPUCount)
	return clampScore(ratio * 100.0)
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