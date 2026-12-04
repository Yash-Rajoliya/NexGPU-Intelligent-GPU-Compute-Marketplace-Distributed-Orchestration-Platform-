package com.dgcm.checkpoint.recovery;

import com.dgcm.checkpoint.storage.ObjectStorageClient;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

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
    private final Map<UUID, ReentrantLock> locks = new ConcurrentHashMap<>();

    public RecoveryExecutor(
            RecoveryPlanner recoveryPlanner,
            ObjectStorageClient objectStorageClient
    ) {
        this.recoveryPlanner = recoveryPlanner;
        this.objectStorageClient = objectStorageClient;
    }

    public RecoveryOutcome recoverWorkload(UUID workloadId, UUID tenantId, UUID targetNodeId) {
        Objects.requireNonNull(workloadId, "workloadId is required");
        ReentrantLock lock = locks.computeIfAbsent(workloadId, id -> new ReentrantLock());
        lock.lock();
        try {
            RecoveryPlanner.RecoveryPlan plan = recoveryPlanner.buildPlan(workloadId, tenantId, targetNodeId);

            RecoveryOutcome prior = completedRecoveries.get(workloadId);
            if (prior != null
                    && "RECOVERED".equalsIgnoreCase(prior.status())
                    && Objects.equals(prior.recoveryMode(), plan.recoveryMode())
                    && Objects.equals(prior.checkpointId(), plan.checkpointId())
                    && Objects.equals(prior.targetNodeId(), targetNodeId)) {
                return prior;
            }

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
                            "COLD_RESTART",
                            null,
                            0,
                            0L,
                            targetNodeId,
                            "FAILED",
                            "Checkpoint artifact failed integrity verification; falling back to safe cold restart",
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
        } finally {
            lock.unlock();
        }
    }

    public RecoveryOutcome getLastRecovery(UUID workloadId) {
        return completedRecoveries.get(workloadId);
    }
}