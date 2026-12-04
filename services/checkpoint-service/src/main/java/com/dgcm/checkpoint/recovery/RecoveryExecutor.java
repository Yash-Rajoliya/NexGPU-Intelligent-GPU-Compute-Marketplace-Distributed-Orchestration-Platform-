package com.dgcm.checkpoint.recovery;

import com.dgcm.checkpoint.storage.ObjectStorageClient;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RecoveryExecutor {

    public record RecoveryOutcome(
            UUID recoveryId,
            UUID workloadId,
            UUID tenantId,
            String recoveryMode,
            UUID checkpointId,
            int resumeEpoch,
            long resumeStep,
            UUID targetNodeId,
            String status,
            String message,
            Instant completedAt
    ) {}

    private final RecoveryPlanner recoveryPlanner;
    private final ObjectStorageClient objectStorageClient;
    private final Map<UUID, RecoveryOutcome> completedRecoveries = new ConcurrentHashMap<>();

    public RecoveryExecutor(
            RecoveryPlanner recoveryPlanner,
            ObjectStorageClient objectStorageClient
    ) {
        this.recoveryPlanner = recoveryPlanner;
        this.objectStorageClient = objectStorageClient;
    }

    public RecoveryOutcome recoverWorkload(UUID workloadId, UUID tenantId, UUID targetNodeId) {
        RecoveryPlanner.RecoveryPlan plan = recoveryPlanner.buildPlan(workloadId, tenantId, targetNodeId);

        if ("CHECKPOINT_RESUME".equals(plan.recoveryMode())) {
            boolean intact = objectStorageClient.verifyObjectIntegrity(
                    plan.storageUri(),
                    plan.checksumSha256(),
                    0L
            );
            if (!intact) {
                RecoveryOutcome failed = new RecoveryOutcome(
                        UUID.randomUUID(),
                        workloadId,
                        tenantId,
                        plan.recoveryMode(),
                        plan.checkpointId(),
                        plan.resumeEpoch(),
                        plan.resumeStep(),
                        targetNodeId,
                        "FAILED",
                        "Checkpoint artifact failed integrity verification prior to restore",
                        Instant.now()
                );
                completedRecoveries.put(workloadId, failed);
                return failed;
            }
        }

        RecoveryOutcome outcome = new RecoveryOutcome(
                UUID.randomUUID(),
                workloadId,
                tenantId,
                plan.recoveryMode(),
                plan.checkpointId(),
                plan.resumeEpoch(),
                plan.resumeStep(),
                targetNodeId,
                "RECOVERED",
                plan.rationale(),
                Instant.now()
        );
        completedRecoveries.put(workloadId, outcome);
        return outcome;
    }

    public RecoveryOutcome getLastRecovery(UUID workloadId) {
        return completedRecoveries.get(workloadId);
    }
}