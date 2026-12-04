package com.dgcm.checkpoint.service;

import com.dgcm.checkpoint.domain.Checkpoint;
import com.dgcm.checkpoint.domain.CheckpointStatus;
import com.dgcm.checkpoint.domain.Migration;
import com.dgcm.checkpoint.repository.CheckpointRepository;
import com.dgcm.checkpoint.repository.MigrationRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MigrationService {

    private final CheckpointRepository checkpoints;
    private final MigrationRepository migrations;
    private final CheckpointEventPublisher events;

    public MigrationService(
            CheckpointRepository checkpoints,
            MigrationRepository migrations,
            CheckpointEventPublisher events) {
        this.checkpoints = checkpoints;
        this.migrations = migrations;
        this.events = events;
    }

    @Transactional
    public Migration request(
            UUID tenantId,
            UUID workloadId,
            UUID checkpointId,
            UUID sourceClusterId,
            UUID targetClusterId) {
        Checkpoint checkpoint = checkpoints.findByIdAndTenantId(
                        checkpointId, tenantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Checkpoint not found"));

        if (!checkpoint.getWorkloadId().equals(workloadId)) {
            throw new IllegalArgumentException(
                    "Checkpoint does not belong to this workload");
        }
        if (checkpoint.getStatus() != CheckpointStatus.AVAILABLE) {
            throw new IllegalStateException("Checkpoint is not available");
        }

        Migration migration = Migration.create(
                UUID.randomUUID(), tenantId, workloadId, checkpointId,
                sourceClusterId, targetClusterId);

        Migration saved = migrations.save(migration);
        events.publishMigrationRequested(saved);
        return saved;
    }

    @Transactional
    public Migration start(UUID tenantId, UUID migrationId) {
        Migration migration = getRequired(tenantId, migrationId);
        migration.markInProgress();
        Migration saved = migrations.save(migration);
        events.publishMigrationStarted(saved);
        return saved;
    }

    @Transactional
    public Migration complete(UUID tenantId, UUID migrationId) {
        Migration migration = getRequired(tenantId, migrationId);
        migration.markCompleted();
        Migration saved = migrations.save(migration);
        events.publishMigrationCompleted(saved);
        return saved;
    }

    @Transactional
    public Migration fail(
            UUID tenantId, UUID migrationId, String reason) {
        Migration migration = getRequired(tenantId, migrationId);
        migration.markFailed(reason);
        Migration saved = migrations.save(migration);
        events.publishMigrationFailed(saved);
        return saved;
    }

    public Migration getRequired(UUID tenantId, UUID migrationId) {
        return migrations.findByIdAndTenantId(migrationId, tenantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Migration not found: " + migrationId));
    }
}