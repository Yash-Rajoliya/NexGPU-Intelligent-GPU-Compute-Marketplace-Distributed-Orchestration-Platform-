package com.dgcm.workload.application;

import com.dgcm.workload.api.events.WorkloadEventPublisher;
import com.dgcm.workload.api.model.WorkloadResponse;
import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadStatus;
import com.dgcm.workload.exception.InvalidWorkloadException;
import com.dgcm.workload.exception.WorkloadNotFoundException;
import com.dgcm.workload.repository.WorkloadRepository;
import jakarta.persistence.OptimisticLockException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Service
public class WorkloadCancellationService {

    private final WorkloadRepository workloadRepository;
    private final WorkloadEventPublisher eventPublisher;

    public WorkloadCancellationService(
            WorkloadRepository workloadRepository,
            WorkloadEventPublisher eventPublisher
    ) {
        this.workloadRepository = workloadRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public WorkloadResponse cancelWorkload(
            UUID workloadId,
            UUID tenantId,
            String cancelledBy,
            String reason,
            String idempotencyKey
    ) {
        Objects.requireNonNull(workloadId, "workloadId must not be null");
        Objects.requireNonNull(tenantId, "tenantId must not be null");

        try {
            Workload workload = workloadRepository.findByIdAndTenantId(workloadId, tenantId)
                    .orElseThrow(() -> new WorkloadNotFoundException("Workload not found: " + workloadId));

            WorkloadStatus current = workload.getStatus();

            // Idempotent return if already cancelled
            if (current == WorkloadStatus.CANCELLED) {
                return toResponse(workload);
            }

            // Guard against races with already-terminal states
            if (current == WorkloadStatus.COMPLETED || current == WorkloadStatus.FAILED) {
                throw new InvalidWorkloadException(
                        "Cannot cancel workload " + workloadId + " in terminal status " + current
                );
            }

            if (!current.canTransitionTo(WorkloadStatus.CANCELLED)) {
                throw new InvalidWorkloadException(
                        "Transition from " + current + " to CANCELLED is not allowed"
                );
            }

            String resolvedReason = (reason != null && !reason.isBlank())
                    ? reason.trim()
                    : "Workload cancelled";
            String actor = (cancelledBy != null && !cancelledBy.isBlank())
                    ? cancelledBy.trim()
                    : "system";

            workload.setStatus(WorkloadStatus.CANCELLED);
            workload.setFailureReason(resolvedReason + " (by " + actor + ")");
            if (workload.getCompletedAt() == null) {
                workload.setCompletedAt(Instant.now());
            }

            Workload saved = workloadRepository.save(workload);
            if (eventPublisher != null) {
                eventPublisher.publishWorkloadCancelled(saved, actor, resolvedReason, idempotencyKey);
            }
            return toResponse(saved);
        } catch (ObjectOptimisticLockingFailureException | OptimisticLockException ex) {
            throw new InvalidWorkloadException(
                    "Concurrent state modification while cancelling workload " + workloadId + "; retry request",
                    ex
            );
        }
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