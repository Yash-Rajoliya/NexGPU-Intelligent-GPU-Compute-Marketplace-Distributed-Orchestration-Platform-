package com.dgcm.workload.mapper;

import com.dgcm.workload.api.model.WorkloadResponse;
import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadPriority;
import com.dgcm.workload.domain.WorkloadSpec;
import com.dgcm.workload.domain.WorkloadStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class WorkloadMapper {

    public Workload toEntity(UUID tenantId, WorkloadSpec spec) {
        Workload workload = new Workload();
        workload.setTenantId(tenantId);
        workload.setName(spec.name());
        workload.setContainerImage(spec.containerImage());
        workload.setStatus(WorkloadStatus.SUBMITTED);
        workload.setPriority(spec.priority() != null ? spec.priority() : WorkloadPriority.NORMAL);
        workload.setGpuCount(spec.gpuCount());
        workload.setGpuMemoryMb(spec.gpuMemoryMb());
        workload.setCpuMillicores(spec.cpuMillicores());
        workload.setMemoryMb(spec.memoryMb());
        workload.setStorageMb(spec.storageMb());
        workload.setDeadline(spec.deadline());
        workload.setMaxRuntimeMinutes(spec.maxRuntimeMinutes());
        workload.setPreemptible(spec.preemptible());
        workload.setCheckpointEnabled(spec.checkpointEnabled());
        return workload;
    }

    public WorkloadResponse toResponse(Workload workload) {
        return new WorkloadResponse(
                workload.getId(),
                workload.getTenantId(),
                workload.getName(),
                workload.getContainerImage(),
                workload.getStatus(),
                workload.getPriority(),
                workload.getPlacementId(),
                workload.getGpuCount(),
                workload.getGpuMemoryMb(),
                workload.getCpuMillicores(),
                workload.getMemoryMb(),
                workload.getStorageMb(),
                workload.getDeadline(),
                workload.getMaxRuntimeMinutes(),
                workload.isPreemptible(),
                workload.isCheckpointEnabled(),
                workload.getSubmittedAt(),
                workload.getStartedAt(),
                workload.getCompletedAt(),
                workload.getFailureReason()
        );
    }
}