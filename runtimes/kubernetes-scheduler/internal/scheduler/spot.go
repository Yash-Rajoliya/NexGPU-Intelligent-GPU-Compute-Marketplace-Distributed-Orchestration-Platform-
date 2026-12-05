package scheduler

type SpotPolicy struct {
	AllowSpot            bool
	RequireCheckpointing bool
	MaxInterruptionRisk  float64
}

type SpotCandidate struct {
	Candidate
	InterruptionRisk float64
}

func (p SpotPolicy) Accept(w Workload, c SpotCandidate) bool {
	if !c.Spot {
		return true
	}
	if !p.AllowSpot || !w.SpotAllowed {
		return false
	}
	if p.RequireCheckpointing && !w.Preemptible {
		return false
	}
	if c.InterruptionRisk < 0 || c.InterruptionRisk > 1 {
		return false
	}
	return c.InterruptionRisk <= p.MaxInterruptionRisk
}