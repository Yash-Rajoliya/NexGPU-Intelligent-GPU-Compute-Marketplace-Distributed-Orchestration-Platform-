package plugins

import (
	"math"

	"dgcm/kubernetes-scheduler/internal/scheduler"
)

type ScorePlugin struct {
	cfg scheduler.Config
}

func NewScorer(cfg scheduler.Config) *ScorePlugin {
	return &ScorePlugin{cfg: cfg}
}

// Score returns a relative score; it is not a monetary price or probability.
func (s *ScorePlugin) Score(w scheduler.Workload, c scheduler.Candidate) (float64, []string) {
	costScore := 0.0
	if c.HourlyCost >= 0 {
		costScore = 1.0 / (1.0 + c.HourlyCost)
	}

	gpuFit := resourceFit(float64(c.GPUFree), float64(w.GPUCount))
	memoryFit := resourceFit(float64(c.GPUMemoryFreeMiB), float64(w.GPUMemoryMiB))
	cpuFit := resourceFit(float64(c.CPUFreeMilli), float64(w.CPURequestMilli))
	ramFit := resourceFit(float64(c.MemoryFreeMiB), float64(w.MemoryRequestMiB))

	score := 0.45*costScore + 0.25*gpuFit + 0.15*memoryFit + 0.075*cpuFit + 0.075*ramFit
	reasons := []string{"cost-and-resource-fit"}

	if w.PreferredTopology != "" && c.Topology == w.PreferredTopology {
		score += 0.05
		reasons = append(reasons, "preferred-topology")
	}
	if c.Spot {
		reasons = append(reasons, "spot-capacity")
	}
	if math.IsNaN(score) || math.IsInf(score, 0) {
		return math.NaN(), nil
	}
	return score, reasons
}

func resourceFit(available, requested float64) float64 {
	if requested <= 0 {
		return 1
	}
	if available <= 0 {
		return 0
	}
	// Prefer placements that leave headroom without allowing scores above 1.
	return math.Max(0, math.Min(1, requested/available))
}