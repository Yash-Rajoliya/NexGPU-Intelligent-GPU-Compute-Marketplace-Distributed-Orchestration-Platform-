package tests

import (
	"testing"

	"github.com/dgcm/kubernetes-scheduler/pkg/plugins"
	"github.com/dgcm/kubernetes-scheduler/pkg/scheduler"
)

func TestScoringPluginsAndWeights(t *testing.T) {
	wl := scheduler.WorkloadSpec{
		WorkloadID:       "wl-score-1",
		GPUCount:         2,
		MinVRAMPerGPUMB:  32000,
		MaxHourlyCostUSD: 10.0,
		RequireNVLink:    true,
	}

	node := scheduler.NodeCandidate{
		Name: "h100-node",
		GPUs: []scheduler.GPUCandidate{
			{Index: 0, UUID: "G0", VRAMTotalMB: 81920, VRAMFreeMB: 60000, UtilizationPct: 40, HealthScore: 0.98, NVLinkGroup: "nv0", HourlyCostUSD: 3.0},
			{Index: 1, UUID: "G1", VRAMTotalMB: 81920, VRAMFreeMB: 60000, UtilizationPct: 40, HealthScore: 0.98, NVLinkGroup: "nv0", HourlyCostUSD: 3.0},
		},
	}

	weighted := []scheduler.WeightedPlugin{
		{Name: "binpack", Weight: 0.3, Scorer: &plugins.GPUBinpackingPlugin{PreferHighUtilization: true}},
		{Name: "memory", Weight: 0.3, Scorer: &plugins.GPUMemoryPlugin{HeadroomRatio: 0.1}},
		{Name: "cost", Weight: 0.2, Scorer: &plugins.CostAwarePlugin{DefaultHourlyRateUSD: 3.0}},
		{Name: "topo", Weight: 0.1, Scorer: &plugins.TopologyAwarePlugin{PreferNVLinkAffinity: true}},
		{Name: "rel", Weight: 0.1, Scorer: &plugins.ReliabilityAwarePlugin{MaxECCErrors: 2, MinHealthScore: 0.7}},
	}

	scored := scheduler.ScoreNodes(wl, []scheduler.NodeCandidate{node}, weighted)
	if len(scored) != 1 || scored[0].Score <= 0 {
		t.Fatalf("expected positive weighted score, got %+v", scored)
	}
}