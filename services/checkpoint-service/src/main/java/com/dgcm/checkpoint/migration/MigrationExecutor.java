package com.dgcm.checkpoint.migration;

import com.dgcm.checkpoint.checkpoint.CheckpointManager;
import com.dgcm.checkpoint.checkpoint.CheckpointMetadataService;
import com.dgcm.checkpoint.events.MigrationEventPublisher;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationRecord;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationState;
import com.dgcm.checkpoint.storage.CheckpointRepository.CheckpointRecord;
import com.dgcm.checkpoint.storage.ObjectStorageClient;
import org.springframework.stereotype.Component;

import java.util.UUID;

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
        MigrationRecord current = initial;

        try {
            CheckpointRecord checkpoint;
            if (plan.requiresFreshCheckpoint() || plan.existingCheckpointId() == null) {
                stateMachine.requireTransition(current.state(), MigrationState.CHECKPOINTING);
                current = current.withTransition(MigrationState.CHECKPOINTING, null, 0L, current.attemptCount(), null);
                publish("migration.checkpointing", current);

                checkpoint = checkpointManager.createAndVerifyCheckpoint(
                        new CheckpointManager.CreateCheckpointCommand(
                                current.workloadId(),
                                current.tenantId(),
                                current.sourceNodeId(),
                                "mig-" + current.migrationId(),
                                1,
                                System.currentTimeMillis(),
                                null,
                                null,
                                0L
                        )
                );
            } else {
                checkpoint = metadataService.getCheckpoint(plan.existingCheckpointId());
            }

            if (!"VERIFIED".equalsIgnoreCase(checkpoint.getStatus())) {
                stateMachine.requireTransition(current.state(), MigrationState.FAILED);
                current = current.withTransition(
                        MigrationState.FAILED,
                        checkpoint.getId(),
                        current.transferredBytes(),
                        current.attemptCount(),
                        "Checkpoint verification failed with status=" + checkpoint.getStatus()
                );
                publish("migration.failed", current);
                return current;
            }

            // Transition to TRANSFERRING and verify artifact availability for target node
            stateMachine.requireTransition(current.state(), MigrationState.TRANSFERRING);
            long totalBytes = Math.max(current.totalBytes(), checkpoint.getSizeBytes());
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
                    0L,
                    current.attemptCount(),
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
                        "Checkpoint object integrity check failed during transfer"
                );
                publish("migration.failed", current);
                return current;
            }

            // Transition to RESTORING on target node
            stateMachine.requireTransition(current.state(), MigrationState.RESTORING);
            current = current.withTransition(
                    MigrationState.RESTORING,
                    checkpoint.getId(),
                    totalBytes,
                    current.attemptCount(),
                    null
            );
            publish("migration.restoring", current);

            // Transition to COMPLETED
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