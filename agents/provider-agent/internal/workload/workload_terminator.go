
package workload

import (
	"context"
	"errors"
	"fmt"
	"strings"
)

type Terminator struct {
	runtime Runtime
}

func NewTerminator(runtime Runtime) *Terminator {
	return &Terminator{runtime: runtime}
}

func (t *Terminator) Terminate(ctx context.Context, handle string) error {
	if strings.TrimSpace(handle) == "" {
		return errors.New("runtime handle is required")
	}
	if err := t.runtime.Terminate(ctx, handle); err != nil {
		return fmt.Errorf("terminate runtime workload: %w", err)
	}
	return nil
}
