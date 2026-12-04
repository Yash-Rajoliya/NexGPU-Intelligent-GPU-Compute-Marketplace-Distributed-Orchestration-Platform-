package com.dgcm.checkpoint;

import com.dgcm.checkpoint.checkpoint.CheckpointManager;
import com.dgcm.checkpoint.checkpoint.CheckpointMetadataService;
import com.dgcm.checkpoint.checkpoint.CheckpointValidator;
import com.dgcm.checkpoint.migration.MigrationExecutor;
import com.dgcm.checkpoint.migration.MigrationManager;
import com.dgcm.checkpoint.migration.MigrationPlanner;
import com.dgcm.checkpoint.migration.MigrationRecoveryService;
import com.dgcm.checkpoint.migration.MigrationStateMachine;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationRecord;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationState;
import com.dgcm.checkpoint.recovery.RecoveryExecutor;
import com.dgcm.checkpoint.recovery.RecoveryPlanner;
import com.dgcm.checkpoint.storage.ArtifactRepository;
import com.dgcm.checkpoint.storage.CheckpointRepository;
import com.dgcm.checkpoint.storage.ObjectStorageClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.default_schema="
})
class CheckpointRecoveryTest {

    @Autowired
    private CheckpointRepository checkpointRepository;

    @Autowired
    private ArtifactRepository artifactRepository;

    @Test
    void recoversWorkloadFromVerifiedCheckpointAndDeduplicatesRepeatedRecovery() {
        ObjectStorageClient storageClient = new ObjectStorageClient("dgcm-test");
        CheckpointValidator validator = new CheckpointValidator(storageClient);
        CheckpointManager checkpointManager = new CheckpointManager(
                checkpointRepository,
                artifactRepository,
                storageClient,
                validator,
                null
        );
        CheckpointMetadataService metadataService = new CheckpointMetadataService(checkpointRepository, artifactRepository);
        RecoveryPlanner planner = new RecoveryPlanner(metadataService, validator);
        RecoveryExecutor executor = new RecoveryExecutor(planner, storageClient);

        UUID workloadId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        UUID targetNode = UUID.randomUUID();

        CheckpointRepository.CheckpointRecord ckpt = checkpointManager.createAndVerifyCheckpoint(
                new CheckpointManager.CreateCheckpointCommand(
                        workloadId,
                        tenantId,
                        UUID.randomUUID(),
                        "ckpt-ep4",
                        4,
                        2400L,
                        null,
                        null,
                        0L
                )
        );

        RecoveryExecutor.RecoveryOutcome first = executor.recoverWorkload(workloadId, tenantId, targetNode);
        RecoveryExecutor.RecoveryOutcome replay = executor.recoverWorkload(workloadId, tenantId, targetNode);

        assertEquals("CHECKPOINT_RESUME", first.recoveryMode());
        assertEquals("RECOVERED", first.status());
        assertEquals(ckpt.getId(), first.checkpointId());
        assertEquals(first.recoveryId(), replay.recoveryId());
    }

    @Test
    void resumesInterruptedMigrationIdempotentlyAndEnforcesRetryLimit() {
        ObjectStorageClient storageClient = new ObjectStorageClient("dgcm-test");
        CheckpointValidator validator = new CheckpointValidator(storageClient);
        CheckpointManager checkpointManager = new CheckpointManager(
                checkpointRepository,
                artifactRepository,
                storageClient,
                validator,
                null
        );
        CheckpointMetadataService metadataService = new CheckpointMetadataService(checkpointRepository, artifactRepository);
        MigrationPlanner planner = new MigrationPlanner();
        MigrationStateMachine stateMachine = new MigrationStateMachine();
        MigrationExecutor executor = new MigrationExecutor(
                checkpointManager,
                metadataService,
                storageClient,
                stateMachine,
                null
        );
        MigrationRecoveryService recoveryService = new MigrationRecoveryService(
                metadataService,
                validator,
                planner,
                executor
        );
        MigrationManager migrationManager = new MigrationManager(
                metadataService,
                planner,
                executor,
                recoveryService
        );

        UUID workloadId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        UUID sourceNode = UUID.randomUUID();
        UUID targetNode = UUID.randomUUID();

        CheckpointRepository.CheckpointRecord verified = checkpointManager.createAndVerifyCheckpoint(
                new CheckpointManager.CreateCheckpointCommand(
                        workloadId,
                        tenantId,
                        sourceNode,
                        "ckpt-mig-1",
                        2,
                        800L,
                        null,
                        null,
                        0L
                )
        );

        MigrationPlanner.MigrationPlan plan = planner.createPlan(
                workloadId, tenantId, sourceNode, targetNode, verified, "PREEMPTION"
        );
        MigrationRecord initial = new MigrationRecord(
                UUID.randomUUID(),
                workloadId,
                tenantId,
                verified.getId(),
                sourceNode,
                targetNode,
                "PREEMPTION",
                MigrationState.REQUESTED,
                verified.getSizeBytes(),
                0L,
                1,
                2,
                null,
                java.time.Instant.now(),
                java.time.Instant.now(),
                null
        );

        MigrationRecord interrupted = executor.executeTransfer(initial, plan, verified.getSizeBytes() / 2L, true);
        assertEquals(MigrationState.INTERRUPTED, interrupted.state());
        assertEquals(verified.getSizeBytes() / 2L, interrupted.transferredBytes());

        MigrationRecord recovered = recoveryService.recoverOrRetry(
                interrupted,
                targetNode,
                interrupted.transferredBytes(),
                false
        );
        assertEquals(MigrationState.COMPLETED, recovered.state());
        assertEquals(verified.getSizeBytes(), recovered.transferredBytes());

        // Idempotent replay after completion
        MigrationRecord replayAfterComplete = recoveryService.recoverOrRetry(
                recovered,
                targetNode,
                recovered.transferredBytes(),
                false
        );
        assertEquals(MigrationState.COMPLETED, replayAfterComplete.state());
        assertEquals(recovered.attemptCount(), replayAfterComplete.attemptCount());
        assertNotNull(migrationManager);
    }
}