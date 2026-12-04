package com.dgcm.marketplace.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "bids",
    indexes = {
        @Index(name = "idx_bids_tenant_status", columnList = "tenant_id, status"),
        @Index(name = "idx_bids_model_price", columnList = "gpu_model, maximum_price_per_gpu_hour")
    }
)
public class Bid {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "workload_id")
    private UUID workloadId;

    @Column(name = "auction_id")
    private UUID auctionId;

    @Column(name = "region_code", length = 64)
    private String regionCode;

    @Column(name = "gpu_model", nullable = false, length = 255)
    private String gpuModel;

    @Column(name = "gpu_count", nullable = false)
    private int gpuCount;

    @Column(name = "filled_gpu_count", nullable = false)
    private int filledGpuCount;

    @Column(name = "maximum_price_per_gpu_hour", nullable = false, precision = 20, scale = 8)
    private BigDecimal maximumPricePerGpuHour;

    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(name = "allow_partial_fill", nullable = false)
    private boolean allowPartialFill = true;

    @Column(nullable = false, length = 32)
    private String status = "PENDING";

    @Column(name = "idempotency_key", length = 128)
    private String idempotencyKey;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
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

    public int remainingGpuCount() {
        return Math.max(0, gpuCount - filledGpuCount);
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getWorkloadId() {
        return workloadId;
    }

    public UUID getAuctionId() {
        return auctionId;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public String getGpuModel() {
        return gpuModel;
    }

    public int getGpuCount() {
        return gpuCount;
    }

    public int getFilledGpuCount() {
        return filledGpuCount;
    }

    public BigDecimal getMaximumPricePerGpuHour() {
        return maximumPricePerGpuHour;
    }

    public String getCurrency() {
        return currency;
    }

    public boolean isAllowPartialFill() {
        return allowPartialFill;
    }

    public String getStatus() {
        return status;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public Instant getExpiresAt() {
        return expiresAt;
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

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public void setWorkloadId(UUID workloadId) {
        this.workloadId = workloadId;
    }

    public void setAuctionId(UUID auctionId) {
        this.auctionId = auctionId;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public void setGpuModel(String gpuModel) {
        this.gpuModel = gpuModel;
    }

    public void setGpuCount(int gpuCount) {
        this.gpuCount = gpuCount;
    }

    public void setFilledGpuCount(int filledGpuCount) {
        this.filledGpuCount = filledGpuCount;
    }

    public void setMaximumPricePerGpuHour(BigDecimal maximumPricePerGpuHour) {
        this.maximumPricePerGpuHour = maximumPricePerGpuHour;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setAllowPartialFill(boolean allowPartialFill) {
        this.allowPartialFill = allowPartialFill;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}