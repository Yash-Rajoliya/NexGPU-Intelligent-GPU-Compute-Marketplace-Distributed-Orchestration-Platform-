package com.dgcm.checkpoint.api.model;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record MigrationRequest(
    @NotNull UUID workloadId,
    @NotNull UUID checkpointId,
    @NotNull UUID sourceClusterId,
    @NotNull UUID targetClusterId,
    String reason
) {
    public MigrationRequest {
        if (sourceClusterId != null && sourceClusterId.equals(targetClusterId)) {
            throw new IllegalArgumentException("Source and target clusters must differ");
        }
    }
}