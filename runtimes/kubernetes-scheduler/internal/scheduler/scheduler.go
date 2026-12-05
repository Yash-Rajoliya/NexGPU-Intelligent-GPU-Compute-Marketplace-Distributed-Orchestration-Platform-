package scheduler

import (
	"context"
	"errors"
	"log/slog"
	"time"

	"dgcm/kubernetes-scheduler/internal/metrics"
	"dgcm/kubernetes-scheduler/internal/plugins"
)

type CapacityAPI interface {
	ListCandidates(context.Context, int) ([]Candidate, error)
}

type SchedulerAPI interface {
	ClaimWorkload(context.Context, Workload, time.Duration) (bool, error)
	RecordPlacement(context.Context, Placement) error
	ReleaseClaim(context.Context, string) error
}

type WorkloadAPI interface {
	ListPending(context.Context, int) ([]Workload, error)
	MarkRejected(context.Context, string, string) error
}

type CheckpointAPI interface {
	CreateCheckpoint(context.Context, string) (string, error)
	TerminateOrSuspend(context.Context, string, string) error
}

type Dependencies struct {
	Capacity    CapacityAPI
	Control     SchedulerAPI
	Workloads   WorkloadAPI
	Checkpoints CheckpointAPI
	Metrics     *metrics.Metrics
	Logger      *slog.Logger
}

type Scorer interface {
	Score(Workload, Candidate) (float64, []string)
}

type Filter interface {
	Check(Workload, Candidate) error
}

type Scheduler struct {
	cfg          Config
	deps         Dependencies
	queue        *Queue
	engine       PlacementEngine
	fairShare    *FairShare
	lastDiscovery time.Time
}

func New(cfg Config, deps Dependencies) (*Scheduler, error) {
	if deps.Capacity == nil || deps.Control == nil || deps.Workloads == nil {
		return nil, errors.New("capacity, scheduler, and workload clients are required")
	}
	if deps.Metrics == nil {
		deps.Metrics = metrics.New()
	}
	if deps.Logger == nil {
		deps.Logger = slog.Default()
	}

	filter := plugins.NewFilter(cfg)
	scorer := plugins.NewScorer(cfg)
	return &Scheduler{
		cfg:       cfg,
		deps:      deps,
		queue:     NewQueue(),
		engine:    PlacementEngine{Filter: filter, Scorer: scorer},
		fairShare: NewFairShare(),
	}, nil
}

func (s *Scheduler) Run(ctx context.Context) error {
	ticker := time.NewTicker(s.cfg.PollInterval)
	defer ticker.Stop()

	s.deps.Logger.Info("scheduler started",
		"identity", s.cfg.Identity,
		"cluster", s.cfg.ClusterName,
	)

	for {
		if err := s.cycle(ctx); err != nil && !errors.Is(err, context.Canceled) {
			s.deps.Logger.Error("scheduling cycle failed", "error", err)
			s.deps.Metrics.IncCycleErrors()
		}
		select {
		case <-ctx.Done():
			s.deps.Logger.Info("scheduler stopping")
			return ctx.Err()
		case <-ticker.C:
		}
	}
}

func (s *Scheduler) cycle(ctx context.Context) error {
	workloads, err := s.deps.Workloads.ListPending(ctx, s.cfg.MaxQueueBatch)
	if err != nil {
		return err
	}
	for _, w := range workloads {
		if err := s.queue.Enqueue(w); err != nil && !errors.Is(err, ErrDuplicateWorkload) {
			s.deps.Logger.Warn("unable to enqueue workload", "workloadId", w.ID, "error", err)
		}
	}

	candidates, err := s.deps.Capacity.ListCandidates(ctx, s.cfg.MaxQueueBatch)
	if err != nil {
		return err
	}
	s.lastDiscovery = time.Now().UTC()
	s.deps.Metrics.SetCandidates(float64(len(candidates)))

	for processed := 0; processed < s.cfg.MaxConcurrent; processed++ {
		if err := ctx.Err(); err != nil {
			return err
		}
		w, ok := s.queue.Dequeue()
		if !ok {
			break
		}
		s.scheduleOne(ctx, w, candidates)
	}
	return nil
}

func (s *Scheduler) scheduleOne(ctx context.Context, w Workload, candidates []Candidate) {
	start := time.Now()
	defer func() {
		s.deps.Metrics.ObserveSchedulingDuration(time.Since(start).Seconds())
	}()

	claimed, err := s.deps.Control.ClaimWorkload(ctx, w, s.cfg.LeaseDuration)
	if err != nil {
		s.deps.Logger.Warn("workload claim failed", "workloadId", w.ID, "error", err)
		s.deps.Metrics.IncSchedulingErrors()
		return
	}
	if !claimed {
		return
	}

	placement, err := s.engine.Choose(w, candidates)
	if err != nil {
		if rejectErr := s.deps.Workloads.MarkRejected(ctx, w.ID, err.Error()); rejectErr != nil {
			s.deps.Logger.Error("failed to record unschedulable workload",
				"workloadId", w.ID, "error", rejectErr)
		}
		_ = s.deps.Control.ReleaseClaim(ctx, w.ID)
		s.deps.Metrics.IncUnschedulable()
		return
	}

	if err := s.deps.Control.RecordPlacement(ctx, placement); err != nil {
		s.deps.Logger.Error("placement commit failed", "workloadId", w.ID, "error", err)
		_ = s.deps.Control.ReleaseClaim(ctx, w.ID)
		s.deps.Metrics.IncSchedulingErrors()
		return
	}

	s.deps.Metrics.IncScheduled()
	s.deps.Logger.Info("workload placed",
		"workloadId", w.ID,
		"tenantId", w.TenantID,
		"nodeId", placement.NodeID,
		"clusterId", placement.ClusterID,
		"score", placement.Score,
	)
}