
package agent

import (
	"context"
	"time"

	"dgcm/provider-agent/internal/capacity"
)

type HeartbeatRequest struct {
	AgentID        string             `json:"agentId"`
	ProviderID     string             `json:"providerId"`
	ClusterID      string             `json:"clusterId"`
	NodeName       string             `json:"nodeName"`
	ReportedAt     time.Time          `json:"reportedAt"`
	ReadyGPUCount  int                `json:"readyGpuCount"`
	TotalGPUCount  int                `json:"totalGpuCount"`
	Healthy        bool               `json:"healthy"`
	AgentVersion   string             `json:"agentVersion"`
}

type HeartbeatReporter interface {
	ReportHeartbeat(context.Context, HeartbeatRequest) error
}

func BuildHeartbeat(cfg Config, snapshot capacity.Snapshot) HeartbeatRequest {
	return HeartbeatRequest{
		AgentID:       cfg.AgentID,
		ProviderID:    cfg.ProviderID,
		ClusterID:     cfg.ClusterID,
		NodeName:      cfg.NodeName,
		ReportedAt:    time.Now().UTC(),
		ReadyGPUCount: snapshot.ReadyGPUCount,
		TotalGPUCount: snapshot.TotalGPUCount,
		Healthy:       snapshot.Healthy,
		AgentVersion:  "1.0.0",
	}
}
