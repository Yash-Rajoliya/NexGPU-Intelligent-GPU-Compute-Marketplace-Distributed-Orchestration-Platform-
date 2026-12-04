package com.dgcm.checkpoint.storage;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CheckpointRepository extends JpaRepository<CheckpointRepository.CheckpointRecord, UUID> {

    List<CheckpointRecord> findByWorkloadIdOrderByEpochDescCreatedAtDesc(UUID workloadId);

    Optional<CheckpointRecord> findFirstByWorkloadIdAndStatusOrderByEpochDescCreatedAtDesc(
            UUID workloadId,
            String status
    );

    Optional<CheckpointRecord> findByWorkloadIdAndIdempotencyKey(UUID workloadId, String idempotencyKey);

    @Entity
    @Table(
        name = "checkpoints",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_checkpoints_workload_idem", columnNames = {"workload_id", "idempotency_key"})
        },
        indexes = {
            @Index(name = "idx_checkpoints_workload_epoch", columnList = "workload_id, epoch, status")
        }
    )
    class CheckpointRecord {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private UUID id;

        @Column(name = "workload_id", nullable = false)
        private UUID workloadId;

        @Column(name = "tenant_id", nullable = false)
        private UUID tenantId;

        @Column(name = "node_id")
        private UUID nodeId;

        @Column(name = "idempotency_key", length = 128)
        private String idempotencyKey;

        @Column(nullable = false)
        private int epoch;

        @Column(name = "step_number", nullable = false)
        private long stepNumber;

        @Column(name = "storage_uri", nullable = false, length = 512)
        private String storageUri;

        @Column(name = "checksum_sha256", nullable = false, length = 128)
        private String checksumSha256;

        @Column(name = "size_bytes", nullable = false)
        private long sizeBytes;

        @Column(nullable = false, length = 32)
        private String status = "CREATED";

        @Column(name = "created_at", nullable = false, updatable = false)
        private Instant createdAt;

        @Column(name = "updated_at", nullable = false)
        private Instant updatedAt;

        @Version
        @Column(nullable = false)
        private long version;

        @PrePersist
        void onCreate() {
            if (status == null || status.isBlank()) {
                status = "CREATED";
            } else {
                status = status.trim().toUpperCase(Locale.ROOT);
            }
            if (checksumSha256 != null) {
                checksumSha256 = checksumSha256.trim().toLowerCase(Locale.ROOT);
            }
            Instant now = Instant.now();
            if (createdAt == null) {
                createdAt = now;
            }
            updatedAt = now;
        }

        @PreUpdate
        void onUpdate() {
            if (status != null) {
                status = status.trim().toUpperCase(Locale.ROOT);
            }
            updatedAt = Instant.now();
        }

        public UUID getId() {
            return id;
        }

        public UUID getWorkloadId() {
            return workloadId;
        }

        public UUID getTenantId() {
            return tenantId;
        }

        public UUID getNodeId() {
            return nodeId;
        }

        public String getIdempotencyKey() {
            return idempotencyKey;
        }

        public int getEpoch() {
            return epoch;
        }

        public long getStepNumber() {
            return stepNumber;
        }

        public String getStorageUri() {
            return storageUri;
        }

        public String getChecksumSha256() {
            return checksumSha256;
        }

        public long getSizeBytes() {
            return sizeBytes;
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

        public void setWorkloadId(UUID workloadId) {
            this.workloadId = workloadId;
        }

        public void setTenantId(UUID tenantId) {
            this.tenantId = tenantId;
        }

        public void setNodeId(UUID nodeId) {
            this.nodeId = nodeId;
        }

        public void setIdempotencyKey(String idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
        }

        public void setEpoch(int epoch) {
            this.epoch = epoch;
        }

        public void setStepNumber(long stepNumber) {
            this.stepNumber = stepNumber;
        }

        public void setStorageUri(String storageUri) {
            this.storageUri = storageUri;
        }

        public void setChecksumSha256(String checksumSha256) {
            this.checksumSha256 = checksumSha256;
        }

        public void setSizeBytes(long sizeBytes) {
            this.sizeBytes = sizeBytes;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}