package com.dgcm.checkpoint;

import com.dgcm.checkpoint.checkpoint.CheckpointManager;
import com.dgcm.checkpoint.checkpoint.CheckpointMetadataService;
import com.dgcm.checkpoint.checkpoint.CheckpointValidator;
import com.dgcm.checkpoint.migration.MigrationExecutor;
import com.dgcm.checkpoint.migration.MigrationManager;
import com.dgcm.checkpoint.migration.MigrationPlanner;
import com.dgcm.checkpoint.migration.MigrationRecoveryService;
import com.dgcm.checkpoint.migration.MigrationStateMachine;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationState;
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
class MigrationManagerTest {

    @Autowired
    private CheckpointRepository checkpointRepository;

    @Autowired
    private ArtifactRepository artifactRepository;

    @Test
    void executesEndToEndQuicksaveAndMigrationToTargetNode() {
        ObjectStorageClient storageClient = new ObjectStorageClient("dgcm-test");
        CheckpointManager checkpointManager = new CheckpointManager(
                checkpointRepository,
                artifactRepository,
                storageClient,
                new CheckpointValidator(storageClient),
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
        MigrationRecoveryService recoveryService = new MigrationRecoveryService(metadataService, planner, executor);
        MigrationManager migrationManager = new MigrationManager(metadataService, planner, executor, recoveryService);

        MigrationStateMachine.MigrationRecord record = migrationManager.startMigration(
                new MigrationManager.StartMigrationRequest(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        "SPOT_PREEMPTION"
                )
        );

        assertEquals(MigrationState.COMPLETED, record.state());
        assertNotNull(record.checkpointId());
        assertTrue(record.transferredBytes() > 0);
    }
}