package com.dgcm.scheduler.scoring;

import com.dgcm.scheduler.placement.PlacementConstraints;
import org.springframework.stereotype.Component;

@Component
public class LocalityScorer {

    public double score(PlacementConstraints constraints, PlacementConstraints.NodeCandidate node) {
        double score = 50.0;

        if (constraints.preferredRegion() != null && node.regionCode() != null) {
            if (constraints.preferredRegion().equalsIgnoreCase(node.regionCode())) {
                score += 25.0;
            } else {
                score -= 25.0;
            }
        } else {
            score += 10.0;
        }

        // Prefer single-node fit to maximize NVLink/PCIe locality
        if (node.availableGpus() >= constraints.requiredGpus()) {
            score += 20.0;
            // Tight packing bonus (minimal leftover fragmentation)
            int leftover = node.availableGpus() - constraints.requiredGpus();
            if (leftover == 0) {
                score += 5.0;
            }
        } else if (node.totalGpus() >= 8) {
            score += 5.0;
        }

        return Math.max(0.0, Math.min(100.0, score));
    }
}