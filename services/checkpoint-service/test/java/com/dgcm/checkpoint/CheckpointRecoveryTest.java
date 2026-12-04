package com.dgcm.checkpoint;

import com.dgcm.checkpoint.checkpoint.CheckpointManager;
import com.dgcm.checkpoint.checkpoint.CheckpointMetadataService;
import com.dgcm.checkpoint.checkpoint.CheckpointValidator;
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
    void recoversWorkloadFromVerifiedCheckpointAndFallsBackToColdRestartWhenNoneExist() {
        ObjectStorageClient storageClient = new ObjectStorageClient("dgcm-test");
        CheckpointManager checkpointManager = new CheckpointManager(
                checkpointRepository,
                artifactRepository,
                storageClient,
                new CheckpointValidator(storageClient),
                null
        );
        CheckpointMetadataService metadataService = new CheckpointMetadataService(checkpointRepository, artifactRepository);
        RecoveryPlanner planner = new RecoveryPlanner(metadataService);
        RecoveryExecutor executor = new RecoveryExecutor(planner, storageClient);

        UUID workloadId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        UUID targetNode = UUID.randomUUID();

        // Cold restart when no checkpoint exists
        RecoveryExecutor.RecoveryOutcome coldOutcome = executor.recoverWorkload(workloadId, tenantId, targetNode);
        assertEquals("COLD_RESTART", coldOutcome.recoveryMode());
        assertEquals("RECOVERED", coldOutcome.status());
        assertEquals(0L, coldOutcome.resumeStep());

        // Create verified checkpoint and recover from it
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

        RecoveryExecutor.RecoveryOutcome warmOutcome = executor.recoverWorkload(workloadId, tenantId, targetNode);
        assertEquals("CHECKPOINT_RESUME", warmOutcome.recoveryMode());
        assertEquals("RECOVERED", warmOutcome.status());
        assertEquals(ckpt.getId(), warmOutcome.checkpointId());
        assertEquals(4, warmOutcome.resumeEpoch());
        assertEquals(2400L, warmOutcome.resumeStep());
    }
}