package com.dgcm.marketplace.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(
    name = "markets",
    indexes = {
        @Index(name = "idx_markets_gpu_model_region", columnList = "gpu_model, region_code"),
        @Index(name = "idx_markets_status", columnList = "status")
    }
)
public class Market {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "market_key", nullable = false, unique = true, length = 128)
    private String marketKey;

    @Column(name = "gpu_model", nullable = false, length = 255)
    private String gpuModel;

    @Column(name = "region_code", length = 64)
    private String regionCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "pricing_tier", nullable = false, length = 32)
    private MarketTier pricingTier = MarketTier.SPOT;

    @Column(name = "base_price_per_gpu_hour", nullable = false, precision = 20, scale = 8)
    private BigDecimal basePricePerGpuHour = BigDecimal.ONE;

    @Column(name = "current_price_per_gpu_hour", nullable = false, precision = 20, scale = 8)
    private BigDecimal currentPricePerGpuHour = BigDecimal.ONE;

    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(name = "total_gpus", nullable = false)
    private int totalGpus;

    @Column(name = "available_gpus", nullable = false)
    private int availableGpus;

    @Column(name = "active_auction_id")
    private UUID activeAuctionId;

    @Column(nullable = false, length = 32)
    private String status = "OPEN";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        if (marketKey != null) {
            marketKey = marketKey.trim().toLowerCase(Locale.ROOT);
        }
        if (regionCode != null && !regionCode.isBlank()) {
            regionCode = regionCode.trim().toLowerCase(Locale.ROOT);
        }
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public boolean isOpen() {
        return "OPEN".equalsIgnoreCase(status);
    }

    public UUID getId() {
        return id;
    }

    public String getMarketKey() {
        return marketKey;
    }

    public String getGpuModel() {
        return gpuModel;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public MarketTier getPricingTier() {
        return pricingTier;
    }

    public BigDecimal getBasePricePerGpuHour() {
        return basePricePerGpuHour;
    }

    public BigDecimal getCurrentPricePerGpuHour() {
        return currentPricePerGpuHour;
    }

    public String getCurrency() {
        return currency;
    }

    public int getTotalGpus() {
        return totalGpus;
    }

    public int getAvailableGpus() {
        return availableGpus;
    }

    public UUID getActiveAuctionId() {
        return activeAuctionId;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setMarketKey(String marketKey) {
        this.marketKey = marketKey;
    }

    public void setGpuModel(String gpuModel) {
        this.gpuModel = gpuModel;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public void setPricingTier(MarketTier pricingTier) {
        this.pricingTier = pricingTier;
    }

    public void setBasePricePerGpuHour(BigDecimal basePricePerGpuHour) {
        this.basePricePerGpuHour = basePricePerGpuHour;
    }

    public void setCurrentPricePerGpuHour(BigDecimal currentPricePerGpuHour) {
        this.currentPricePerGpuHour = currentPricePerGpuHour;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setTotalGpus(int totalGpus) {
        this.totalGpus = totalGpus;
    }

    public void setAvailableGpus(int availableGpus) {
        this.availableGpus = availableGpus;
    }

    public void setActiveAuctionId(UUID activeAuctionId) {
        this.activeAuctionId = activeAuctionId;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}