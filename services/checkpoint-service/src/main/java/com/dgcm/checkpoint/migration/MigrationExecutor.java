package com.dgcm.checkpoint.migration;

import com.dgcm.checkpoint.checkpoint.CheckpointManager;
import com.dgcm.checkpoint.checkpoint.CheckpointMetadataService;
import com.dgcm.checkpoint.events.MigrationEventPublisher;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationRecord;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationState;
import com.dgcm.checkpoint.storage.CheckpointRepository.CheckpointRecord;
import com.dgcm.checkpoint.storage.ObjectStorageClient;
import org.springframework.stereotype.Component;

@Component
public class MigrationExecutor {

    private final CheckpointManager checkpointManager;
    private final CheckpointMetadataService metadataService;
    private final ObjectStorageClient objectStorageClient;
    private final MigrationStateMachine stateMachine;
    private final MigrationEventPublisher eventPublisher;

    public MigrationExecutor(
            CheckpointManager checkpointManager,
            CheckpointMetadataService metadataService,
            ObjectStorageClient objectStorageClient,
            MigrationStateMachine stateMachine,
            MigrationEventPublisher eventPublisher
    ) {
        this.checkpointManager = checkpointManager;
        this.metadataService = metadataService;
        this.objectStorageClient = objectStorageClient;
        this.stateMachine = stateMachine;
        this.eventPublisher = eventPublisher;
    }

    public MigrationRecord execute(MigrationRecord initial, MigrationPlanner.MigrationPlan plan) {
        return executeTransfer(initial, plan, initial.transferredBytes(), false);
    }

    public MigrationRecord executeTransfer(
            MigrationRecord initial,
            MigrationPlanner.MigrationPlan plan,
            long reportedTransferredBytes,
            boolean simulateInterruption
    ) {
        MigrationRecord current = initial;

        if (current.state() == MigrationState.COMPLETED) {
            return current;
        }

        try {
            CheckpointRecord checkpoint;
            if (current.checkpointId() != null) {
                checkpoint = metadataService.getCheckpoint(current.checkpointId());
            } else if (!plan.requiresFreshCheckpoint() && plan.existingCheckpointId() != null) {
                checkpoint = metadataService.getCheckpoint(plan.existingCheckpointId());
            } else {
                stateMachine.requireTransition(current.state(), MigrationState.CHECKPOINTING);
                current = current.withTransition(
                        MigrationState.CHECKPOINTING,
                        null,
                        current.transferredBytes(),
                        current.attemptCount(),
                        null
                );
                publish("migration.checkpointing", current);

                checkpoint = checkpointManager.createAndVerifyCheckpoint(
                        new CheckpointManager.CreateCheckpointCommand(
                                current.workloadId(),
                                current.tenantId(),
                                current.sourceNodeId(),
                                "mig-" + current.migrationId(),
                                1,
                                current.attemptCount(),
                                null,
                                null,
                                0L
                        )
                );
            }

            if (!"VERIFIED".equalsIgnoreCase(checkpoint.getStatus())) {
                stateMachine.requireTransition(current.state(), MigrationState.FAILED);
                current = current.withTransition(
                        MigrationState.FAILED,
                        checkpoint.getId(),
                        current.transferredBytes(),
                        current.attemptCount(),
                        "Checkpoint metadata invalid or corrupted with status=" + checkpoint.getStatus()
                );
                publish("migration.failed", current);
                return current;
            }

            long totalBytes = Math.max(current.totalBytes(), checkpoint.getSizeBytes());
            stateMachine.requireTransition(current.state(), MigrationState.TRANSFERRING);
            long resumedBytes = Math.max(current.transferredBytes(), Math.max(0L, reportedTransferredBytes));
            if (totalBytes > 0L) {
                resumedBytes = Math.min(totalBytes, resumedBytes);
            }
            current = new MigrationRecord(
                    current.migrationId(),
                    current.workloadId(),
                    current.tenantId(),
                    checkpoint.getId(),
                    current.sourceNodeId(),
                    current.targetNodeId(),
                    current.reason(),
                    MigrationState.TRANSFERRING,
                    totalBytes,
                    resumedBytes,
                    current.attemptCount(),
                    current.maxRetries(),
                    null,
                    current.createdAt(),
                    current.updatedAt(),
                    null
            );
            publish("migration.transferring", current);

            boolean artifactValid = objectStorageClient.verifyObjectIntegrity(
                    checkpoint.getStorageUri(),
                    checkpoint.getChecksumSha256(),
                    checkpoint.getSizeBytes()
            );
            if (!artifactValid) {
                stateMachine.requireTransition(current.state(), MigrationState.FAILED);
                current = current.withTransition(
                        MigrationState.FAILED,
                        checkpoint.getId(),
                        current.transferredBytes(),
                        current.attemptCount(),
                        "Checkpoint artifact failed integrity verification"
                );
                publish("migration.failed", current);
                return current;
            }

            if (simulateInterruption || (totalBytes > 0L && current.transferredBytes() < totalBytes)) {
                long partial = totalBytes > 0L && !simulateInterruption
                        ? Math.max(current.transferredBytes(), totalBytes / 2L)
                        : current.transferredBytes();
                stateMachine.requireTransition(current.state(), MigrationState.INTERRUPTED);
                current = current.withTransition(
                        MigrationState.INTERRUPTED,
                        checkpoint.getId(),
                        partial,
                        current.attemptCount(),
                        "Checkpoint transfer interrupted at " + partial + "/" + totalBytes + " bytes"
                );
                publish("migration.interrupted", current);
                return current;
            }

            stateMachine.requireTransition(current.state(), MigrationState.RESTORING);
            current = current.withTransition(
                    MigrationState.RESTORING,
                    checkpoint.getId(),
                    totalBytes,
                    current.attemptCount(),
                    null
            );
            publish("migration.restoring", current);

            stateMachine.requireTransition(current.state(), MigrationState.COMPLETED);
            current = current.withTransition(
                    MigrationState.COMPLETED,
                    checkpoint.getId(),
                    totalBytes,
                    current.attemptCount(),
                    null
            );
            publish("migration.completed", current);
            return current;
        } catch (Exception ex) {
            if (stateMachine.canTransition(current.state(), MigrationState.FAILED)) {
                current = current.withTransition(
                        MigrationState.FAILED,
                        current.checkpointId(),
                        current.transferredBytes(),
                        current.attemptCount(),
                        ex.getMessage()
                );
                publish("migration.failed", current);
            }
            return current;
        }
    }

    private void publish(String eventType, MigrationRecord record) {
        if (eventPublisher != null) {
            eventPublisher.publishMigrationState(eventType, record);
        }
    }
}