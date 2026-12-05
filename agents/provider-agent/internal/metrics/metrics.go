
package metrics

import (
	"context"
	"errors"
	"fmt"
	"net"
	"net/http"
	"sort"
	"strconv"
	"strings"
	"sync"
	"time"

	"dgcm/provider-agent/internal/logging"
)

type Registry struct {
	mu        sync.RWMutex
	readyGPUs int
	counters  map[string]uint64
	gauges    map[string]float64
}

func NewRegistry() *Registry {
	return &Registry{
		counters: make(map[string]uint64),
		gauges:   make(map[string]float64),
	}
}

func (r *Registry) SetConnected(readyGPUs int) {
	r.mu.Lock()
	defer r.mu.Unlock()
	if readyGPUs < 0 {
		readyGPUs = 0
	}
	r.readyGPUs = readyGPUs
	r.gauges["dgcm_provider_agent_ready_gpus"] = float64(readyGPUs)
}

func (r *Registry) Inc(name string) {
	r.mu.Lock()
	defer r.mu.Unlock()
	r.counters[sanitizeMetricName(name)]++
}

func (r *Registry) SetGauge(name string, value float64) {
	r.mu.Lock()
	defer r.mu.Unlock()
	r.gauges[sanitizeMetricName(name)] = value
}

func (r *Registry) ServeHTTP(w http.ResponseWriter, _ *http.Request) {
	r.mu.RLock()
	defer r.mu.RUnlock()

	w.Header().Set("Content-Type", "text/plain; version=0.0.4; charset=utf-8")
	_, _ = fmt.Fprintln(w, "# HELP dgcm_provider_agent_ready_gpus Number of GPUs ready for scheduling.")
	_, _ = fmt.Fprintln(w, "# TYPE dgcm_provider_agent_ready_gpus gauge")
	_, _ = fmt.Fprintf(w, "dgcm_provider_agent_ready_gpus %d\n", r.readyGPUs)

	writeMap := func(kind string, values map[string]float64) {
		keys := make([]string, 0, len(values))
		for key := range values {
			keys = append(keys, key)
		}
		sort.Strings(keys)
		for _, key := range keys {
			_, _ = fmt.Fprintf(w, "%s %s\n", key, strconv.FormatFloat(values[key], 'f', -1, 64))
		}
		_ = kind
	}

	counterValues := make(map[string]float64, len(r.counters))
	for key, value := range r.counters {
		counterValues[key] = float64(value)
	}
	writeMap("counter", counterValues)
	writeMap("gauge", r.gauges)
}

func sanitizeMetricName(name string) string {
	var b strings.Builder
	for i, r := range name {
		valid := r == '_' || r == ':' ||
			r >= 'a' && r <= 'z' ||
			r >= 'A' && r <= 'Z' ||
			(i > 0 && r >= '0' && r <= '9')
		if valid {
			b.WriteRune(r)
		} else {
			b.WriteRune('_')
		}
	}
	if b.Len() == 0 {
		return "dgcm_unknown_metric"
	}
	return b.String()
}

type Server struct {
	server *http.Server
	logger *logging.Logger
}

func NewServer(address string, registry *Registry, logger *logging.Logger) *Server {
	mux := http.NewServeMux()
	mux.Handle("/metrics", registry)
	mux.HandleFunc("/health/live", func(w http.ResponseWriter, _ *http.Request) {
		w.WriteHeader(http.StatusOK)
		_, _ = w.Write([]byte("alive\n"))
	})
	return &Server{
		server: &http.Server{
			Addr:              address,
			Handler:           mux,
			ReadHeaderTimeout: 3 * time.Second,
		},
		logger: logger,
	}
}

func (s *Server) Start(ctx context.Context) error {
	listener, err := net.Listen("tcp", s.server.Addr)
	if err != nil {
		return fmt.Errorf("listen for metrics: %w", err)
	}

	go func() {
		<-ctx.Done()
		shutdownCtx, cancel := context.WithTimeout(context.Background(), 5*time.Second)
		defer cancel()
		_ = s.server.Shutdown(shutdownCtx)
	}()

	err = s.server.Serve(listener)
	if errors.Is(err, http.ErrServerClosed) {
		return nil
	}
	if err != nil {
		s.logger.Error("metrics_http_server_failed", "error", err)
	}
	return err
}

func (s *Server) Shutdown(ctx context.Context) error {
	return s.server.Shutdown(ctx)
}
