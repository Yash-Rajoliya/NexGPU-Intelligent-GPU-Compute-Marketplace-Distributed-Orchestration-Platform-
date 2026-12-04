package com.dgcm.marketplace.domain;

import java.math.BigDecimal;

public enum MarketTier {
    SPOT(new BigDecimal("0.70")),
    ON_DEMAND(new BigDecimal("1.15")),
    RESERVED(new BigDecimal("0.85"));

    private final BigDecimal defaultMultiplier;

    MarketTier(BigDecimal defaultMultiplier) {
        this.defaultMultiplier = defaultMultiplier;
    }

    public BigDecimal getDefaultMultiplier() {
        return defaultMultiplier;
    }
}