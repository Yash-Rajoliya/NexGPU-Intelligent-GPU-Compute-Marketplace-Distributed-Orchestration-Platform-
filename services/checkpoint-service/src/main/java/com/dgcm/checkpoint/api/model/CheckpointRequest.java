package com.dgcm.checkpoint.api.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CheckpointRequest(
    @NotNull UUID workloadId,
    String fileName,
    @NotBlank String contentType,
    @NotNull byte[] payload,
    String format,
    String requestedBy
) {
    public CheckpointRequest {
        if (payload != null && payload.length > 0 && payload.length > 512 * 1024 * 1024) {
            throw new IllegalArgumentException("Checkpoint exceeds the 512 MiB API limit");
        }
    }
}