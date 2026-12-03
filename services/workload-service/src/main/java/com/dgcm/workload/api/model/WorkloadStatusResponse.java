package com.dgcm.workload.api.model;

import java.time.Instant;
import java.util.UUID;

import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadStatus;

public record WorkloadStatusResponse(
    UUID workloadId,
    UUID tenantId,
    WorkloadStatus status,
    UUID placementId,
    Instant submittedAt,
    Instant startedAt,
    Instant completedAt,
    String failureReason
) {

    public static WorkloadStatusResponse from(
            Workload workload) {

        return new WorkloadStatusResponse(
            workload.getId(),
            workload.getTenantId(),
            workload.getStatus(),
            workload.getPlacementId(),
            workload.getSubmittedAt(),
            workload.getStartedAt(),
            workload.getCompletedAt(),
            workload.getFailureReason()
        );
    }
}