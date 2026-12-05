package tests

import (
	"testing"

	"github.com/dgcm/kubernetes-scheduler/pkg/plugins"
	"github.com/dgcm/kubernetes-scheduler/pkg/scheduler"
)

func TestBinpackingPrefersHigherUtilizationNode(t *testing.T) {
	wl := scheduler.WorkloadSpec{
		WorkloadID:      "wl-bp-1",
		GPUCount:        1,
		MinVRAMPerGPUMB: 20000,
	}

	sparseNode := scheduler.NodeCandidate{
		Name: "sparse-node",
		GPUs: []scheduler.GPUCandidate{
			{Index: 0, UUID: "G-S0", VRAMTotalMB: 80000, VRAMFreeMB: 80000, UtilizationPct: 5},
		},
	}
	packedNode := scheduler.NodeCandidate{
		Name: "packed-node",
		GPUs: []scheduler.GPUCandidate{
			{Index: 0, UUID: "G-P0", VRAMTotalMB: 80000, VRAMFreeMB: 30000, UtilizationPct: 75},
		},
	}

	bp := &plugins.GPUBinpackingPlugin{PreferHighUtilization: true}
	if bp.Score(wl, packedNode) <= bp.Score(wl, sparseNode) {
		t.Fatalf("expected packed node to score higher than sparse node")
	}
}