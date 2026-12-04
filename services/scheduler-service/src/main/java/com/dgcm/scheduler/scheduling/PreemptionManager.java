package com.dgcm.scheduler.scheduling;

import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.state.CheckpointMigrationState;
import com.dgcm.scheduler.state.SchedulerState;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Component
public class PreemptionManager {

    private static final int MIN_PRIORITY_ADVANTAGE = 10;

    private final SchedulerState schedulerState;

    public PreemptionManager() {
        this.schedulerState = null;
    }

    @Autowired
    public PreemptionManager(SchedulerState schedulerState) {
        this.schedulerState = schedulerState;
    }

    public record PreemptionPlan(
            List<UUID> victimWorkloadIds,
            int reclaimedGpus,
            List<PlacementConstraints.NodeCandidate> augmentedNodes
    ) {}

    public PreemptionPlan planPreemption(
            PlacementConstraints incoming,
            List<PlacementConstraints.NodeCandidate> nodes
    ) {
        if (incoming == null || nodes == null || nodes.isEmpty()) {
            return new PreemptionPlan(List.of(), 0, List.of());
        }

        int currentAvailable = nodes.stream()
                .mapToInt(PlacementConstraints.NodeCandidate::availableGpus)
                .sum();
        int deficit = incoming.requiredGpus() - currentAvailable;
        if (deficit <= 0) {
            return new PreemptionPlan(List.of(), 0, nodes);
        }

        record VictimCandidate(
                UUID nodeId,
                PlacementConstraints.RunningAllocation allocation
        ) {}

        List<VictimCandidate> victims = new ArrayList<>();
        for (PlacementConstraints.NodeCandidate node : nodes) {
            for (PlacementConstraints.RunningAllocation alloc : node.runningAllocations()) {
                if (alloc.preemptible()
                        && (incoming.priorityScore() - alloc.priorityScore()) >= MIN_PRIORITY_ADVANTAGE
                        && !isAlreadyRecovering(alloc.workloadId())) {
                    victims.add(new VictimCandidate(node.nodeId(), alloc));
                }
            }
        }

        // Evict lowest-priority preemptible workloads first, preferring newest workloads (least lost progress)
        victims.sort(Comparator
                .comparingInt((VictimCandidate v) -> v.allocation().priorityScore())
                .thenComparing(v -> v.allocation().startedAt(), Comparator.nullsLast(Comparator.reverseOrder())));

        List<UUID> selectedVictimIds = new ArrayList<>();
        int reclaimed = 0;

        for (VictimCandidate victim : victims) {
            if (reclaimed >= deficit) {
                break;
            }
            if (!selectedVictimIds.contains(victim.allocation().workloadId())) {
                selectedVictimIds.add(victim.allocation().workloadId());
                reclaimed += victim.allocation().gpuCount();
            }
        }

        if (reclaimed < deficit) {
            return new PreemptionPlan(List.of(), 0, List.of());
        }

        List<PlacementConstraints.NodeCandidate> augmented = new ArrayList<>();
        for (PlacementConstraints.NodeCandidate node : nodes) {
            int freedOnNode = node.runningAllocations().stream()
                    .filter(a -> selectedVictimIds.contains(a.workloadId()))
                    .mapToInt(PlacementConstraints.RunningAllocation::gpuCount)
                    .sum();
            List<PlacementConstraints.RunningAllocation> remainingAllocs = node.runningAllocations().stream()
                    .filter(a -> !selectedVictimIds.contains(a.workloadId()))
                    .toList();

            augmented.add(new PlacementConstraints.NodeCandidate(
                    node.nodeId(),
                    node.clusterId(),
                    node.providerId(),
                    node.regionCode(),
                    node.rackId(),
                    node.gpuModel(),
                    node.interconnect(),
                    node.totalGpus(),
                    Math.min(node.totalGpus(), node.availableGpus() + freedOnNode),
                    node.gpuMemoryMb(),
                    node.availableCpuMillicores(),
                    node.availableMemoryMb(),
                    node.hourlyPricePerGpu(),
                    node.healthScore(),
                    node.healthy(),
                    node.allocatable(),
                    remainingAllocs
            ));
        }

        return new PreemptionPlan(selectedVictimIds, reclaimed, augmented);
    }

    private boolean isAlreadyRecovering(UUID workloadId) {
        if (schedulerState == null || workloadId == null) {
            return false;
        }
        return schedulerState.getCheckpointMigration(workloadId)
                .map(state -> state.phase() == CheckpointMigrationState.MigrationPhase.TRANSFERRING
                        || state.phase() == CheckpointMigrationState.MigrationPhase.VERIFYING)
                .orElse(false);
    }
}