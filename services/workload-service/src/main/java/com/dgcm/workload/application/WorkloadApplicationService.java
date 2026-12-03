package com.dgcm.workload.application;

import com.dgcm.workload.api.events.WorkloadEventPublisher;
import com.dgcm.workload.api.model.WorkloadResponse;
import com.dgcm.workload.api.model.WorkloadStatusUpdateRequest;
import com.dgcm.workload.api.model.WorkloadSubmitRequest;
import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadPriority;
import com.dgcm.workload.domain.WorkloadSpec;
import com.dgcm.workload.domain.WorkloadStatus;
import com.dgcm.workload.exception.InvalidWorkloadException;
import com.dgcm.workload.exception.WorkloadNotFoundException;
import com.dgcm.workload.repository.WorkloadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WorkloadApplicationService {

    private final WorkloadRepository workloadRepository;
    private final WorkloadValidationService validationService;
    private final WorkloadEventPublisher eventPublisher;
    private final Map<String, UUID> idempotencyIndex = new ConcurrentHashMap<>();

    public WorkloadApplicationService(
            WorkloadRepository workloadRepository,
            WorkloadValidationService validationService,
            WorkloadEventPublisher eventPublisher
    ) {
        this.workloadRepository = workloadRepository;
        this.validationService = validationService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public WorkloadResponse submitWorkload(
            UUID tenantId,
            UUID userId,
            WorkloadSubmitRequest request,
            String idempotencyKey
    ) {
        Objects.requireNonNull(tenantId, "tenantId must not be null");
        if (request == null) {
            throw new InvalidWorkloadException("Workload submission request must not be null");
        }

        String normalizedKey = normalizeIdempotencyKey(idempotencyKey);
        if (normalizedKey != null) {
            UUID existingId = idempotencyIndex.get(tenantId + ":" + normalizedKey);
            if (existingId != null) {
                return workloadRepository.findByIdAndTenantId(existingId, tenantId)
                        .map(this::toResponse)
                        .orElseThrow(() -> new WorkloadNotFoundException("Idempotent workload not found: " + existingId));
            }
        }

        WorkloadSpec spec = WorkloadSpec.fromRequest(request);
        validationService.validateForSubmission(tenantId, spec);

        Workload workload = new Workload();
        workload.setTenantId(tenantId);
        workload.setName(spec.name());
        workload.setContainerImage(spec.containerImage());
        workload.setPriority(spec.priority() != null ? spec.priority() : WorkloadPriority.NORMAL);
        workload.setStatus(WorkloadStatus.SUBMITTED);
        workload.setGpuCount(spec.gpuCount());
        workload.setGpuMemoryMb(spec.gpuMemoryMb());
        workload.setCpuMillicores(spec.cpuMillicores());
        workload.setMemoryMb(spec.memoryMb());
        workload.setStorageMb(spec.storageMb());
        workload.setDeadline(spec.deadline());
        workload.setMaxRuntimeMinutes(spec.maxRuntimeMinutes());
        workload.setPreemptible(spec.preemptible());
        workload.setCheckpointEnabled(spec.checkpointEnabled());

        Workload saved = workloadRepository.save(workload);

        // Transition to VALIDATED / QUEUED once validation succeeds
        saved.setStatus(WorkloadStatus.QUEUED);
        saved = workloadRepository.save(saved);

        if (normalizedKey != null && saved.getId() != null) {
            idempotencyIndex.putIfAbsent(tenantId + ":" + normalizedKey, saved.getId());
        }

        if (eventPublisher != null) {
            eventPublisher.publishWorkloadSubmitted(saved, userId);
            eventPublisher.publishWorkloadValidated(saved);
        }

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public WorkloadResponse getWorkload(UUID workloadId, UUID tenantId) {
        Objects.requireNonNull(workloadId, "workloadId must not be null");
        Objects.requireNonNull(tenantId, "tenantId must not be null");

        Workload workload = workloadRepository.findByIdAndTenantId(workloadId, tenantId)
                .orElseThrow(() -> new WorkloadNotFoundException("Workload not found: " + workloadId));
        return toResponse(workload);
    }

    @Transactional
    public WorkloadResponse transitionStatus(
            UUID workloadId,
            UUID tenantId,
            WorkloadStatusUpdateRequest request,
            String idempotencyKey
    ) {
        Objects.requireNonNull(workloadId, "workloadId must not be null");
        Objects.requireNonNull(tenantId, "tenantId must not be null");
        if (request == null || request.targetStatus() == null) {
            throw new InvalidWorkloadException("Target status is required");
        }

        Workload workload = workloadRepository.findByIdAndTenantId(workloadId, tenantId)
                .orElseThrow(() -> new WorkloadNotFoundException("Workload not found: " + workloadId));

        WorkloadStatus current = workload.getStatus();
        WorkloadStatus target = request.targetStatus();

        if (current == target) {
            return toResponse(workload);
        }

        if (!current.canTransitionTo(target)) {
            throw new InvalidWorkloadException(
                    "Invalid workload state transition from " + current + " to " + target
            );
        }

        workload.setStatus(target);
        if (target == WorkloadStatus.RUNNING && workload.getStartedAt() == null) {
            workload.setStartedAt(Instant.now());
        }
        if (target.isTerminal() && workload.getCompletedAt() == null) {
            workload.setCompletedAt(Instant.now());
        }
        if (request.reason() != null && !request.reason().isBlank()) {
            workload.setFailureReason(request.reason().trim());
        }

        Workload saved = workloadRepository.save(workload);
        if (eventPublisher != null) {
            eventPublisher.publishWorkloadStatusChanged(saved, current, target, request.reason());
        }
        return toResponse(saved);
    }

    private String normalizeIdempotencyKey(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        String trimmed = key.trim();
        if (trimmed.length() > 128) {
            throw new InvalidWorkloadException("Idempotency-Key must not exceed 128 characters");
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    private WorkloadResponse toResponse(Workload workload) {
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