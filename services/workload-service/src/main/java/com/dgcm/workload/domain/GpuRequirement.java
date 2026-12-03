package com.dgcm.workload.domain;

import com.dgcm.workload.exception.InvalidWorkloadException;

import java.util.Locale;

public record GpuRequirement(
        int count,
        String model,
        String architecture,
        long minMemoryMb,
        String interconnect,
        boolean migAllowed,
        String migProfile
) {
    public GpuRequirement {
        model = (model != null && !model.isBlank()) ? model.trim() : null;
        architecture = (architecture != null && !architecture.isBlank()) ? architecture.trim().toLowerCase(Locale.ROOT) : null;
        interconnect = (interconnect != null && !interconnect.isBlank()) ? interconnect.trim().toLowerCase(Locale.ROOT) : null;
        migProfile = (migProfile != null && !migProfile.isBlank()) ? migProfile.trim() : null;
    }

    public static GpuRequirement none() {
        return new GpuRequirement(0, null, null, 0L, null, false, null);
    }

    public static GpuRequirement of(int count, String model, long minMemoryMb) {
        return new GpuRequirement(count, model, null, minMemoryMb, null, false, null);
    }

    public void validate() {
        if (count < 0 || count > 128) {
            throw new InvalidWorkloadException("GPU requirement count must be between 0 and 128");
        }
        if (count > 0 && minMemoryMb <= 0) {
            throw new InvalidWorkloadException("GPU minMemoryMb must be greater than 0 when GPU count > 0");
        }
        if (minMemoryMb < 0 || minMemoryMb > 819_200L) {
            throw new InvalidWorkloadException("GPU minMemoryMb must be between 0 and 819200");
        }
        if (!migAllowed && migProfile != null) {
            throw new InvalidWorkloadException("migProfile cannot be specified when migAllowed is false");
        }
    }

    public boolean requiresGpu() {
        return count > 0;
    }
}