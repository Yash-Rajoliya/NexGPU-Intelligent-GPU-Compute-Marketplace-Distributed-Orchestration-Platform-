package com.dgcm.scheduler.scoring;

import com.dgcm.scheduler.placement.PlacementConstraints;
import org.springframework.stereotype.Component;

@Component
public class NodeScorer {

    private static final double WEIGHT_LOCALITY = 0.40;
    private static final double WEIGHT_RELIABILITY = 0.35;
    private static final double WEIGHT_COST = 0.25;

    private final CostScorer costScorer;
    private final LocalityScorer localityScorer;
    private final ReliabilityScorer reliabilityScorer;

    public NodeScorer(
            CostScorer costScorer,
            LocalityScorer localityScorer,
            ReliabilityScorer reliabilityScorer
    ) {
        this.costScorer = costScorer;
        this.localityScorer = localityScorer;
        this.reliabilityScorer = reliabilityScorer;
    }

    public double scoreNode(PlacementConstraints constraints, PlacementConstraints.NodeCandidate node) {
        double locality = localityScorer.score(constraints, node);
        double reliability = reliabilityScorer.score(constraints, node);
        double cost = costScorer.score(constraints, node);

        double weighted = (locality * WEIGHT_LOCALITY)
                + (reliability * WEIGHT_RELIABILITY)
                + (cost * WEIGHT_COST);
        return Math.round(weighted * 100.0) / 100.0;
    }
}