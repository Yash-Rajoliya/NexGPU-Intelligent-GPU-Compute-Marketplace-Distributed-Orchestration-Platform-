package com.dgcm.workload.domain;

import com.dgcm.workload.exception.InvalidWorkloadException;

public record ResourceRequirement(
        GpuRequirement gpu,
        int cpuMillicores,
        long memoryMb,
        long storageMb,
        long ephemeralStorageMb
) {
    public ResourceRequirement {
        gpu = gpu != null ? gpu : GpuRequirement.none();
    }

    public static ResourceRequirement of(
            int gpuCount,
            String gpuModel,
            long gpuMemoryMb,
            int cpuMillicores,
            long memoryMb,
            long storageMb
    ) {
        return new ResourceRequirement(
                GpuRequirement.of(gpuCount, gpuModel, gpuMemoryMb),
                cpuMillicores,
                memoryMb,
                storageMb,
                0L
        );
    }

    public void validate() {
        gpu.validate();
        if (cpuMillicores < 250 || cpuMillicores > 1_024_000) {
            throw new InvalidWorkloadException("cpuMillicores must be between 250 and 1024000");
        }
        if (memoryMb < 512L || memoryMb > 4_194_304L) {
            throw new InvalidWorkloadException("memoryMb must be between 512 and 4194304");
        }
        if (storageMb < 0L || storageMb > 16_777_216L) {
            throw new InvalidWorkloadException("storageMb must be between 0 and 16777216");
        }
        if (ephemeralStorageMb < 0L || ephemeralStorageMb > 4_194_304L) {
            throw new InvalidWorkloadException("ephemeralStorageMb must be between 0 and 4194304");
        }
    }
}