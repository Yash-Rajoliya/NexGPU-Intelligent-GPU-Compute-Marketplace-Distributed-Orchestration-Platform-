package com.dgcm.scheduler.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workload_placements")
public class Placement {
    public enum Status { PENDING, RESERVED, SCHEDULED, RUNNING, COMPLETED, FAILED, RELEASED }

    @Id
    @Column(name = "placement_id", nullable = false, updatable = false)
    private UUID placementId;

    @Column(name = "workload_id", nullable = false)
    private UUID workloadId;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "provider_id")
    private UUID providerId;

    @Column(name = "cluster_id", nullable = false)
    private UUID clusterId;

    @Column(name = "node_id")
    private String nodeId;

    @Column(name = "gpu_model", nullable = false)
    private String gpuModel;

    @Column(name = "gpu_count", nullable = false)
    private int gpuCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(name = "hourly_price", nullable = false, precision = 18, scale = 6)
    private BigDecimal hourlyPrice;

    @Column(name = "scheduling_reason", length = 1000)
    private String reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Placement() {}

    public static Placement create(
            UUID workloadId, UUID tenantId, UUID clusterId,
            String gpuModel, int gpuCount, BigDecimal hourlyPrice, String reason) {
        if (workloadId == null || tenantId == null || clusterId == null
                || gpuModel == null || gpuModel.isBlank()
                || gpuCount < 1 || hourlyPrice == null || hourlyPrice.signum() < 0) {
            throw new IllegalArgumentException("Invalid placement attributes");
        }
        Placement p = new Placement();
        p.placementId = UUID.randomUUID();
        p.workloadId = workloadId;
        p.tenantId = tenantId;
        p.clusterId = clusterId;
        p.gpuModel = gpuModel;
        p.gpuCount = gpuCount;
        p.hourlyPrice = hourlyPrice;
        p.reason = reason;
        p.status = Status.PENDING;
        p.createdAt = Instant.now();
        p.updatedAt = p.createdAt;
        return p;
    }

    public void transitionTo(Status next) {
        if (next == null || !allowed(this.status, next)) {
            throw new IllegalStateException("Invalid placement transition: " + status + " -> " + next);
        }
        this.status = next;
        this.updatedAt = Instant.now();
    }

    private boolean allowed(Status from, Status to) {
        return switch (from) {
            case PENDING -> to == Status.RESERVED || to == Status.SCHEDULED || to == Status.FAILED;
            case RESERVED -> to == Status.SCHEDULED || to == Status.RELEASED || to == Status.FAILED;
            case SCHEDULED -> to == Status.RUNNING || to == Status.FAILED || to == Status.RELEASED;
            case RUNNING -> to == Status.COMPLETED || to == Status.FAILED || to == Status.RELEASED;
            case FAILED -> to == Status.PENDING || to == Status.RELEASED;
            case COMPLETED, RELEASED -> false;
        };
    }

    public UUID getPlacementId() { return placementId; }
    public UUID getWorkloadId() { return workloadId; }
    public UUID getTenantId() { return tenantId; }
    public UUID getProviderId() { return providerId; }
    public UUID getClusterId() { return clusterId; }
    public String getNodeId() { return nodeId; }
    public String getGpuModel() { return gpuModel; }
    public int getGpuCount() { return gpuCount; }
    public Status getStatus() { return status; }
    public BigDecimal getHourlyPrice() { return hourlyPrice; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}