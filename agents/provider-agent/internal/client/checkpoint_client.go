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

type CheckpointMetadata struct {
	CheckpointID string `json:"checkpoint_id"`
	WorkloadID   string `json:"workload_id"`
	Step         int64  `json:"step"`
	Checksum     string `json:"checksum"`
}

type CheckpointClient struct {
	BaseURL    string
	HTTPClient *http.Client
}

func NewCheckpointClient(baseURL string) *CheckpointClient {
	return &CheckpointClient{
		BaseURL: strings.TrimRight(strings.TrimSpace(baseURL), "/"),
		HTTPClient: &http.Client{
			Timeout: 5 * time.Second,
		},
	}
}

func (c *CheckpointClient) NotifyCheckpointStored(ctx context.Context, meta CheckpointMetadata) error {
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

	body, err := json.Marshal(meta)
	if err != nil {
		return err
	}
	req, err := http.NewRequestWithContext(ctx, http.MethodPost, c.BaseURL+"/api/v1/checkpoints", bytes.NewReader(body))
	if err != nil {
		return err
	}
	req.Header.Set("Content-Type", "application/json")

	resp, err := httpClient.Do(req)
	if err != nil {
		return err
	}
	defer resp.Body.Close()

	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return fmt.Errorf("checkpoint notify failed with status %d", resp.StatusCode)
	}
	return nil
}