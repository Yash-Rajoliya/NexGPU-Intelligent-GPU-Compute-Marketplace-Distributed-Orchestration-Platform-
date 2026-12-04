package com.dgcm.scheduler.api.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record PlacementRequest(
    @NotNull UUID workloadId,
    @NotNull UUID tenantId,
    @NotBlank String gpuModel,
    @Min(1) int gpuCount,
    @NotNull BigDecimal maxHourlyPrice,
    String region,
    String strategy,
    Boolean checkpointable,
    String reservationId,
    Instant deadline,
    Map<String, String> requiredTopology,
    @Valid List<Candidate> candidates
) {
    public PlacementRequest {
        if (maxHourlyPrice != null && maxHourlyPrice.signum() < 0) {
            throw new IllegalArgumentException("maxHourlyPrice cannot be negative");
        }
        candidates = candidates == null ? List.of() : List.copyOf(candidates);
        requiredTopology = requiredTopology == null ? Map.of() : Map.copyOf(requiredTopology);
    }

    public record Candidate(
        @NotNull UUID clusterId,
        @NotBlank String gpuModel,
        @Min(0) int availableGpuCount,
        @NotNull BigDecimal hourlyPrice,
        String region,
        boolean spot,
        Map<String, String> topologyLabels,
        String reservationId,
        Instant reservationExpiresAt
    ) {
        public Candidate {
            topologyLabels = topologyLabels == null ? Map.of() : Map.copyOf(topologyLabels);
            if (hourlyPrice != null && hourlyPrice.signum() < 0) {
                throw new IllegalArgumentException("hourlyPrice cannot be negative");
            }
        }
    }
}