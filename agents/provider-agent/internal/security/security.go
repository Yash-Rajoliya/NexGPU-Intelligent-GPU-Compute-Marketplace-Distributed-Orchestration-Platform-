
package security

import (
	"context"
	"errors"
	"fmt"
	"os"
	"strings"

	"dgcm/provider-agent/internal/agent"
	"dgcm/provider-agent/internal/logging"
)

type Attestor interface {
	Verify(context.Context) error
}

type Manager struct {
	cfg      agent.Config
	attestor Attestor
	logger   *logging.Logger
}

func NewManager(cfg agent.Config, logger *logging.Logger) *Manager {
	return &Manager{
		cfg:      cfg,
		attestor: NewLocalAttestor(),
		logger:   logger,
	}
}

func (m *Manager) VerifyStartup(ctx context.Context) error {
	if err := ctx.Err(); err != nil {
		return err
	}
	if strings.TrimSpace(m.cfg.AgentToken) == "" {
		return errors.New("agent credential is missing")
	}
	if m.cfg.RequireTLS {
		for name, endpoint := range map[string]string{
			"identity": m.cfg.IdentityBaseURL,
			"capacity": m.cfg.CapacityBaseURL,
			"workload": m.cfg.WorkloadBaseURL,
		} {
			if !strings.HasPrefix(endpoint, "https://") {
				return fmt.Errorf("%s endpoint must use HTTPS", name)
			}
		}
	}
	if err := m.attestor.Verify(ctx); err != nil {
		return fmt.Errorf("host attestation failed: %w", err)
	}
	m.logger.Info("startup_security_checks_passed")
	return nil
}

// VerifyTaskPolicy is a local policy gate, not a replacement for a container
// runtime's seccomp, namespaces, cgroups, device ACLs or admission policy.
func (m *Manager) VerifyTaskPolicy(privileged bool, image string) error {
	if strings.TrimSpace(image) == "" {
		return errors.New("task image is required")
	}
	if privileged && !m.cfg.AllowPrivilegedTasks {
		return errors.New("privileged tasks are disabled by policy")
	}
	return nil
}

type LocalAttestor struct{}

func NewLocalAttestor() *LocalAttestor {
	return &LocalAttestor{}
}

func (a *LocalAttestor) Verify(ctx context.Context) error {
	if err := ctx.Err(); err != nil {
		return err
	}
	// This only checks that the process has a usable local host identity.
	// It does not prove secure boot, TPM state, GPU firmware integrity or
	// remote attestation. Production attestation requires a trusted verifier.
	host, err := os.Hostname()
	if err != nil || strings.TrimSpace(host) == "" {
		return errors.New("host identity is unavailable")
	}
	return nil
}
