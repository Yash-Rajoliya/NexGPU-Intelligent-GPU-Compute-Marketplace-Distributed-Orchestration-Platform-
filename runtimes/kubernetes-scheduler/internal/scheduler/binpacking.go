package scheduler

import (
	"errors"
	"sort"
)

type Bin struct {
	Candidate Candidate
	UsedGPU   int
	UsedCPU   int64
	UsedMem   int64
}

type BinPacker struct{}

func (BinPacker) Pack(workloads []Workload, candidates []Candidate) (map[string]Candidate, error) {
	remaining := make([]Bin, 0, len(candidates))
	for _, c := range candidates {
		remaining = append(remaining, Bin{Candidate: c})
	}

	ordered := append([]Workload(nil), workloads...)
	sort.SliceStable(ordered, func(i, j int) bool {
		if ordered[i].GPUCount != ordered[j].GPUCount {
			return ordered[i].GPUCount > ordered[j].GPUCount
		}
		if ordered[i].GPUMemoryMiB != ordered[j].GPUMemoryMiB {
			return ordered[i].GPUMemoryMiB > ordered[j].GPUMemoryMiB
		}
		return ordered[i].Priority > ordered[j].Priority
	})

	assignments := make(map[string]Candidate, len(ordered))
	for _, w := range ordered {
		best := -1
		for i := range remaining {
			b := remaining[i]
			if b.Candidate.Health != "HEALTHY" ||
				b.Candidate.GPUFree-b.UsedGPU < w.GPUCount ||
				b.Candidate.GPUMemoryFreeMiB < w.GPUMemoryMiB ||
				b.Candidate.CPUFreeMilli-b.UsedCPU < w.CPURequestMilli ||
				b.Candidate.MemoryFreeMiB-b.UsedMem < w.MemoryRequestMiB {
				continue
			}
			if best == -1 || remaining[i].Candidate.HourlyCost < remaining[best].Candidate.HourlyCost {
				best = i
			}
		}
		if best == -1 {
			return nil, errors.New("bin packing failed: insufficient candidate capacity")
		}
		assignments[w.ID] = remaining[best].Candidate
		remaining[best].UsedGPU += w.GPUCount
		remaining[best].UsedCPU += w.CPURequestMilli
		remaining[best].UsedMem += w.MemoryRequestMiB
	}
	return assignments, nil
}