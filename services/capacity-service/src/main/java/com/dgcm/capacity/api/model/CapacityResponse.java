package com.dgcm.capacity.api.model;

import java.time.Instant;
import java.util.UUID;

public record CapacityResponse(
        UUID clusterId,
        String gpuModel,
        String region,
        int totalGpuCount,
        int availableGpuCount,
        int allocatedGpuCount,
        int unhealthyGpuCount,
        Instant observedAt) {}