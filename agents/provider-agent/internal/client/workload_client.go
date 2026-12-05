
package client

import (
	"bytes"
	"context"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"strings"
	"time"

	"dgcm/provider-agent/internal/agent"
	"dgcm/provider-agent/internal/logging"
	"dgcm/provider-agent/internal/workload"
)

type WorkloadClient struct {
	baseURL string
	token   string
	http    *http.Client
	logger  *logging.Logger
}

func NewWorkloadClient(cfg agent.Config, logger *logging.Logger) *WorkloadClient {
	return &WorkloadClient{
		baseURL: cfg.WorkloadBaseURL,
		token:   cfg.AgentToken,
		http:    &http.Client{Timeout: cfg.HTTPTimeout},
		logger:  logger,
	}
}

type pollResponse struct {
	Tasks []workload.Task `json:"tasks"`
}

func (c *WorkloadClient) PollAndExecute(ctx context.Context, manager *workload.Manager) error {
	ticker := time.NewTicker(5 * time.Second)
	defer ticker.Stop()

	for {
		if err := c.pollOnce(ctx, manager); err != nil && ctx.Err() == nil {
			c.logger.Warn("workload_poll_failed", "error", err)
		}
		select {
		case <-ctx.Done():
			return ctx.Err()
		case <-ticker.C:
		}
	}
}

func (c *WorkloadClient) pollOnce(ctx context.Context, manager *workload.Manager) error {
	req, err := http.NewRequestWithContext(
		ctx,
		http.MethodGet,
		c.baseURL+"/v1/agents/workloads?limit=20",
		nil,
	)
	if err != nil {
		return err
	}
	req.Header.Set("Authorization", "Bearer "+c.token)

	resp, err := c.http.Do(req)
	if err != nil {
		return err
	}
	defer resp.Body.Close()

	if resp.StatusCode == http.StatusNoContent {
		return nil
	}
	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return fmt.Errorf("workload poll returned HTTP %d", resp.StatusCode)
	}

	const maxResponseBytes = 2 << 20
	body, err := io.ReadAll(io.LimitReader(resp.Body, maxResponseBytes+1))
	if err != nil {
		return err
	}
	if len(body) > maxResponseBytes {
		return fmt.Errorf("workload response exceeded size limit")
	}

	var response pollResponse
	if err := json.Unmarshal(body, &response); err != nil {
		return fmt.Errorf("decode workload response: %w", err)
	}
	for _, task := range response.Tasks {
		if err := ctx.Err(); err != nil {
			return err
		}
		if err := manager.HandleTask(ctx, task); err != nil {
			c.logger.Warn("workload_launch_failed",
				"workload_id", task.ID,
				"error", err,
			)
		}
	}
	return nil
}

func (c *WorkloadClient) ReportStarted(ctx context.Context, workloadID, handle string) error {
	return c.post(ctx, "/v1/agents/workloads/"+safeSegment(workloadID)+"/started",
		map[string]string{"runtimeHandle": handle})
}

func (c *WorkloadClient) ReportTerminated(ctx context.Context, workloadID string) error {
	return c.post(ctx, "/v1/agents/workloads/"+safeSegment(workloadID)+"/terminated",
		map[string]string{"status": "TERMINATED"})
}

func (c *WorkloadClient) ReportStatus(ctx context.Context, workloadID string, status workload.RuntimeStatus) error {
	return c.post(ctx, "/v1/agents/workloads/"+safeSegment(workloadID)+"/status", status)
}

func (c *WorkloadClient) post(ctx context.Context, path string, value any) error {
	body, err := json.Marshal(value)
	if err != nil {
		return err
	}
	req, err := http.NewRequestWithContext(
		ctx,
		http.MethodPost,
		c.baseURL+path,
		bytes.NewReader(body),
	)
	if err != nil {
		return err
	}
	req.Header.Set("Content-Type", "application/json")
	req.Header.Set("Authorization", "Bearer "+c.token)

	resp, err := c.http.Do(req)
	if err != nil {
		return err
	}
	defer resp.Body.Close()
	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return fmt.Errorf("workload API returned HTTP %d", resp.StatusCode)
	}
	return nil
}

func safeSegment(value string) string {
	if value == "" || strings.ContainsAny(value, `/\?#`) || value == "." || value == ".." {
		return "invalid"
	}
	return value
}
