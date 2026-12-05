package predicates

import (
	"fmt"
	"strings"

	"github.com/dgcm/kubernetes-scheduler/pkg/scheduler"
)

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