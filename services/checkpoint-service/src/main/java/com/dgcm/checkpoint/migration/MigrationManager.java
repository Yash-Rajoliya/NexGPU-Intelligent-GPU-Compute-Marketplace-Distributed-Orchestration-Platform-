package com.dgcm.checkpoint.migration;

import com.dgcm.checkpoint.checkpoint.CheckpointMetadataService;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationRecord;
import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationState;
import com.dgcm.checkpoint.storage.CheckpointRepository.CheckpointRecord;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class MigrationManager {

    public record StartMigrationRequest(
            UUID workloadId,
            UUID tenantId,
            UUID sourceNodeId,
            UUID targetNodeId,
            String reason,
            Integer maxRetries
    ) {
        public StartMigrationRequest(
                UUID workloadId,
                UUID tenantId,
                UUID sourceNodeId,
                UUID targetNodeId,
                String reason
        ) {
            this(workloadId, tenantId, sourceNodeId, targetNodeId, reason, 3);
        }
    }

    private final CheckpointMetadataService metadataService;
    private final MigrationPlanner migrationPlanner;
    private final MigrationExecutor migrationExecutor;
    private final MigrationRecoveryService recoveryService;
    private final Map<UUID, MigrationRecord> migrations = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> latestMigrationByWorkload = new ConcurrentHashMap<>();
    private final Map<UUID, ReentrantLock> workloadLocks = new ConcurrentHashMap<>();

    public MigrationManager(
            CheckpointMetadataService metadataService,
            MigrationPlanner migrationPlanner,
            MigrationExecutor migrationExecutor,
            MigrationRecoveryService recoveryService
    ) {
        this.metadataService = metadataService;
        this.migrationPlanner = migrationPlanner;
        this.migrationExecutor = migrationExecutor;
        this.recoveryService = recoveryService;
    }

    private ReentrantLock lockFor(UUID workloadId) {
        return workloadLocks.computeIfAbsent(workloadId, id -> new ReentrantLock());
    }

    public MigrationRecord startMigration(StartMigrationRequest request) {
        Objects.requireNonNull(request, "StartMigrationRequest is required");
        UUID workloadId = Objects.requireNonNull(request.workloadId(), "workloadId is required");
        UUID tenantId = Objects.requireNonNull(request.tenantId(), "tenantId is required");

        ReentrantLock lock = lockFor(workloadId);
        lock.lock();
        try {
            UUID existingId = latestMigrationByWorkload.get(workloadId);
            if (existingId != null) {
                MigrationRecord existing = migrations.get(existingId);
                if (existing != null) {
                    // Duplicate execution guard: return existing non-terminal or completed migration idempotently
                    if (existing.state() == MigrationState.COMPLETED || !existing.state().isTerminal()) {
                        return existing;
                    }
                    // If previously interrupted or failed within retry budget, resume idempotently instead of orphaning state
                    if (existing.state() == MigrationState.INTERRUPTED
                            || (existing.state() == MigrationState.FAILED && existing.attemptCount() < existing.maxRetries())) {
                        MigrationRecord recovered = recoveryService.recoverOrRetry(
                                existing,
                                request.targetNodeId(),
                                existing.transferredBytes(),
                                false
                        );
                        migrations.put(existing.migrationId(), recovered);
                        return recovered;
                    }
                }
            }

            CheckpointRecord latestVerified = metadataService.findLatestVerified(workloadId).orElse(null);
            MigrationPlanner.MigrationPlan plan = migrationPlanner.createPlan(
                    workloadId,
                    tenantId,
                    request.sourceNodeId(),
                    request.targetNodeId(),
                    latestVerified,
                    request.reason()
            );

            int retries = (request.maxRetries() != null && request.maxRetries() > 0) ? request.maxRetries() : 3;
            UUID migrationId = UUID.randomUUID();
            Instant now = Instant.now();
            MigrationRecord initial = new MigrationRecord(
                    migrationId,
                    workloadId,
                    tenantId,
                    plan.existingCheckpointId(),
                    request.sourceNodeId(),
                    request.targetNodeId(),
                    request.reason() != null ? request.reason() : "PREEMPTION_MIGRATION",
                    MigrationState.REQUESTED,
                    plan.estimatedTransferBytes(),
                    0L,
                    1,
                    retries,
                    null,
                    now,
                    now,
                    null
            );

            migrations.put(migrationId, initial);
            latestMigrationByWorkload.put(workloadId, migrationId);

            MigrationRecord result = migrationExecutor.execute(initial, plan);
            migrations.put(migrationId, result);
            return result;
        } finally {
            lock.unlock();
        }
    }

    public MigrationRecord retryMigration(UUID migrationId, UUID fallbackTargetNodeId) {
        MigrationRecord existing = getMigration(migrationId);
        ReentrantLock lock = lockFor(existing.workloadId());
        lock.lock();
        try {
            MigrationRecord current = getMigration(migrationId);
            MigrationRecord retried = recoveryService.recoverOrRetry(
                    current,
                    fallbackTargetNodeId,
                    current.transferredBytes(),
                    false
            );
            migrations.put(migrationId, retried);
            return retried;
        } finally {
            lock.unlock();
        }
    }

    public MigrationRecord getMigration(UUID migrationId) {
        MigrationRecord record = migrations.get(migrationId);
        if (record == null) {
            throw new NoSuchElementException("Migration not found: " + migrationId);
        }
        return record;
    }

    public Collection<MigrationRecord> listMigrations() {
        return migrations.values();
    }
}