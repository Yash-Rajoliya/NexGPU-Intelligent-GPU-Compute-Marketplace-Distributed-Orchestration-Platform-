package com.dgcm.scheduler.state;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record CheckpointMigrationState(
        UUID migrationId,
        UUID workloadId,
        UUID tenantId,
        UUID sourceNodeId,
        UUID targetNodeId,
        String checkpointUri,
        String metadataChecksum,
        long totalBytes,
        long transferredBytes,
        int attemptCount,
        int maxRetries,
        MigrationPhase phase,
        String lastError,
        Instant createdAt,
        Instant updatedAt,
        Instant completedAt
) {
    public enum MigrationPhase {
        PENDING,
        TRANSFERRING,
        INTERRUPTED,
        VERIFYING,
        RECOVERED,
        FAILED_CORRUPT,
        EXHAUSTED;

        public boolean isTerminalSuccess() {
            return this == RECOVERED;
        }

        public boolean isTerminalFailure() {
            return this == FAILED_CORRUPT || this == EXHAUSTED;
        }

        public boolean canTransitionTo(MigrationPhase next) {
            if (next == null) {
                return false;
            }
            if (this == next) {
                return true;
            }
            return switch (this) {
                case PENDING -> Set.of(TRANSFERRING, INTERRUPTED, VERIFYING, FAILED_CORRUPT, EXHAUSTED).contains(next);
                case TRANSFERRING -> Set.of(INTERRUPTED, VERIFYING, FAILED_CORRUPT, EXHAUSTED).contains(next);
                case INTERRUPTED -> Set.of(TRANSFERRING, VERIFYING, FAILED_CORRUPT, EXHAUSTED).contains(next);
                case VERIFYING -> Set.of(RECOVERED, INTERRUPTED, FAILED_CORRUPT, EXHAUSTED).contains(next);
                case RECOVERED, FAILED_CORRUPT, EXHAUSTED -> false;
            };
        }
    }

    public record CheckpointMetadata(
            String checkpointUri,
            String checksum,
            long expectedBytes,
            long actualBytes,
            int epoch
    ) {
        public List<String> validate() {
            if (checkpointUri == null || checkpointUri.isBlank()) {
                return List.of("MISSING_CHECKPOINT_URI");
            }
            if (checksum == null || !checksum.matches("^[a-fA-F0-9]{16,128}$")) {
                return List.of("CORRUPT_CHECKSUM");
            }
            if (expectedBytes < 0 || actualBytes < 0) {
                return List.of("NEGATIVE_BYTE_COUNT");
            }
            if (expectedBytes > 0 && actualBytes > expectedBytes) {
                return List.of("SIZE_EXCEEDS_EXPECTED");
            }
            if (epoch < 0) {
                return List.of("INVALID_EPOCH");
            }
            return List.of();
        }
    }

    public CheckpointMigrationState {
        Objects.requireNonNull(workloadId, "workloadId is required");
        phase = phase != null ? phase : MigrationPhase.PENDING;
        totalBytes = Math.max(0L, totalBytes);
        transferredBytes = Math.max(0L, Math.min(transferredBytes, totalBytes > 0 ? totalBytes : Long.MAX_VALUE));
        attemptCount = Math.max(0, attemptCount);
        maxRetries = Math.max(1, maxRetries);
        Instant now = Instant.now();
        createdAt = createdAt != null ? createdAt : now;
        updatedAt = updatedAt != null ? updatedAt : createdAt;
    }

    public boolean isIdempotentReplaySafe() {
        return phase.isTerminalSuccess() || phase.isTerminalFailure();
    }

    public double progressPercent() {
        if (totalBytes <= 0L) {
            return phase.isTerminalSuccess() ? 100.0 : 0.0;
        }
        return Math.min(100.0, Math.round(((double) transferredBytes / totalBytes) * 10000.0) / 100.0);
    }
}