package health

import (
	"context"
	"time"

	"github.com/dgcm/provider-agent/internal/discovery"
)

type DiagnosticBundle struct {
	GeneratedAt time.Time               `json:"generated_at"`
	Schedulable bool                    `json:"schedulable"`
	Summary     string                  `json:"summary"`
	NodeHealth  *NodeHealthReport       `json:"node_health"`
	GPUHealth   *GPUHealthReport        `json:"gpu_health"`
	Node        *discovery.NodeProfile  `json:"node,omitempty"`
	Runtime     *discovery.RuntimeInfo  `json:"runtime,omitempty"`
	GPUInventory *discovery.GPUInventory `json:"gpu_inventory,omitempty"`
}

type DiagnosticsRunner struct {
	NodeDiscoverer    *discovery.NodeDiscoverer
	GPUDiscoverer     *discovery.GPUDiscoverer
	RuntimeDiscoverer *discovery.RuntimeDiscoverer
	NodeChecker       *NodeHealthChecker
	GPUChecker        *GPUHealthChecker
}

func NewDiagnosticsRunner() *DiagnosticsRunner {
	return &DiagnosticsRunner{
		NodeDiscoverer:    discovery.NewNodeDiscoverer(),
		GPUDiscoverer:     discovery.NewGPUDiscoverer(),
		RuntimeDiscoverer: discovery.NewRuntimeDiscoverer(),
		NodeChecker:       NewNodeHealthChecker(),
		GPUChecker:        NewGPUHealthChecker(),
	}
}

func (r *DiagnosticsRunner) Run(ctx context.Context) (*DiagnosticBundle, error) {
	nodeDisc := r.NodeDiscoverer
	if nodeDisc == nil {
		nodeDisc = discovery.NewNodeDiscoverer()
	}
	gpuDisc := r.GPUDiscoverer
	if gpuDisc == nil {
		gpuDisc = discovery.NewGPUDiscoverer()
	}
	rtDisc := r.RuntimeDiscoverer
	if rtDisc == nil {
		rtDisc = discovery.NewRuntimeDiscoverer()
	}
	nodeChk := r.NodeChecker
	if nodeChk == nil {
		nodeChk = NewNodeHealthChecker()
	}
	gpuChk := r.GPUChecker
	if gpuChk == nil {
		gpuChk = NewGPUHealthChecker()
	}

	nodeProfile, err := nodeDisc.Discover(ctx)
	if err != nil {
		return nil, err
	}

	runtimeInfo, err := rtDisc.Discover(ctx)
	if err != nil {
		return nil, err
	}

	gpuInv, err := gpuDisc.Discover(ctx)
	if err != nil {
		return nil, err
	}

	nodeReport := nodeChk.Evaluate(nodeProfile, runtimeInfo)
	gpuReport := gpuChk.Evaluate(gpuInv)

	schedulable := nodeReport.Status != NodeHealthNotReady && gpuReport.OverallStatus != GPUHealthUnhealthy
	summary := "node and GPU diagnostics healthy"
	if !schedulable {
		summary = "node or GPU unhealthy; exclude from scheduling"
	} else if nodeReport.Status == NodeHealthDegraded || gpuReport.OverallStatus == GPUHealthDegraded {
		summary = "degraded hardware telemetry detected; monitor closely"
	}

	return &DiagnosticBundle{
		GeneratedAt:  time.Now().UTC(),
		Schedulable:  schedulable,
		Summary:      summary,
		NodeHealth:   nodeReport,
		GPUHealth:    gpuReport,
		Node:         nodeProfile,
		Runtime:      runtimeInfo,
		GPUInventory: gpuInv,
	}, nil
}