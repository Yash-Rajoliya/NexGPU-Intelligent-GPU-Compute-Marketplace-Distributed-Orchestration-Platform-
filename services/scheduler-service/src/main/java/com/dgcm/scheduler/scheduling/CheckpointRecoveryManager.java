package com.dgcm.scheduler.scheduling;

import com.dgcm.scheduler.events.SchedulerEventPublisher;
import com.dgcm.scheduler.state.CheckpointMigrationState;
import com.dgcm.scheduler.state.CheckpointMigrationState.CheckpointMetadata;
import com.dgcm.scheduler.state.CheckpointMigrationState.MigrationPhase;
import com.dgcm.scheduler.state.SchedulerState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class CheckpointRecoveryManager {

    private static final Logger log = LoggerFactory.getLogger(CheckpointRecoveryManager.class);
    private static final Duration RECOVERY_LEASE_TTL = Duration.ofSeconds(30);
    private static final int DEFAULT_MAX_RETRIES = 3;

    public record RecoveryRequest(
            UUID migrationId,
            UUID workloadId,
            UUID tenantId,
            UUID sourceNodeId,
            UUID targetNodeId,
            CheckpointMetadata metadata,
            long chunkTransferredBytes,
            boolean transferInterrupted,
            boolean forceRetry
    ) {}

    public record RecoveryResult(
            boolean idempotentHit,
            boolean recovered,
            boolean retryable,
            String status,
            String reason,
            CheckpointMigrationState state
    ) {}

    private final SchedulerState schedulerState;
    private final SchedulerEventPublisher eventPublisher;

    public CheckpointRecoveryManager(
            SchedulerState schedulerState,
            SchedulerEventPublisher eventPublisher
    ) {
        this.schedulerState = schedulerState;
        this.eventPublisher = eventPublisher;
    }

    public RecoveryResult recoverCheckpoint(RecoveryRequest request) {
        Objects.requireNonNull(request, "RecoveryRequest must not be null");
        UUID workloadId = Objects.requireNonNull(request.workloadId(), "workloadId is required");

        if (!schedulerState.tryAcquireLease(workloadId, RECOVERY_LEASE_TTL)) {
            CheckpointMigrationState current = schedulerState.getCheckpointMigration(workloadId).orElse(null);
            return new RecoveryResult(
                    true,
                    false,
                    true,
                    "IN_PROGRESS",
                    "Concurrent checkpoint recovery lease active for workloadId=" + workloadId,
                    current
            );
        }

        try {
            return executeIdempotentRecovery(workloadId, request);
        } finally {
            schedulerState.releaseLease(workloadId);
        }
    }

    private RecoveryResult executeIdempotentRecovery(UUID workloadId, RecoveryRequest request) {
        Instant now = Instant.now();
        CheckpointMigrationState existing = schedulerState.getCheckpointMigration(workloadId).orElse(null);

        // 1. Short-circuit if already recovered (duplicate recovery execution guard)
        if (existing != null && existing.phase() == MigrationPhase.RECOVERED) {
            log.info("Idempotent replay hit: workloadId={} already RECOVERED at {}", workloadId, existing.completedAt());
            return new RecoveryResult(
                    true,
                    true,
                    false,
                    MigrationPhase.RECOVERED.name(),
                    "Checkpoint already recovered idempotently",
                    existing
            );
        }

        // 2. Short-circuit terminal corrupt metadata failures unless explicitly reset via new metadata
        if (existing != null && existing.phase() == MigrationPhase.FAILED_CORRUPT && !request.forceRetry()) {
            return new RecoveryResult(
                    true,
                    false,
                    false,
                    MigrationPhase.FAILED_CORRUPT.name(),
                    existing.lastError(),
                    existing
            );
        }

        // 3. Validate checkpoint metadata before mutating transfer state
        CheckpointMetadata meta = request.metadata();
        List<String> metadataErrors = meta != null ? meta.validate() : List.of("MISSING_METADATA");
        if (!metadataErrors.isEmpty()) {
            String reason = "Corrupted or invalid checkpoint metadata: " + String.join(",", metadataErrors);
            MigrationPhase nextPhase = transitionSafely(existing, MigrationPhase.FAILED_CORRUPT);
            CheckpointMigrationState corruptState = new CheckpointMigrationState(
                    existing != null ? existing.migrationId() : (request.migrationId() != null ? request.migrationId() : UUID.randomUUID()),
                    workloadId,
                    request.tenantId() != null ? request.tenantId() : (existing != null ? existing.tenantId() : null),
                    request.sourceNodeId() != null ? request.sourceNodeId() : (existing != null ? existing.sourceNodeId() : null),
                    request.targetNodeId() != null ? request.targetNodeId() : (existing != null ? existing.targetNodeId() : null),
                    meta != null ? meta.checkpointUri() : (existing != null ? existing.checkpointUri() : null),
                    meta != null ? meta.checksum() : (existing != null ? existing.checksum() : null),
                    meta != null ? Math.max(0L, meta.expectedBytes()) : (existing != null ? existing.totalBytes() : 0L),
                    existing != null ? existing.transferredBytes() : 0L,
                    existing != null ? existing.attemptCount() : 1,
                    existing != null ? existing.maxRetries() : DEFAULT_MAX_RETRIES,
                    nextPhase,
                    reason,
                    existing != null ? existing.createdAt() : now,
                    now,
                    null
            );
            schedulerState.recordCheckpointMigration(corruptState);
            publishIfPossible(corruptState, "scheduler.checkpoint.failed");
            return new RecoveryResult(false, false, false, nextPhase.name(), reason, corruptState);
        }

        // 4. Enforce retry bounds and state transition consistency
        int priorAttempts = existing != null ? existing.attemptCount() : 0;
        int maxRetries = existing != null ? existing.maxRetries() : DEFAULT_MAX_RETRIES;
        if (existing != null && existing.phase() == MigrationPhase.EXHAUSTED && !request.forceRetry()) {
            return new RecoveryResult(
                    true,
                    false,
                    false,
                    MigrationPhase.EXHAUSTED.name(),
                    "Checkpoint recovery retry budget exhausted (" + priorAttempts + "/" + maxRetries + ")",
                    existing
            );
        }

        int nextAttempt = priorAttempts + 1;
        if (nextAttempt > maxRetries && !request.forceRetry()) {
            MigrationPhase exhaustedPhase = transitionSafely(existing, MigrationPhase.EXHAUSTED);
            CheckpointMigrationState exhaustedState = new CheckpointMigrationState(
                    existing != null ? existing.migrationId() : UUID.randomUUID(),
                    workloadId,
                    request.tenantId(),
                    request.sourceNodeId(),
                    request.targetNodeId(),
                    meta.checkpointUri(),
                    meta.checksum(),
                    Math.max(meta.expectedBytes(), meta.actualBytes()),
                    existing != null ? existing.transferredBytes() : 0L,
                    priorAttempts,
                    maxRetries,
                    exhaustedPhase,
                    "Max checkpoint migration retries exceeded",
                    existing != null ? existing.createdAt() : now,
                    now,
                    null
            );
            schedulerState.recordCheckpointMigration(exhaustedState);
            publishIfPossible(exhaustedState, "scheduler.checkpoint.exhausted");
            return new RecoveryResult(
                    false,
                    false,
                    false,
                    exhaustedPhase.name(),
                    exhaustedState.lastError(),
                    exhaustedState
            );
        }

        // 5. Reconcile interrupted transfers & resume monotonically without double-counting bytes
        long totalBytes = Math.max(meta.expectedBytes(), meta.actualBytes());
        long priorBytes = existing != null ? existing.transferredBytes() : 0L;
        long incomingBytes = Math.max(0L, request.chunkTransferredBytes());
        long reconciledBytes = totalBytes > 0
                ? Math.min(totalBytes, Math.max(priorBytes, incomingBytes))
                : Math.max(priorBytes, incomingBytes);

        if (request.transferInterrupted() || (totalBytes > 0 && reconciledBytes < totalBytes)) {
            MigrationPhase interruptedPhase = transitionSafely(existing, MigrationPhase.INTERRUPTED);
            String reason = request.transferInterrupted()
                    ? "Checkpoint transfer interrupted; progress preserved at " + reconciledBytes + "/" + totalBytes + " bytes"
                    : "Checkpoint transfer partial (" + reconciledBytes + "/" + totalBytes + " bytes); ready to resume";
            CheckpointMigrationState interruptedState = new CheckpointMigrationState(
                    existing != null ? existing.migrationId() : (request.migrationId() != null ? request.migrationId() : UUID.randomUUID()),
                    workloadId,
                    request.tenantId(),
                    request.sourceNodeId(),
                    request.targetNodeId(),
                    meta.checkpointUri(),
                    meta.checksum(),
                    totalBytes,
                    reconciledBytes,
                    nextAttempt,
                    maxRetries,
                    interruptedPhase,
                    reason,
                    existing != null ? existing.createdAt() : now,
                    now,
                    null
            );
            schedulerState.recordCheckpointMigration(interruptedState);
            publishIfPossible(interruptedState, "scheduler.checkpoint.interrupted");
            return new RecoveryResult(
                    false,
                    false,
                    true,
                    interruptedPhase.name(),
                    reason,
                    interruptedState
            );
        }

        // 6. Complete transfer & mark RECOVERED idempotently
        long finalBytes = totalBytes > 0 ? totalBytes : reconciledBytes;
        MigrationPhase recoveredPhase = transitionSafely(existing, MigrationPhase.RECOVERED);
        CheckpointMigrationState recoveredState = new CheckpointMigrationState(
                existing != null ? existing.migrationId() : (request.migrationId() != null ? request.migrationId() : UUID.randomUUID()),
                workloadId,
                request.tenantId(),
                request.sourceNodeId(),
                request.targetNodeId(),
                meta.checkpointUri(),
                meta.checksum(),
                finalBytes,
                finalBytes,
                nextAttempt,
                maxRetries,
                recoveredPhase,
                null,
                existing != null ? existing.createdAt() : now,
                now,
                now
        );
        schedulerState.recordCheckpointMigration(recoveredState);
        publishIfPossible(recoveredState, "scheduler.checkpoint.recovered");

        return new RecoveryResult(
                false,
                true,
                false,
                recoveredPhase.name(),
                "Checkpoint recovered cleanly",
                recoveredState
        );
    }

    private MigrationPhase transitionSafely(CheckpointMigrationState existing, MigrationPhase desired) {
        if (existing == null) {
            return desired;
        }
        if (existing.phase().canTransitionTo(desired)) {
            return desired;
        }
        // Prevent invalid backwards transition from terminal states
        if (existing.phase().isTerminalSuccess() || existing.phase().isTerminalFailure()) {
            return existing.phase();
        }
        return desired;
    }

    private void publishIfPossible(CheckpointMigrationState state, String eventType) {
        if (eventPublisher != null && state != null) {
            eventPublisher.publishCheckpointMigrationEvent(eventType, state);
        }
    }
}