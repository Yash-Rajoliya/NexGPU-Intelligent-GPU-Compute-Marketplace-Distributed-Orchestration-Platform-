package com.dgcm.workload.messaging;

import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadStatus;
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
public class WorkloadEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(WorkloadEventPublisher.class);
    private static final String SCHEMA_VERSION = "v1.0.0";
    private static final String SOURCE_SERVICE = "workload-service";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String workloadTopic;

    public WorkloadEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${dgcm.kafka.topics.workload-events:dgcm.workload.events}") String workloadTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.workloadTopic = workloadTopic;
    }

    public void publishWorkloadSubmitted(Workload workload, UUID submittedByUserId) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("submitted_by_user_id", submittedByUserId != null ? submittedByUserId.toString() : null);
        data.put("name", workload.getName());
        data.put("image", workload.getContainerImage());
        data.put("gpu_count", workload.getGpuCount());
        data.put("min_gpu_memory_mib", workload.getGpuMemoryMb());
        data.put("priority", workload.getPriority().name());
        data.put("checkpoint_policy", workload.isCheckpointEnabled() ? "PERIODIC_AND_ON_PREEMPTION" : "DISABLED");
        data.put("deadline_at", workload.getDeadline() != null ? workload.getDeadline().toString() : null);

        publishEnvelope("workload.submitted", workload, null, data);
    }

    public void publishWorkloadValidated(Workload workload) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("validated_by_service", SOURCE_SERVICE);
        data.put("status", WorkloadStatus.QUEUED.name());
        data.put("quota_checked", true);
        data.put("checkpoint_enabled", workload.isCheckpointEnabled());

        publishEnvelope("workload.validated", workload, null, data);
    }

    public void publishWorkloadCancelled(Workload workload, String cancelledBy, String reason, String idempotencyKey) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("placement_id", workload.getPlacementId() != null ? workload.getPlacementId().toString() : null);
        data.put("cancelled_by", cancelledBy);
        data.put("reason", reason);
        data.put("checkpoint_saved", false);
        data.put("cancelled_at", Instant.now().toString());
        data.put("status", WorkloadStatus.CANCELLED.name());

        publishEnvelope("workload.cancelled", workload, idempotencyKey, data);
    }

    public void publishWorkloadStatusChanged(
            Workload workload,
            WorkloadStatus previousStatus,
            WorkloadStatus newStatus,
            String reason
    ) {
        String eventType = switch (newStatus) {
            case RESERVED, SCHEDULING -> "workload.scheduled";
            case RUNNING -> "workload.started";
            case COMPLETED -> "workload.completed";
            case FAILED, PREEMPTED -> "workload.failed";
            case CANCELLED -> "workload.cancelled";
            default -> "workload.status.changed";
        };

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("previous_status", previousStatus.name());
        data.put("status", newStatus.name());
        data.put("placement_id", workload.getPlacementId() != null ? workload.getPlacementId().toString() : null);
        if (reason != null && !reason.isBlank()) {
            data.put("reason", reason);
        }
        if (workload.getStartedAt() != null) {
            data.put("started_at", workload.getStartedAt().toString());
        }
        if (workload.getCompletedAt() != null) {
            data.put("completed_at", workload.getCompletedAt().toString());
        }

        publishEnvelope(eventType, workload, null, data);
    }

    private void publishEnvelope(
            String eventType,
            Workload workload,
            String idempotencyKey,
            Map<String, Object> data
    ) {
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("event_id", UUID.randomUUID().toString());
        envelope.put("event_type", eventType);
        envelope.put("schema_version", SCHEMA_VERSION);
        envelope.put("occurred_at", Instant.now().toString());
        envelope.put("idempotency_key", idempotencyKey);
        envelope.put("source_service", SOURCE_SERVICE);
        envelope.put("tenant_id", workload.getTenantId().toString());
        envelope.put("workload_id", workload.getId().toString());
        envelope.put("data", data);

        try {
            String json = objectMapper.writeValueAsString(envelope);
            String key = workload.getId().toString();
            if (kafkaTemplate != null) {
                kafkaTemplate.send(workloadTopic, key, json);
            }
        } catch (JsonProcessingException ex) {
            log.error("Failed to serialize workload event type={} workloadId={}", eventType, workload.getId(), ex);
            throw new IllegalStateException("Failed to serialize workload domain event", ex);
        }
    }
}