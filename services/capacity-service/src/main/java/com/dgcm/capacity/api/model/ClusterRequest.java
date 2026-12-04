package com.dgcm.capacity.api.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Map;
import java.util.UUID;

public record ClusterRequest(
        @NotNull UUID providerId,
        @NotBlank @Size(max = 120) String clusterKey,
        @NotBlank @Size(max = 120) String region,
        @Size(max = 120) String availabilityZone,
        @Min(0) int totalCpuMilliCores,
        @Min(0) long totalMemoryMiB,
        @NotNull Map<String, String> labels) {}