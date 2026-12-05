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
)

type NodeHealthReport struct {
	CheckedAt     time.Time        `json:"checked_at"`
	Hostname      string           `json:"hostname"`
	Status        NodeHealthStatus `json:"status"`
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
}

func NewNodeHealthChecker() *NodeHealthChecker {
	return &NodeHealthChecker{
		MinCPUCores:    1,
		MinMemoryMB:    512,
		RequireRuntime: false,
	}
}

func (c *NodeHealthChecker) Evaluate(
	node *discovery.NodeProfile,
	runtimeInfo *discovery.RuntimeInfo,
) *NodeHealthReport {
	now := time.Now().UTC()
	issues := make([]string, 0)
	status := NodeHealthReady

	hostname := "unknown-node"
	cpuCores := 0
	memTotalMB := int64(0)
	if node != nil {
		if strings.TrimSpace(node.Hostname) != "" {
			hostname = node.Hostname
		}
		cpuCores = node.CPUCores
		memTotalMB = node.MemoryTotalMB
	}

	runtimeName := "none"
	runtimeReady := false
	if runtimeInfo != nil {
		runtimeName = runtimeInfo.ContainerRuntime
		runtimeReady = runtimeInfo.ContainerdAvail || runtimeInfo.DockerAvailable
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

	return &NodeHealthReport{
		CheckedAt:     now,
		Hostname:      hostname,
		Status:        status,
		CPUCores:      cpuCores,
		MemoryTotalMB: memTotalMB,
		Runtime:       runtimeName,
		RuntimeReady:  runtimeReady,
		Issues:        issues,
	}
}