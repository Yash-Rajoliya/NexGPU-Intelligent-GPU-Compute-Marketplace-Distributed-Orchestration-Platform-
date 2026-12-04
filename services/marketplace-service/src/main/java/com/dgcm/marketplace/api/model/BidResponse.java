package com.dgcm.marketplace.api.model;

import com.dgcm.marketplace.domain.Bid;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BidResponse(
        UUID id,
        UUID tenantId,
        UUID workloadId,
        UUID auctionId,
        String gpuModel,
        String region,
        int gpuCount,
        BigDecimal maxPricePerGpuHour,
        String status,
        Instant expiresAt,
        Instant createdAt) {

    public static BidResponse from(Bid bid) {
        return new BidResponse(
                bid.getId(), bid.getTenantId(), bid.getWorkloadId(),
                bid.getAuctionId(), bid.getGpuModel(), bid.getRegion(),
                bid.getGpuCount(), bid.getMaxPricePerGpuHour(),
                bid.getStatus().name(), bid.getExpiresAt(), bid.getCreatedAt());
    }
}