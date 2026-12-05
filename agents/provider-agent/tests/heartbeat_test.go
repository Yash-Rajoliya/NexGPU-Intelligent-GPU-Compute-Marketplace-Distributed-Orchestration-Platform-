package tests

import (
	"context"
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"sync/atomic"
	"testing"
	"time"

	"github.com/dgcm/provider-agent/internal/agent"
	"github.com/dgcm/provider-agent/internal/capacity"
	"github.com/dgcm/provider-agent/internal/client"
	"github.com/dgcm/provider-agent/internal/config"
	"github.com/dgcm/provider-agent/internal/discovery"
	"github.com/dgcm/provider-agent/internal/health"
	"github.com/dgcm/provider-agent/internal/telemetry"
)

func TestRegistrationRetriesAndBackoffProgression(t *testing.T) {
	var regCalls atomic.Int32
	srv := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		n := regCalls.Add(1)
		if n < 3 {
			w.WriteHeader(http.StatusServiceUnavailable)
			return
		}
		w.Header().Set("Content-Type", "application/json")
		_ = json.NewEncoder(w).Encode(map[string]string{
			"session_token": "tok-after-retry",
		})
	}))
	defer srv.Close()

	cfg := config.DefaultConfig()
	cfg.NodeID = "gpu-node-test"
	cfg.ControlPlaneURL = srv.URL
	cfg.RegisterMaxRetries = 4
	cfg.RegisterBaseBackoff = 5 * time.Millisecond
	cfg.RegisterMaxBackoff = 50 * time.Millisecond

	registrar := agent.NewRegistrar(cfg, srv.Client())
	res, err := registrar.RegisterWithRetry(context.Background(), &discovery.NodeProfile{Hostname: "gpu-node-test"}, &discovery.GPUInventory{})
	if err != nil {
		t.Fatalf("expected registration to succeed after retries, got: %v", err)
	}
	if !res.Registered || res.Attempts != 3 || res.SessionToken != "tok-after-retry" {
		t.Fatalf("unexpected registration result: %+v", res)
	}
}

func TestHeartbeatBackoffAndRecovery(t *testing.T) {
	var hbCalls atomic.Int32
	srv := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		n := hbCalls.Add(1)
		if n <= 2 {
			w.WriteHeader(http.StatusInternalServerError)
			return
		}
		w.WriteHeader(http.StatusOK)
	}))
	defer srv.Close()

	cfg := config.DefaultConfig()
	cfg.NodeID = "gpu-node-hb"
	cfg.SchedulerURL = srv.URL
	cfg.HeartbeatBaseBackoff = 10 * time.Millisecond
	cfg.HeartbeatMaxBackoff = 100 * time.Millisecond

	schedClient := client.NewSchedulerClient(srv.URL)
	schedClient.HTTPClient = srv.Client()
	hb := agent.NewHeartbeatRunner(cfg, schedClient, nil)

	snap := capacity.AllocatableCapacity{Schedulable: true, AvailableGPUs: 2, AvailableVRAMMB: 81920}
	node := &discovery.NodeProfile{Hostname: "gpu-node-hb"}

	if err := hb.BeatOnce(context.Background(), node, snap); err == nil {
		t.Fatalf("expected first heartbeat to fail")
	}
	b1 := hb.CurrentBackoff()
	if b1 != 10*time.Millisecond {
		t.Fatalf("expected backoff 10ms after first failure, got %v", b1)
	}

	if err := hb.BeatOnce(context.Background(), node, snap); err == nil {
		t.Fatalf("expected second heartbeat to fail")
	}
	b2 := hb.CurrentBackoff()
	if b2 != 20*time.Millisecond {
		t.Fatalf("expected backoff 20ms after second failure, got %v", b2)
	}

	if err := hb.BeatOnce(context.Background(), node, snap); err != nil {
		t.Fatalf("expected third heartbeat to succeed, got %v", err)
	}
	if hb.CurrentBackoff() != 0 {
		t.Fatalf("expected backoff to reset to 0 on success, got %v", hb.CurrentBackoff())
	}
}

func TestStaleHealthDetectionAndDeduplicatedTelemetry(t *testing.T) {
	checker := health.NewNodeHealthChecker()
	checker.MaxStaleAge = 10 * time.Second

	now := time.Date(2026, 12, 5, 14, 0, 0, 0, time.UTC)
	staleNode := &discovery.NodeProfile{
		Hostname:     "gpu-node-stale",
		CPUCores:     16,
		MemoryTotalMB: 65536,
		DiscoveredAt: now.Add(-30 * time.Second),
	}
	rt := &discovery.RuntimeInfo{
		ContainerRuntime: "containerd",
		ContainerdAvail:  true,
		DiscoveredAt:     now.Add(-30 * time.Second),
	}

	rep := checker.EvaluateAt(staleNode, rt, now)
	if !rep.Stale || rep.Status != health.NodeHealthStale {
		t.Fatalf("expected stale node health status, got %+v", rep)
	}

	pt := telemetry.NewProviderTelemetry()
	bundle := &health.DiagnosticBundle{
		GeneratedAt: now,
		Schedulable: true,
		NodeHealth:  rep,
		GPUHealth: &health.GPUHealthReport{
			OverallStatus: health.GPUHealthHealthy,
		},
		Node: staleNode,
		Runtime: rt,
		GPUInventory: &discovery.GPUInventory{
			Driver:  "550.54.15",
			Devices: []discovery.GPUDevice{{Index: 0, UUID: "GPU-1", Name: "H100-SXM5", MemoryTotalMB: 81920, MemoryFreeMB: 81920}},
		},
	}

	pt.RecordDiagnostics(bundle, 25*time.Millisecond, nil)
	pt.RecordDiagnostics(bundle, 25*time.Millisecond, nil)

	mfs, err := pt.Registry.Gather()
	if err != nil {
		t.Fatalf("failed to gather metrics: %v", err)
	}
	for _, mf := range mfs {
		if mf.GetName() == "dgcm_provider_diagnostics_runs_total" {
			for _, m := range mf.GetMetric() {
				if m.GetCounter().GetValue() != 2 {
					t.Fatalf("expected diagnostic run counter to increment twice, got %v", m.GetCounter().GetValue())
				}
			}
		}
	}
}