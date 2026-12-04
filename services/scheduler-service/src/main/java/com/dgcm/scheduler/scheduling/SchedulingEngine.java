package com.dgcm.scheduler.scheduling;

import com.dgcm.scheduler.events.SchedulerEventPublisher;
import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.placement.PlacementDecision;
import com.dgcm.scheduler.queues.FairQueueManager;
import com.dgcm.scheduler.queues.PriorityQueueManager;
import com.dgcm.scheduler.queues.WorkloadQueue;
import com.dgcm.scheduler.state.SchedulerState;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class SchedulingEngine {

    private static final Duration LEASE_TTL = Duration.ofSeconds(15);

    private final PriorityQueueManager priorityQueueManager;
    private final FairQueueManager fairQueueManager;
    private final FairShareScheduler fairShareScheduler;
    private final PlacementEngine placementEngine;
    private final SchedulerState schedulerState;
    private final SchedulerEventPublisher eventPublisher;

    public SchedulingEngine(
            PriorityQueueManager priorityQueueManager,
            FairQueueManager fairQueueManager,
            FairShareScheduler fairShareScheduler,
            PlacementEngine placementEngine,
            SchedulerState schedulerState,
            SchedulerEventPublisher eventPublisher
    ) {
        this.priorityQueueManager = priorityQueueManager;
        this.fairQueueManager = fairQueueManager;
        this.fairShareScheduler = fairShareScheduler;
        this.placementEngine = placementEngine;
        this.schedulerState = schedulerState;
        this.eventPublisher = eventPublisher;
    }

    public boolean enqueueWorkload(PlacementConstraints constraints) {
        if (constraints == null || constraints.workloadId() == null) {
            return false;
        }
        WorkloadQueue entry = new WorkloadQueue(
                constraints.workloadId(),
                constraints.tenantId(),
                constraints,
                constraints.priorityScore(),
                Instant.now(),
                0
        );
        return priorityQueueManager.enqueue(entry);
    }

    public PlacementDecision scheduleSingle(
            PlacementConstraints constraints,
            List<PlacementConstraints.NodeCandidate> candidates
    ) {
        UUID workloadId = constraints != null ? constraints.workloadId() : null;
        if (workloadId == null) {
            return placementEngine.place(constraints, candidates);
        }

        if (!schedulerState.tryAcquireLease(workloadId, LEASE_TTL)) {
            return PlacementDecision.unschedulable(
                    workloadId,
                    constraints.tenantId(),
                    "LEASE_CONTENTION",
                    "Workload is currently being scheduled by another worker"
            );
        }

        try {
            PlacementDecision decision = placementEngine.place(constraints, candidates);
            schedulerState.recordDecision(decision);
            if (decision.isPlaced()) {
                priorityQueueManager.remove(workloadId);
                fairQueueManager.recordWorkloadAllocation(workloadId, constraints.tenantId(), decision.totalAssignedGpus());
            }
            if (eventPublisher != null) {
                eventPublisher.publishPlacementDecision(decision);
            }
            return decision;
        } finally {
            schedulerState.releaseLease(workloadId);
        }
    }

    public synchronized List<PlacementDecision> runSchedulingCycle(List<PlacementConstraints.NodeCandidate> availableNodes) {
        List<WorkloadQueue> snapshot = priorityQueueManager.snapshot();
        if (snapshot.isEmpty()) {
            return List.of();
        }

        List<WorkloadQueue> fairOrdered = fairShareScheduler.orderByFairShare(snapshot);
        List<PlacementConstraints.NodeCandidate> mutablePool = new ArrayList<>(availableNodes != null ? availableNodes : List.of());
        List<PlacementDecision> results = new ArrayList<>();

        for (WorkloadQueue entry : fairOrdered) {
            // Skip if cancelled or already scheduled concurrently
            if (priorityQueueManager.remove(entry.workloadId())) {
                PlacementDecision decision = scheduleSingle(entry.constraints(), mutablePool);
                results.add(decision);
                if (decision.isPlaced()) {
                    deductAllocatedCapacity(mutablePool, entry.constraints(), decision);
                } else {
                    // Re-enqueue unschedulable workload if still valid
                    priorityQueueManager.enqueue(entry.withIncrementedAttempt());
                }
            }
        }
        return results;
    }

    private void deductAllocatedCapacity(
            List<PlacementConstraints.NodeCandidate> pool,
            PlacementConstraints constraints,
            PlacementDecision decision
    ) {
        for (PlacementDecision.NodeAllocation alloc : decision.allocations()) {
            for (int i = 0; i < pool.size(); i++) {
                PlacementConstraints.NodeCandidate n = pool.get(i);
                if (n.nodeId().equals(alloc.nodeId())) {
                    pool.set(i, new PlacementConstraints.NodeCandidate(
                            n.nodeId(),
                            n.clusterId(),
                            n.providerId(),
                            n.regionCode(),
                            n.rackId(),
                            n.gpuModel(),
                            n.interconnect(),
                            n.totalGpus(),
                            Math.max(0, n.availableGpus() - alloc.gpuCount()),
                            n.gpuMemoryMb(),
                            Math.max(0, n.availableCpuMillicores() - constraints.requiredCpuMillicores()),
                            Math.max(0L, n.availableMemoryMb() - constraints.requiredMemoryMb()),
                            n.hourlyPricePerGpu(),
                            n.healthScore(),
                            n.healthy(),
                            n.allocatable(),
                            n.runningAllocations()
                    ));
                    break;
                }
            }
        }
    }
}