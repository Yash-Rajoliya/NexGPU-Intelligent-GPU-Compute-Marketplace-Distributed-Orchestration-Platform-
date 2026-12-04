package com.dgcm.scheduler;

import com.dgcm.scheduler.scheduling.CheckpointRecoveryManager;
import com.dgcm.scheduler.state.CheckpointMigrationState.CheckpointMetadata;
import com.dgcm.scheduler.state.CheckpointMigrationState.MigrationPhase;
import com.dgcm.scheduler.state.SchedulerState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CheckpointRecoveryManagerTest {

    private CheckpointRecoveryManager recoveryManager;
    private SchedulerState schedulerState;

    @BeforeEach
    void setUp() {
        schedulerState = new SchedulerState();
        recoveryManager = new CheckpointRecoveryManager(schedulerState, null);
    }

    @Test
    void handlesInterruptedTransferAndResumesIdempotentlyWithoutDuplicateExecution() {
        UUID workloadId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        UUID sourceNode = UUID.randomUUID();
        UUID targetNode = UUID.randomUUID();
        String checksum = "a1b2c3d4e5f60718293a4b5c6d7e8f90";

        CheckpointMetadata partialMeta = new CheckpointMetadata(
                "s3://dgcm-checkpoints/ckpt-1.bin",
                checksum,
                1000L,
                400L,
                1
        );

        CheckpointRecoveryManager.RecoveryResult interrupted = recoveryManager.recoverCheckpoint(
                new CheckpointRecoveryManager.RecoveryRequest(
                        null, workloadId, tenantId, sourceNode, targetNode,
                        partialMeta, 400L, true, false
                )
        );
        assertFalse(interrupted.recovered());
        assertTrue(interrupted.retryable());
        assertEquals(MigrationPhase.INTERRUPTED.name(), interrupted.status());
        assertEquals(400L, interrupted.state().transferredBytes());

        CheckpointMetadata completeMeta = new CheckpointMetadata(
                "s3://dgcm-checkpoints/ckpt-1.bin",
                checksum,
                1000L,
                1000L,
                1
        );

        CheckpointRecoveryManager.RecoveryResult completed = recoveryManager.recoverCheckpoint(
                new CheckpointRecoveryManager.RecoveryRequest(
                        interrupted.state().migrationId(), workloadId, tenantId, sourceNode, targetNode,
                        completeMeta, 1000L, false, false
                )
        );
        assertTrue(completed.recovered());
        assertFalse(completed.idempotentHit());
        assertEquals(MigrationPhase.RECOVERED.name(), completed.status());
        assertEquals(1000L, completed.state().transferredBytes());

        // Duplicate recovery replay returns idempotent hit without incrementing attempts
        CheckpointRecoveryManager.RecoveryResult duplicateReplay = recoveryManager.recoverCheckpoint(
                new CheckpointRecoveryManager.RecoveryRequest(
                        completed.state().migrationId(), workloadId, tenantId, sourceNode, targetNode,
                        completeMeta, 1000L, false, false
                )
        );
        assertTrue(duplicateReplay.idempotentHit());
        assertTrue(duplicateReplay.recovered());
        assertEquals(completed.state().attemptCount(), duplicateReplay.state().attemptCount());
    }

    @Test
    void rejectsCorruptedCheckpointMetadataAndPreventsInvalidRecovery() {
        UUID workloadId = UUID.randomUUID();
        CheckpointMetadata corruptMeta = new CheckpointMetadata(
                "s3://dgcm-checkpoints/bad.bin",
                "INVALID_CHECKSUM!",
                1000L,
                250L,
                1
        );

        CheckpointRecoveryManager.RecoveryResult result = recoveryManager.recoverCheckpoint(
                new CheckpointRecoveryManager.RecoveryRequest(
                        null, workloadId, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                        corruptMeta, 250L, false, false
                )
        );

        assertFalse(result.recovered());
        assertFalse(result.retryable());
        assertEquals(MigrationPhase.FAILED_CORRUPT.name(), result.status());
        assertTrue(result.reason().contains("CORRUPT_CHECKSUM"));
    }

    @Test
    void marksExhaustedAfterExceedingRetryBudget() {
        UUID workloadId = UUID.randomUUID();
        CheckpointMetadata partialMeta = new CheckpointMetadata(
                "s3://dgcm-checkpoints/retry.bin",
                "0123456789abcdef0123456789abcdef",
                500L,
                100L,
                2
        );

        for (int i = 0; i < 3; i++) {
            recoveryManager.recoverCheckpoint(
                    new CheckpointRecoveryManager.RecoveryRequest(
                            null, workloadId, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                            partialMeta, 100L, true, false
                    )
            );
        }

        CheckpointRecoveryManager.RecoveryResult fourthAttempt = recoveryManager.recoverCheckpoint(
                new CheckpointRecoveryManager.RecoveryRequest(
                        null, workloadId, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                        partialMeta, 100L, true, false
                )
        );

        assertFalse(fourthAttempt.recovered());
        assertFalse(fourthAttempt.retryable());
        assertEquals(MigrationPhase.EXHAUSTED.name(), fourthAttempt.status());
    }
}