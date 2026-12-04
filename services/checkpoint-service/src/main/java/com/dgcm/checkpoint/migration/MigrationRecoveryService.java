package com.dgcm.checkpoint.migration;

import com.dgcm.checkpoint.checkpoint.CheckpointMetadataService;
import com.dgcm.checkpoint.checkpoint.CheckpointValidator;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationRecord;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationState;
import com.dgcm.checkpoint.storage.CheckpointRepository.CheckpointRecord;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class MigrationRecoveryService {

    private final CheckpointMetadataService metadataService;
    private final CheckpointValidator checkpointValidator;
    private final MigrationPlanner migrationPlanner;
    private final MigrationExecutor migrationExecutor;

    public MigrationRecoveryService(
            CheckpointMetadataService metadataService,
            CheckpointValidator checkpointValidator,
            MigrationPlanner migrationPlanner,
            MigrationExecutor migrationExecutor
    ) {
        this.metadataService = metadataService;
        this.checkpointValidator = checkpointValidator;
        this.migrationPlanner = migrationPlanner;
        this.migrationExecutor = migrationExecutor;
    }

    public MigrationRecord recoverOrRetry(
            MigrationRecord record,
            UUID fallbackTargetNodeId,
            long resumeOffsetBytes,
            boolean simulateInterruption
    ) {
        if (record == null) {
            throw new IllegalArgumentException("MigrationRecord is required");
        }

        // Idempotent replay: already completed migrations never re-execute
        if (record.state() == MigrationState.COMPLETED) {
            return record;
        }

        // Do not retry cancelled migrations or migrations that exceeded maxRetries
        if (record.state() == MigrationState.CANCELLED) {
            return record;
        }
        if (record.attemptCount() >= record.maxRetries()) {
            if (record.state() == MigrationState.FAILED) {
                return record;
            }
            return record.withTransition(
                    MigrationState.FAILED,
                    record.checkpointId(),
                    record.transferredBytes(),
                    record.attemptCount(),
                    "Retry budget exhausted (" + record.attemptCount() + "/" + record.maxRetries() + ")"
            );
        }

        UUID targetNode = fallbackTargetNodeId != null ? fallbackTargetNodeId : record.targetNodeId();
        CheckpointRecord latestVerified = metadataService.findLatestVerified(record.workloadId()).orElse(null);

        if (latestVerified != null) {
            CheckpointValidator.ValidationResult ckptValidation = checkpointValidator.validate(latestVerified);
            if (!ckptValidation.valid()) {
                latestVerified = null;
            }
        }

        MigrationPlanner.MigrationPlan plan = migrationPlanner.createPlan(
                record.workloadId(),
                record.tenantId(),
                record.sourceNodeId(),
                targetNode,
                latestVerified,
                "IDEMPOTENT_RECOVERY"
        );

        long preservedBytes = Math.max(record.transferredBytes(), Math.max(0L, resumeOffsetBytes));
        long totalBytes = Math.max(record.totalBytes(), plan.estimatedTransferBytes());
        if (totalBytes > 0L) {
            preservedBytes = Math.min(totalBytes, preservedBytes);
        }

        int nextAttempt = record.attemptCount() + 1;
        Instant now = Instant.now();

        MigrationRecord restarted = new MigrationRecord(
                record.migrationId(),
                record.workloadId(),
                record.tenantId(),
                plan.existingCheckpointId(),
                record.sourceNodeId(),
                targetNode,
                record.reason(),
                MigrationState.REQUESTED,
                totalBytes,
                preservedBytes,
                nextAttempt,
                record.maxRetries(),
                null,
                record.createdAt(),
                now,
                null
        );

        return migrationExecutor.executeTransfer(restarted, plan, preservedBytes, simulateInterruption);
    }

    public MigrationRecord retryFailedMigration(MigrationRecord failedRecord, UUID fallbackTargetNodeId) {
        return recoverOrRetry(failedRecord, fallbackTargetNodeId, 0L, false);
    }
}