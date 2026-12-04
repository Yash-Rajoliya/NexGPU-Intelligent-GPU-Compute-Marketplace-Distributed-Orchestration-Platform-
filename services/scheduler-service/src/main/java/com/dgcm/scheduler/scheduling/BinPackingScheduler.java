package com.dgcm.scheduler.api.scheduling;

import com.dgcm.scheduler.api.model.PlacementRequest;
import com.dgcm.scheduler.api.model.PlacementRequest.Candidate;
import java.util.Comparator;
import org.springframework.stereotype.Component;

/**
 * Best-fit bin packing minimizes the remaining GPU capacity after placement,
 * reducing fragmentation while respecting workload constraints.
 */
@Component
public class BinPackingScheduler {

    public Candidate select(PlacementRequest request) {
        if (request == null || request.candidates() == null) {
            throw new IllegalArgumentException("Placement request and candidates are required");
        }

        return request.candidates().stream()
            .filter(c -> c != null && c.clusterId() != null)
            .filter(c -> c.gpuModel().equalsIgnoreCase(request.gpuModel()))
            .filter(c -> c.availableGpuCount() >= request.gpuCount())
            .filter(c -> c.hourlyPrice().compareTo(request.maxHourlyPrice()) <= 0)
            .filter(c -> request.region() == null
                || request.region().equalsIgnoreCase(c.region()))
            .min(Comparator
                .comparingInt((Candidate c) -> c.availableGpuCount() - request.gpuCount())
                .thenComparing(Candidate::hourlyPrice)
                .thenComparing(Candidate::clusterId))
            .orElseThrow(() -> new IllegalStateException("No eligible bin-packing candidate"));
    }
}