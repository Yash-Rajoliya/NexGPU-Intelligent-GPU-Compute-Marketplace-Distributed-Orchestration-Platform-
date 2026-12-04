package com.dgcm.checkpoint.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
    name = "checkpoint_migrations",
    indexes = {
        @Index(name = "idx_migration_tenant_workload",
               columnList = "tenant_id,workload_id"),
        @Index(name = "idx_migration_status_created",
               columnList = "status,created_at")
    }
)
public class Migration {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "workload_id", nullable = false)
    private UUID workloadId;

    @Column(name = "checkpoint_id", nullable = false)
    private UUID checkpointId;

    @Column(name = "source_cluster_id")
    private UUID sourceClusterId;

    @Column(name = "target_cluster_id", nullable = false)
    private UUID targetClusterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private MigrationStatus status;

    @Column(name = "failure_reason", length = 1000)
    private String failureReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected Migration() {
    }

    private Migration(
            UUID id,
            UUID tenantId,
            UUID workloadId,
            UUID checkpointId,
            UUID sourceClusterId,
            UUID targetClusterId) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = Objects.requireNonNull(tenantId);
        this.workloadId = Objects.requireNonNull(workloadId);
        this.checkpointId = Objects.requireNonNull(checkpointId);
        this.sourceClusterId = sourceClusterId;
        this.targetClusterId = Objects.requireNonNull(targetClusterId);

        if (targetClusterId.equals(sourceClusterId)) {
            throw new IllegalArgumentException(
                    "Source and target clusters must differ");
        }

        this.status = MigrationStatus.REQUESTED;
        this.createdAt = Instant.now();
        this.updatedAt = createdAt;
    }

    public static Migration create(
            UUID id,
            UUID tenantId,
            UUID workloadId,
            UUID checkpointId,
            UUID sourceClusterId,
            UUID targetClusterId) {
        return new Migration(
                id, tenantId, workloadId, checkpointId,
                sourceClusterId, targetClusterId);
    }

    public void markInProgress() {
        requireStatus(MigrationStatus.REQUESTED);
        status = MigrationStatus.IN_PROGRESS;
        touch();
    }

    public void markCompleted() {
        requireStatus(MigrationStatus.IN_PROGRESS);
        status = MigrationStatus.COMPLETED;
        failureReason = null;
        touch();
    }

    public void markFailed(String reason) {
        if (status == MigrationStatus.COMPLETED
                || status == MigrationStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Cannot fail migration in state " + status);
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Failure reason is required");
        }
        status = MigrationStatus.FAILED;
        failureReason = reason.substring(0, Math.min(reason.length(), 1000));
        touch();
    }

    public void cancel() {
        if (status == MigrationStatus.COMPLETED
                || status == MigrationStatus.FAILED) {
            throw new IllegalStateException(
                    "Cannot cancel migration in state " + status);
        }
        status = MigrationStatus.CANCELLED;
        touch();
    }

    private void requireStatus(MigrationStatus expected) {
        if (status != expected) {
            throw new IllegalStateException(
                    "Expected " + expected + " but was " + status);
        }
    }

    private void touch() {
        updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getWorkloadId() { return workloadId; }
    public UUID getCheckpointId() { return checkpointId; }
    public UUID getSourceClusterId() { return sourceClusterId; }
    public UUID getTargetClusterId() { return targetClusterId; }
    public MigrationStatus getStatus() { return status; }
    public String getFailureReason() { return failureReason; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public long getVersion() { return version; }
}