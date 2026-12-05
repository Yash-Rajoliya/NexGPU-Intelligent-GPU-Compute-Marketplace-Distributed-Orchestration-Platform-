package client

import (
	"bytes"
	"context"
	"encoding/json"
	"fmt"
	"net/http"
	"net/url"
	"time"

	"dgcm/kubernetes-scheduler/internal/scheduler"
)

type SchedulerClient struct {
	baseURL string
	http    *http.Client
	token   string
}

func NewSchedulerClient(cfg scheduler.Config) (*SchedulerClient, error) {
	h, err := newHTTPClient(cfg.RequestTimeout)
	if err != nil {
		return nil, err
	}
	return &SchedulerClient{baseURL: cfg.SchedulerURL, http: h, token: cfg.BearerToken}, nil
}

func (c *SchedulerClient) ClaimWorkload(ctx context.Context, w scheduler.Workload, lease time.Duration) (bool, error) {
	body := map[string]any{
		"workloadId": w.ID,
		"tenantId":   w.TenantID,
		"scheduler":  "kubernetes-scheduler",
		"leaseMs":    lease.Milliseconds(),
	}
	var result struct {
		Claimed bool `json:"claimed"`
	}
	if err := c.doJSON(ctx, http.MethodPost, "/v1/scheduler/claims", body, &result); err != nil {
		return false, err
	}
	return result.Claimed, nil
}

func (c *SchedulerClient) RecordPlacement(ctx context.Context, p scheduler.Placement) error {
	return c.doJSON(ctx, http.MethodPost, "/v1/scheduler/placements", p, nil)
}

func (c *SchedulerClient) ReleaseClaim(ctx context.Context, workloadID string) error {
	path := "/v1/scheduler/claims/" + url.PathEscape(workloadID)
	return c.doJSON(ctx, http.MethodDelete, path, nil, nil)
}

func (c *SchedulerClient) doJSON(ctx context.Context, method, path string, input, output any) error {
	var body *bytes.Reader
	if input == nil {
		body = bytes.NewReader(nil)
	} else {
		raw, err := json.Marshal(input)
		if err != nil {
			return err
		}
		body = bytes.NewReader(raw)
	}
	req, err := http.NewRequestWithContext(ctx, method, c.baseURL+path, body)
	if err != nil {
		return err
	}
	if input != nil {
		req.Header.Set("Content-Type", "application/json")
	}
	authorize(req, c.token)
	resp, err := c.http.Do(req)
	if err != nil {
		return fmt.Errorf("scheduler service request: %w", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return fmt.Errorf("scheduler service returned HTTP %d", resp.StatusCode)
	}
	if output != nil {
		if err := json.NewDecoder(resp.Body).Decode(output); err != nil {
			return fmt.Errorf("decode scheduler response: %w", err)
		}
	}
	return nil
}