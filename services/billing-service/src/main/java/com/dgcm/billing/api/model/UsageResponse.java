package com.dgcm.billing.api.model;

import com.dgcm.billing.domain.UsageRecord;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record UsageResponse(
        UUID id,
        UUID tenantId,
        UUID accountId,
        UUID workloadId,
        UUID providerId,
        UUID gpuId,
        Instant startedAt,
        Instant endedAt,
        long gpuSeconds,
        BigDecimal ratePerGpuHour,
        BigDecimal totalCost,
        String currency) {

    public static UsageResponse from(UsageRecord usage) {
        return new UsageResponse(
                usage.getId(),
                usage.getTenantId(),
                usage.getAccountId(),
                usage.getWorkloadId(),
                usage.getProviderId(),
                usage.getGpuId(),
                usage.getStartedAt(),
                usage.getEndedAt(),
                usage.getGpuSeconds(),
                usage.getRatePerGpuHour(),
                usage.getTotalCost(),
                usage.getCurrency());
    }
}