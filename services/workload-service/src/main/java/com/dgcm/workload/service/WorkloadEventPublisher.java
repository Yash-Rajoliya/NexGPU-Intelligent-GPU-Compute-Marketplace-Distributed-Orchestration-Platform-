package com.dgcm.workload.service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadStatus;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class WorkloadEventPublisher {

    public static final String SUBMITTED =
        "workload.submitted.v1";

    public static final String CANCELLED =
        "workload.cancelled.v1";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public WorkloadEventPublisher(
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishSubmitted(
            Workload workload,
            UUID submittedBy,
            List<String> preferredRegions,
            List<String> requiredGpuModels) {

        Map<String, Object> event = Map.of(
            "eventType", SUBMITTED,
            "eventId", UUID.randomUUID().toString(),
            "occurredAt", Instant.now().toString(),
            "tenantId", workload.getTenantId().toString(),
            "workloadId", workload.getId().toString(),
            "submittedBy", submittedBy.toString(),
            "name", workload.getName(),
            "priority", workload.getPriority().name(),
            "gpuCount", workload.getGpuCount(),
            "gpuMemoryMb", workload.getGpuMemoryMb(),
            "cpuMillicores", workload.getCpuMillicores(),
            "memoryMb", workload.getMemoryMb(),
            "storageMb", workload.getStorageMb(),
            "preferredRegions",
            preferredRegions == null
                ? List.of()
                : List.copyOf(preferredRegions),
            "requiredGpuModels",
            requiredGpuModels == null
                ? List.of()
                : List.copyOf(requiredGpuModels)
        );

        kafkaTemplate.send(
            SUBMITTED,
            workload.getId().toString(),
            event);
    }

    public void publishCancelled(
            Workload workload,
            WorkloadStatus previousStatus) {

        Map<String, Object> event = Map.of(
            "eventType", CANCELLED,
            "eventId", UUID.randomUUID().toString(),
            "occurredAt", Instant.now().toString(),
            "tenantId", workload.getTenantId().toString(),
            "workloadId", workload.getId().toString(),
            "previousStatus", previousStatus.name(),
            "status", WorkloadStatus.CANCELLED.name()
        );

        kafkaTemplate.send(
            CANCELLED,
            workload.getId().toString(),
            event);
    }
}