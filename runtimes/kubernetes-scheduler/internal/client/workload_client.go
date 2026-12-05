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

type WorkloadClient struct {
	baseURL string
	http    *http.Client
	token   string
}

func NewWorkloadClient(cfg scheduler.Config) (*WorkloadClient, error) {
	h, err := newHTTPClient(cfg.RequestTimeout)
	if err != nil {
		return nil, err
	}
	return &WorkloadClient{baseURL: cfg.WorkloadURL, http: h, token: cfg.BearerToken}, nil
}

func (c *WorkloadClient) ListPending(ctx context.Context, limit int) ([]scheduler.Workload, error) {
	u, err := url.Parse(c.baseURL + "/v1/workloads")
	if err != nil {
		return nil, err
	}
	q := u.Query()
	q.Set("status", "PENDING")
	q.Set("limit", fmt.Sprint(limit))
	u.RawQuery = q.Encode()

	req, err := http.NewRequestWithContext(ctx, http.MethodGet, u.String(), nil)
	if err != nil {
		return nil, err
	}
	authorize(req, c.token)
	resp, err := c.http.Do(req)
	if err != nil {
		return nil, fmt.Errorf("list pending workloads: %w", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		return nil, fmt.Errorf("workload service returned HTTP %d", resp.StatusCode)
	}
	var envelope struct {
		Items []scheduler.Workload `json:"items"`
	}
	if err := json.NewDecoder(resp.Body).Decode(&envelope); err != nil {
		return nil, fmt.Errorf("decode workloads: %w", err)
	}
	return envelope.Items, nil
}

func (c *WorkloadClient) MarkRejected(ctx context.Context, id, reason string) error {
	raw, err := json.Marshal(map[string]string{"reason": reason})
	if err != nil {
		return err
	}
	path := c.baseURL + "/v1/workloads/" + url.PathEscape(id) + "/reject"
	req, err := http.NewRequestWithContext(ctx, http.MethodPost, path, bytes.NewReader(raw))
	if err != nil {
		return err
	}
	req.Header.Set("Content-Type", "application/json")
	authorize(req, c.token)
	resp, err := c.http.Do(req)
	if err != nil {
		return fmt.Errorf("reject workload: %w", err)
	}
	defer resp.Body.Close()
	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return fmt.Errorf("workload service returned HTTP %d while rejecting workload", resp.StatusCode)
	}
	return nil
}