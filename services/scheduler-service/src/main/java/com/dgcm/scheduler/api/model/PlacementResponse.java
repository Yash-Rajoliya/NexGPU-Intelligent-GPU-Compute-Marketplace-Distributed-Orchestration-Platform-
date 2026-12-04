package com.dgcm.scheduler.api.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PlacementResponse(
    UUID placementId,
    UUID workloadId,
    UUID tenantId,
    UUID clusterId,
    String gpuModel,
    int gpuCount,
    String status,
    String strategy,
    BigDecimal hourlyPrice,
    Instant createdAt,
    String reason
) {}