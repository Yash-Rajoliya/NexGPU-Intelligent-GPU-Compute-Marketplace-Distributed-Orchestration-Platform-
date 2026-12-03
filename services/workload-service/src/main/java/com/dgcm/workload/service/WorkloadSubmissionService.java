package com.dgcm.workload.service;

import java.util.UUID;

import com.dgcm.workload.api.model.WorkloadRequest;
import com.dgcm.workload.api.model.WorkloadResponse;
import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadResource;
import com.dgcm.workload.domain.WorkloadStatus;
import com.dgcm.workload.repository.WorkloadRepository;
import com.dgcm.workload.repository.WorkloadResourceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkloadSubmissionService {

    private final WorkloadRepository workloadRepository;
    private final WorkloadResourceRepository resourceRepository;
    private final WorkloadEventPublisher eventPublisher;
    private final WorkloadStateMachine stateMachine;

    public WorkloadSubmissionService(
            WorkloadRepository workloadRepository,
            WorkloadResourceRepository resourceRepository,
            WorkloadEventPublisher eventPublisher,
            WorkloadStateMachine stateMachine) {
        this.workloadRepository = workloadRepository;
        this.resourceRepository = resourceRepository;
        this.eventPublisher = eventPublisher;
        this.stateMachine = stateMachine;
    }

    @Transactional
    public WorkloadResponse submit(
            UUID tenantId,
            UUID userId,
            WorkloadRequest request) {

        validateRequest(request);

        Workload workload = new Workload();

        workload.setTenantId(tenantId);
        workload.setName(request.name());
        workload.setContainerImage(
            request.containerImage());
        workload.setPriority(request.priority());
        workload.setDeadline(request.deadline());
        workload.setMaxRuntimeMinutes(
            request.maxRuntimeMinutes());
        workload.setPreemptible(
            request.preemptible() == null ||
            request.preemptible());
        workload.setCheckpointEnabled(
            request.checkpointEnabled() != null &&
            request.checkpointEnabled());

        workload.setGpuCount(
            request.resources().gpuCount());
        workload.setGpuMemoryMb(
            request.resources().gpuMemoryMb());
        workload.setCpuMillicores(
            request.resources().cpuMillicores());
        workload.setMemoryMb(
            request.resources().memoryMb());
        workload.setStorageMb(
            request.resources().storageMb());

        workload.setStatus(WorkloadStatus.SUBMITTED);

        Workload saved =
            workloadRepository.save(workload);

        WorkloadResource resource =
            new WorkloadResource();

        resource.setWorkloadId(saved.getId());
        resource.setGpuCount(
            request.resources().gpuCount());
        resource.setGpuMemoryMb(
            request.resources().gpuMemoryMb());
        resource.setCpuMillicores(
            request.resources().cpuMillicores());
        resource.setMemoryMb(
            request.resources().memoryMb());
        resource.setStorageMb(
            request.resources().storageMb());

        resourceRepository.save(resource);

        eventPublisher.publishSubmitted(
            saved,
            userId,
            request.preferredRegions(),
            request.requiredGpuModels());

        stateMachine.transition(
            saved,
            WorkloadStatus.QUEUED);

        workloadRepository.save(saved);

        return WorkloadResponse.from(saved);
    }

    private void validateRequest(
            WorkloadRequest request) {

        if (request.resources().gpuCount() == 0 &&
            request.resources().gpuMemoryMb() > 0) {
            throw new IllegalArgumentException(
                "GPU memory cannot be requested without GPUs");
        }

        if (request.deadline() != null &&
            request.deadline().isBefore(
                java.time.Instant.now())) {
            throw new IllegalArgumentException(
                "Deadline must be in the future");
        }
    }
}