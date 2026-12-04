package com.dgcm.checkpoint.recovery;

import com.dgcm.checkpoint.checkpoint.CheckpointMetadataService;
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

    public RecoveryPlanner(CheckpointMetadataService metadataService) {
        this.metadataService = metadataService;
    }

    public RecoveryPlan buildPlan(UUID workloadId, UUID tenantId, UUID targetNodeId) {
        List<CheckpointRecord> history = metadataService.listByWorkload(workloadId);
        CheckpointRecord latestVerified = history.stream()
                .filter(c -> "VERIFIED".equalsIgnoreCase(c.getStatus()))
                .findFirst()
                .orElse(null);

        if (latestVerified != null) {
            return new RecoveryPlan(
                    workloadId,
                    tenantId,
                    "CHECKPOINT_RESUME",
                    latestVerified.getId(),
                    latestVerified.getStorageUri(),
                    latestVerified.getChecksumSha256(),
                    latestVerified.getEpoch(),
                    latestVerified.getStepNumber(),
                    targetNodeId,
                    "Resuming from latest verified checkpoint at epoch=" + latestVerified.getEpoch()
                            + ", step=" + latestVerified.getStepNumber()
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
                "No verified checkpoint available; cold-restarting workload from step 0"
        );
    }
}