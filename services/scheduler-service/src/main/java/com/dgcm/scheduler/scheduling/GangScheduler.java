package com.dgcm.scheduler.scheduling;

import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.placement.PlacementDecision;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class GangScheduler {

    private final BinPackingEngine binPackingEngine;

    public GangScheduler(BinPackingEngine binPackingEngine) {
        this.binPackingEngine = binPackingEngine;
    }

    /**
     * Co-schedules all gang tasks atomically within a single cluster (preferring rack locality)
     * so distributed collective communication (e.g., NCCL all-reduce) never partially places.
     */
    public List<PlacementDecision.NodeAllocation> scheduleGang(
            PlacementConstraints constraints,
            List<PlacementConstraints.NodeCandidate> eligibleNodes
    ) {
        if (constraints == null || eligibleNodes == null || eligibleNodes.isEmpty()) {
            return List.of();
        }

        int needed = constraints.requiredGpus();

        // First attempt rack-local gang placement
        Map<String, List<PlacementConstraints.NodeCandidate>> byRack = eligibleNodes.stream()
                .filter(n -> n.rackId() != null && !n.rackId().isBlank())
                .collect(Collectors.groupingBy(n -> n.clusterId() + "::" + n.rackId()));

        List<List<PlacementConstraints.NodeCandidate>> viableRacks = byRack.values().stream()
                .filter(rackNodes -> rackNodes.stream().mapToInt(PlacementConstraints.NodeCandidate::availableGpus).sum() >= needed)
                .sorted(Comparator.comparingInt(List::size))
                .toList();

        for (List<PlacementConstraints.NodeCandidate> rackNodes : viableRacks) {
            List<PlacementDecision.NodeAllocation> packed = binPackingEngine.pack(constraints, rackNodes);
            if (!packed.isEmpty()) {
                return packed;
            }
        }

        // Fallback to cluster-local gang placement
        Map<UUID, List<PlacementConstraints.NodeCandidate>> byCluster = eligibleNodes.stream()
                .filter(n -> n.clusterId() != null)
                .collect(Collectors.groupingBy(PlacementConstraints.NodeCandidate::clusterId));

        List<List<PlacementConstraints.NodeCandidate>> viableClusters = byCluster.values().stream()
                .filter(clusterNodes -> clusterNodes.stream().mapToInt(PlacementConstraints.NodeCandidate::availableGpus).sum() >= needed)
                .sorted(Comparator.comparingInt(List::size))
                .toList();

        for (List<PlacementConstraints.NodeCandidate> clusterNodes : viableClusters) {
            List<PlacementDecision.NodeAllocation> packed = binPackingEngine.pack(constraints, clusterNodes);
            if (!packed.isEmpty()) {
                return packed;
            }
        }

        return List.of();
    }
}