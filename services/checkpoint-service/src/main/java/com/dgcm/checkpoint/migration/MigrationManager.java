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

@Service
public class MigrationManager {

    public record StartMigrationRequest(
            UUID workloadId,
            UUID tenantId,
            UUID sourceNodeId,
            UUID targetNodeId,
            String reason
    ) {}

    private final CheckpointMetadataService metadataService;
    private final MigrationPlanner migrationPlanner;
    private final MigrationExecutor migrationExecutor;
    private final MigrationRecoveryService recoveryService;
    private final Map<UUID, MigrationRecord> migrations = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> activeMigrationByWorkload = new ConcurrentHashMap<>();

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

    public MigrationRecord startMigration(StartMigrationRequest request) {
        Objects.requireNonNull(request, "StartMigrationRequest is required");
        UUID workloadId = Objects.requireNonNull(request.workloadId(), "workloadId is required");
        UUID tenantId = Objects.requireNonNull(request.tenantId(), "tenantId is required");

        // Idempotency guard: if workload already has an active or recently completed migration, return it
        UUID existingId = activeMigrationByWorkload.get(workloadId);
        if (existingId != null) {
            MigrationRecord existing = migrations.get(existingId);
            if (existing != null && !existing.state().isTerminal()) {
                return existing;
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
                null,
                now,
                now,
                null
        );

        migrations.put(migrationId, initial);
        activeMigrationByWorkload.put(workloadId, migrationId);

        MigrationRecord result = migrationExecutor.execute(initial, plan);
        migrations.put(migrationId, result);
        if (result.state().isTerminal()) {
            activeMigrationByWorkload.remove(workloadId, migrationId);
        }
        return result;
    }

    public MigrationRecord retryMigration(UUID migrationId, UUID fallbackTargetNodeId) {
        MigrationRecord existing = getMigration(migrationId);
        MigrationRecord retried = recoveryService.retryFailedMigration(existing, fallbackTargetNodeId);
        migrations.put(migrationId, retried);
        return retried;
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