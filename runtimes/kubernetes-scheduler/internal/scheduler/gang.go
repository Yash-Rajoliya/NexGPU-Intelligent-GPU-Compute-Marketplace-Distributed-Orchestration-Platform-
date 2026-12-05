package scheduler

import (
	"context"
	"errors"
)

type GangRequest struct {
	ID        string
	Workloads []Workload
	MinReady  int
}

type GangReservation interface {
	ReserveGang(context.Context, string, map[string]Placement) error
	ReleaseGang(context.Context, string) error
}

type GangScheduler struct {
	Engine      PlacementEngine
	Reservations GangReservation
}

func (g *GangScheduler) Schedule(ctx context.Context, req GangRequest, candidates []Candidate) (map[string]Placement, error) {
	if req.ID == "" || len(req.Workloads) == 0 {
		return nil, errors.New("gang ID and workloads are required")
	}
	if req.MinReady < 1 || req.MinReady > len(req.Workloads) {
		return nil, errors.New("minReady must be between 1 and workload count")
	}
	if g.Reservations == nil {
		return nil, errors.New("gang reservation service is not configured")
	}

	placements := make(map[string]Placement, len(req.Workloads))
	for _, w := range req.Workloads {
		p, err := g.Engine.Choose(w, candidates)
		if err != nil {
			return nil, err
		}
		placements[w.ID] = p
	}

	if err := ctx.Err(); err != nil {
		return nil, err
	}
	if err := g.Reservations.ReserveGang(ctx, req.ID, placements); err != nil {
		return nil, err
	}
	return placements, nil
}