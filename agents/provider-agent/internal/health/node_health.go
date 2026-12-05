package health

import (
	"strings"
	"time"

	"github.com/dgcm/provider-agent/internal/discovery"
)

type NodeHealthStatus string

const (
	NodeHealthReady    NodeHealthStatus = "READY"
	NodeHealthDegraded NodeHealthStatus = "DEGRADED"
	NodeHealthNotReady NodeHealthStatus = "NOT_READY"
	NodeHealthStale    NodeHealthStatus = "STALE"
)

type NodeHealthReport struct {
	CheckedAt     time.Time        `json:"checked_at"`
	Hostname      string           `json:"hostname"`
	Status        NodeHealthStatus `json:"status"`
	Stale         bool             `json:"stale"`
	CPUCores      int              `json:"cpu_cores"`
	MemoryTotalMB int64            `json:"memory_total_mb"`
	Runtime       string           `json:"container_runtime"`
	RuntimeReady  bool             `json:"runtime_ready"`
	Issues        []string         `json:"issues"`
}

type NodeHealthChecker struct {
	MinCPUCores    int
	MinMemoryMB    int64
	RequireRuntime bool
	MaxStaleAge    time.Duration
}

func NewNodeHealthChecker() *NodeHealthChecker {
	return &NodeHealthChecker{
		MinCPUCores:    1,
		MinMemoryMB:    512,
		RequireRuntime: false,
		MaxStaleAge:    15 * time.Second,
	}
}

func (c *NodeHealthChecker) Evaluate(
	node *discovery.NodeProfile,
	runtimeInfo *discovery.RuntimeInfo,
) *NodeHealthReport {
	return c.EvaluateAt(node, runtimeInfo, time.Now().UTC())
}

func (c *NodeHealthChecker) EvaluateAt(
	node *discovery.NodeProfile,
	runtimeInfo *discovery.RuntimeInfo,
	now time.Time,
) *NodeHealthReport {
	if now.IsZero() {
		now = time.Now().UTC()
	} else {
		now = now.UTC()
	}

	issues := make([]string, 0)
	status := NodeHealthReady
	stale := false

	hostname := "unknown-node"
	cpuCores := 0
	memTotalMB := int64(0)
	if node != nil {
		if strings.TrimSpace(node.Hostname) != "" {
			hostname = strings.TrimSpace(node.Hostname)
		}
		cpuCores = node.CPUCores
		memTotalMB = node.MemoryTotalMB
		if c.MaxStaleAge > 0 && !node.DiscoveredAt.IsZero() && now.Sub(node.DiscoveredAt) > c.MaxStaleAge {
			stale = true
			issues = append(issues, "stale_node_telemetry")
		}
	}

	runtimeName := "none"
	runtimeReady := false
	if runtimeInfo != nil {
		if strings.TrimSpace(runtimeInfo.ContainerRuntime) != "" {
			runtimeName = strings.TrimSpace(runtimeInfo.ContainerRuntime)
		}
		runtimeReady = runtimeInfo.ContainerdAvail || runtimeInfo.DockerAvailable
		if c.MaxStaleAge > 0 && !runtimeInfo.DiscoveredAt.IsZero() && now.Sub(runtimeInfo.DiscoveredAt) > c.MaxStaleAge {
			stale = true
			issues = append(issues, "stale_runtime_telemetry")
		}
	}

	if cpuCores < c.MinCPUCores {
		status = NodeHealthNotReady
		issues = append(issues, "insufficient_cpu_cores")
	}

	if memTotalMB > 0 && memTotalMB < c.MinMemoryMB {
		if status != NodeHealthNotReady {
			status = NodeHealthDegraded
		}
		issues = append(issues, "low_system_memory")
	}

	if !runtimeReady {
		issues = append(issues, "no_container_runtime_detected")
		if c.RequireRuntime {
			status = NodeHealthNotReady
		} else if status == NodeHealthReady {
			status = NodeHealthDegraded
		}
	}

	if stale && status != NodeHealthNotReady {
		status = NodeHealthStale
	}

	return &NodeHealthReport{
		CheckedAt:     now,
		Hostname:      hostname,
		Status:        status,
		Stale:         stale,
		CPUCores:      cpuCores,
		MemoryTotalMB: memTotalMB,
		Runtime:       runtimeName,
		RuntimeReady:  runtimeReady,
		Issues:        issues,
	}
}