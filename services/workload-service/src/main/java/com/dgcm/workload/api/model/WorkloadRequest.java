package com.dgcm.workload.api.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import com.dgcm.workload.domain.WorkloadPriority;

public record WorkloadRequest(

    @NotBlank
    @Size(max = 128)
    String name,

    @NotBlank
    @Size(max = 512)
    String containerImage,

    List<@Size(max = 512) String> command,

    List<@Size(max = 4096) String> args,

    @Valid
    @NotNull
    ResourceRequest resources,

    @NotNull
    WorkloadPriority priority,

    Instant deadline,

    @Positive
    Integer maxRuntimeMinutes,

    Boolean preemptible,

    Boolean checkpointEnabled,

    Map<
        @Size(max = 128) String,
        @Size(max = 4096) String
    > environment,

    Map<
        @Size(max = 128) String,
        @Size(max = 512) String
    > labels,

    @Size(max = 64)
    List<@NotBlank String> preferredRegions,

    @Size(max = 64)
    List<@NotBlank String> requiredGpuModels
) {

    public record ResourceRequest(

        @PositiveOrZero
        int gpuCount,

        @PositiveOrZero
        long gpuMemoryMb,

        @PositiveOrZero
        int cpuMillicores,

        @PositiveOrZero
        long memoryMb,

        @PositiveOrZero
        long storageMb
    ) {}
}