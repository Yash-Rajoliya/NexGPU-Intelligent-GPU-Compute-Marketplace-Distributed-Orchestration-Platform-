package com.dgcm.marketplace.api.model;

import com.dgcm.marketplace.domain.Auction;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AuctionResponse(
        UUID id,
        UUID providerId,
        String gpuModel,
        String region,
        int gpuCount,
        BigDecimal startingPricePerGpuHour,
        BigDecimal clearingPricePerGpuHour,
        String status,
        Instant startsAt,
        Instant endsAt) {

    public static AuctionResponse from(Auction auction) {
        return new AuctionResponse(
                auction.getId(), auction.getProviderId(), auction.getGpuModel(),
                auction.getRegion(), auction.getGpuCount(),
                auction.getStartingPricePerGpuHour(),
                auction.getClearingPricePerGpuHour(),
                auction.getStatus().name(), auction.getStartsAt(),
                auction.getEndsAt());
    }
}