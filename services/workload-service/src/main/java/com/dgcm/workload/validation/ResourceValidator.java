package com.dgcm.workload.validation;

import com.dgcm.workload.domain.WorkloadSpec;
import com.dgcm.workload.exception.InvalidWorkloadException;
import org.springframework.stereotype.Component;

@Component
public class ResourceValidator {

    private static final int MAX_GPUS_PER_WORKLOAD = 128;
    private static final long MAX_GPU_MEMORY_MB = 819_200L; // 800 GiB per GPU
    private static final int MIN_CPU_MILLICORES = 250;
    private static final int MAX_CPU_MILLICORES = 1_024_000;
    private static final long MIN_MEMORY_MB = 512L;
    private static final long MAX_MEMORY_MB = 4_194_304L; // 4 TiB
    private static final long MAX_STORAGE_MB = 16_777_216L; // 16 TiB

    public void validate(WorkloadSpec spec) {
        if (spec == null) {
            throw new InvalidWorkloadException("WorkloadSpec is required");
        }
        if (spec.gpuCount() < 0 || spec.gpuCount() > MAX_GPUS_PER_WORKLOAD) {
            throw new InvalidWorkloadException(
                    "gpuCount must be between 0 and " + MAX_GPUS_PER_WORKLOAD
            );
        }
        if (spec.gpuCount() > 0 && spec.gpuMemoryMb() <= 0) {
            throw new InvalidWorkloadException("gpuMemoryMb must be greater than 0 when gpuCount > 0");
        }
        if (spec.gpuMemoryMb() < 0 || spec.gpuMemoryMb() > MAX_GPU_MEMORY_MB) {
            throw new InvalidWorkloadException(
                    "gpuMemoryMb must be between 0 and " + MAX_GPU_MEMORY_MB
            );
        }
        if (spec.cpuMillicores() < MIN_CPU_MILLICORES || spec.cpuMillicores() > MAX_CPU_MILLICORES) {
            throw new InvalidWorkloadException(
                    "cpuMillicores must be between " + MIN_CPU_MILLICORES + " and " + MAX_CPU_MILLICORES
            );
        }
        if (spec.memoryMb() < MIN_MEMORY_MB || spec.memoryMb() > MAX_MEMORY_MB) {
            throw new InvalidWorkloadException(
                    "memoryMb must be between " + MIN_MEMORY_MB + " and " + MAX_MEMORY_MB
            );
        }
        if (spec.storageMb() < 0 || spec.storageMb() > MAX_STORAGE_MB) {
            throw new InvalidWorkloadException(
                    "storageMb must be between 0 and " + MAX_STORAGE_MB
            );
        }
    }
}