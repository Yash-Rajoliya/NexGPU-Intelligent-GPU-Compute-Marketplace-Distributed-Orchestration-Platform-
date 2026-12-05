package scheduler

import "sort"

type TopologyPolicy string

const (
	TopologyBestEffort TopologyPolicy = "BEST_EFFORT"
	TopologySameNode   TopologyPolicy = "SAME_NODE"
	TopologySameRack   TopologyPolicy = "SAME_RACK"
	TopologySameZone   TopologyPolicy = "SAME_ZONE"
)

type TopologyPlanner struct{}

func (TopologyPlanner) Filter(candidates []Candidate, policy TopologyPolicy, anchor Candidate) []Candidate {
	out := make([]Candidate, 0, len(candidates))
	for _, c := range candidates {
		switch policy {
		case TopologySameNode:
			if c.NodeID != anchor.NodeID {
				continue
			}
		case TopologySameRack:
			if c.Labels["topology.kubernetes.io/rack"] != anchor.Labels["topology.kubernetes.io/rack"] {
				continue
			}
		case TopologySameZone:
			if c.Labels["topology.kubernetes.io/zone"] != anchor.Labels["topology.kubernetes.io/zone"] {
				continue
			}
		}
		out = append(out, c)
	}
	sort.SliceStable(out, func(i, j int) bool {
		return out[i].NodeID < out[j].NodeID
	})
	return out
}