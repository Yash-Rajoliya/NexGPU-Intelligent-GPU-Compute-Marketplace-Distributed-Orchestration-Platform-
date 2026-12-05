package scheduler

import (
	"errors"
	"math"
	"sort"
	"strings"
)

var ErrNoPlacement = errors.New("no feasible placement found")

type Workload struct {
	ID                string            `json:"id"`
	TenantID          string            `json:"tenantId"`
	Priority          int               `json:"priority"`
	GPUCount          int               `json:"gpuCount"`
	GPUMemoryMiB      int64             `json:"gpuMemoryMiB"`
	CPURequestMilli   int64             `json:"cpuRequestMilli"`
	MemoryRequestMiB  int64             `json:"memoryRequestMiB"`
	Region            string            `json:"region,omitempty"`
	RequiredLabels    map[string]string `json:"requiredLabels,omitempty"`
	PreferredTopology string            `json:"preferredTopology,omitempty"`
	MaxHourlyCost     float64           `json:"maxHourlyCost,omitempty"`
	SpotAllowed       bool              `json:"spotAllowed"`
	Preemptible       bool              `json:"preemptible"`
	GangID            string            `json:"gangId,omitempty"`
}

type Candidate struct {
	ProviderID       string            `json:"providerId"`
	ClusterID        string            `json:"clusterId"`
	NodeID           string            `json:"nodeId"`
	Region           string            `json:"region"`
	Labels           map[string]string `json:"labels,omitempty"`
	GPUFree          int               `json:"gpuFree"`
	GPUMemoryFreeMiB int64             `json:"gpuMemoryFreeMiB"`
	CPUFreeMilli     int64             `json:"cpuFreeMilli"`
	MemoryFreeMiB    int64             `json:"memoryFreeMiB"`
	HourlyCost       float64           `json:"hourlyCost"`
	Spot             bool              `json:"spot"`
	Topology         string            `json:"topology,omitempty"`
	Health           string            `json:"health"`
}

type Placement struct {
	WorkloadID string    `json:"workloadId"`
	ProviderID string    `json:"providerId"`
	ClusterID  string    `json:"clusterId"`
	NodeID     string    `json:"nodeId"`
	HourlyCost float64   `json:"hourlyCost"`
	Score      float64   `json:"score"`
	Reasons    []string  `json:"reasons"`
}

type PlacementEngine struct {
	Scorer Scorer
	Filter Filter
}

func (e PlacementEngine) Choose(w Workload, candidates []Candidate) (Placement, error) {
	if err := validateWorkload(w); err != nil {
		return Placement{}, err
	}

	type scored struct {
		candidate Candidate
		score     float64
		reasons   []string
	}
	var feasible []scored

	for _, c := range candidates {
		if err := e.Filter.Check(w, c); err != nil {
			continue
		}
		score, reasons := e.Scorer.Score(w, c)
		if math.IsNaN(score) || math.IsInf(score, 0) {
			continue
		}
		feasible = append(feasible, scored{candidate: c, score: score, reasons: reasons})
	}

	if len(feasible) == 0 {
		return Placement{}, ErrNoPlacement
	}

	sort.SliceStable(feasible, func(i, j int) bool {
		if feasible[i].score == feasible[j].score {
			if feasible[i].candidate.HourlyCost == feasible[j].candidate.HourlyCost {
				return strings.Compare(feasible[i].candidate.NodeID, feasible[j].candidate.NodeID) < 0
			}
			return feasible[i].candidate.HourlyCost < feasible[j].candidate.HourlyCost
		}
		return feasible[i].score > feasible[j].score
	})

	best := feasible[0]
	return Placement{
		WorkloadID: w.ID,
		ProviderID: best.candidate.ProviderID,
		ClusterID:  best.candidate.ClusterID,
		NodeID:     best.candidate.NodeID,
		HourlyCost: best.candidate.HourlyCost,
		Score:      best.score,
		Reasons:    best.reasons,
	}, nil
}

func validateWorkload(w Workload) error {
	switch {
	case strings.TrimSpace(w.ID) == "":
		return errors.New("workload ID is required")
	case strings.TrimSpace(w.TenantID) == "":
		return errors.New("tenant ID is required")
	case w.GPUCount < 0 || w.GPUMemoryMiB < 0:
		return errors.New("GPU requirements cannot be negative")
	case w.CPURequestMilli < 0 || w.MemoryRequestMiB < 0:
		return errors.New("CPU and memory requirements cannot be negative")
	case w.MaxHourlyCost < 0:
		return errors.New("maximum hourly cost cannot be negative")
	default:
		return nil
	}
}