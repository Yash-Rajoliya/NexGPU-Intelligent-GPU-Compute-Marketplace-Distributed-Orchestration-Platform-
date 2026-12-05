package predicates

import (
	"fmt"
	"strings"

	"github.com/dgcm/kubernetes-scheduler/pkg/scheduler"
)

type PredicateResult struct {
	Passed bool   `json:"passed"`
	Reason string `json:"reason,omitempty"`
}

func EvaluateGPUPredicate(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) PredicateResult {
	if wl.GPUCount <= 0 {
		return PredicateResult{Passed: true}
	}

	matching := 0
	for _, g := range node.GPUs {
		if g.Allocated {
			continue
		}
		if g.VRAMFreeMB < wl.MinVRAMPerGPUMB {
			continue
		}
		if wl.GPUModelPreference != "" && !strings.EqualFold(g.Model, wl.GPUModelPreference) {
			continue
		}
		matching++
	}

	if matching < wl.GPUCount {
		return PredicateResult{
			Passed: false,
			Reason: fmt.Sprintf("node %s has %d eligible GPUs, need %d", node.Name, matching, wl.GPUCount),
		}
	}
	return PredicateResult{Passed: true}
}