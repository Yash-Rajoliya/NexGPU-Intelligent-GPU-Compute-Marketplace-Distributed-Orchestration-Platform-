package com.dgcm.checkpoint.events;

import com.dgcm.checkpoint.storage.CheckpointRepository.CheckpointRecord;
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
public class CheckpointEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(CheckpointEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String checkpointTopic;

    public CheckpointEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${dgcm.kafka.topics.checkpoint-events:dgcm.checkpoint.events}") String checkpointTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.checkpointTopic = checkpointTopic;
    }

    public void publishCheckpointCreated(CheckpointRecord record) {
        publishCheckpointEvent("checkpoint.created", record);
    }

    public void publishCheckpointVerified(CheckpointRecord record) {
        publishCheckpointEvent("checkpoint.verified", record);
    }

    public void publishCheckpointFailed(CheckpointRecord record, String reason) {
        Map<String, Object> data = toPayload(record);
        data.put("reason", reason);
        send("checkpoint.failed", record.getWorkloadId().toString(), record.getTenantId().toString(), data);
    }

    private void publishCheckpointEvent(String eventType, CheckpointRecord record) {
        send(eventType, record.getWorkloadId().toString(), record.getTenantId().toString(), toPayload(record));
    }

    private Map<String, Object> toPayload(CheckpointRecord record) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("checkpoint_id", record.getId().toString());
        data.put("workload_id", record.getWorkloadId().toString());
        data.put("epoch", record.getEpoch());
        data.put("step_number", record.getStepNumber());
        data.put("storage_uri", record.getStorageUri());
        data.put("checksum_sha256", record.getChecksumSha256());
        data.put("size_bytes", record.getSizeBytes());
        data.put("status", record.getStatus());
        return data;
    }

    private void send(String eventType, String key, String tenantId, Map<String, Object> data) {
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("event_id", UUID.randomUUID().toString());
        envelope.put("event_type", eventType);
        envelope.put("schema_version", "v1.0.0");
        envelope.put("occurred_at", Instant.now().toString());
        envelope.put("source_service", "checkpoint-service");
        envelope.put("tenant_id", tenantId);
        envelope.put("data", data);

        try {
            String json = objectMapper.writeValueAsString(envelope);
            if (kafkaTemplate != null) {
                kafkaTemplate.send(checkpointTopic, key, json);
            }
        } catch (JsonProcessingException ex) {
            log.error("Failed to publish checkpoint event type={} key={}", eventType, key, ex);
        }
    }
}