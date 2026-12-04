package com.dgcm.scheduler.scoring;

import com.dgcm.scheduler.placement.PlacementConstraints;
import org.springframework.stereotype.Component;

@Component
public class LocalityScorer {

    public double score(PlacementConstraints constraints, PlacementConstraints.NodeCandidate node) {
        double score = 50.0;

        // Region topology affinity
        if (constraints.preferredRegion() != null && node.regionCode() != null) {
            if (constraints.preferredRegion().equalsIgnoreCase(node.regionCode())) {
                score += 20.0;
            } else {
                score -= 25.0;
            }
        } else {
            score += 10.0;
        }

        // Interconnect & rack topology affinity
        if (constraints.requiredInterconnect() != null && node.interconnect() != null
                && constraints.requiredInterconnect().equalsIgnoreCase(node.interconnect())) {
            score += 10.0;
        }
        if (node.rackId() != null && !node.rackId().isBlank()) {
            score += 5.0;
        }

        // GPU memory headroom fit
        if (constraints.minGpuMemoryMb() > 0 && node.gpuMemoryMb() >= constraints.minGpuMemoryMb()) {
            long excessMb = node.gpuMemoryMb() - constraints.minGpuMemoryMb();
            score += excessMb == 0 ? 5.0 : 2.0;
        }

        // Single-node fit & tight bin packing
        if (node.availableGpus() >= constraints.requiredGpus()) {
            score += 15.0;
            int leftover = node.availableGpus() - constraints.requiredGpus();
            if (leftover == 0) {
                score += 5.0;
            }
        }

        return Math.max(0.0, Math.min(100.0, score));
    }
}