package com.dgcm.scheduler;

import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.placement.PlacementDecision;
import com.dgcm.scheduler.scheduling.BinPackingEngine;
import com.dgcm.scheduler.scoring.CostScorer;
import com.dgcm.scheduler.scoring.LocalityScorer;
import com.dgcm.scheduler.scoring.NodeScorer;
import com.dgcm.scheduler.scoring.ReliabilityScorer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BinPackingEngineTest {

    private BinPackingEngine binPackingEngine;

    @BeforeEach
    void setUp() {
        NodeScorer nodeScorer = new NodeScorer(
                new CostScorer(),
                new LocalityScorer(),
                new ReliabilityScorer()
        );
        binPackingEngine = new BinPackingEngine(nodeScorer);
    }

    @Test
    void selectsTightestFittingSingleNodeToMinimizeFragmentation() {
        PlacementConstraints constraints = new PlacementConstraints(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "H100-SXM5",
                4,
                81920L,
                16000,
                65536L,
                "us-east-1",
                null,
                false,
                true,
                50,
                new BigDecimal("4.00"),
                null
        );

        PlacementConstraints.NodeCandidate eightFree = candidate(UUID.randomUUID(), 8, 8, "3.00");
        PlacementConstraints.NodeCandidate fourFree = candidate(UUID.randomUUID(), 8, 4, "3.00");

        List<PlacementDecision.NodeAllocation> result = binPackingEngine.pack(
                constraints,
                List.of(eightFree, fourFree)
        );

        assertEquals(1, result.size());
        assertEquals(fourFree.nodeId(), result.get(0).nodeId());
        assertEquals(4, result.get(0).gpuCount());
    }

    private PlacementConstraints.NodeCandidate candidate(UUID clusterId, int total, int avail, String price) {
        return new PlacementConstraints.NodeCandidate(
                UUID.randomUUID(),
                clusterId,
                UUID.randomUUID(),
                "us-east-1",
                "rack-1",
                "H100-SXM5",
                "nvlink",
                total,
                avail,
                81920L,
                64000,
                524288L,
                new BigDecimal(price),
                98.0,
                true,
                true,
                List.of()
        );
    }
}