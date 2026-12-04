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
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "reservations",
    indexes = {
        @Index(name = "idx_reservations_tenant_status", columnList = "tenant_id, status"),
        @Index(name = "idx_reservations_provider_status", columnList = "provider_id, status"),
        @Index(name = "idx_reservations_workload_status", columnList = "workload_id, status"),
        @Index(name = "idx_reservations_tenant_idempotency", columnList = "tenant_id, idempotency_key")
    }
)
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "workload_id")
    private UUID workloadId;

    @Column(name = "bid_id")
    private UUID bidId;

    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @Column(name = "cluster_id")
    private UUID clusterId;

    @Column(name = "gpu_id")
    private UUID gpuId;

    @Column(name = "gpu_count", nullable = false)
    private int gpuCount = 1;

    @Column(name = "agreed_price_per_gpu_hour", nullable = false, precision = 20, scale = 8)
    private BigDecimal agreedPricePerGpuHour = BigDecimal.ZERO;

    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(nullable = false, length = 32)
    private String status = "RESERVED";

    @Column(name = "idempotency_key", length = 128)
    private String idempotencyKey;

    @Column(name = "reserved_at", nullable = false)
    private Instant reservedAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "released_at")
    private Instant releasedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (reservedAt == null) {
            reservedAt = now;
        }
        if (createdAt == null) {
            createdAt = now;
        }
        if (currency == null || currency.isBlank()) {
            currency = "USD";
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public boolean isActiveReservation() {
        return "RESERVED".equalsIgnoreCase(status) || "ACTIVE".equalsIgnoreCase(status);
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public UUID getWorkloadId() {
        return workloadId;
    }

    public UUID getBidId() {
        return bidId;
    }

    public UUID getProviderId() {
        return providerId;
    }

    public UUID getClusterId() {
        return clusterId;
    }

    public UUID getGpuId() {
        return gpuId;
    }

    public int getGpuCount() {
        return gpuCount;
    }

    public BigDecimal getAgreedPricePerGpuHour() {
        return agreedPricePerGpuHour;
    }

    public String getCurrency() {
        return currency;
    }

    public String getStatus() {
        return status;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public Instant getReservedAt() {
        return reservedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getReleasedAt() {
        return releasedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public void setWorkloadId(UUID workloadId) {
        this.workloadId = workloadId;
    }

    public void setBidId(UUID bidId) {
        this.bidId = bidId;
    }

    public void setProviderId(UUID providerId) {
        this.providerId = providerId;
    }

    public void setClusterId(UUID clusterId) {
        this.clusterId = clusterId;
    }

    public void setGpuId(UUID gpuId) {
        this.gpuId = gpuId;
    }

    public void setGpuCount(int gpuCount) {
        this.gpuCount = gpuCount;
    }

    public void setAgreedPricePerGpuHour(BigDecimal agreedPricePerGpuHour) {
        this.agreedPricePerGpuHour = agreedPricePerGpuHour;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public void setReservedAt(Instant reservedAt) {
        this.reservedAt = reservedAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public void setReleasedAt(Instant releasedAt) {
        this.releasedAt = releasedAt;
    }
}