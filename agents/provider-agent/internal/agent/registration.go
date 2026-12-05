package agent

import (
	"bytes"
	"context"
	"encoding/json"
	"errors"
	"fmt"
	"net/http"
	"sync"
	"time"

	"github.com/dgcm/provider-agent/internal/config"
	"github.com/dgcm/provider-agent/internal/discovery"
)

type RegistrationResult struct {
	Registered   bool      `json:"registered"`
	SessionToken string    `json:"session_token"`
	Attempts     int       `json:"attempts"`
	RegisteredAt time.Time `json:"registered_at"`
}

type Registrar struct {
	mu         sync.RWMutex
	cfg        config.Config
	httpClient *http.Client
	sleepFn    func(ctx context.Context, d time.Duration) error
	token      string
	registered bool
}

func NewRegistrar(cfg config.Config, httpClient *http.Client) *Registrar {
	if httpClient == nil {
		timeout := cfg.RequestTimeout
		if timeout <= 0 {
			timeout = 5 * time.Second
		}
		httpClient = &http.Client{Timeout: timeout}
	}
	return &Registrar{
		cfg:        cfg,
		httpClient: httpClient,
		sleepFn:    sleepWithContext,
	}
}

func (r *Registrar) RegisterWithRetry(
	ctx context.Context,
	node *discovery.NodeProfile,
	inv *discovery.GPUInventory,
) (RegistrationResult, error) {
	if ctx != nil && ctx.Err() != nil {
		return RegistrationResult{}, ctx.Err()
	}

	maxRetries := r.cfg.RegisterMaxRetries
	if maxRetries < 0 {
		maxRetries = 0
	}
	baseBackoff := r.cfg.RegisterBaseBackoff
	if baseBackoff <= 0 {
		baseBackoff = 100 * time.Millisecond
	}
	maxBackoff := r.cfg.RegisterMaxBackoff
	if maxBackoff < baseBackoff {
		maxBackoff = baseBackoff
	}

	var lastErr error
	attempts := 0

	for attempt := 0; attempt <= maxRetries; attempt++ {
		attempts = attempt + 1
		if ctx != nil && ctx.Err() != nil {
			return RegistrationResult{Attempts: attempts}, ctx.Err()
		}

		token, err := r.registerOnce(ctx, node, inv)
		if err == nil {
			r.mu.Lock()
			r.token = token
			r.registered = true
			r.mu.Unlock()
			return RegistrationResult{
				Registered:   true,
				SessionToken: token,
				Attempts:     attempts,
				RegisteredAt: time.Now().UTC(),
			}, nil
		}
		lastErr = err

		if attempt == maxRetries {
			break
		}
		delay := computeExponentialBackoff(baseBackoff, maxBackoff, attempt)
		if sleepErr := r.sleepFn(ctx, delay); sleepErr != nil {
			return RegistrationResult{Attempts: attempts}, sleepErr
		}
	}

	return RegistrationResult{
		Registered: false,
		Attempts:   attempts,
	}, fmt.Errorf("provider registration failed after %d attempts: %w", attempts, lastErr)
}

func (r *Registrar) registerOnce(
	ctx context.Context,
	node *discovery.NodeProfile,
	inv *discovery.GPUInventory,
) (string, error) {
	if r.cfg.ControlPlaneURL == "" {
		return fmt.Sprintf("local-session-%s-%d", r.cfg.NodeID, time.Now().UTC().UnixNano()), nil
	}

	hostname := ""
	var gpuCount int
	if node != nil {
		hostname = node.Hostname
	}
	if inv != nil {
		gpuCount = len(inv.Devices)
	}

	body, err := json.Marshal(map[string]any{
		"node_id":    r.cfg.NodeID,
		"cluster_id": r.cfg.ClusterID,
		"hostname":   hostname,
		"gpu_count":  gpuCount,
	})
	if err != nil {
		return "", err
	}

	req, err := http.NewRequestWithContext(ctx, http.MethodPost, r.cfg.ControlPlaneURL+"/api/v1/nodes/register", bytes.NewReader(body))
	if err != nil {
		return "", err
	}
	req.Header.Set("Content-Type", "application/json")

	resp, err := r.httpClient.Do(req)
	if err != nil {
		return "", err
	}
	defer resp.Body.Close()

	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return "", fmt.Errorf("registration rejected with status %d", resp.StatusCode)
	}

	var parsed struct {
		SessionToken string `json:"session_token"`
		Token        string `json:"token"`
	}
	_ = json.NewDecoder(resp.Body).Decode(&parsed)
	tok := parsed.SessionToken
	if tok == "" {
		tok = parsed.Token
	}
	if tok == "" {
		tok = fmt.Sprintf("session-%s", r.cfg.NodeID)
	}
	return tok, nil
}

func (r *Registrar) InvalidateSession() {
	r.mu.Lock()
	defer r.mu.Unlock()
	r.registered = false
	r.token = ""
}

func (r *Registrar) SessionToken() (string, bool) {
	r.mu.RLock()
	defer r.mu.RUnlock()
	return r.token, r.registered
}

func computeExponentialBackoff(base, maxDelay time.Duration, attempt int) time.Duration {
	if attempt < 0 {
		attempt = 0
	}
	mult := time.Duration(1) << minInt(attempt, 20)
	delay := base * mult
	if delay < 0 || delay > maxDelay {
		return maxDelay
	}
	return delay
}

func sleepWithContext(ctx context.Context, d time.Duration) error {
	if d <= 0 {
		return nil
	}
	if ctx == nil {
		time.Sleep(d)
		return nil
	}
	timer := time.NewTimer(d)
	defer timer.Stop()
	select {
	case <-ctx.Done():
		return ctx.Err()
	case <-timer.C:
		return nil
	}
}

func minInt(a, b int) int {
	if a < b {
		return a
	}
	return b
}

var ErrNotRegistered = errors.New("provider agent is not registered")