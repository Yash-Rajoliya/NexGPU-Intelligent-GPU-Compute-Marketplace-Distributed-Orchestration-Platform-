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

	var eligibleVRAM int64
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
		eligibleVRAM += g.VRAMFreeMB
	}

	if matching < wl.GPUCount {
		return PredicateResult{
			Passed: false,
			Reason: fmt.Sprintf("node %s has %d eligible GPUs, need %d", node.Name, matching, wl.GPUCount),
		}
	}

	requiredVRAM := int64(wl.GPUCount) * wl.MinVRAMPerGPUMB
	if eligibleVRAM < requiredVRAM {
		return PredicateResult{
			Passed: false,
			Reason: fmt.Sprintf("node %s eligible VRAM %dMB below required %dMB", node.Name, eligibleVRAM, requiredVRAM),
		}
	}

	return PredicateResult{Passed: true}
}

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

func EvaluateIsolationPredicate(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) PredicateResult {
	for _, taint := range node.Taints {
		if strings.HasPrefix(taint, "dgcm.io/unschedulable") || strings.HasPrefix(taint, "dgcm.io/draining") {
			return PredicateResult{
				Passed: false,
				Reason: fmt.Sprintf("node %s has blocking taint %s", node.Name, taint),
			}
		}
	}

	if node.DedicatedTenant && node.TenantID != "" && wl.TenantID != "" && node.TenantID != wl.TenantID {
		return PredicateResult{
			Passed: false,
			Reason: fmt.Sprintf("node %s dedicated to tenant %s, workload belongs to %s", node.Name, node.TenantID, wl.TenantID),
		}
	}

	if wl.RequireIsolation && !node.DedicatedTenant {
		return PredicateResult{
			Passed: false,
			Reason: fmt.Sprintf("workload %s requires dedicated tenant isolation", wl.WorkloadID),
		}
	}

	return PredicateResult{Passed: true}
}

func DefaultPredicates() []scheduler.PredicateFunc {
	return []scheduler.PredicateFunc{
		func(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) (bool, string) {
			res := EvaluateIsolationPredicate(wl, node)
			return res.Passed, res.Reason
		},
		func(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) (bool, string) {
			res := EvaluateGPUPredicate(wl, node)
			return res.Passed, res.Reason
		},
		func(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) (bool, string) {
			res := EvaluateCapacityPredicate(wl, node)
			return res.Passed, res.Reason
		},
	}
}