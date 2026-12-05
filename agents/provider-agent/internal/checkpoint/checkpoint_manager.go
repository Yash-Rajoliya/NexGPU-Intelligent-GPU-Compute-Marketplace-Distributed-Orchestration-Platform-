
package checkpoint

import (
	"context"
	"errors"
	"fmt"
	"os"
	"path/filepath"
	"strings"

	"dgcm/provider-agent/internal/logging"
)

type Client interface {
	Upload(context.Context, string, string) error
	Download(context.Context, string, string) error
}

type Manager struct {
	root   string
	client Client
	logger *logging.Logger
}

func NewManager(root string, client Client, logger *logging.Logger) *Manager {
	return &Manager{root: root, client: client, logger: logger}
}

func (m *Manager) CreateAndUpload(
	ctx context.Context,
	workloadID string,
	checkpointID string,
) error {
	if err := validateID(workloadID); err != nil {
		return err
	}
	if err := validateID(checkpointID); err != nil {
		return err
	}
	path := filepath.Join(m.root, workloadID, checkpointID+".checkpoint")
	if _, err := os.Stat(path); err != nil {
		return fmt.Errorf("checkpoint file unavailable: %w", err)
	}
	if err := m.client.Upload(ctx, checkpointID, path); err != nil {
		return fmt.Errorf("upload checkpoint: %w", err)
	}
	m.logger.Info("checkpoint_uploaded",
		"workload_id", workloadID,
		"checkpoint_id", checkpointID,
	)
	return nil
}

func (m *Manager) Restore(
	ctx context.Context,
	workloadID string,
	checkpointID string,
) (string, error) {
	if err := validateID(workloadID); err != nil {
		return "", err
	}
	if err := validateID(checkpointID); err != nil {
		return "", err
	}

	destination := filepath.Join(m.root, workloadID, checkpointID+".checkpoint")
	if err := os.MkdirAll(filepath.Dir(destination), 0750); err != nil {
		return "", fmt.Errorf("create checkpoint directory: %w", err)
	}
	if err := m.client.Download(ctx, checkpointID, destination); err != nil {
		return "", fmt.Errorf("download checkpoint: %w", err)
	}
	return destination, nil
}

func (m *Manager) RecoverInterrupted(context.Context) error {
	// Recovery requires a durable inventory of active workload/checkpoint
	// assignments. The provider control plane must supply that inventory.
	return nil
}

func validateID(value string) error {
	if value == "" || value == "." || value == ".." ||
		strings.ContainsAny(value, `/\`) {
		return errors.New("invalid checkpoint or workload identifier")
	}
	return nil
}
