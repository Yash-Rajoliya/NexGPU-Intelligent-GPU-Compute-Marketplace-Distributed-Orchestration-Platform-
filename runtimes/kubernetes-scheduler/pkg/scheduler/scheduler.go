package scheduler

import (
	"context"
	"errors"
	"fmt"
	"sync"
	"time"
)

type PredicateFunc func(wl WorkloadSpec, node NodeCandidate) (bool, string)

type Engine struct {
	mu         sync.RWMutex
	name       string
	queue      *SchedulingQueue
	predicates []PredicateFunc
	plugins    []WeightedPlugin
	costFn     func(wl WorkloadSpec, node NodeCandidate) float64
	bindings   map[string]PlacementDecision
}

func NewEngine(
	name string,
	queue *SchedulingQueue,
	predicates []PredicateFunc,
	plugins []WeightedPlugin,
	costFn func(wl WorkloadSpec, node NodeCandidate) float64,
) *Engine {
	if name == "" {
		name = "dgcm-gpu-scheduler"
	}
	if queue == nil {
		queue = NewSchedulingQueue()
	}
	return &Engine{
		name:       name,
		queue:      queue,
		predicates: predicates,
		plugins:    plugins,
		costFn:     costFn,
		bindings:   make(map[string]PlacementDecision),
	}
}

func (e *Engine) Enqueue(wl WorkloadSpec) {
	e.queue.Enqueue(wl)
}

func (e *Engine) ScheduleOne(ctx context.Context, nodes []NodeCandidate) (PlacementDecision, error) {
	if ctx != nil && ctx.Err() != nil {
		return PlacementDecision{}, ctx.Err()
	}
	wl, ok := e.queue.Dequeue()
	if !ok {
		return PlacementDecision{}, errors.New("scheduling queue is empty")
	}
	return e.PlaceWorkload(ctx, wl, nodes)
}

func (e *Engine) PlaceWorkload(ctx context.Context, wl WorkloadSpec, nodes []NodeCandidate) (PlacementDecision, error) {
	if ctx != nil && ctx.Err() != nil {
		return PlacementDecision{}, ctx.Err()
	}

	feasible := make([]NodeCandidate, 0, len(nodes))
	for _, n := range nodes {
		passedAll := true
		for _, pred := range e.predicates {
			if ok, _ := pred(wl, n); !ok {
				passedAll = false
				break
			}
		}
		if passedAll {
			feasible = append(feasible, n)
		}
	}

	if len(feasible) == 0 {
		return PlacementDecision{}, fmt.Errorf("no feasible GPU node found for workload %s", wl.WorkloadID)
	}

	scored := ScoreNodes(wl, feasible, e.plugins)
	best := scored[0]
	for _, candidate := range scored[1:] {
		if candidate.Score > best.Score {
			best = candidate
		}
	}

	selectedIndices := make([]int, 0, wl.GPUCount)
	selectedUUIDs := make([]string, 0, wl.GPUCount)
	for _, g := range best.Node.GPUs {
		if !g.Allocated && g.VRAMFreeMB >= wl.MinVRAMPerGPUMB {
			selectedIndices = append(selectedIndices, g.Index)
			selectedUUIDs = append(selectedUUIDs, g.UUID)
			if len(selectedIndices) == wl.GPUCount {
				break
			}
		}
	}

	var estCost float64
	if e.costFn != nil {
		estCost = e.costFn(wl, best.Node)
	}

	decision := PlacementDecision{
		WorkloadID:      wl.WorkloadID,
		NodeName:        best.Node.Name,
		SelectedGPUIdx:  selectedIndices,
		SelectedGPUUUID: selectedUUIDs,
		Score:           best.Score,
		EstimatedCostHr: estCost,
		Reason:          fmt.Sprintf("selected by %s with weighted score %.2f", e.name, best.Score),
		BoundAt:         nowUTC(),
	}

	e.mu.Lock()
	e.bindings[wl.WorkloadID] = decision
	e.mu.Unlock()

	return decision, nil
}

func (e *Engine) GetBinding(workloadID string) (PlacementDecision, bool) {
	e.mu.RLock()
	defer e.mu.RUnlock()
	d, ok := e.bindings[workloadID]
	return d, ok
}

func nowUTC() time.Time {
	return time.Now().UTC()
}