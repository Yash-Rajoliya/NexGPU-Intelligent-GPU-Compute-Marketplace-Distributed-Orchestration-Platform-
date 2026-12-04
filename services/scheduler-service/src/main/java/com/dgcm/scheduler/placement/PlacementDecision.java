package com.dgcm.scheduler.placement;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PlacementDecision(
        UUID placementId,
        UUID workloadId,
        UUID tenantId,
        String status,
        String strategy,
        int totalAssignedGpus,
        BigDecimal agreedPricePerGpuHour,
        double compositeScore,
        List<NodeAllocation> allocations,
        List<UUID> preemptedWorkloadIds,
        String failureReason,
        Instant decidedAt
) {
    public record NodeAllocation(
            UUID nodeId,
            UUID clusterId,
            UUID providerId,
            String regionCode,
            int gpuCount,
            BigDecimal pricePerGpuHour,
            double nodeScore
    ) {}

    public static PlacementDecision placed(
            UUID workloadId,
            UUID tenantId,
            String strategy,
            List<NodeAllocation> allocations,
            List<UUID> preemptedWorkloadIds,
            double compositeScore
    ) {
        int totalGpus = allocations.stream().mapToInt(NodeAllocation::gpuCount).sum();
        BigDecimal maxPrice = allocations.stream()
                .map(NodeAllocation::pricePerGpuHour)
                .filter(p -> p != null)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        return new PlacementDecision(
                UUID.randomUUID(),
                workloadId,
                tenantId,
                "PLACED",
                strategy,
                totalGpus,
                maxPrice,
                compositeScore,
                List.copyOf(allocations),
                preemptedWorkloadIds != null ? List.copyOf(preemptedWorkloadIds) : List.of(),
                null,
                Instant.now()
        );
    }

    public static PlacementDecision unschedulable(
            UUID workloadId,
            UUID tenantId,
            String strategy,
            String reason
    ) {
        return new PlacementDecision(
                UUID.randomUUID(),
                workloadId,
                tenantId,
                "UNSCHEDULABLE",
                strategy,
                0,
                BigDecimal.ZERO,
                0.0,
                List.of(),
                List.of(),
                reason,
                Instant.now()
        );
    }

    public boolean isPlaced() {
        return "PLACED".equalsIgnoreCase(status);
    }
}