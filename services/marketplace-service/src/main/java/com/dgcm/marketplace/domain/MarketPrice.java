package com.dgcm.marketplace.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "market_metrics", indexes = {
        @Index(name = "idx_market_metrics_model_region_time",
                columnList = "gpu_model,region,observed_at")
})
public class MarketPrice {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "gpu_model", nullable = false, length = 120)
    private String gpuModel;

    @Column(nullable = false, length = 120)
    private String region;

    @Column(name = "price_per_gpu_hour", nullable = false, precision = 19, scale = 6)
    private BigDecimal pricePerGpuHour;

    @Column(name = "available_gpu_count", nullable = false)
    private int availableGpuCount;

    @Column(name = "observed_at", nullable = false)
    private Instant observedAt;

    protected MarketPrice() {}

    public MarketPrice(String gpuModel, String region,
            BigDecimal pricePerGpuHour, int availableGpuCount) {
        if (pricePerGpuHour == null || pricePerGpuHour.signum() < 0) {
            throw new IllegalArgumentException("Price must be non-negative");
        }
        if (availableGpuCount < 0) {
            throw new IllegalArgumentException("GPU count must be non-negative");
        }
        this.gpuModel = gpuModel;
        this.region = region;
        this.pricePerGpuHour = pricePerGpuHour;
        this.availableGpuCount = availableGpuCount;
        this.observedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getGpuModel() { return gpuModel; }
    public String getRegion() { return region; }
    public BigDecimal getPricePerGpuHour() { return pricePerGpuHour; }
    public int getAvailableGpuCount() { return availableGpuCount; }
    public Instant getObservedAt() { return observedAt; }
}