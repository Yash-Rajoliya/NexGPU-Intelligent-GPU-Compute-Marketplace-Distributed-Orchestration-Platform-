package com.dgcm.capacity.api.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record GpuRequest(
        @NotNull UUID providerId,
        @NotNull UUID clusterId,
        @NotBlank @Size(max = 120) String nodeName,
        @Min(0) int deviceIndex,
        @NotBlank @Size(max = 120) String vendor,
        @NotBlank @Size(max = 120) String model,
        @Min(1) long memoryMiB,
        @Size(max = 80) String driverVersion,
        @Size(max = 80) String cudaVersion) {}