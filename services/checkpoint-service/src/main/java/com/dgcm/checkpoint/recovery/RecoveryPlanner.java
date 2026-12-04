package com.dgcm.checkpoint.recovery;

import com.dgcm.checkpoint.checkpoint.CheckpointMetadataService;
import com.dgcm.checkpoint.checkpoint.CheckpointValidator;
import com.dgcm.checkpoint.storage.CheckpointRepository.CheckpointRecord;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class RecoveryPlanner {

    public record RecoveryPlan(
            UUID workloadId,
            UUID tenantId,
            String recoveryMode,
            UUID checkpointId,
            String storageUri,
            String checksumSha256,
            int resumeEpoch,
            long resumeStep,
            UUID targetNodeId,
            String rationale
    ) {}

    private final CheckpointMetadataService metadataService;
    private final CheckpointValidator checkpointValidator;

    public RecoveryPlanner(CheckpointMetadataService metadataService) {
        this.metadataService = metadataService;
        this.checkpointValidator = null;
    }

    public RecoveryPlanner(
            CheckpointMetadataService metadataService,
            CheckpointValidator checkpointValidator
    ) {
        this.metadataService = metadataService;
        this.checkpointValidator = checkpointValidator;
    }

    public RecoveryPlan buildPlan(UUID workloadId, UUID tenantId, UUID targetNodeId) {
        List<CheckpointRecord> history = metadataService.listByWorkload(workloadId);
        CheckpointRecord latestValidVerified = history.stream()
                .filter(c -> "VERIFIED".equalsIgnoreCase(c.getStatus()))
                .filter(c -> checkpointValidator == null || checkpointValidator.validate(c).valid())
                .findFirst()
                .orElse(null);

        if (latestValidVerified != null) {
            return new RecoveryPlan(
                    workloadId,
                    tenantId,
                    "CHECKPOINT_RESUME",
                    latestValidVerified.getId(),
                    latestValidVerified.getStorageUri(),
                    latestValidVerified.getChecksumSha256(),
                    latestValidVerified.getEpoch(),
                    latestValidVerified.getStepNumber(),
                    targetNodeId,
                    "Resuming from latest verified checkpoint at epoch=" + latestValidVerified.getEpoch()
                            + ", step=" + latestValidVerified.getStepNumber()
            );
        }

        return new RecoveryPlan(
                workloadId,
                tenantId,
                "COLD_RESTART",
                null,
                null,
                null,
                0,
                0L,
                targetNodeId,
                "No valid verified checkpoint available; cold-restarting workload from step 0"
        );
    }
}