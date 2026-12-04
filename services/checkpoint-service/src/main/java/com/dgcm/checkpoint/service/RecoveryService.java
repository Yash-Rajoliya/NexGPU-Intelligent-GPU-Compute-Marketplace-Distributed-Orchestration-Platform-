package com.dgcm.checkpoint.service;

import com.dgcm.checkpoint.client.WorkloadClient;
import com.dgcm.checkpoint.domain.Checkpoint;
import com.dgcm.checkpoint.domain.CheckpointStatus;
import com.dgcm.checkpoint.repository.CheckpointRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RecoveryService {

    private final CheckpointRepository checkpoints;
    private final CheckpointService checkpointService;
    private final WorkloadClient workloadClient;
    private final CheckpointEventPublisher events;

    public RecoveryService(
            CheckpointRepository checkpoints,
            CheckpointService checkpointService,
            WorkloadClient workloadClient,
            CheckpointEventPublisher events) {
        this.checkpoints = checkpoints;
        this.checkpointService = checkpointService;
        this.workloadClient = workloadClient;
        this.events = events;
    }

    @Transactional
    public RecoveryResult recover(UUID tenantId, UUID checkpointId) {
        Checkpoint checkpoint = checkpoints.findByIdAndTenantId(
                        checkpointId, tenantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Checkpoint not found"));

        if (checkpoint.getStatus() != CheckpointStatus.AVAILABLE) {
            throw new IllegalStateException(
                    "Only available checkpoints can be recovered");
        }

        byte[] payload = checkpointService.download(tenantId, checkpointId);
        events.publishRecoveryStarted(checkpoint);

        String recoveryOperationId = workloadClient.restore(
                tenantId, checkpoint.getWorkloadId(), payload);

        return new RecoveryResult(
                checkpointId, checkpoint.getWorkloadId(),
                recoveryOperationId, "REQUESTED");
    }

    public record RecoveryResult(
            UUID checkpointId,
            UUID workloadId,
            String recoveryOperationId,
            String status) {
    }
}