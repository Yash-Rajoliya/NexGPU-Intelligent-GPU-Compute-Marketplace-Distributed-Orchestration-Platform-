package com.dgcm.scheduler.api.scheduling;

import com.dgcm.scheduler.api.model.PlacementRequest;
import com.dgcm.scheduler.api.model.PlacementRequest.Candidate;
import java.util.Comparator;
import org.springframework.stereotype.Component;

/**
 * Prefers candidates that satisfy requested topology constraints.
 * Topology labels are supplied by the capacity discovery layer.
 */
@Component
public class TopologyAwareScheduler {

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
            .filter(c -> request.requiredTopology() == null
                || request.requiredTopology().isEmpty()
                || request.requiredTopology().entrySet().stream().allMatch(e ->
                    e.getValue().equals(c.topologyLabels().get(e.getKey()))))
            .min(Comparator
                .comparingInt((Candidate c) -> c.topologyLabels().size())
                .reversed()
                .thenComparing(Candidate::hourlyPrice)
                .thenComparing(Candidate::clusterId))
            .orElseThrow(() -> new IllegalStateException("No topology-compatible candidate"));
    }
}