
package client

import (
	"bytes"
	"context"
	"crypto/sha256"
	"encoding/hex"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"os"
	"path/filepath"
	"strings"

	"dgcm/provider-agent/internal/agent"
	"dgcm/provider-agent/internal/logging"
)

type CheckpointClient struct {
	baseURL string
	token   string
	http    *http.Client
	maxSize int64
	logger  *logging.Logger
}

func NewCheckpointClient(cfg agent.Config, logger *logging.Logger) *CheckpointClient {
	return &CheckpointClient{
		baseURL: strings.TrimRight(cfg.CheckpointBaseURL, "/"),
		token:   cfg.AgentToken,
		http:    &http.Client{Timeout: cfg.HTTPTimeout},
		maxSize: cfg.MaxCheckpointBytes,
		logger:  logger,
	}
}

func (c *CheckpointClient) Upload(ctx context.Context, checkpointID, path string) error {
	if err := validateID(checkpointID); err != nil {
		return err
	}
	info, err := os.Stat(path)
	if err != nil {
		return err
	}
	if !info.Mode().IsRegular() || info.Size() > c.maxSize {
		return fmt.Errorf("checkpoint is not a regular file or exceeds size limit")
	}

	file, err := os.Open(path)
	if err != nil {
		return err
	}
	defer file.Close()

	payload, err := io.ReadAll(io.LimitReader(file, c.maxSize+1))
	if err != nil {
		return err
	}
	if int64(len(payload)) > c.maxSize {
		return fmt.Errorf("checkpoint exceeds size limit")
	}

	sum := sha256.Sum256(payload)
	body, err := json.Marshal(map[string]any{
		"checkpointId": checkpointID,
		"sizeBytes":    len(payload),
		"sha256":       hex.EncodeToString(sum[:]),
		"data":         payload,
	})
	if err != nil {
		return err
	}

	req, err := http.NewRequestWithContext(
		ctx,
		http.MethodPut,
		c.baseURL+"/v1/checkpoints/"+checkpointID+"/content",
		bytes.NewReader(body),
	)
	if err != nil {
		return err
	}
	req.Header.Set("Authorization", "Bearer "+c.token)
	req.Header.Set("Content-Type", "application/json")

	resp, err := c.http.Do(req)
	if err != nil {
		return err
	}
	defer resp.Body.Close()
	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return fmt.Errorf("checkpoint upload returned HTTP %d", resp.StatusCode)
	}
	c.logger.Info("checkpoint_transfer_uploaded", "checkpoint_id", checkpointID, "bytes", len(payload))
	return nil
}

func (c *CheckpointClient) Download(ctx context.Context, checkpointID, destination string) error {
	if err := validateID(checkpointID); err != nil {
		return err
	}
	req, err := http.NewRequestWithContext(
		ctx,
		http.MethodGet,
		c.baseURL+"/v1/checkpoints/"+checkpointID+"/content",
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
	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return fmt.Errorf("checkpoint download returned HTTP %d", resp.StatusCode)
	}

	payload, err := io.ReadAll(io.LimitReader(resp.Body, c.maxSize+1))
	if err != nil {
		return err
	}
	if int64(len(payload)) > c.maxSize {
		return fmt.Errorf("downloaded checkpoint exceeds size limit")
	}

	if err := os.MkdirAll(filepath.Dir(destination), 0750); err != nil {
		return err
	}
	tmp, err := os.CreateTemp(filepath.Dir(destination), ".checkpoint-*")
	if err != nil {
		return err
	}
	tmpName := tmp.Name()
	defer os.Remove(tmpName)

	if _, err := tmp.Write(payload); err != nil {
		tmp.Close()
		return err
	}
	if err := tmp.Sync(); err != nil {
		tmp.Close()
		return err
	}
	if err := tmp.Close(); err != nil {
		return err
	}
	return os.Rename(tmpName, destination)
}

func validateID(value string) error {
	if value == "" || value == "." || value == ".." ||
		strings.ContainsAny(value, `/\?#`) {
		return fmt.Errorf("invalid checkpoint ID")
	}
	return nil
}
