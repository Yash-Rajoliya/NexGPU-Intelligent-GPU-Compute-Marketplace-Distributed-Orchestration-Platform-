package com.dgcm.scheduler.domain;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.UUID;

public record ResourceRequest(
    @NotNull UUID workloadId,
    @NotNull UUID tenantId,
    @NotBlank String gpuModel,
    @Min(1) int gpuCount,
    @Min(1) int cpuMillicores,
    @Min(1) long memoryMiB,
    @Min(0) long ephemeralStorageMiB,
    boolean gang,
    Map<String, String> topologyConstraints
) {
    public ResourceRequest {
        topologyConstraints = topologyConstraints == null
            ? Map.of() : Map.copyOf(topologyConstraints);
    }
}