package com.dgcm.scheduler;

import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.placement.PlacementDecision;
import com.dgcm.scheduler.scheduling.BinPackingEngine;
import com.dgcm.scheduler.scheduling.GangScheduler;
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

class GangSchedulerTest {

    private GangScheduler gangScheduler;

    @BeforeEach
    void setUp() {
        NodeScorer scorer = new NodeScorer(new CostScorer(), new LocalityScorer(), new ReliabilityScorer());
        gangScheduler = new GangScheduler(new BinPackingEngine(scorer));
    }

    @Test
    void coSchedulesGangWithinSingleClusterAndRejectsCrossClusterSplit() {
        PlacementConstraints gangRequest = new PlacementConstraints(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "H100-SXM5",
                8,
                81920L,
                32000,
                131072L,
                "us-east-1",
                "nvlink",
                true,
                false,
                80,
                new BigDecimal("5.00"),
                null
        );

        UUID clusterA = UUID.randomUUID();
        UUID clusterB = UUID.randomUUID();

        PlacementConstraints.NodeCandidate cA1 = nodeInCluster(clusterA, "rack-1", 4);
        PlacementConstraints.NodeCandidate cB1 = nodeInCluster(clusterB, "rack-1", 4);

        // Cannot fit 8 GPUs in a single cluster when split 4 + 4 across different clusters
        List<PlacementDecision.NodeAllocation> splitAttempt = gangScheduler.scheduleGang(
                gangRequest,
                List.of(cA1, cB1)
        );
        assertTrue(splitAttempt.isEmpty());

        // Succeeds when two 4-GPU nodes reside in the same cluster
        PlacementConstraints.NodeCandidate cA2 = nodeInCluster(clusterA, "rack-1", 4);
        List<PlacementDecision.NodeAllocation> validGang = gangScheduler.scheduleGang(
                gangRequest,
                List.of(cA1, cA2, cB1)
        );
        assertEquals(2, validGang.size());
        assertEquals(8, validGang.stream().mapToInt(PlacementDecision.NodeAllocation::gpuCount).sum());
        assertTrue(validGang.stream().allMatch(a -> a.clusterId().equals(clusterA)));
    }

    private PlacementConstraints.NodeCandidate nodeInCluster(UUID clusterId, String rackId, int avail) {
        return new PlacementConstraints.NodeCandidate(
                UUID.randomUUID(),
                clusterId,
                UUID.randomUUID(),
                "us-east-1",
                rackId,
                "H100-SXM5",
                "nvlink",
                8,
                avail,
                81920L,
                64000,
                524288L,
                new BigDecimal("3.50"),
                99.0,
                true,
                true,
                List.of()
        );
    }
}