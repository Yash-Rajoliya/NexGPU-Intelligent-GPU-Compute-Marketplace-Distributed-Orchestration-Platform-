package com.dgcm.scheduler.scheduling;

import com.dgcm.scheduler.queues.FairQueueManager;
import com.dgcm.scheduler.queues.WorkloadQueue;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class FairShareScheduler {

    private final FairQueueManager fairQueueManager;

    public FairShareScheduler(FairQueueManager fairQueueManager) {
        this.fairQueueManager = fairQueueManager;
    }

    public List<WorkloadQueue> orderByFairShare(List<WorkloadQueue> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            return List.of();
        }
        return candidates.stream()
                .sorted(Comparator
                        .comparingDouble((WorkloadQueue w) -> fairQueueManager.getWeightedShareRatio(w.tenantId()))
                        .thenComparing(Comparator.comparingInt(WorkloadQueue::priorityScore).reversed())
                        .thenComparing(WorkloadQueue::enqueuedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(WorkloadQueue::workloadId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    public double computeDominantShare(int tenantAllocatedGpus, int clusterTotalGpus) {
        if (clusterTotalGpus <= 0 || tenantAllocatedGpus <= 0) {
            return 0.0;
        }
        return Math.min(1.0, Math.max(0.0, (double) tenantAllocatedGpus / clusterTotalGpus));
    }
}