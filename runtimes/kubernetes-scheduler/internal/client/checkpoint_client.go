package client

import (
	"bytes"
	"context"
	"encoding/json"
	"fmt"
	"net/http"
	"net/url"

	"dgcm/kubernetes-scheduler/internal/scheduler"
)

type CheckpointClient struct {
	baseURL string
	http    *http.Client
	token   string
}

func NewCheckpointClient(cfg scheduler.Config) (*CheckpointClient, error) {
	h, err := newHTTPClient(cfg.RequestTimeout)
	if err != nil {
		return nil, err
	}
	return &CheckpointClient{baseURL: cfg.CheckpointURL, http: h, token: cfg.BearerToken}, nil
}

func (c *CheckpointClient) CreateCheckpoint(ctx context.Context, workloadID string) (string, error) {
	raw, err := json.Marshal(map[string]string{
		"workloadId": workloadID,
		"reason":     "scheduler-preemption",
	})
	if err != nil {
		return "", err
	}
	req, err := http.NewRequestWithContext(ctx, http.MethodPost,
		c.baseURL+"/v1/checkpoints", bytes.NewReader(raw))
	if err != nil {
		return "", err
	}
	req.Header.Set("Content-Type", "application/json")
	authorize(req, c.token)
	resp, err := c.http.Do(req)
	if err != nil {
		return "", fmt.Errorf("create checkpoint: %w", err)
	}
	defer resp.Body.Close()
	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return "", fmt.Errorf("checkpoint service returned HTTP %d", resp.StatusCode)
	}
	var result struct {
		ID string `json:"id"`
	}
	if err := json.NewDecoder(resp.Body).Decode(&result); err != nil {
		return "", err
	}
	if result.ID == "" {
		return "", fmt.Errorf("checkpoint service returned an empty checkpoint ID")
	}
	return result.ID, nil
}

func (c *CheckpointClient) TerminateOrSuspend(ctx context.Context, workloadID, checkpointID string) error {
	raw, err := json.Marshal(map[string]string{
		"checkpointId": checkpointID,
		"reason":       "scheduler-preemption",
	})
	if err != nil {
		return err
	}
	path := c.baseURL + "/v1/workloads/" + url.PathEscape(workloadID) + "/suspend"
	req, err := http.NewRequestWithContext(ctx, http.MethodPost, path, bytes.NewReader(raw))
	if err != nil {
		return err
	}
	req.Header.Set("Content-Type", "application/json")
	authorize(req, c.token)
	resp, err := c.http.Do(req)
	if err != nil {
		return fmt.Errorf("suspend workload: %w", err)
	}
	defer resp.Body.Close()
	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return fmt.Errorf("workload service returned HTTP %d while suspending", resp.StatusCode)
	}
	return nil
}