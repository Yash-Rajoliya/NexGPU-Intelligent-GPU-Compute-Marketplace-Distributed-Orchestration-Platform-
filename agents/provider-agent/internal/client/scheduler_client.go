package client

import (
	"bytes"
	"context"
	"encoding/json"
	"fmt"
	"net/http"
	"strings"
	"time"
)

type HeartbeatPayload struct {
	NodeID          string `json:"node_id,omitempty"`
	ClusterID       string `json:"cluster_id,omitempty"`
	NodeHostname    string `json:"node_hostname"`
	Schedulable     bool   `json:"schedulable"`
	AvailableGPUs   int    `json:"available_gpus"`
	AvailableVRAMMB int64  `json:"available_vram_mb,omitempty"`
	SessionToken    string `json:"session_token,omitempty"`
	Sequence        int64  `json:"sequence,omitempty"`
}

type SchedulerClient struct {
	BaseURL    string
	HTTPClient *http.Client
}

func NewSchedulerClient(baseURL string) *SchedulerClient {
	return &SchedulerClient{
		BaseURL: strings.TrimRight(strings.TrimSpace(baseURL), "/"),
		HTTPClient: &http.Client{
			Timeout: 5 * time.Second,
		},
	}
}

func (c *SchedulerClient) SendHeartbeat(ctx context.Context, hb HeartbeatPayload) error {
	if ctx != nil && ctx.Err() != nil {
		return ctx.Err()
	}
	if c.BaseURL == "" {
		return nil
	}
	httpClient := c.HTTPClient
	if httpClient == nil {
		httpClient = &http.Client{Timeout: 5 * time.Second}
	}

	body, err := json.Marshal(hb)
	if err != nil {
		return err
	}
	req, err := http.NewRequestWithContext(ctx, http.MethodPost, c.BaseURL+"/api/v1/scheduler/heartbeat", bytes.NewReader(body))
	if err != nil {
		return err
	}
	req.Header.Set("Content-Type", "application/json")
	if hb.SessionToken != "" {
		req.Header.Set("Authorization", "Bearer "+hb.SessionToken)
	}

	resp, err := httpClient.Do(req)
	if err != nil {
		return err
	}
	defer resp.Body.Close()

	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return fmt.Errorf("scheduler heartbeat failed with status %d", resp.StatusCode)
	}
	return nil
}