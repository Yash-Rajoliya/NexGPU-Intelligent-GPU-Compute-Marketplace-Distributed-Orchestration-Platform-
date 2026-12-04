package com.dgcm.checkpoint;

import com.dgcm.checkpoint.checkpoint.CheckpointManager;
import com.dgcm.checkpoint.checkpoint.CheckpointValidator;
import com.dgcm.checkpoint.storage.ArtifactRepository;
import com.dgcm.checkpoint.storage.CheckpointRepository;
import com.dgcm.checkpoint.storage.ObjectStorageClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.default_schema="
})
class CheckpointManagerTest {

    @Autowired
    private CheckpointRepository checkpointRepository;

    @Autowired
    private ArtifactRepository artifactRepository;

    @Test
    void createsVerifiesAndDeduplicatesCheckpointByIdempotencyKey() {
        ObjectStorageClient storageClient = new ObjectStorageClient("dgcm-test");
        CheckpointValidator validator = new CheckpointValidator(storageClient);
        CheckpointManager manager = new CheckpointManager(
                checkpointRepository,
                artifactRepository,
                storageClient,
                validator,
                null
        );

        UUID workloadId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        UUID nodeId = UUID.randomUUID();

        CheckpointManager.CreateCheckpointCommand cmd = new CheckpointManager.CreateCheckpointCommand(
                workloadId,
                tenantId,
                nodeId,
                "ckpt-epoch-3-step-1200",
                3,
                1200L,
                null,
                null,
                0L
        );

        CheckpointRepository.CheckpointRecord first = manager.createAndVerifyCheckpoint(cmd);
        CheckpointRepository.CheckpointRecord duplicate = manager.createAndVerifyCheckpoint(cmd);

        assertNotNull(first.getId());
        assertEquals("VERIFIED", first.getStatus());
        assertEquals(first.getId(), duplicate.getId());
        assertEquals(1, artifactRepository.findByCheckpointIdOrderByShardIndexAsc(first.getId()).size());
    }
}