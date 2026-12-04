package com.dgcm.billing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(
    name = "usage_records",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_usage_records_idempotency_key", columnNames = {"idempotency_key"})
    },
    indexes = {
        @Index(name = "idx_usage_tenant_window", columnList = "tenant_id, window_start, window_end"),
        @Index(name = "idx_usage_workload_id", columnList = "workload_id"),
        @Index(name = "idx_usage_invoice_id", columnList = "invoice_id")
    }
)
public class UsageRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "idempotency_key", nullable = false, length = 128)
    private String idempotencyKey;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "workload_id", nullable = false)
    private UUID workloadId;

    @Column(name = "node_id")
    private UUID nodeId;

    @Column(name = "gpu_model", nullable = false, length = 128)
    private String gpuModel;

    @Column(name = "gpu_count", nullable = false)
    private int gpuCount;

    @Column(name = "duration_seconds", nullable = false)
    private long durationSeconds;

    @Column(name = "gpu_hours", nullable = false, precision = 18, scale = 6)
    private BigDecimal gpuHours;

    @Column(name = "unit_rate_per_gpu_hour", nullable = false, precision = 18, scale = 6)
    private BigDecimal unitRatePerGpuHour;

    @Column(name = "computed_cost", nullable = false, precision = 18, scale = 6)
    private BigDecimal computedCost;

    @Column(nullable = false, length = 8)
    private String currency = "USD";

    @Column(name = "pricing_tier", nullable = false, length = 32)
    private String pricingTier = "ON_DEMAND";

    @Column(name = "window_start", nullable = false)
    private Instant windowStart;

    @Column(name = "window_end", nullable = false)
    private Instant windowEnd;

    @Column(nullable = false)
    private boolean billed = false;

    @Column(name = "invoice_id")
    private UUID invoiceId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        currency = (currency == null || currency.isBlank()) ? "USD" : currency.trim().toUpperCase(Locale.ROOT);
        pricingTier = (pricingTier == null || pricingTier.isBlank()) ? "ON_DEMAND" : pricingTier.trim().toUpperCase(Locale.ROOT);
        if (gpuHours != null) {
            gpuHours = gpuHours.setScale(6, RoundingMode.HALF_UP);
        }
        if (unitRatePerGpuHour != null) {
            unitRatePerGpuHour = unitRatePerGpuHour.setScale(6, RoundingMode.HALF_UP);
        }
        if (computedCost != null) {
            computedCost = computedCost.setScale(6, RoundingMode.HALF_UP);
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public UUID getWorkloadId() {
        return workloadId;
    }

    public UUID getNodeId() {
        return nodeId;
    }

    public String getGpuModel() {
        return gpuModel;
    }

    public int getGpuCount() {
        return gpuCount;
    }

    public long getDurationSeconds() {
        return durationSeconds;
    }

    public BigDecimal getGpuHours() {
        return gpuHours;
    }

    public BigDecimal getUnitRatePerGpuHour() {
        return unitRatePerGpuHour;
    }

    public BigDecimal getComputedCost() {
        return computedCost;
    }

    public String getCurrency() {
        return currency;
    }

    public String getPricingTier() {
        return pricingTier;
    }

    public Instant getWindowStart() {
        return windowStart;
    }

    public Instant getWindowEnd() {
        return windowEnd;
    }

    public boolean isBilled() {
        return billed;
    }

    public UUID getInvoiceId() {
        return invoiceId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public void setWorkloadId(UUID workloadId) {
        this.workloadId = workloadId;
    }

    public void setNodeId(UUID nodeId) {
        this.nodeId = nodeId;
    }

    public void setGpuModel(String gpuModel) {
        this.gpuModel = gpuModel;
    }

    public void setGpuCount(int gpuCount) {
        this.gpuCount = gpuCount;
    }

    public void setDurationSeconds(long durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public void setGpuHours(BigDecimal gpuHours) {
        this.gpuHours = gpuHours;
    }

    public void setUnitRatePerGpuHour(BigDecimal unitRatePerGpuHour) {
        this.unitRatePerGpuHour = unitRatePerGpuHour;
    }

    public void setComputedCost(BigDecimal computedCost) {
        this.computedCost = computedCost;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setPricingTier(String pricingTier) {
        this.pricingTier = pricingTier;
    }

    public void setWindowStart(Instant windowStart) {
        this.windowStart = windowStart;
    }

    public void setWindowEnd(Instant windowEnd) {
        this.windowEnd = windowEnd;
    }

    public void setBilled(boolean billed) {
        this.billed = billed;
    }

    public void setInvoiceId(UUID invoiceId) {
        this.invoiceId = invoiceId;
    }
}