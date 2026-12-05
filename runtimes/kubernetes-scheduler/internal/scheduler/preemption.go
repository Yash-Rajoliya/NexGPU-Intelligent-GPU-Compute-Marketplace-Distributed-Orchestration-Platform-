package scheduler

import (
	"context"
	"errors"
	"sort"
)

type PreemptionCandidate struct {
	WorkloadID string
	TenantID   string
	Priority   int
	Preemptible bool
	Spot       bool
	Running    bool
}

type CheckpointCoordinator interface {
	CreateCheckpoint(context.Context, string) (string, error)
}

type PreemptionControl interface {
	TerminateOrSuspend(context.Context, string, string) error
}

type PreemptionPlanner struct {
	Checkpoint CheckpointCoordinator
	Control    PreemptionControl
}

func (p *PreemptionPlanner) Reclaim(
	ctx context.Context,
	incoming Workload,
	victims []PreemptionCandidate,
) ([]string, error) {
	if p.Checkpoint == nil || p.Control == nil {
		return nil, errors.New("preemption dependencies are not configured")
	}

	sort.SliceStable(victims, func(i, j int) bool {
		if victims[i].Priority != victims[j].Priority {
			return victims[i].Priority < victims[j].Priority
		}
		if victims[i].Spot != victims[j].Spot {
			return victims[i].Spot
		}
		return victims[i].WorkloadID < victims[j].WorkloadID
	})

	var reclaimed []string
	for _, v := range victims {
		if err := ctx.Err(); err != nil {
			return reclaimed, err
		}
		if !v.Running || !v.Preemptible || v.Priority >= incoming.Priority {
			continue
		}

		checkpointID, err := p.Checkpoint.CreateCheckpoint(ctx, v.WorkloadID)
		if err != nil {
			continue
		}
		if err := p.Control.TerminateOrSuspend(ctx, v.WorkloadID, checkpointID); err != nil {
			continue
		}
		reclaimed = append(reclaimed, v.WorkloadID)
	}
	return reclaimed, nil
}