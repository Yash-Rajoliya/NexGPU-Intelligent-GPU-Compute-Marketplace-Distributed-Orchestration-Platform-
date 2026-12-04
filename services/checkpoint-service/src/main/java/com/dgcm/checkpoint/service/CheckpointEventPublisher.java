package com.dgcm.checkpoint.service;

import com.dgcm.checkpoint.domain.Checkpoint;
import com.dgcm.checkpoint.domain.Migration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
public class CheckpointEventPublisher {

    private final KafkaTemplate<String, Object> kafka;
    private final String checkpointTopic;
    private final String migrationTopic;
    private final String recoveryTopic;

    public CheckpointEventPublisher(
            KafkaTemplate<String, Object> kafka,
            @Value("${dgcm.events.topics.checkpoint:checkpoint.events}") String checkpointTopic,
            @Value("${dgcm.events.topics.migration:checkpoint.migrations}") String migrationTopic,
            @Value("${dgcm.events.topics.recovery:checkpoint.recovery}") String recoveryTopic) {
        this.kafka = kafka;
        this.checkpointTopic = checkpointTopic;
        this.migrationTopic = migrationTopic;
        this.recoveryTopic = recoveryTopic;
    }

    public void publishCheckpointCreated(Checkpoint checkpoint) {
        kafka.send(checkpointTopic, checkpoint.getId().toString(), Map.of(
                "eventType", "checkpoint.created",
                "eventId", java.util.UUID.randomUUID().toString(),
                "occurredAt", Instant.now().toString(),
                "tenantId", checkpoint.getTenantId().toString(),
                "checkpointId", checkpoint.getId().toString(),
                "workloadId", checkpoint.getWorkloadId().toString(),
                "status", checkpoint.getStatus().name(),
                "objectKey", checkpoint.getObjectKey(),
                "checksumSha256", checkpoint.getChecksumSha256()));
    }

    public void publishMigrationRequested(Migration migration) {
        publishMigration("migration.requested", migration);
    }

    public void publishMigrationStarted(Migration migration) {
        publishMigration("migration.started", migration);
    }

    public void publishMigrationCompleted(Migration migration) {
        publishMigration("migration.completed", migration);
    }

    public void publishMigrationFailed(Migration migration) {
        publishMigration("migration.failed", migration);
    }

    public void publishRecoveryStarted(Checkpoint checkpoint) {
        kafka.send(recoveryTopic, checkpoint.getId().toString(), Map.of(
                "eventType", "recovery.started",
                "eventId", java.util.UUID.randomUUID().toString(),
                "occurredAt", Instant.now().toString(),
                "tenantId", checkpoint.getTenantId().toString(),
                "checkpointId", checkpoint.getId().toString(),
                "workloadId", checkpoint.getWorkloadId().toString()));
    }

    private void publishMigration(String eventType, Migration migration) {
        kafka.send(migrationTopic, migration.getId().toString(), Map.of(
                "eventType", eventType,
                "eventId", java.util.UUID.randomUUID().toString(),
                "occurredAt", Instant.now().toString(),
                "tenantId", migration.getTenantId().toString(),
                "migrationId", migration.getId().toString(),
                "checkpointId", migration.getCheckpointId().toString(),
                "workloadId", migration.getWorkloadId().toString(),
                "sourceClusterId", migration.getSourceClusterId() == null
                        ? "" : migration.getSourceClusterId().toString(),
                "targetClusterId", migration.getTargetClusterId().toString(),
                "status", migration.getStatus().name()));
    }
}