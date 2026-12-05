
package checkpoint

import (
	"context"
	"fmt"
	"os"
	"path/filepath"
)

type Uploader struct {
	manager *Manager
	root    string
	maxSize int64
}

func NewUploader(manager *Manager, root string, maxSize int64) *Uploader {
	return &Uploader{manager: manager, root: root, maxSize: maxSize}
}

func (u *Uploader) Upload(ctx context.Context, workloadID, checkpointID string) error {
	if u.maxSize <= 0 {
		return fmt.Errorf("maximum checkpoint size must be positive")
	}
	path := filepath.Join(u.root, workloadID, checkpointID+".checkpoint")
	info, err := os.Stat(path)
	if err != nil {
		return err
	}
	if !info.Mode().IsRegular() {
		return fmt.Errorf("checkpoint must be a regular file")
	}
	if info.Size() > u.maxSize {
		return fmt.Errorf("checkpoint exceeds configured maximum size")
	}
	return u.manager.CreateAndUpload(ctx, workloadID, checkpointID)
}
