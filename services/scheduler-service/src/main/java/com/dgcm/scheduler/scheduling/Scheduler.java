package com.dgcm.scheduler.api.scheduling;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class Scheduler {
    public enum PlacementStatus {
        PLACED, REJECTED, CANCELLED
    }

    public record PlacementRequest(
            UUID workloadId,
            UUID tenantId,
            String gpuModel,
            String region,
            int gpuCount,
            long gpuMemoryMiBPerGpu,
            int cpuMilliCores,
            long memoryMiB,
            int priority,
            Instant deadline,
            Map<String, String> constraints) {}

    public record CapacityCandidate(
            UUID clusterId,
            UUID providerId,
            String gpuModel,
            String region,
            int availableGpuCount,
            long gpuMemoryMiBPerGpu,
            int availableCpuMilliCores,
            long availableMemoryMiB,
            BigDecimal pricePerGpuHour,
            Map<String, String> labels) {}

    public record PlacementDecision(
            UUID placementId,
            UUID workloadId,
            UUID tenantId,
            UUID clusterId,
            UUID providerId,
            String gpuModel,
            String region,
            int gpuCount,
            BigDecimal pricePerGpuHour,
            double score,
            PlacementStatus status,
            String reason,
            Instant createdAt) {}

    private final Map<UUID, PlacementDecision> placements =
            new ConcurrentHashMap<>();

    /**
     * This method is a deterministic scheduling core. The candidate source
     * and durable placement persistence must be integrated before deployment.
     */
    public PlacementDecision schedule(PlacementRequest request) {
        validate(request);

        UUID placementId = UUID.randomUUID();
        PlacementDecision decision = new PlacementDecision(
                placementId, request.workloadId(), request.tenantId(),
                null, null, request.gpuModel(), request.region(),
                request.gpuCount(), null, 0.0, PlacementStatus.REJECTED,
                "No capacity candidate was supplied to the scheduling core",
                Instant.now());

        placements.put(placementId, decision);
        return decision;
    }

    public PlacementDecision place(
            PlacementRequest request,
            java.util.List<CapacityCandidate> candidates) {
        validate(request);

        CapacityCandidate winner = candidates == null ? null : candidates.stream()
                .filter(c -> c.availableGpuCount() >= request.gpuCount())
                .filter(c -> c.gpuModel().equalsIgnoreCase(request.gpuModel()))
                .filter(c -> c.region().equalsIgnoreCase(request.region()))
                .filter(c -> c.gpuMemoryMiBPerGpu() >= request.gpuMemoryMiBPerGpu())
                .filter(c -> c.availableCpuMilliCores() >= request.cpuMilliCores())
                .filter(c -> c.availableMemoryMiB() >= request.memoryMiB())
                .filter(c -> labelsMatch(request.constraints(), c.labels()))
                .min(Comparator
                        .comparing(CapacityCandidate::pricePerGpuHour,
                                Comparator.nullsLast(BigDecimal::compareTo))
                        .thenComparing(CapacityCandidate::clusterId))
                .orElse(null);

        UUID placementId = UUID.randomUUID();
        PlacementDecision decision;

        if (winner == null) {
            decision = new PlacementDecision(
                    placementId, request.workloadId(), request.tenantId(),
                    null, null, request.gpuModel(), request.region(),
                    request.gpuCount(), null, 0.0,
                    PlacementStatus.REJECTED,
                    "No candidate satisfies the resource and constraint requirements",
                    Instant.now());
        } else {
            decision = new PlacementDecision(
                    placementId, request.workloadId(), request.tenantId(),
                    winner.clusterId(), winner.providerId(),
                    winner.gpuModel(), winner.region(), request.gpuCount(),
                    winner.pricePerGpuHour(), 1.0, PlacementStatus.PLACED,
                    "Selected lowest-priced eligible capacity candidate",
                    Instant.now());
        }

        placements.put(placementId, decision);
        return decision;
    }

    public PlacementDecision getPlacement(UUID placementId) {
        PlacementDecision decision = placements.get(placementId);
        if (decision == null) {
            throw new IllegalArgumentException("Placement not found: " + placementId);
        }
        return decision;
    }

    public PlacementDecision cancelPlacement(UUID placementId) {
        PlacementDecision current = getPlacement(placementId);
        if (current.status() != PlacementStatus.PLACED) {
            throw new IllegalStateException("Only placed workloads can be cancelled");
        }

        PlacementDecision cancelled = new PlacementDecision(
                current.placementId(), current.workloadId(), current.tenantId(),
                current.clusterId(), current.providerId(), current.gpuModel(),
                current.region(), current.gpuCount(), current.pricePerGpuHour(),
                current.score(), PlacementStatus.CANCELLED,
                "Placement cancellation requested", Instant.now());
        placements.put(placementId, cancelled);
        return cancelled;
    }

    private static boolean labelsMatch(
            Map<String, String> constraints, Map<String, String> labels) {
        if (constraints == null || constraints.isEmpty()) {
            return true;
        }
        if (labels == null) {
            return false;
        }
        return constraints.entrySet().stream()
                .allMatch(e -> e.getValue().equals(labels.get(e.getKey())));
    }

    private static void validate(PlacementRequest request) {
        if (request == null || request.workloadId() == null
                || request.tenantId() == null
                || request.gpuModel() == null || request.gpuModel().isBlank()
                || request.region() == null || request.region().isBlank()
                || request.gpuCount() < 1
                || request.gpuMemoryMiBPerGpu() < 1
                || request.cpuMilliCores() < 1
                || request.memoryMiB() < 1) {
            throw new IllegalArgumentException("Invalid placement request");
        }
        if (request.deadline() != null
                && !request.deadline().isAfter(Instant.now())) {
            throw new IllegalArgumentException("Workload deadline has already passed");
        }
    }
}