package main

import (
	"context"
	"fmt"
	"os"
	"time"

	"github.com/dgcm/kubernetes-scheduler/pkg/plugins"
	"github.com/dgcm/kubernetes-scheduler/pkg/predicates"
	"github.com/dgcm/kubernetes-scheduler/pkg/scheduler"
)

func main() {
	queue := scheduler.NewSchedulingQueue()
	queue.Enqueue(scheduler.WorkloadSpec{
		WorkloadID:      "wl-demo-1",
		Namespace:       "dgcm-workloads",
		TenantID:        "tenant-alpha",
		Priority:        100,
		SubmittedAt:     time.Now().UTC(),
		GPUCount:        2,
		MinVRAMPerGPUMB: 40960,
		RequireNVLink:   true,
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

	weightedPlugins := []scheduler.WeightedPlugin{
		{Name: "gpu-binpacking", Weight: 0.30, Scorer: &plugins.GPUBinpackingPlugin{PreferHighUtilization: true}},
		{Name: "gpu-memory", Weight: 0.25, Scorer: &plugins.GPUMemoryPlugin{HeadroomRatio: 0.10}},
		{Name: "cost-aware", Weight: 0.20, Scorer: &plugins.CostAwarePlugin{DefaultHourlyRateUSD: 2.50}},
		{Name: "topology-aware", Weight: 0.15, Scorer: &plugins.TopologyAwarePlugin{PreferNVLinkAffinity: true}},
		{Name: "reliability-aware", Weight: 0.10, Scorer: &plugins.ReliabilityAwarePlugin{MaxECCErrors: 2, MinHealthScore: 0.70}},
	}

	engine := scheduler.NewEngine(
		"dgcm-gpu-scheduler",
		queue,
		preds,
		weightedPlugins,
		func(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) float64 {
			return plugins.EstimateWorkloadHourlyCost(wl, node, 2.50)
		},
	)

	nodes := []scheduler.NodeCandidate{
		{
			Name:     "h100-node-01",
			TenantID: "tenant-alpha",
			GPUs: []scheduler.GPUCandidate{
				{Index: 0, UUID: "GPU-0", Model: "H100-SXM5", VRAMTotalMB: 81920, VRAMFreeMB: 81920, HealthScore: 0.99, NVLinkGroup: "nvlink-0", HourlyCostUSD: 3.20},
				{Index: 1, UUID: "GPU-1", Model: "H100-SXM5", VRAMTotalMB: 81920, VRAMFreeMB: 81920, HealthScore: 0.99, NVLinkGroup: "nvlink-0", HourlyCostUSD: 3.20},
			},
		},
	}

	decision, err := engine.ScheduleOne(context.Background(), nodes)
	if err != nil {
		fmt.Fprintf(os.Stderr, "scheduling error: %v\n", err)
		os.Exit(1)
	}
	fmt.Printf("Scheduled %s -> node=%s gpus=%v score=%.2f\n", decision.WorkloadID, decision.NodeName, decision.SelectedGPUIdx, decision.Score)
}