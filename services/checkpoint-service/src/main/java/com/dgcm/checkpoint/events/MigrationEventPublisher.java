package com.dgcm.checkpoint.events;

import com.dgcm.checkpoint.migration.MigrationStateMachine.MigrationRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class MigrationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(MigrationEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String migrationTopic;

    public MigrationEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${dgcm.kafka.topics.migration-events:dgcm.migration.events}") String migrationTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.migrationTopic = migrationTopic;
    }

    public void publishMigrationState(String eventType, MigrationRecord migration) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("migration_id", migration.migrationId().toString());
        data.put("workload_id", migration.workloadId().toString());
        data.put("checkpoint_id", migration.checkpointId() != null ? migration.checkpointId().toString() : null);
        data.put("source_node_id", migration.sourceNodeId() != null ? migration.sourceNodeId().toString() : null);
        data.put("target_node_id", migration.targetNodeId() != null ? migration.targetNodeId().toString() : null);
        data.put("state", migration.state().name());
        data.put("transferred_bytes", migration.transferredBytes());
        data.put("total_bytes", migration.totalBytes());
        data.put("attempt_count", migration.attemptCount());
        if (migration.failureReason() != null) {
            data.put("failure_reason", migration.failureReason());
        }

        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("event_id", UUID.randomUUID().toString());
        envelope.put("event_type", eventType);
        envelope.put("schema_version", "v1.0.0");
        envelope.put("occurred_at", Instant.now().toString());
        envelope.put("source_service", "checkpoint-service");
        envelope.put("tenant_id", migration.tenantId() != null ? migration.tenantId().toString() : null);
        envelope.put("data", data);

        try {
            String json = objectMapper.writeValueAsString(envelope);
            if (kafkaTemplate != null) {
                kafkaTemplate.send(migrationTopic, migration.workloadId().toString(), json);
            }
        } catch (JsonProcessingException ex) {
            log.error("Failed to publish migration event type={} migrationId={}", eventType, migration.migrationId(), ex);
        }
    }
}