
package agent

import (
	"context"
	"time"
)

type RegistrationRequest struct {
	AgentID    string    `json:"agentId"`
	ProviderID string    `json:"providerId"`
	ClusterID  string    `json:"clusterId"`
	NodeName   string    `json:"nodeName"`
	Region     string    `json:"region"`
	Version    string    `json:"version"`
	StartedAt  time.Time `json:"startedAt,omitempty"`
}

type RegistrationResponse struct {
	Accepted  bool      `json:"accepted"`
	AgentID   string    `json:"agentId"`
	LeaseID   string    `json:"leaseId,omitempty"`
	ExpiresAt time.Time `json:"expiresAt,omitempty"`
}

type RegistrationClient interface {
	Register(context.Context, RegistrationRequest) error
}
