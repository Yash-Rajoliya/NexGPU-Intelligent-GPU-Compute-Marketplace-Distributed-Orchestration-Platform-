package com.dgcm.marketplace.auction;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;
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
    private static final Set<String> VALID_STATUSES = Set.of(
            "SCHEDULED",
            "RUNNING",
            "CLEARING",
            "COMPLETED",
            "CANCELLED"
    );

    public MarketWindow {
        Objects.requireNonNull(opensAt, "opensAt is required");
        Objects.requireNonNull(closesAt, "closesAt is required");
        if (!closesAt.isAfter(opensAt)) {
            throw new IllegalArgumentException("closesAt must be strictly after opensAt");
        }
        status = (status != null && !status.isBlank()) ? status.trim().toUpperCase() : "SCHEDULED";
        if (!VALID_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Unsupported market window status: " + status);
        }
    }

    public boolean isOpenAt(Instant now) {
        Instant checkTime = now != null ? now : Instant.now();
        return "RUNNING".equals(status)
                && !checkTime.isBefore(opensAt)
                && checkTime.isBefore(closesAt);
    }

    public boolean isClosedAt(Instant now) {
        Instant checkTime = now != null ? now : Instant.now();
        return "COMPLETED".equals(status)
                || "CANCELLED".equals(status)
                || !checkTime.isBefore(closesAt);
    }

    public boolean canTransitionTo(String nextStatus, Instant now) {
        if (nextStatus == null || nextStatus.isBlank()) {
            return false;
        }
        String normalized = nextStatus.trim().toUpperCase();
        if (!VALID_STATUSES.contains(normalized)) {
            return false;
        }
        if (this.status.equals(normalized)) {
            return true;
        }
        Instant checkTime = now != null ? now : Instant.now();
        return switch (this.status) {
            case "SCHEDULED" -> ("RUNNING".equals(normalized) && !checkTime.isBefore(opensAt))
                    || "CANCELLED".equals(normalized);
            case "RUNNING" -> ("CLEARING".equals(normalized) && !checkTime.isBefore(closesAt))
                    || "CANCELLED".equals(normalized);
            case "CLEARING" -> "COMPLETED".equals(normalized) || "CANCELLED".equals(normalized);
            case "COMPLETED", "CANCELLED" -> false;
            default -> false;
        };
    }

    public MarketWindow transitionTo(String nextStatus, Instant now) {
        if (!canTransitionTo(nextStatus, now)) {
            throw new IllegalStateException(
                    "Invalid market window transition from " + status + " to " + nextStatus
            );
        }
        return new MarketWindow(
                auctionId,
                gpuModel,
                regionCode,
                pricingMode,
                mechanism,
                opensAt,
                closesAt,
                nextStatus.trim().toUpperCase()
        );
    }
}