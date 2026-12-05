
package checkpoint

import (
	"context"
	"fmt"
	"os"
	"path/filepath"
)

type Downloader struct {
	manager *Manager
	root    string
	maxSize int64
}

func NewDownloader(manager *Manager, root string, maxSize int64) *Downloader {
	return &Downloader{manager: manager, root: root, maxSize: maxSize}
}

func (d *Downloader) Download(ctx context.Context, workloadID, checkpointID string) (string, error) {
	if d.maxSize <= 0 {
		return "", fmt.Errorf("maximum checkpoint size must be positive")
	}
	path, err := d.manager.Restore(ctx, workloadID, checkpointID)
	if err != nil {
		return "", err
	}

	info, err := os.Stat(path)
	if err != nil {
		return "", err
	}
	if !info.Mode().IsRegular() || info.Size() > d.maxSize {
		_ = os.Remove(path)
		return "", fmt.Errorf("downloaded checkpoint failed file or size validation")
	}
	cleanRoot, err := filepath.Abs(d.root)
	if err != nil {
		return "", err
	}
	cleanPath, err := filepath.Abs(path)
	if err != nil {
		return "", err
	}
	rel, err := filepath.Rel(cleanRoot, cleanPath)
	if err != nil || rel == ".." || len(rel) >= 3 && rel[:3] == ".."+string(os.PathSeparator) {
		_ = os.Remove(path)
		return "", fmt.Errorf("checkpoint path escapes configured root")
	}
	return path, nil
}
