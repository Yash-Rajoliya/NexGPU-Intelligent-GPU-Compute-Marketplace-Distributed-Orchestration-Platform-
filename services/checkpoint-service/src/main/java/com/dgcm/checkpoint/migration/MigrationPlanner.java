package com.dgcm.checkpoint.migration;

import com.dgcm.checkpoint.storage.CheckpointRepository.CheckpointRecord;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MigrationPlanner {

    public record MigrationPlan(
            UUID workloadId,
            UUID tenantId,
            UUID sourceNodeId,
            UUID targetNodeId,
            UUID existingCheckpointId,
            boolean requiresFreshCheckpoint,
            long estimatedTransferBytes,
            long estimatedDowntimeMs,
            String strategy
    ) {}

    public MigrationPlan createPlan(
            UUID workloadId,
            UUID tenantId,
            UUID sourceNodeId,
            UUID targetNodeId,
            CheckpointRecord latestVerifiedCheckpoint,
            String triggerReason
    ) {
        boolean hasReusableCheckpoint = latestVerifiedCheckpoint != null
                && "VERIFIED".equalsIgnoreCase(latestVerifiedCheckpoint.getStatus());

        long transferBytes = hasReusableCheckpoint
                ? latestVerifiedCheckpoint.getSizeBytes()
                : 1024L * 1024L * 512L;

        // Estimate ~2.5 GB/s object-store bandwidth + 1500ms container & CUDA context restore overhead
        long transferMs = Math.max(200L, (transferBytes * 1000L) / (2500L * 1024L * 1024L));
        long downtimeMs = (hasReusableCheckpoint ? 1500L : 3000L) + transferMs;
        String strategy = hasReusableCheckpoint
                ? "WARM_CHECKPOINT_RESTORE"
                : "QUICKSAVE_AND_MIGRATE";

        return new MigrationPlan(
                workloadId,
                tenantId,
                sourceNodeId,
                targetNodeId,
                hasReusableCheckpoint ? latestVerifiedCheckpoint.getId() : null,
                !hasReusableCheckpoint,
                transferBytes,
                downtimeMs,
                strategy
        );
    }
}