package agent

import (
	"context"
	"sync"
	"sync/atomic"
	"time"

	"github.com/dgcm/provider-agent/internal/capacity"
	"github.com/dgcm/provider-agent/internal/client"
	"github.com/dgcm/provider-agent/internal/config"
	"github.com/dgcm/provider-agent/internal/discovery"
)

type HeartbeatStatus struct {
	LastAttemptAt   time.Time `json:"last_attempt_at"`
	LastSuccessAt   time.Time `json:"last_success_at"`
	ConsecutiveFail int       `json:"consecutive_failures"`
	CurrentBackoff  time.Duration `json:"current_backoff"`
	TotalSent       int64     `json:"total_sent"`
	TotalErrors     int64     `json:"total_errors"`
	LastError       string    `json:"last_error,omitempty"`
}

type HeartbeatRunner struct {
	mu              sync.Mutex
	cfg             config.Config
	schedulerClient *client.SchedulerClient
	registrar       *Registrar
	sleepFn         func(ctx context.Context, d time.Duration) error
	sequence        atomic.Int64
	consecutiveFail int
	currentBackoff  time.Duration
	status          HeartbeatStatus
}

func NewHeartbeatRunner(
	cfg config.Config,
	schedulerClient *client.SchedulerClient,
	registrar *Registrar,
) *HeartbeatRunner {
	if schedulerClient == nil {
		schedulerClient = client.NewSchedulerClient(cfg.SchedulerURL)
	}
	return &HeartbeatRunner{
		cfg:             cfg,
		schedulerClient: schedulerClient,
		registrar:       registrar,
		sleepFn:         sleepWithContext,
	}
}

func (h *HeartbeatRunner) BeatOnce(
	ctx context.Context,
	node *discovery.NodeProfile,
	capSnap capacity.AllocatableCapacity,
) error {
	if ctx != nil && ctx.Err() != nil {
		return ctx.Err()
	}

	seq := h.sequence.Add(1)
	hostname := h.cfg.NodeID
	if node != nil && node.Hostname != "" {
		hostname = node.Hostname
	}

	var token string
	if h.registrar != nil {
		tok, _ := h.registrar.SessionToken()
		token = tok
	}

	payload := client.HeartbeatPayload{
		NodeID:          h.cfg.NodeID,
		ClusterID:       h.cfg.ClusterID,
		NodeHostname:    hostname,
		Schedulable:     capSnap.Schedulable,
		AvailableGPUs:   capSnap.AvailableGPUs,
		AvailableVRAMMB: capSnap.AvailableVRAMMB,
		SessionToken:    token,
		Sequence:        seq,
	}

	now := time.Now().UTC()
	err := h.schedulerClient.SendHeartbeat(ctx, payload)

	h.mu.Lock()
	defer h.mu.Unlock()

	h.status.LastAttemptAt = now
	h.status.TotalSent++

	if err != nil {
		h.consecutiveFail++
		h.currentBackoff = h.nextBackoffLocked()
		h.status.ConsecutiveFail = h.consecutiveFail
		h.status.CurrentBackoff = h.currentBackoff
		h.status.TotalErrors++
		h.status.LastError = err.Error()
		return err
	}

	h.consecutiveFail = 0
	h.currentBackoff = 0
	h.status.LastSuccessAt = now
	h.status.ConsecutiveFail = 0
	h.status.CurrentBackoff = 0
	h.status.LastError = ""
	return nil
}

func (h *HeartbeatRunner) nextBackoffLocked() time.Duration {
	base := h.cfg.HeartbeatBaseBackoff
	if base <= 0 {
		base = 100 * time.Millisecond
	}
	maxDelay := h.cfg.HeartbeatMaxBackoff
	if maxDelay < base {
		maxDelay = base
	}
	return computeExponentialBackoff(base, maxDelay, h.consecutiveFail-1)
}

func (h *HeartbeatRunner) CurrentBackoff() time.Duration {
	h.mu.Lock()
	defer h.mu.Unlock()
	return h.currentBackoff
}

func (h *HeartbeatRunner) Status() HeartbeatStatus {
	h.mu.Lock()
	defer h.mu.Unlock()
	return h.status
}