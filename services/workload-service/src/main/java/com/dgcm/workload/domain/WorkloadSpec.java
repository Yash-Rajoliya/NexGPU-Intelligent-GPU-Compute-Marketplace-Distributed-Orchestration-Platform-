package com.dgcm.workload.domain;

import com.dgcm.workload.api.model.WorkloadSubmitRequest;
import com.dgcm.workload.exception.InvalidWorkloadException;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record WorkloadSpec(
        String name,
        String containerImage,
        List<String> command,
        List<String> args,
        Map<String, String> environment,
        Map<String, String> labels,
        WorkloadPriority priority,
        ResourceRequirement resources,
        Instant deadline,
        Integer maxRuntimeMinutes,
        boolean preemptible,
        boolean checkpointEnabled,
        String preferredRegion
) {
    public WorkloadSpec {
        command = command != null ? List.copyOf(command) : List.of();
        args = args != null ? List.copyOf(args) : List.of();
        environment = environment != null ? Map.copyOf(environment) : Map.of();
        labels = labels != null ? Map.copyOf(labels) : Map.of();
        priority = priority != null ? priority : WorkloadPriority.NORMAL;
        resources = resources != null ? resources : ResourceRequirement.of(0, null, 0L, 1000, 2048L, 0L);
        preferredRegion = (preferredRegion != null && !preferredRegion.isBlank()) ? preferredRegion.trim() : null;
    }

    public static WorkloadSpec fromRequest(WorkloadSubmitRequest request) {
        if (request == null) {
            throw new InvalidWorkloadException("Workload submit request must not be null");
        }
        ResourceRequirement req = ResourceRequirement.of(
                request.gpuCount(),
                request.gpuModel(),
                request.gpuMemoryMb(),
                request.cpuMillicores(),
                request.memoryMb(),
                request.storageMb()
        );
        return new WorkloadSpec(
                request.name() != null ? request.name().trim() : null,
                request.containerImage() != null ? request.containerImage().trim() : null,
                request.command(),
                request.args(),
                request.environment(),
                request.labels(),
                request.priority(),
                req,
                request.deadline(),
                request.maxRuntimeMinutes(),
                request.preemptible(),
                request.checkpointEnabled(),
                request.preferredRegion()
        );
    }

    public int gpuCount() {
        return resources.gpu().count();
    }

    public String gpuModel() {
        return resources.gpu().model();
    }

    public long gpuMemoryMb() {
        return resources.gpu().minMemoryMb();
    }

    public int cpuMillicores() {
        return resources.cpuMillicores();
    }

    public long memoryMb() {
        return resources.memoryMb();
    }

    public long storageMb() {
        return resources.storageMb();
    }

    public void validateBasicStructure() {
        if (name == null || name.isBlank()) {
            throw new InvalidWorkloadException("Workload name must not be blank");
        }
        if (name.length() > 128 || !name.matches("^[a-zA-Z0-9._-]+$")) {
            throw new InvalidWorkloadException(
                    "Workload name must be 1-128 chars containing only letters, digits, '.', '_', or '-'"
            );
        }
        if (containerImage == null || containerImage.isBlank()) {
            throw new InvalidWorkloadException("Container image must not be blank");
        }
        if (containerImage.length() > 512) {
            throw new InvalidWorkloadException("Container image exceeds maximum length of 512 characters");
        }
        if (deadline != null && !deadline.isAfter(Instant.now())) {
            throw new InvalidWorkloadException("Workload deadline must be in the future");
        }
        if (maxRuntimeMinutes != null && maxRuntimeMinutes <= 0) {
            throw new InvalidWorkloadException("maxRuntimeMinutes must be greater than 0");
        }
        resources.validate();
    }
}