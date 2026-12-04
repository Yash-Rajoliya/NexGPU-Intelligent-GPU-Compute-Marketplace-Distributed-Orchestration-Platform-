package com.dgcm.marketplace.auction;

import com.dgcm.marketplace.domain.Bid;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;

@Component
public class BidValidator {

    public void validateBid(Bid bid, BigDecimal reservePrice, Instant now) {
        if (bid == null) {
            throw new IllegalArgumentException("Bid must not be null");
        }
        if (bid.getTenantId() == null) {
            throw new IllegalArgumentException("Bid tenantId is required");
        }
        if (bid.getGpuModel() == null || bid.getGpuModel().isBlank()) {
            throw new IllegalArgumentException("Bid gpuModel is required");
        }
        if (bid.getGpuCount() <= 0 || bid.getGpuCount() > 1024) {
            throw new IllegalArgumentException("Bid gpuCount must be between 1 and 1024");
        }
        if (bid.getMaximumPricePerGpuHour() == null || bid.getMaximumPricePerGpuHour().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Bid maximumPricePerGpuHour must be non-negative");
        }
        if (reservePrice != null && bid.getMaximumPricePerGpuHour().compareTo(reservePrice) < 0) {
            throw new IllegalArgumentException(
                    "Bid price " + bid.getMaximumPricePerGpuHour() + " is below reserve price " + reservePrice
            );
        }
        if (bid.getCurrency() == null || !bid.getCurrency().matches("^[A-Z]{3}$")) {
            throw new IllegalArgumentException("Bid currency must be a 3-letter ISO code");
        }
        if (bid.getExpiresAt() != null && now != null && !bid.getExpiresAt().isAfter(now)) {
            throw new IllegalArgumentException("Bid expiration timestamp must be in the future");
        }
    }
}