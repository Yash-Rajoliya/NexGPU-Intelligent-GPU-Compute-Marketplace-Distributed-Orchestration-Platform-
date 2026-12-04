package com.dgcm.scheduler.service;

import com.dgcm.scheduler.domain.Placement;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class SchedulerEventPublisher {
    private final KafkaTemplate<String, Object> kafka;

    public SchedulerEventPublisher(KafkaTemplate<String, Object> kafka) {
        this.kafka = kafka;
    }

    public void publishPlacementCreated(Placement placement, String strategy) {
        Map<String, Object> event = Map.of(
            "eventId", UUID.randomUUID().toString(),
            "eventType", "scheduler.placement-created",
            "occurredAt", Instant.now().toString(),
            "placementId", placement.getPlacementId().toString(),
            "workloadId", placement.getWorkloadId().toString(),
            "tenantId", placement.getTenantId().toString(),
            "clusterId", placement.getClusterId().toString(),
            "gpuModel", placement.getGpuModel(),
            "gpuCount", placement.getGpuCount(),
            "strategy", strategy,
            "hourlyPrice", placement.getHourlyPrice().toPlainString()
        );
        kafka.send("scheduler.placement-created", placement.getWorkloadId().toString(), event);
    }

    public void publishPlacementFailed(UUID workloadId, String reason) {
        Map<String, Object> event = Map.of(
            "eventId", UUID.randomUUID().toString(),
            "eventType", "scheduler.placement-failed",
            "occurredAt", Instant.now().toString(),
            "workloadId", workloadId.toString(),
            "reason", reason == null ? "unspecified" : reason
        );
        kafka.send("scheduler.placement-failed", workloadId.toString(), event);
    }
}