package com.dgcm.checkpoint.api.model;

import java.time.Instant;
import java.util.UUID;

public record CheckpointResponse(
    UUID checkpointId,
    UUID workloadId,
    String status,
    String objectUri,
    String checksumSha256,
    long sizeBytes,
    Instant createdAt
) {}