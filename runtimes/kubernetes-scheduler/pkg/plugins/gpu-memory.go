package plugins

import "github.com/dgcm/kubernetes-scheduler/pkg/scheduler"

type GPUMemoryPlugin struct {
	HeadroomRatio float64
}

func (p *GPUMemoryPlugin) Score(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) float64 {
	neededPerGPU := wl.MinVRAMPerGPUMB
	if neededPerGPU <= 0 {
		neededPerGPU = 1024
	}
	headroom := p.HeadroomRatio
	if headroom < 0 {
		headroom = 0
	}
	targetPerGPU := float64(neededPerGPU) * (1.0 + headroom)

	var matching, total int
	for _, g := range node.GPUs {
		if g.Allocated {
			continue
		}
		total++
		if float64(g.VRAMFreeMB) >= targetPerGPU {
			matching++
		}
	}
	if total == 0 || wl.GPUCount <= 0 {
		return 0
	}
	ratio := float64(matching) / float64(wl.GPUCount)
	if ratio > 1.0 {
		ratio = 1.0
	}
	return clampScore(ratio * 100.0)
}