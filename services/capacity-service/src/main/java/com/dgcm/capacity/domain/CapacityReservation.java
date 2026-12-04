package com.dgcm.capacity.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "capacity_reservations",
       indexes = @Index(name = "idx_reservation_workload_status",
               columnList = "workload_id,status"))
public class CapacityReservation {
    public enum Status { HELD, CONFIRMED, RELEASED, EXPIRED }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "workload_id", nullable = false)
    private UUID workloadId;

    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @Column(name = "cluster_id", nullable = false)
    private UUID clusterId;

    @Column(name = "gpu_count", nullable = false)
    private int gpuCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.HELD;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Version
    private long version;

    protected CapacityReservation() {}

    public static CapacityReservation create(UUID workloadId, UUID providerId,
            UUID clusterId, int gpuCount, Instant expiresAt) {
        if (gpuCount < 1 || expiresAt == null || !expiresAt.isAfter(Instant.now())) {
            throw new IllegalArgumentException("Invalid reservation");
        }
        CapacityReservation r = new CapacityReservation();
        r.workloadId = workloadId;
        r.providerId = providerId;
        r.clusterId = clusterId;
        r.gpuCount = gpuCount;
        r.expiresAt = expiresAt;
        return r;
    }

    public void confirm() {
        if (status != Status.HELD || !expiresAt.isAfter(Instant.now())) {
            throw new IllegalStateException("Reservation cannot be confirmed");
        }
        status = Status.CONFIRMED;
    }

    public void release() {
        if (status == Status.RELEASED || status == Status.EXPIRED) {
            return;
        }
        status = Status.RELEASED;
    }

    public void expireIfDue(Instant now) {
        if (status == Status.HELD && !expiresAt.isAfter(now)) {
            status = Status.EXPIRED;
        }
    }

    public UUID getId() { return id; }
    public UUID getWorkloadId() { return workloadId; }
    public UUID getProviderId() { return providerId; }
    public UUID getClusterId() { return clusterId; }
    public int getGpuCount() { return gpuCount; }
    public Status getStatus() { return status; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getCreatedAt() { return createdAt; }
}