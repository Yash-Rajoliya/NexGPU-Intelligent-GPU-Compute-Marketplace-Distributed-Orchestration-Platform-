package com.dgcm.workload.messaging;

import com.dgcm.workload.api.model.WorkloadStatusUpdateRequest;
import com.dgcm.workload.application.WorkloadApplicationService;
import com.dgcm.workload.domain.WorkloadStatus;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class WorkloadEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(WorkloadEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final WorkloadApplicationService workloadApplicationService;

    public WorkloadEventConsumer(
            ObjectMapper objectMapper,
            WorkloadApplicationService workloadApplicationService
    ) {
        this.objectMapper = objectMapper;
        this.workloadApplicationService = workloadApplicationService;
    }

    @KafkaListener(
            topics = {
                    "${dgcm.kafka.topics.market-events:dgcm.market.events}",
                    "${dgcm.kafka.topics.runtime-events:dgcm.runtime.events}",
                    "${dgcm.kafka.topics.checkpoint-events:dgcm.checkpoint.events}"
            },
            groupId = "${spring.application.name:dgcm-workload-service}"
    )
    public void onDomainEvent(String rawPayload) {
        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            String eventType = root.path("event_type").asText(root.path("type").asText(""));
            String eventId = root.path("event_id").asText(root.path("id").asText(""));
            JsonNode data = root.path("data");

            String workloadIdRaw = firstNonBlank(
                    root.path("workload_id").asText(null),
                    data.path("workload_id").asText(null)
            );
            String tenantIdRaw = firstNonBlank(
                    root.path("tenant_id").asText(null),
                    data.path("tenant_id").asText(null)
            );

            if (workloadIdRaw == null || tenantIdRaw == null) {
                return;
            }

            UUID workloadId = UUID.fromString(workloadIdRaw);
            UUID tenantId = UUID.fromString(tenantIdRaw);

            switch (eventType) {
                case "market.reservation.created" -> workloadApplicationService.transitionStatus(
                        workloadId,
                        tenantId,
                        new WorkloadStatusUpdateRequest(WorkloadStatus.RESERVED, "Capacity reservation created"),
                        eventId
                );
                case "runtime.workload.started", "workload.started" -> workloadApplicationService.transitionStatus(
                        workloadId,
                        tenantId,
                        new WorkloadStatusUpdateRequest(WorkloadStatus.RUNNING, "Execution started on node"),
                        eventId
                );
                case "runtime.workload.completed", "workload.completed" -> workloadApplicationService.transitionStatus(
                        workloadId,
                        tenantId,
                        new WorkloadStatusUpdateRequest(WorkloadStatus.COMPLETED, "Execution completed"),
                        eventId
                );
                case "runtime.workload.preempted", "capacity.node.unhealthy" -> workloadApplicationService.transitionStatus(
                        workloadId,
                        tenantId,
                        new WorkloadStatusUpdateRequest(WorkloadStatus.PREEMPTED, "Preempted due to node/market event"),
                        eventId
                );
                case "runtime.workload.failed" -> {
                    String failureMessage = data.path("failure_message").asText("Workload runtime failure");
                    workloadApplicationService.transitionStatus(
                            workloadId,
                            tenantId,
                            new WorkloadStatusUpdateRequest(WorkloadStatus.FAILED, failureMessage),
                            eventId
                    );
                }
                default -> log.debug("Ignoring unrelated event_type={} event_id={}", eventType, eventId);
            }
        } catch (Exception ex) {
            log.error("Failed to process inbound workload domain event payload", ex);
        }
    }

    private String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a.trim();
        }
        if (b != null && !b.isBlank()) {
            return b.trim();
        }
        return null;
    }
}