package scheduler

type NodeScorer interface {
	Score(wl WorkloadSpec, node NodeCandidate) float64
}

type WeightedPlugin struct {
	Name   string
	Weight float64
	Scorer NodeScorer
}

type ScoredNode struct {
	Node  NodeCandidate `json:"node"`
	Score float64       `json:"score"`
}

func ScoreNodes(wl WorkloadSpec, nodes []NodeCandidate, plugins []WeightedPlugin) []ScoredNode {
	var totalWeight float64
	for _, p := range plugins {
		if p.Weight > 0 && p.Scorer != nil {
			totalWeight += p.Weight
		}
	}
	if totalWeight <= 0 {
		totalWeight = 1.0
	}

	results := make([]ScoredNode, 0, len(nodes))
	for _, n := range nodes {
		var weightedSum float64
		for _, p := range plugins {
			if p.Weight <= 0 || p.Scorer == nil {
				continue
			}
			s := p.Scorer.Score(wl, n)
			if s < 0 {
				s = 0
			} else if s > 100 {
				s = 100
			}
			weightedSum += s * p.Weight
		}
		results = append(results, ScoredNode{
			Node:  n,
			Score: weightedSum / totalWeight,
		})
	}
	return results
}