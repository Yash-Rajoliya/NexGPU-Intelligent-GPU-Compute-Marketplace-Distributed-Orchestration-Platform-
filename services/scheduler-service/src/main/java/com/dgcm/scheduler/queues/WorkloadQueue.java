package com.dgcm.scheduler.queues;

import com.dgcm.scheduler.placement.PlacementConstraints;

import java.time.Instant;
import java.util.UUID;

public record WorkloadQueue(
        UUID workloadId,
        UUID tenantId,
        PlacementConstraints constraints,
        int priorityScore,
        Instant enqueuedAt,
        int attemptCount
) {
    public WorkloadQueue withIncrementedAttempt() {
        return new WorkloadQueue(
                workloadId,
                tenantId,
                constraints,
                priorityScore,
                enqueuedAt,
                attemptCount + 1
        );
    }
}