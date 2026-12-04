package com.dgcm.marketplace.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Ask(
        UUID askId,
        UUID providerId,
        UUID clusterId,
        String regionCode,
        String gpuModel,
        int availableGpuCount,
        int allocatedGpuCount,
        BigDecimal minimumPricePerGpuHour,
        String currency,
        Instant createdAt
) {
    public int remainingGpuCount() {
        return Math.max(0, availableGpuCount - allocatedGpuCount);
    }

    public Ask withAllocated(int additionalGpus) {
        return new Ask(
                askId,
                providerId,
                clusterId,
                regionCode,
                gpuModel,
                availableGpuCount,
                allocatedGpuCount + additionalGpus,
                minimumPricePerGpuHour,
                currency,
                createdAt
        );
    }
}