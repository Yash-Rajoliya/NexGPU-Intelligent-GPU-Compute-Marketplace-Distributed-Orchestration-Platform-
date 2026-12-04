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
     * Best-fit-decreasing bin packing with node score tie-breaking:
     * 1. Prefer a single node that fits the entire workload with minimal leftover GPU fragmentation.
     * 2. Otherwise pack across highest-scoring nodes in descending available GPU order.
     */
    public List<PlacementDecision.NodeAllocation> pack(
            PlacementConstraints constraints,
            List<PlacementConstraints.NodeCandidate> eligibleNodes
    ) {
        if (constraints == null || eligibleNodes == null || eligibleNodes.isEmpty()) {
            return List.of();
        }

        int needed = constraints.requiredGpus();
        int totalAvailable = eligibleNodes.stream()
                .mapToInt(PlacementConstraints.NodeCandidate::availableGpus)
                .sum();
        if (totalAvailable < needed) {
            return List.of();
        }

        List<ScoredCandidate> scored = eligibleNodes.stream()
                .filter(n -> n.availableGpus() > 0)
                .map(n -> new ScoredCandidate(n, nodeScorer.scoreNode(constraints, n)))
                .toList();

        // Step 1: Best-fit single-node placement (smallest sufficient residual capacity, highest score)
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

        // Step 2: Multi-node decreasing bin-packing across highest-scoring nodes
        List<ScoredCandidate> orderedMulti = scored.stream()
                .sorted(Comparator
                        .comparingDouble(ScoredCandidate::score).reversed()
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