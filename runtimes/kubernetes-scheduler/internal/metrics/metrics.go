package metrics

import (
	"fmt"
	"log/slog"
	"net/http"
	"strconv"
	"sync"
	"time"
)

type Metrics struct {
	mu                  sync.RWMutex
	scheduled           uint64
	unschedulable       uint64
	schedulingErrors    uint64
	cycleErrors         uint64
	candidates          float64
	schedulingSeconds   float64
	schedulingObservations uint64
}

func New() *Metrics { return &Metrics{} }

func (m *Metrics) IncScheduled() {
	m.mu.Lock()
	m.scheduled++
	m.mu.Unlock()
}

func (m *Metrics) IncUnschedulable() {
	m.mu.Lock()
	m.unschedulable++
	m.mu.Unlock()
}

func (m *Metrics) IncSchedulingErrors() {
	m.mu.Lock()
	m.schedulingErrors++
	m.mu.Unlock()
}

func (m *Metrics) IncCycleErrors() {
	m.mu.Lock()
	m.cycleErrors++
	m.mu.Unlock()
}

func (m *Metrics) SetCandidates(v float64) {
	m.mu.Lock()
	m.candidates = v
	m.mu.Unlock()
}

func (m *Metrics) ObserveSchedulingDuration(seconds float64) {
	m.mu.Lock()
	m.schedulingSeconds += seconds
	m.schedulingObservations++
	m.mu.Unlock()
}

func (m *Metrics) ServeHTTP(w http.ResponseWriter, _ *http.Request) {
	m.mu.RLock()
	defer m.mu.RUnlock()

	w.Header().Set("Content-Type", "text/plain; version=0.0.4; charset=utf-8")
	fmt.Fprintf(w, "# TYPE dgcm_scheduler_scheduled_total counter\ndgcm_scheduler_scheduled_total %d\n", m.scheduled)
	fmt.Fprintf(w, "# TYPE dgcm_scheduler_unschedulable_total counter\ndgcm_scheduler_unschedulable_total %d\n", m.unschedulable)
	fmt.Fprintf(w, "# TYPE dgcm_scheduler_errors_total counter\ndgcm_scheduler_errors_total %d\n", m.schedulingErrors)
	fmt.Fprintf(w, "# TYPE dgcm_scheduler_cycle_errors_total counter\ndgcm_scheduler_cycle_errors_total %d\n", m.cycleErrors)
	fmt.Fprintf(w, "# TYPE dgcm_scheduler_candidates gauge\ndgcm_scheduler_candidates %s\n", strconv.FormatFloat(m.candidates, 'f', -1, 64))
	fmt.Fprintf(w, "# TYPE dgcm_scheduler_schedule_duration_seconds_sum counter\ndgcm_scheduler_schedule_duration_seconds_sum %s\n", strconv.FormatFloat(m.schedulingSeconds, 'f', -1, 64))
	fmt.Fprintf(w, "# TYPE dgcm_scheduler_schedule_duration_seconds_count counter\ndgcm_scheduler_schedule_duration_seconds_count %d\n", m.schedulingObservations)
}

func NewServer(address string, m *Metrics, logger *slog.Logger) *http.Server {
	mux := http.NewServeMux()
	mux.Handle("/metrics", m)
	mux.HandleFunc("/healthz", func(w http.ResponseWriter, _ *http.Request) {
		w.WriteHeader(http.StatusOK)
		_, _ = w.Write([]byte("ok\n"))
	})
	return &http.Server{
		Addr:              address,
		Handler:           mux,
		ReadHeaderTimeout: 3 * time.Second,
		IdleTimeout:       30 * time.Second,
		ErrorLog:          slog.NewLogLogger(logger.Handler(), slog.LevelError),
	}
}