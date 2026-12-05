package tests

import (
	"context"
	"testing"
	"time"

	"github.com/dgcm/kubernetes-scheduler/pkg/plugins"
	"github.com/dgcm/kubernetes-scheduler/pkg/predicates"
	"github.com/dgcm/kubernetes-scheduler/pkg/scheduler"
)

func TestEndToEndPlacementRespectsPredicatesAndPriority(t *testing.T) {
	q := scheduler.NewSchedulingQueue()
	q.Enqueue(scheduler.WorkloadSpec{
		WorkloadID:      "low-prio",
		Priority:        10,
		SubmittedAt:     time.Now().UTC(),
		GPUCount:        1,
		MinVRAMPerGPUMB: 16000,
	})
	q.Enqueue(scheduler.WorkloadSpec{
		WorkloadID:      "high-prio",
		Priority:        90,
		SubmittedAt:     time.Now().UTC().Add(time.Second),
		GPUCount:        1,
		MinVRAMPerGPUMB: 16000,
		TenantID:        "tenant-1",
	})

	preds := []scheduler.PredicateFunc{
		func(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) (bool, string) {
			r := predicates.EvaluateIsolationPredicate(wl, node)
			return r.Passed, r.Reason
		},
		func(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) (bool, string) {
			r := predicates.EvaluateGPUPredicate(wl, node)
			return r.Passed, r.Reason
		},
		func(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) (bool, string) {
			r := predicates.EvaluateCapacityPredicate(wl, node)
			return r.Passed, r.Reason
		},
	}

	weighted := []scheduler.WeightedPlugin{
		{Name: "binpack", Weight: 0.5, Scorer: &plugins.GPUBinpackingPlugin{PreferHighUtilization: true}},
		{Name: "reliability", Weight: 0.5, Scorer: &plugins.ReliabilityAwarePlugin{MaxECCErrors: 2, MinHealthScore: 0.7}},
	}

	engine := scheduler.NewEngine("dgcm-gpu-scheduler", q, preds, weighted, nil)

	nodes := []scheduler.NodeCandidate{
		{
			Name:            "isolated-other-tenant",
			DedicatedTenant: true,
			TenantID:        "tenant-other",
			GPUs:            []scheduler.GPUCandidate{{Index: 0, UUID: "G-X", VRAMTotalMB: 81920, VRAMFreeMB: 81920, HealthScore: 1.0}},
		},
		{
			Name:     "eligible-node",
			TenantID: "tenant-1",
			GPUs:     []scheduler.GPUCandidate{{Index: 0, UUID: "G-OK", VRAMTotalMB: 81920, VRAMFreeMB: 64000, HealthScore: 0.95}},
		},
	}

	dec, err := engine.ScheduleOne(context.Background(), nodes)
	if err != nil {
		t.Fatalf("unexpected placement error: %v", err)
	}
	if dec.WorkloadID != "high-prio" {
		t.Fatalf("expected high-prio workload to schedule first, got %s", dec.WorkloadID)
	}
	if dec.NodeName != "eligible-node" {
		t.Fatalf("expected eligible-node to be chosen, got %s", dec.NodeName)
	}
}