package com.dgcm.scheduler.events;

import com.dgcm.scheduler.placement.PlacementDecision;
import com.dgcm.scheduler.state.CheckpointMigrationState;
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
public class SchedulerEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(SchedulerEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String schedulerTopic;

    public SchedulerEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${dgcm.kafka.topics.scheduler-events:dgcm.scheduler.events}") String schedulerTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.schedulerTopic = schedulerTopic;
    }

    public void publishPlacementDecision(PlacementDecision decision) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("placement_id", decision.placementId().toString());
        data.put("workload_id", decision.workloadId().toString());
        data.put("status", decision.status());
        data.put("strategy", decision.strategy());
        data.put("total_assigned_gpus", decision.totalAssignedGpus());
        data.put("agreed_price_per_gpu_hour", decision.agreedPricePerGpuHour());
        data.put("composite_score", decision.compositeScore());
        data.put("allocations", decision.allocations());
        data.put("preempted_workload_ids", decision.preemptedWorkloadIds());
        if (decision.failureReason() != null) {
            data.put("failure_reason", decision.failureReason());
        }

        String eventType = decision.isPlaced() ? "scheduler.placement.decided" : "scheduler.placement.failed";
        String tenantId = decision.tenantId() != null ? decision.tenantId().toString() : null;
        publish(eventType, decision.workloadId().toString(), tenantId, data);
    }

    public void publishCheckpointMigrationEvent(String eventType, CheckpointMigrationState state) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("migration_id", state.migrationId().toString());
        data.put("workload_id", state.workloadId().toString());
        data.put("phase", state.phase().name());
        data.put("attempt_count", state.attemptCount());
        data.put("max_retries", state.maxRetries());
        data.put("transferred_bytes", state.transferredBytes());
        data.put("total_bytes", state.totalBytes());
        data.put("progress_pct", state.progressPercent());
        if (state.lastError() != null) {
            data.put("error", state.lastError());
        }
        String tenantId = state.tenantId() != null ? state.tenantId().toString() : null;
        publish(eventType, state.workloadId().toString(), tenantId, data);
    }

    private void publish(String eventType, String key, String tenantId, Map<String, Object> data) {
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("event_id", UUID.randomUUID().toString());
        envelope.put("event_type", eventType);
        envelope.put("schema_version", "v1.0.0");
        envelope.put("occurred_at", Instant.now().toString());
        envelope.put("source_service", "scheduler-service");
        if (tenantId != null) {
            envelope.put("tenant_id", tenantId);
        }
        envelope.put("data", data);

        try {
            String json = objectMapper.writeValueAsString(envelope);
            if (kafkaTemplate != null) {
                kafkaTemplate.send(schedulerTopic, key, json);
            }
        } catch (JsonProcessingException ex) {
            log.error("Failed to serialize scheduler event type={} key={}", eventType, key, ex);
        }
    }
}