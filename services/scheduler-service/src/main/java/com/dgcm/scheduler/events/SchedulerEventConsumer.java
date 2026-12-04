package com.dgcm.scheduler.events;

import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.queues.FairQueueManager;
import com.dgcm.scheduler.queues.PriorityQueueManager;
import com.dgcm.scheduler.scheduling.SchedulingEngine;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SchedulerEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(SchedulerEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final SchedulingEngine schedulingEngine;
    private final PriorityQueueManager priorityQueueManager;
    private final FairQueueManager fairQueueManager;

    public SchedulerEventConsumer(
            ObjectMapper objectMapper,
            SchedulingEngine schedulingEngine,
            PriorityQueueManager priorityQueueManager,
            FairQueueManager fairQueueManager
    ) {
        this.objectMapper = objectMapper;
        this.schedulingEngine = schedulingEngine;
        this.priorityQueueManager = priorityQueueManager;
        this.fairQueueManager = fairQueueManager;
    }

    @KafkaListener(
            topics = "${dgcm.kafka.topics.workload-events:dgcm.workload.events}",
            groupId = "${spring.application.name:dgcm-scheduler-service}"
    )
    public void onWorkloadEvent(String rawPayload) {
        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            String eventType = root.path("event_type").asText("");
            String workloadIdRaw = root.path("workload_id").asText(null);
            String tenantIdRaw = root.path("tenant_id").asText(null);
            JsonNode data = root.path("data");

            if (workloadIdRaw == null) {
                return;
            }
            UUID workloadId = UUID.fromString(workloadIdRaw);
            UUID tenantId = tenantIdRaw != null ? UUID.fromString(tenantIdRaw) : null;

            switch (eventType) {
                case "workload.validated" -> {
                    if (tenantId == null) {
                        return;
                    }
                    int gpuCount = Math.max(1, data.path("gpu_count").asInt(1));
                    long minMem = Math.max(0L, data.path("min_gpu_memory_mib").asLong(0L));
                    int cpuMillicores = Math.max(0, data.path("required_cpu_millicores").asInt(4000));
                    long ramMb = Math.max(0L, data.path("required_memory_mb").asLong(16384L));
                    String model = data.path("gpu_model").asText("H100-SXM5");
                    String interconnect = data.path("required_interconnect").asText(null);
                    int priority = data.path("priority_score").asInt(50);

                    PlacementConstraints constraints = new PlacementConstraints(
                            workloadId,
                            tenantId,
                            model,
                            gpuCount,
                            minMem,
                            cpuMillicores,
                            ramMb,
                            data.path("preferred_region").asText(null),
                            interconnect,
                            gpuCount > 1,
                            data.path("preemptible").asBoolean(true),
                            priority,
                            null,
                            null
                    );
                    schedulingEngine.enqueueWorkload(constraints);
                }
                case "workload.cancelled", "workload.completed", "workload.failed" -> {
                    priorityQueueManager.remove(workloadId);
                    fairQueueManager.releaseWorkloadAllocation(workloadId);
                    int releasedGpus = data.path("gpu_count").asInt(0);
                    if (releasedGpus > 0 && tenantId != null) {
                        fairQueueManager.releaseAllocation(tenantId, releasedGpus);
                    }
                }
                default -> log.debug("Ignoring workload event type={}", eventType);
            }
        } catch (Exception ex) {
            log.error("Failed to process inbound workload event in scheduler", ex);
        }
    }
}