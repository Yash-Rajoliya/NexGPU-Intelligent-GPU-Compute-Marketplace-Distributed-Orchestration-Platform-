package com.dgcm.capacity.events;

import com.dgcm.capacity.domain.ComputeNode;
import com.dgcm.capacity.domain.GpuDevice;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class CapacityEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(CapacityEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String capacityTopic;

    public CapacityEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${dgcm.kafka.topics.capacity-events:dgcm.capacity.events}") String capacityTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.capacityTopic = capacityTopic;
    }

    public void publishNodeHealthChanged(ComputeNode node, String previousStatus, List<String> reasons) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("node_id", node.getId().toString());
        data.put("cluster_id", node.getClusterId().toString());
        data.put("provider_id", node.getProviderId().toString());
        data.put("region_code", node.getRegionCode());
        data.put("previous_status", previousStatus);
        data.put("health_status", node.getHealthStatus());
        data.put("health_score", node.getHealthScore());
        data.put("allocatable", node.isAllocatable());
        data.put("reasons", reasons);

        publish("capacity.node.health.changed", node.getId().toString(), data);
    }

    public void publishGpuFaultDetected(GpuDevice gpu, String faultCode, String severity) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("gpu_id", gpu.getId().toString());
        data.put("gpu_uuid", gpu.getGpuUuid());
        data.put("node_id", gpu.getNodeId().toString());
        data.put("cluster_id", gpu.getClusterId().toString());
        data.put("provider_id", gpu.getProviderId().toString());
        data.put("gpu_model", gpu.getGpuModel());
        data.put("fault_code", faultCode);
        data.put("severity", severity);
        data.put("health_state", gpu.getHealthState());

        publish("capacity.gpu.fault.detected", gpu.getId().toString(), data);
    }

    public void publishCapacityUpdated(String regionCode, String gpuModel, int totalGpus, int availableGpus) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("region_code", regionCode);
        data.put("gpu_model", gpuModel);
        data.put("total_gpus", totalGpus);
        data.put("available_gpus", availableGpus);

        publish("capacity.inventory.updated", regionCode + ":" + gpuModel, data);
    }

    private void publish(String eventType, String key, Map<String, Object> data) {
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("event_id", UUID.randomUUID().toString());
        envelope.put("event_type", eventType);
        envelope.put("schema_version", "v1.0.0");
        envelope.put("occurred_at", Instant.now().toString());
        envelope.put("source_service", "capacity-service");
        envelope.put("data", data);

        try {
            String payload = objectMapper.writeValueAsString(envelope);
            if (kafkaTemplate != null) {
                kafkaTemplate.send(capacityTopic, key, payload);
            }
        } catch (JsonProcessingException ex) {
            log.error("Failed to publish capacity event type={} key={}", eventType, key, ex);
        }
    }
}