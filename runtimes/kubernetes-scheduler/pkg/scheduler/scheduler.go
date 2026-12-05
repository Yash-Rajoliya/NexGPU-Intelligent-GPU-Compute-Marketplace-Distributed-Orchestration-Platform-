package scheduler

import (
	"context"
	"errors"
	"fmt"
	"sort"
	"sync"
	"time"
)

type PredicateFunc func(wl WorkloadSpec, node NodeCandidate) (bool, string)

type Engine struct {
	mu          sync.RWMutex
	name        string
	queue       *SchedulingQueue
	predicates  []PredicateFunc
	plugins     []WeightedPlugin
	costFn      func(wl WorkloadSpec, node NodeCandidate) float64
	bindings    map[string]PlacementDecision
	cycleNumber int64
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
	orderedPlugins := make([]WeightedPlugin, len(plugins))
	copy(orderedPlugins, plugins)
	sort.SliceStable(orderedPlugins, func(i, j int) bool {
		return orderedPlugins[i].Weight > orderedPlugins[j].Weight
	})

	return &Engine{
		name:       name,
		queue:      queue,
		predicates: predicates,
		plugins:    orderedPlugins,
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

	e.mu.Lock()
	activeNodes := e.applyActiveBindingsLocked(nodes)
	e.mu.Unlock()

	decision, err := e.PlaceWorkload(ctx, wl, activeNodes)
	if err != nil {
		return PlacementDecision{}, err
	}
	return decision, nil
}

func (e *Engine) applyActiveBindingsLocked(nodes []NodeCandidate) []NodeCandidate {
	cloned := make([]NodeCandidate, len(nodes))
	for i, n := range nodes {
		nc := n
		nc.GPUs = make([]GPUCandidate, len(n.GPUs))
		copy(nc.GPUs, n.GPUs)
		cloned[i] = nc
	}

	for _, b := range e.bindings {
		for ni := range cloned {
			if cloned[ni].Name != b.NodeName {
				continue
			}
			for _, gpuIdx := range b.SelectedGPUIdx {
				for gi := range cloned[ni].GPUs {
					if cloned[ni].GPUs[gi].Index == gpuIdx {
						cloned[ni].GPUs[gi].Allocated = true
						cloned[ni].GPUs[gi].VRAMFreeMB = 0
					}
				}
			}
		}
	}
	return cloned
}

func (e *Engine) PlaceWorkload(ctx context.Context, wl WorkloadSpec, nodes []NodeCandidate) (PlacementDecision, error) {
	if ctx != nil && ctx.Err() != nil {
		return PlacementDecision{}, ctx.Err()
	}
	if wl.WorkloadID == "" {
		return PlacementDecision{}, errors.New("workload_id is required")
	}
	if wl.GPUCount < 0 {
		return PlacementDecision{}, errors.New("gpu_count cannot be negative")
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
	if len(selectedIndices) < wl.GPUCount {
		return PlacementDecision{}, fmt.Errorf("unable to select %d GPUs on node %s", wl.GPUCount, best.Node.Name)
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
	e.cycleNumber++
	e.bindings[wl.WorkloadID] = decision
	e.mu.Unlock()

	return decision, nil
}

func (e *Engine) ReleaseBinding(workloadID string) {
	e.mu.Lock()
	defer e.mu.Unlock()
	delete(e.bindings, workloadID)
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