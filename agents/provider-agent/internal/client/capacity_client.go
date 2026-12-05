
package client

import (
	"bytes"
	"context"
	"encoding/json"
	"fmt"
	"net/http"
	"time"

	"dgcm/provider-agent/internal/agent"
	"dgcm/provider-agent/internal/capacity"
	"dgcm/provider-agent/internal/logging"
)

type CapacityClient struct {
	baseURL string
	token   string
	http    *http.Client
	logger  *logging.Logger
}

func NewCapacityClient(cfg agent.Config, logger *logging.Logger) *CapacityClient {
	return &CapacityClient{
		baseURL: cfg.CapacityBaseURL,
		token:   cfg.AgentToken,
		http:    &http.Client{Timeout: cfg.HTTPTimeout},
		logger:  logger,
	}
}

func (c *CapacityClient) ReportCapacity(ctx context.Context, snapshot capacity.Snapshot) error {
	return c.postJSON(ctx, "/v1/capacity/report", snapshot)
}

func (c *CapacityClient) ReportHeartbeat(ctx context.Context, heartbeat agent.HeartbeatRequest) error {
	return c.postJSON(ctx, "/v1/agents/heartbeat", heartbeat)
}

func (c *CapacityClient) postJSON(ctx context.Context, path string, body any) error {
	payload, err := json.Marshal(body)
	if err != nil {
		return fmt.Errorf("encode request: %w", err)
	}
	req, err := http.NewRequestWithContext(
		ctx,
		http.MethodPost,
		c.baseURL+path,
		bytes.NewReader(payload),
	)
	if err != nil {
		return err
	}
	req.Header.Set("Content-Type", "application/json")
	req.Header.Set("Authorization", "Bearer "+c.token)
	req.Header.Set("X-DGCM-Agent", "provider-agent")

	resp, err := c.http.Do(req)
	if err != nil {
		return fmt.Errorf("capacity request failed: %w", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return fmt.Errorf("capacity API returned HTTP %d", resp.StatusCode)
	}
	c.logger.Debug("capacity_request_succeeded",
		"path", path,
		"status", resp.StatusCode,
		"at", time.Now().UTC(),
	)
	return nil
}
