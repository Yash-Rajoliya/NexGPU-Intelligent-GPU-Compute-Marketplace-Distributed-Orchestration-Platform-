package com.dgcm.checkpoint.migration;

import com.dgcm.checkpoint.checkpoint.CheckpointMetadataService;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationRecord;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationState;
import com.dgcm.checkpoint.storage.CheckpointRepository.CheckpointRecord;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class MigrationRecoveryService {

    private static final int MAX_ATTEMPTS = 3;

    private final CheckpointMetadataService metadataService;
    private final MigrationPlanner migrationPlanner;
    private final MigrationExecutor migrationExecutor;

    public MigrationRecoveryService(
            CheckpointMetadataService metadataService,
            MigrationPlanner migrationPlanner,
            MigrationExecutor migrationExecutor
    ) {
        this.metadataService = metadataService;
        this.migrationPlanner = migrationPlanner;
        this.migrationExecutor = migrationExecutor;
    }

    public MigrationRecord retryFailedMigration(MigrationRecord failedRecord, UUID fallbackTargetNodeId) {
        if (failedRecord == null) {
            throw new IllegalArgumentException("MigrationRecord is required");
        }
        if (failedRecord.state() == MigrationState.COMPLETED) {
            return failedRecord;
        }
        if (failedRecord.attemptCount() >= MAX_ATTEMPTS) {
            return failedRecord;
        }

        UUID targetNode = fallbackTargetNodeId != null ? fallbackTargetNodeId : failedRecord.targetNodeId();
        CheckpointRecord latestVerified = metadataService.findLatestVerified(failedRecord.workloadId()).orElse(null);
        MigrationPlanner.MigrationPlan plan = migrationPlanner.createPlan(
                failedRecord.workloadId(),
                failedRecord.tenantId(),
                failedRecord.sourceNodeId(),
                targetNode,
                latestVerified,
                "RECOVERY_RETRY"
        );

        Instant now = Instant.now();
        MigrationRecord restarted = new MigrationRecord(
                failedRecord.migrationId(),
                failedRecord.workloadId(),
                failedRecord.tenantId(),
                plan.existingCheckpointId(),
                failedRecord.sourceNodeId(),
                targetNode,
                "RECOVERY_RETRY",
                MigrationState.REQUESTED,
                plan.estimatedTransferBytes(),
                0L,
                failedRecord.attemptCount() + 1,
                null,
                failedRecord.createdAt(),
                now,
                null
        );

        return migrationExecutor.execute(restarted, plan);
    }
}