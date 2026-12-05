package predicates

import (
	"fmt"

	"github.com/dgcm/kubernetes-scheduler/pkg/scheduler"
)

func EvaluateCapacityPredicate(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) PredicateResult {
	requiredVRAM := int64(wl.GPUCount) * wl.MinVRAMPerGPUMB
	var availableVRAM int64
	for _, g := range node.GPUs {
		if !g.Allocated && g.VRAMFreeMB > 0 {
			availableVRAM += g.VRAMFreeMB
		}
	}

	if availableVRAM < requiredVRAM {
		return PredicateResult{
			Passed: false,
			Reason: fmt.Sprintf("insufficient free VRAM on %s: available=%dMB required=%dMB", node.Name, availableVRAM, requiredVRAM),
		}
	}

	if node.MemAllocatable > 0 && node.MemUsed > node.MemAllocatable {
		return PredicateResult{
			Passed: false,
			Reason: fmt.Sprintf("host memory exceeded on %s", node.Name),
		}
	}

	return PredicateResult{Passed: true}
}