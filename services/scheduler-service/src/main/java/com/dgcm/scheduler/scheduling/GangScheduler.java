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
     * Co-schedules all gang tasks atomically within a single cluster (and single rack when rack
     * locality is required or available) while verifying GPU memory & resource constraints.
     */
    public List<PlacementDecision.NodeAllocation> scheduleGang(
            PlacementConstraints constraints,
            List<PlacementConstraints.NodeCandidate> eligibleNodes
    ) {
        if (constraints == null || eligibleNodes == null || eligibleNodes.isEmpty()) {
            return List.of();
        }

        int needed = constraints.requiredGpus();
        List<PlacementConstraints.NodeCandidate> validNodes = eligibleNodes.stream()
                .filter(n -> n.healthy() && n.allocatable() && n.availableGpus() > 0)
                .filter(n -> constraints.minGpuMemoryMb() <= 0 || n.gpuMemoryMb() >= constraints.minGpuMemoryMb())
                .filter(n -> constraints.requiredCpuMillicores() <= 0 || n.availableCpuMillicores() >= constraints.requiredCpuMillicores())
                .filter(n -> constraints.requiredMemoryMb() <= 0 || n.availableMemoryMb() >= constraints.requiredMemoryMb())
                .toList();

        // Attempt rack-local gang placement
        Map<String, List<PlacementConstraints.NodeCandidate>> byRack = validNodes.stream()
                .filter(n -> n.clusterId() != null && n.rackId() != null && !n.rackId().isBlank())
                .collect(Collectors.groupingBy(n -> n.clusterId() + "::" + n.rackId()));

        List<List<PlacementConstraints.NodeCandidate>> viableRacks = byRack.values().stream()
                .filter(rackNodes -> rackNodes.stream().mapToInt(PlacementConstraints.NodeCandidate::availableGpus).sum() >= needed)
                .sorted(Comparator.comparingInt(List::size))
                .toList();

        for (List<PlacementConstraints.NodeCandidate> rackNodes : viableRacks) {
            List<PlacementDecision.NodeAllocation> packed = binPackingEngine.pack(constraints, rackNodes);
            if (!packed.isEmpty() && packed.stream().mapToInt(PlacementDecision.NodeAllocation::gpuCount).sum() == needed) {
                return packed;
            }
        }

        // If strict rack locality is required, do not split across racks
        if (constraints.requiresRackLocality()) {
            return List.of();
        }

        // Cluster-local gang placement across racks within the same cluster
        Map<UUID, List<PlacementConstraints.NodeCandidate>> byCluster = validNodes.stream()
                .filter(n -> n.clusterId() != null)
                .collect(Collectors.groupingBy(PlacementConstraints.NodeCandidate::clusterId));

        List<List<PlacementConstraints.NodeCandidate>> viableClusters = byCluster.values().stream()
                .filter(clusterNodes -> clusterNodes.stream().mapToInt(PlacementConstraints.NodeCandidate::availableGpus).sum() >= needed)
                .sorted(Comparator.comparingInt(List::size))
                .toList();

        for (List<PlacementConstraints.NodeCandidate> clusterNodes : viableClusters) {
            List<PlacementDecision.NodeAllocation> packed = binPackingEngine.pack(constraints, clusterNodes);
            if (!packed.isEmpty() && packed.stream().mapToInt(PlacementDecision.NodeAllocation::gpuCount).sum() == needed) {
                return packed;
            }
        }

        return List.of();
    }
}