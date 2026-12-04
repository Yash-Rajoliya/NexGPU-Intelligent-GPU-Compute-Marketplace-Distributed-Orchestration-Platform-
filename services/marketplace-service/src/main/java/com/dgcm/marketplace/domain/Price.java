package com.dgcm.marketplace.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Price(
        String gpuModel,
        String regionCode,
        MarketTier tier,
        BigDecimal previousPricePerGpuHour,
        BigDecimal currentPricePerGpuHour,
        String currency,
        double utilizationPct,
        BigDecimal surgeMultiplier,
        Instant effectiveAt
) {}