package com.dgcm.scheduler.scheduling;

import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.placement.PlacementDecision;
import com.dgcm.scheduler.scoring.NodeScorer;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class BinPackingEngine {

    private final NodeScorer nodeScorer;

    public BinPackingEngine(NodeScorer nodeScorer) {
        this.nodeScorer = nodeScorer;
    }

    public record ScoredCandidate(
            PlacementConstraints.NodeCandidate candidate,
            double score
    ) {}

    /**
     * Best-fit-decreasing bin packing with memory fit, topology preference, and node score tie-breaking:
     * 1. Prefer a single node that satisfies GPU memory & capacity with minimal leftover GPU fragmentation.
     * 2. Otherwise pack across highest-scoring nodes grouped by topology (rack/cluster) first.
     */
    public List<PlacementDecision.NodeAllocation> pack(
            PlacementConstraints constraints,
            List<PlacementConstraints.NodeCandidate> eligibleNodes
    ) {
        if (constraints == null || eligibleNodes == null || eligibleNodes.isEmpty()) {
            return List.of();
        }

        int needed = constraints.requiredGpus();
        List<PlacementConstraints.NodeCandidate> memoryAndCapacityValid = eligibleNodes.stream()
                .filter(n -> n.healthy() && n.allocatable() && n.availableGpus() > 0)
                .filter(n -> constraints.minGpuMemoryMb() <= 0 || n.gpuMemoryMb() >= constraints.minGpuMemoryMb())
                .filter(n -> constraints.requiredCpuMillicores() <= 0 || n.availableCpuMillicores() >= constraints.requiredCpuMillicores())
                .filter(n -> constraints.requiredMemoryMb() <= 0 || n.availableMemoryMb() >= constraints.requiredMemoryMb())
                .toList();

        int totalAvailable = memoryAndCapacityValid.stream()
                .mapToInt(PlacementConstraints.NodeCandidate::availableGpus)
                .sum();
        if (totalAvailable < needed) {
            return List.of();
        }

        List<ScoredCandidate> scored = memoryAndCapacityValid.stream()
                .map(n -> new ScoredCandidate(n, nodeScorer.scoreNode(constraints, n)))
                .toList();

        // Step 1: Best-fit single-node placement (smallest sufficient residual GPU count, highest score)
        ScoredCandidate bestSingleNode = scored.stream()
                .filter(sc -> sc.candidate().availableGpus() >= needed)
                .min(Comparator
                        .comparingInt((ScoredCandidate sc) -> sc.candidate().availableGpus() - needed)
                        .thenComparing(Comparator.comparingDouble(ScoredCandidate::score).reversed()))
                .orElse(null);

        if (bestSingleNode != null) {
            PlacementConstraints.NodeCandidate n = bestSingleNode.candidate();
            return List.of(new PlacementDecision.NodeAllocation(
                    n.nodeId(),
                    n.clusterId(),
                    n.providerId(),
                    n.regionCode(),
                    needed,
                    n.hourlyPricePerGpu(),
                    bestSingleNode.score()
            ));
        }

        // Step 2: Multi-node bin packing ordered by score, rack/cluster affinity, and descending available GPUs
        List<ScoredCandidate> orderedMulti = scored.stream()
                .sorted(Comparator
                        .comparingDouble(ScoredCandidate::score).reversed()
                        .thenComparing(sc -> sc.candidate().clusterId() != null ? sc.candidate().clusterId().toString() : "")
                        .thenComparing(sc -> sc.candidate().rackId() != null ? sc.candidate().rackId() : "")
                        .thenComparing(Comparator.comparingInt((ScoredCandidate sc) -> sc.candidate().availableGpus()).reversed()))
                .toList();

        List<PlacementDecision.NodeAllocation> allocations = new ArrayList<>();
        int remaining = needed;

        for (ScoredCandidate sc : orderedMulti) {
            if (remaining <= 0) {
                break;
            }
            PlacementConstraints.NodeCandidate n = sc.candidate();
            int take = Math.min(remaining, n.availableGpus());
            if (take > 0) {
                allocations.add(new PlacementDecision.NodeAllocation(
                        n.nodeId(),
                        n.clusterId(),
                        n.providerId(),
                        n.regionCode(),
                        take,
                        n.hourlyPricePerGpu(),
                        sc.score()
                ));
                remaining -= take;
            }
        }

        return remaining == 0 ? allocations : List.of();
    }
}