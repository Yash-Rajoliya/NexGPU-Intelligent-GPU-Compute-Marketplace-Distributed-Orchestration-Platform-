package client

import (
	"bytes"
	"context"
	"encoding/json"
	"fmt"
	"net/http"
	"strings"
	"time"

	"github.com/dgcm/provider-agent/internal/capacity"
)

type CapacityClient struct {
	BaseURL    string
	HTTPClient *http.Client
}

func NewCapacityClient(baseURL string) *CapacityClient {
	return &CapacityClient{
		BaseURL: strings.TrimRight(strings.TrimSpace(baseURL), "/"),
		HTTPClient: &http.Client{
			Timeout: 5 * time.Second,
		},
	}
}

func (c *CapacityClient) ReportCapacity(ctx context.Context, capSnapshot capacity.AllocatableCapacity) error {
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

	body, err := json.Marshal(capSnapshot)
	if err != nil {
		return err
	}
	req, err := http.NewRequestWithContext(ctx, http.MethodPost, c.BaseURL+"/api/v1/capacity/report", bytes.NewReader(body))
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
		return fmt.Errorf("capacity report rejected with status %d", resp.StatusCode)
	}
	return nil
}