package com.dgcm.checkpoint;

import com.dgcm.checkpoint.checkpoint.CheckpointMetadataService;
import com.dgcm.checkpoint.recovery.RecoveryPlanner;
import com.dgcm.checkpoint.storage.ArtifactRepository;
import com.dgcm.checkpoint.storage.CheckpointRepository;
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
class RecoveryPlannerTest {

    @Autowired
    private CheckpointRepository checkpointRepository;

    @Autowired
    private ArtifactRepository artifactRepository;

    @Test
    void selectsLatestVerifiedCheckpointOverCorruptedOrOlderCheckpoints() {
        CheckpointMetadataService metadataService = new CheckpointMetadataService(checkpointRepository, artifactRepository);
        RecoveryPlanner planner = new RecoveryPlanner(metadataService);

        UUID workloadId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        UUID targetNode = UUID.randomUUID();

        CheckpointRepository.CheckpointRecord epoch1 = new CheckpointRepository.CheckpointRecord();
        epoch1.setWorkloadId(workloadId);
        epoch1.setTenantId(tenantId);
        epoch1.setEpoch(1);
        epoch1.setStepNumber(500L);
        epoch1.setStorageUri("s3://dgcm-test/e1.safetensors");
        epoch1.setChecksumSha256("a1b2c3d4e5f60718293a4b5c6d7e8f90");
        epoch1.setSizeBytes(1024L);
        epoch1.setStatus("VERIFIED");
        checkpointRepository.save(epoch1);

        CheckpointRepository.CheckpointRecord epoch2Corrupt = new CheckpointRepository.CheckpointRecord();
        epoch2Corrupt.setWorkloadId(workloadId);
        epoch2Corrupt.setTenantId(tenantId);
        epoch2Corrupt.setEpoch(2);
        epoch2Corrupt.setStepNumber(1000L);
        epoch2Corrupt.setStorageUri("s3://dgcm-test/e2.safetensors");
        epoch2Corrupt.setChecksumSha256("0000000000000000");
        epoch2Corrupt.setSizeBytes(1024L);
        epoch2Corrupt.setStatus("CORRUPTED");
        checkpointRepository.save(epoch2Corrupt);

        RecoveryPlanner.RecoveryPlan plan = planner.buildPlan(workloadId, tenantId, targetNode);

        assertEquals("CHECKPOINT_RESUME", plan.recoveryMode());
        assertEquals(epoch1.getId(), plan.checkpointId());
        assertEquals(1, plan.resumeEpoch());
        assertEquals(500L, plan.resumeStep());
    }
}