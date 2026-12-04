package com.dgcm.scheduler.placement;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public record PlacementConstraints(
        UUID workloadId,
        UUID tenantId,
        String gpuModel,
        int requiredGpus,
        long minGpuMemoryMb,
        int requiredCpuMillicores,
        long requiredMemoryMb,
        String preferredRegion,
        String requiredInterconnect,
        boolean gangRequired,
        boolean preemptible,
        int priorityScore,
        BigDecimal maxPricePerGpuHour,
        Instant deadline
) {
    public PlacementConstraints {
        gpuModel = (gpuModel != null && !gpuModel.isBlank()) ? gpuModel.trim() : "H100-SXM5";
        preferredRegion = (preferredRegion != null && !preferredRegion.isBlank())
                ? preferredRegion.trim().toLowerCase(Locale.ROOT)
                : null;
        requiredInterconnect = (requiredInterconnect != null && !requiredInterconnect.isBlank())
                ? requiredInterconnect.trim().toLowerCase(Locale.ROOT)
                : null;
    }

    public boolean requiresRackLocality() {
        return gangRequired && requiredInterconnect != null
                && (requiredInterconnect.contains("nvlink") || requiredInterconnect.equals("rack"));
    }

    public record NodeCandidate(
            UUID nodeId,
            UUID clusterId,
            UUID providerId,
            String regionCode,
            String rackId,
            String gpuModel,
            String interconnect,
            int totalGpus,
            int availableGpus,
            long gpuMemoryMb,
            int availableCpuMillicores,
            long availableMemoryMb,
            BigDecimal hourlyPricePerGpu,
            double healthScore,
            boolean healthy,
            boolean allocatable,
            List<RunningAllocation> runningAllocations
    ) {
        public NodeCandidate {
            runningAllocations = runningAllocations != null ? List.copyOf(runningAllocations) : List.of();
        }
    }

    public record RunningAllocation(
            UUID workloadId,
            UUID tenantId,
            int gpuCount,
            int priorityScore,
            boolean preemptible,
            Instant startedAt
    ) {}
}