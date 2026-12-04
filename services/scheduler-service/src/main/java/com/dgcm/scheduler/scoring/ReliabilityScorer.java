package com.dgcm.scheduler.scoring;

import com.dgcm.scheduler.placement.PlacementConstraints;
import org.springframework.stereotype.Component;

@Component
public class ReliabilityScorer {

    public double score(PlacementConstraints constraints, PlacementConstraints.NodeCandidate node) {
        if (!node.healthy() || !node.allocatable()) {
            return 0.0;
        }
        double baseHealth = Math.max(0.0, Math.min(100.0, node.healthScore()));
        // Non-preemptible workloads strongly prefer nodes with >= 90 health score
        if (!constraints.preemptible() && baseHealth < 85.0) {
            return baseHealth * 0.75;
        }
        return baseHealth;
    }
}