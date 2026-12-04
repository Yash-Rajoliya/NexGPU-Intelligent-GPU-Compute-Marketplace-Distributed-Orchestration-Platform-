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
    name = "checkpoints",
    indexes = {
        @Index(name = "idx_checkpoint_tenant_workload",
               columnList = "tenant_id,workload_id"),
        @Index(name = "idx_checkpoint_status_created",
               columnList = "status,created_at")
    }
)
public class Checkpoint {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "workload_id", nullable = false)
    private UUID workloadId;

    @Column(name = "object_key", nullable = false, length = 1024, unique = true)
    private String objectKey;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(name = "checksum_sha256", nullable = false, length = 64)
    private String checksumSha256;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private CheckpointStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private long version;

    protected Checkpoint() {
    }

    private Checkpoint(
            UUID id,
            UUID tenantId,
            UUID workloadId,
            String objectKey,
            long sizeBytes,
            String checksumSha256) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = Objects.requireNonNull(tenantId);
        this.workloadId = Objects.requireNonNull(workloadId);
        this.objectKey = requireText(objectKey, "objectKey");
        this.checksumSha256 = requireText(checksumSha256, "checksumSha256");

        if (sizeBytes < 0) {
            throw new IllegalArgumentException("sizeBytes cannot be negative");
        }
        if (!checksumSha256.matches("[a-fA-F0-9]{64}")) {
            throw new IllegalArgumentException(
                    "checksumSha256 must be a 64-character hexadecimal SHA-256");
        }

        this.sizeBytes = sizeBytes;
        this.status = CheckpointStatus.CREATED;
        this.createdAt = Instant.now();
    }

    public static Checkpoint create(
            UUID id,
            UUID tenantId,
            UUID workloadId,
            String objectKey,
            long sizeBytes,
            String checksumSha256) {
        return new Checkpoint(
                id, tenantId, workloadId, objectKey, sizeBytes, checksumSha256);
    }

    public void markAvailable() {
        if (status != CheckpointStatus.CREATED
                && status != CheckpointStatus.UPLOADING) {
            throw new IllegalStateException(
                    "Cannot mark checkpoint available from " + status);
        }
        status = CheckpointStatus.AVAILABLE;
    }

    public void markUploading() {
        if (status != CheckpointStatus.CREATED) {
            throw new IllegalStateException(
                    "Cannot start upload from " + status);
        }
        status = CheckpointStatus.UPLOADING;
    }

    public void markFailed() {
        if (status == CheckpointStatus.DELETED) {
            throw new IllegalStateException("Deleted checkpoint cannot fail");
        }
        status = CheckpointStatus.FAILED;
    }

    public void markDeleted() {
        status = CheckpointStatus.DELETED;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim();
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getWorkloadId() { return workloadId; }
    public String getObjectKey() { return objectKey; }
    public long getSizeBytes() { return sizeBytes; }
    public String getChecksumSha256() { return checksumSha256; }
    public CheckpointStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public long getVersion() { return version; }
}