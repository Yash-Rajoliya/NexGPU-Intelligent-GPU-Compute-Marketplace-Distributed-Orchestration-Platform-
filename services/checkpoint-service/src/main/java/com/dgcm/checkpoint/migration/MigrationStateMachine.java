package com.dgcm.checkpoint.migration;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Component
public class MigrationStateMachine {

    public enum MigrationState {
        REQUESTED,
        CHECKPOINTING,
        TRANSFERRING,
        INTERRUPTED,
        RESTORING,
        COMPLETED,
        FAILED,
        CANCELLED;

        public boolean isTerminal() {
            return this == COMPLETED || this == FAILED || this == CANCELLED;
        }
    }

    public record MigrationRecord(
            UUID migrationId,
            UUID workloadId,
            UUID tenantId,
            UUID checkpointId,
            UUID sourceNodeId,
            UUID targetNodeId,
            String reason,
            MigrationState state,
            long totalBytes,
            long transferredBytes,
            int attemptCount,
            int maxRetries,
            String failureReason,
            Instant createdAt,
            Instant updatedAt,
            Instant completedAt
    ) {
        public MigrationRecord {
            totalBytes = Math.max(0L, totalBytes);
            long cap = totalBytes > 0L ? totalBytes : Long.MAX_VALUE;
            transferredBytes = Math.max(0L, Math.min(transferredBytes, cap));
            attemptCount = Math.max(0, attemptCount);
            maxRetries = Math.max(1, maxRetries);
        }

        public MigrationRecord withTransition(
                MigrationState nextState,
                UUID newCheckpointId,
                long newTransferredBytes,
                int newAttemptCount,
                String error
        ) {
            Instant now = Instant.now();
            long effectiveTotal = totalBytes;
            long clampedTransferred = effectiveTotal > 0L
                    ? Math.min(effectiveTotal, Math.max(transferredBytes, newTransferredBytes))
                    : Math.max(transferredBytes, newTransferredBytes);
            return new MigrationRecord(
                    migrationId,
                    workloadId,
                    tenantId,
                    newCheckpointId != null ? newCheckpointId : checkpointId,
                    sourceNodeId,
                    targetNodeId,
                    reason,
                    nextState,
                    effectiveTotal,
                    clampedTransferred,
                    Math.max(attemptCount, newAttemptCount),
                    maxRetries,
                    error,
                    createdAt,
                    now,
                    nextState.isTerminal() ? now : completedAt
            );
        }
    }

    public boolean canTransition(MigrationState current, MigrationState next) {
        if (current == null || next == null) {
            return false;
        }
        if (current == next) {
            return true;
        }
        return switch (current) {
            case REQUESTED -> Set.of(
                    MigrationState.CHECKPOINTING,
                    MigrationState.TRANSFERRING,
                    MigrationState.INTERRUPTED,
                    MigrationState.FAILED,
                    MigrationState.CANCELLED
            ).contains(next);
            case CHECKPOINTING -> Set.of(
                    MigrationState.TRANSFERRING,
                    MigrationState.INTERRUPTED,
                    MigrationState.FAILED,
                    MigrationState.CANCELLED
            ).contains(next);
            case TRANSFERRING -> Set.of(
                    MigrationState.INTERRUPTED,
                    MigrationState.RESTORING,
                    MigrationState.FAILED,
                    MigrationState.CANCELLED
            ).contains(next);
            case INTERRUPTED -> Set.of(
                    MigrationState.TRANSFERRING,
                    MigrationState.RESTORING,
                    MigrationState.FAILED,
                    MigrationState.CANCELLED
            ).contains(next);
            case RESTORING -> Set.of(
                    MigrationState.COMPLETED,
                    MigrationState.INTERRUPTED,
                    MigrationState.FAILED,
                    MigrationState.CANCELLED
            ).contains(next);
            case COMPLETED, FAILED, CANCELLED -> false;
        };
    }

    public MigrationState requireTransition(MigrationState current, MigrationState next) {
        if (!canTransition(current, next)) {
            throw new IllegalStateException("Illegal migration transition: " + current + " -> " + next);
        }
        return next;
    }
}