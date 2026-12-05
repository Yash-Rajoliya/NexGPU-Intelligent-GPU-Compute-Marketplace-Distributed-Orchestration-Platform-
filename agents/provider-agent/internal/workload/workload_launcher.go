
package workload

import (
	"context"
	"errors"
	"fmt"
	"os"
	"os/exec"
	"path/filepath"
	"strings"

	"dgcm/provider-agent/internal/agent"
	"dgcm/provider-agent/internal/logging"
)

type CommandRuntime struct {
	root   string
	logger *logging.Logger
}

func NewCommandRuntime(cfg agent.Config, logger *logging.Logger) *CommandRuntime {
	return &CommandRuntime{
		root:   cfg.WorkloadRoot,
		logger: logger,
	}
}

// Launch is a development adapter that starts a local process. It does not
// provide container isolation, GPU device assignment, or resource enforcement.
// Production deployments should implement Runtime with Kubernetes or a
// hardened container runtime.
func (r *CommandRuntime) Launch(ctx context.Context, task Task) (string, error) {
	if strings.ContainsAny(task.ID, `/\`) || task.ID == "." || task.ID == ".." {
		return "", errors.New("invalid workload ID")
	}
	if len(task.Command) == 0 {
		return "", errors.New("command is required by the local runtime")
	}

	root, err := filepath.Abs(r.root)
	if err != nil {
		return "", err
	}
	if err := os.MkdirAll(root, 0750); err != nil {
		return "", fmt.Errorf("create workload root: %w", err)
	}

	// The local adapter deliberately runs the supplied command directly.
	// Never expose this adapter to untrusted tenants without a sandbox.
	cmd := exec.CommandContext(ctx, task.Command[0], task.Command[1:]...)
	cmd.Dir = root
	cmd.Env = append(os.Environ(), "DGCM_WORKLOAD_ID="+task.ID)

	for key, value := range task.Environment {
		if !validEnvironmentKey(key) {
			return "", fmt.Errorf("invalid environment variable name %q", key)
		}
		cmd.Env = append(cmd.Env, key+"="+value)
	}

	if err := cmd.Start(); err != nil {
		return "", fmt.Errorf("start workload process: %w", err)
	}

	handle := fmt.Sprintf("pid:%d", cmd.Process.Pid)
	go func() {
		err := cmd.Wait()
		if err != nil {
			r.logger.Warn("workload_process_exited",
				"workload_id", task.ID,
				"error", err,
			)
		}
	}()
	return handle, nil
}

func (r *CommandRuntime) Inspect(ctx context.Context, handle string) (RuntimeStatus, error) {
	if err := ctx.Err(); err != nil {
		return RuntimeStatus{}, err
	}
	if !strings.HasPrefix(handle, "pid:") {
		return RuntimeStatus{}, errors.New("unsupported runtime handle")
	}
	return RuntimeStatus{
		Phase:   "UNKNOWN",
		Message: "Local process status requires a managed process registry",
	}, nil
}

func (r *CommandRuntime) Terminate(ctx context.Context, handle string) error {
	if err := ctx.Err(); err != nil {
		return err
	}
	// This adapter cannot reliably terminate a process after Launch returns.
	// A managed runtime implementation is required for safe lifecycle control.
	return fmt.Errorf("termination unsupported for unmanaged local handle %q", handle)
}

func validEnvironmentKey(key string) bool {
	if key == "" {
		return false
	}
	for i, r := range key {
		if !(r == '_' || r >= 'A' && r <= 'Z' ||
			r >= 'a' && r <= 'z' || i > 0 && r >= '0' && r <= '9') {
			return false
		}
	}
	return true
}
