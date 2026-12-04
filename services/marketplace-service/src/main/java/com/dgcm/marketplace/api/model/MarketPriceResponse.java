package com.dgcm.marketplace.api.model;

import com.dgcm.marketplace.domain.MarketPrice;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MarketPriceResponse(
        UUID id,
        String gpuModel,
        String region,
        BigDecimal pricePerGpuHour,
        int availableGpuCount,
        Instant observedAt) {

    public static MarketPriceResponse from(MarketPrice price) {
        return new MarketPriceResponse(
                price.getId(), price.getGpuModel(), price.getRegion(),
                price.getPricePerGpuHour(), price.getAvailableGpuCount(),
                price.getObservedAt());
    }
}