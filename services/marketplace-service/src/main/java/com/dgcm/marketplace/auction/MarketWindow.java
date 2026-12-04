package com.dgcm.marketplace.auction;

import java.time.Instant;
import java.util.UUID;

public record MarketWindow(
        UUID auctionId,
        String gpuModel,
        String regionCode,
        String pricingMode,
        String mechanism,
        Instant opensAt,
        Instant closesAt,
        String status
) {
    public boolean isOpenAt(Instant now) {
        return "RUNNING".equalsIgnoreCase(status)
                && !now.isBefore(opensAt)
                && now.isBefore(closesAt);
    }

    public boolean isClosedAt(Instant now) {
        return !now.isBefore(closesAt);
    }
}