package com.dgcm.marketplace.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "auctions", indexes = {
        @Index(name = "idx_auction_model_region_status",
                columnList = "gpu_model,region,status")
})
public class Auction {
    public enum Status { SCHEDULED, OPEN, CLOSED, CANCELLED }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @Column(name = "gpu_model", nullable = false, length = 120)
    private String gpuModel;

    @Column(nullable = false, length = 120)
    private String region;

    @Column(name = "gpu_count", nullable = false)
    private int gpuCount;

    @Column(name = "starting_price_per_gpu_hour", nullable = false,
            precision = 19, scale = 6)
    private BigDecimal startingPricePerGpuHour;

    @Column(name = "clearing_price_per_gpu_hour", precision = 19, scale = 6)
    private BigDecimal clearingPricePerGpuHour;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    protected Auction() {}

    public static Auction create(UUID providerId, String gpuModel, String region,
            int gpuCount, BigDecimal startingPrice, Instant startsAt, Instant endsAt) {
        if (!endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("Auction end must be after start");
        }
        Auction auction = new Auction();
        auction.providerId = providerId;
        auction.gpuModel = gpuModel;
        auction.region = region;
        auction.gpuCount = gpuCount;
        auction.startingPricePerGpuHour = startingPrice;
        auction.startsAt = startsAt;
        auction.endsAt = endsAt;
        auction.status = startsAt.isAfter(Instant.now()) ? Status.SCHEDULED : Status.OPEN;
        return auction;
    }

    public void close(BigDecimal clearingPrice) {
        if (status == Status.CLOSED || status == Status.CANCELLED) {
            throw new IllegalStateException("Auction is already terminal");
        }
        if (clearingPrice != null && clearingPrice.signum() < 0) {
            throw new IllegalArgumentException("Clearing price cannot be negative");
        }
        clearingPricePerGpuHour = clearingPrice;
        status = Status.CLOSED;
    }

    public UUID getId() { return id; }
    public UUID getProviderId() { return providerId; }
    public String getGpuModel() { return gpuModel; }
    public String getRegion() { return region; }
    public int getGpuCount() { return gpuCount; }
    public BigDecimal getStartingPricePerGpuHour() { return startingPricePerGpuHour; }
    public BigDecimal getClearingPricePerGpuHour() { return clearingPricePerGpuHour; }
    public Status getStatus() { return status; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getEndsAt() { return endsAt; }
}