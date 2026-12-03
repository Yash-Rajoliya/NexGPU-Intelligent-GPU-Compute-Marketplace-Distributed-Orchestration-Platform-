package com.dgcm.workload.api.model;

import java.time.Instant;
import java.util.UUID;

import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadPriority;
import com.dgcm.workload.domain.WorkloadStatus;

public record WorkloadResponse(
    UUID id,
    UUID tenantId,
    String name,
    String containerImage,
    WorkloadStatus status,
    WorkloadPriority priority,
    UUID placementId,
    Instant submittedAt,
    Instant startedAt,
    Instant completedAt,
    Instant deadline,
    int gpuCount,
    long gpuMemoryMb,
    int cpuMillicores,
    long memoryMb,
    long storageMb
) {

    public static WorkloadResponse from(
            Workload workload) {

        return new WorkloadResponse(
            workload.getId(),
            workload.getTenantId(),
            workload.getName(),
            workload.getContainerImage(),
            workload.getStatus(),
            workload.getPriority(),
            workload.getPlacementId(),
            workload.getSubmittedAt(),
            workload.getStartedAt(),
            workload.getCompletedAt(),
            workload.getDeadline(),
            workload.getGpuCount(),
            workload.getGpuMemoryMb(),
            workload.getCpuMillicores(),
            workload.getMemoryMb(),
            workload.getStorageMb()
        );
    }
}