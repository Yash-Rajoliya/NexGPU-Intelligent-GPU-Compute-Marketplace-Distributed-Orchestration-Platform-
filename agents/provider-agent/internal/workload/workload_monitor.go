
package workload

import (
	"context"
	"time"

	"dgcm/provider-agent/internal/logging"
)

type StatusReporter interface {
	ReportStatus(context.Context, string, RuntimeStatus) error
}

type Monitor struct {
	runtime  Runtime
	reporter StatusReporter
	interval time.Duration
	logger   *logging.Logger
}

func NewMonitor(
	runtime Runtime,
	reporter StatusReporter,
	interval time.Duration,
	logger *logging.Logger,
) *Monitor {
	if interval <= 0 {
		interval = 10 * time.Second
	}
	return &Monitor{
		runtime:   runtime,
		reporter:  reporter,
		interval:  interval,
		logger:    logger,
	}
}

func (m *Monitor) Monitor(ctx context.Context, workloadID, handle string) error {
	ticker := time.NewTicker(m.interval)
	defer ticker.Stop()

	for {
		select {
		case <-ctx.Done():
			return ctx.Err()
		case <-ticker.C:
			status, err := m.runtime.Inspect(ctx, handle)
			if err != nil {
				m.logger.Warn("workload_inspection_failed",
					"workload_id", workloadID,
					"error", err,
				)
				continue
			}
			if err := m.reporter.ReportStatus(ctx, workloadID, status); err != nil {
				m.logger.Warn("workload_status_report_failed",
					"workload_id", workloadID,
					"error", err,
				)
			}
			switch status.Phase {
			case "SUCCEEDED", "FAILED", "TERMINATED":
				return nil
			}
		}
	}
}
