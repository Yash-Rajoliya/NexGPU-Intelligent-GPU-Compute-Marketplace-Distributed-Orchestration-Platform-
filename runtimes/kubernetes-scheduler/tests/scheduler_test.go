package tests

import (
	"context"
	"testing"
	"time"

	costaware "github.com/dgcm/kubernetes-scheduler/pkg/plugins/cost-aware"
	gpubinpacking "github.com/dgcm/kubernetes-scheduler/pkg/plugins/gpu-binpacking"
	gpumemory "github.com/dgcm/kubernetes-scheduler/pkg/plugins/gpu-memory"
	reliabilityaware "github.com/dgcm/kubernetes-scheduler/pkg/plugins/reliability-aware"
	topologyaware "github.com/dgcm/kubernetes-scheduler/pkg/plugins/topology-aware"
	"github.com/dgcm/kubernetes-scheduler/pkg/predicates"
	"github.com/dgcm/kubernetes-scheduler/pkg/scheduler"
)

func TestAccountingAcrossMultipleSchedulingCycles(t *testing.T) {
	q := scheduler.NewSchedulingQueue()
	now := time.Now().UTC()

	q.Enqueue(scheduler.WorkloadSpec{
		WorkloadID:      "wl-1",
		TenantID:        "tenant-a",
		Priority:        50,
		SubmittedAt:     now,
		GPUCount:        1,
		MinVRAMPerGPUMB: 40000,
	})
	q.Enqueue(scheduler.WorkloadSpec{
		WorkloadID:      "wl-2",
		TenantID:        "tenant-a",
		Priority:        40,
		SubmittedAt:     now.Add(time.Second),
		GPUCount:        1,
		MinVRAMPerGPUMB: 40000,
	})
	q.Enqueue(scheduler.WorkloadSpec{
		WorkloadID:      "wl-3",
		TenantID:        "tenant-a",
		Priority:        30,
		SubmittedAt:     now.Add(2 * time.Second),
		GPUCount:        1,
		MinVRAMPerGPUMB: 40000,
	})

	weighted := []scheduler.WeightedPlugin{
		{Name: "gpu-binpacking", Weight: 0.30, Scorer: &gpubinpacking.Plugin{PreferHighUtilization: true}},
		{Name: "gpu-memory", Weight: 0.25, Scorer: &gpumemory.Plugin{HeadroomRatio: 0.10}},
		{Name: "cost-aware", Weight: 0.20, Scorer: &costaware.Plugin{DefaultHourlyRateUSD: 2.50}},
		{Name: "topology-aware", Weight: 0.15, Scorer: &topologyaware.Plugin{PreferNVLinkAffinity: true}},
		{Name: "reliability-aware", Weight: 0.10, Scorer: &reliabilityaware.Plugin{MaxECCErrors: 2, MinHealthScore: 0.70}},
	}

	engine := scheduler.NewEngine(
		"dgcm-gpu-scheduler",
		q,
		predicates.DefaultPredicates(),
		weighted,
		func(wl scheduler.WorkloadSpec, node scheduler.NodeCandidate) float64 {
			return costaware.EstimateHourlyCost(wl, node, 2.50)
		},
	)

	nodes := []scheduler.NodeCandidate{
		{
			Name:     "dual-gpu-node",
			TenantID: "tenant-a",
			GPUs: []scheduler.GPUCandidate{
				{Index: 0, UUID: "GPU-0", Model: "H100-SXM5", VRAMTotalMB: 81920, VRAMFreeMB: 81920, HealthScore: 0.99, NVLinkGroup: "nv0", HourlyCostUSD: 3.0},
				{Index: 1, UUID: "GPU-1", Model: "H100-SXM5", VRAMTotalMB: 81920, VRAMFreeMB: 81920, HealthScore: 0.99, NVLinkGroup: "nv0", HourlyCostUSD: 3.0},
			},
		},
	}

	d1, err := engine.ScheduleOne(context.Background(), nodes)
	if err != nil {
		t.Fatalf("expected wl-1 to schedule, got: %v", err)
	}
	d2, err := engine.ScheduleOne(context.Background(), nodes)
	if err != nil {
		t.Fatalf("expected wl-2 to schedule on remaining GPU, got: %v", err)
	}
	if d1.SelectedGPUIdx[0] == d2.SelectedGPUIdx[0] {
		t.Fatalf("expected distinct GPUs across bindings, both got %d", d1.SelectedGPUIdx[0])
	}

	if _, err := engine.ScheduleOne(context.Background(), nodes); err == nil {
		t.Fatalf("expected wl-3 to fail when both GPUs are already bound")
	}

	engine.ReleaseBinding("wl-1")
	d3, err := engine.ScheduleOne(context.Background(), nodes)
	if err != nil {
		t.Fatalf("expected wl-3 to schedule after releasing wl-1 binding, got: %v", err)
	}
	if d3.SelectedGPUIdx[0] != d1.SelectedGPUIdx[0] {
		t.Fatalf("expected released GPU %d to be reclaimed, got %d", d1.SelectedGPUIdx[0], d3.SelectedGPUIdx[0])
	}
}