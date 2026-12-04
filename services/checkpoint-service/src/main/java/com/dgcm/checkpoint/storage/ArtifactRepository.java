package com.dgcm.checkpoint.storage;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface ArtifactRepository extends JpaRepository<ArtifactRepository.CheckpointArtifact, UUID> {

    List<CheckpointArtifact> findByCheckpointIdOrderByShardIndexAsc(UUID checkpointId);

    @Entity
    @Table(
        name = "checkpoint_artifacts",
        indexes = {
            @Index(name = "idx_artifacts_checkpoint_id", columnList = "checkpoint_id")
        }
    )
    class CheckpointArtifact {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private UUID id;

        @Column(name = "checkpoint_id", nullable = false)
        private UUID checkpointId;

        @Column(name = "shard_index", nullable = false)
        private int shardIndex;

        @Column(name = "object_key", nullable = false, length = 512)
        private String objectKey;

        @Column(name = "checksum_sha256", nullable = false, length = 128)
        private String checksumSha256;

        @Column(name = "size_bytes", nullable = false)
        private long sizeBytes;

        @Column(name = "verified", nullable = false)
        private boolean verified;

        @Column(name = "created_at", nullable = false, updatable = false)
        private Instant createdAt;

        @PrePersist
        void onCreate() {
            if (createdAt == null) {
                createdAt = Instant.now();
            }
        }

        public UUID getId() {
            return id;
        }

        public UUID getCheckpointId() {
            return checkpointId;
        }

        public int getShardIndex() {
            return shardIndex;
        }

        public String getObjectKey() {
            return objectKey;
        }

        public String getChecksumSha256() {
            return checksumSha256;
        }

        public long getSizeBytes() {
            return sizeBytes;
        }

        public boolean isVerified() {
            return verified;
        }

        public Instant getCreatedAt() {
            return createdAt;
        }

        public void setCheckpointId(UUID checkpointId) {
            this.checkpointId = checkpointId;
        }

        public void setShardIndex(int shardIndex) {
            this.shardIndex = shardIndex;
        }

        public void setObjectKey(String objectKey) {
            this.objectKey = objectKey;
        }

        public void setChecksumSha256(String checksumSha256) {
            this.checksumSha256 = checksumSha256;
        }

        public void setSizeBytes(long sizeBytes) {
            this.sizeBytes = sizeBytes;
        }

        public void setVerified(boolean verified) {
            this.verified = verified;
        }
    }
}