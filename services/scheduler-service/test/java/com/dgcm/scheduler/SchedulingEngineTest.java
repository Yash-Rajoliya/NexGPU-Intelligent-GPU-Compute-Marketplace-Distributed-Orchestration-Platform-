package com.dgcm.scheduler;

import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.placement.PlacementDecision;
import com.dgcm.scheduler.placement.PlacementValidator;
import com.dgcm.scheduler.queues.FairQueueManager;
import com.dgcm.scheduler.queues.PriorityQueueManager;
import com.dgcm.scheduler.scheduling.BinPackingEngine;
import com.dgcm.scheduler.scheduling.FairShareScheduler;
import com.dgcm.scheduler.scheduling.GangScheduler;
import com.dgcm.scheduler.scheduling.PlacementEngine;
import com.dgcm.scheduler.scheduling.PreemptionManager;
import com.dgcm.scheduler.scheduling.SchedulingEngine;
import com.dgcm.scheduler.scoring.CostScorer;
import com.dgcm.scheduler.scoring.LocalityScorer;
import com.dgcm.scheduler.scoring.NodeScorer;
import com.dgcm.scheduler.scoring.ReliabilityScorer;
import com.dgcm.scheduler.state.SchedulerState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SchedulingEngineTest {

    private SchedulingEngine schedulingEngine;
    private FairQueueManager fairQueueManager;

    @BeforeEach
    void setUp() {
        NodeScorer nodeScorer = new NodeScorer(new CostScorer(), new LocalityScorer(), new ReliabilityScorer());
        BinPackingEngine binPackingEngine = new BinPackingEngine(nodeScorer);
        PlacementEngine placementEngine = new PlacementEngine(
                new PlacementValidator(),
                binPackingEngine,
                new GangScheduler(binPackingEngine),
                new PreemptionManager()
        );
        fairQueueManager = new FairQueueManager();
        schedulingEngine = new SchedulingEngine(
                new PriorityQueueManager(),
                fairQueueManager,
                new FairShareScheduler(fairQueueManager),
                placementEngine,
                new SchedulerState(),
                null
        );
    }

    @Test
    void schedulesUnderServedTenantFirstInFairShareCycle() {
        UUID heavyTenant = UUID.randomUUID();
        UUID underservedTenant = UUID.randomUUID();

        // Heavy tenant already holds 16 GPUs
        fairQueueManager.recordAllocation(heavyTenant, 16);

        PlacementConstraints heavyReq = request(heavyTenant, 4, 60);
        PlacementConstraints fairReq = request(underservedTenant, 4, 50);

        schedulingEngine.enqueueWorkload(heavyReq);
        schedulingEngine.enqueueWorkload(fairReq);

        // Only 4 GPUs available in pool
        PlacementConstraints.NodeCandidate singleNode = new PlacementConstraints.NodeCandidate(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "us-east-1",
                "rack-1",
                "H100-SXM5",
                "nvlink",
                4,
                4,
                81920L,
                64000,
                524288L,
                new BigDecimal("3.00"),
                99.0,
                true,
                true,
                List.of()
        );

        List<PlacementDecision> results = schedulingEngine.runSchedulingCycle(List.of(singleNode));

        assertEquals(2, results.size());
        assertEquals(underservedTenant, results.get(0).tenantId());
        assertTrue(results.get(0).isPlaced());
        assertEquals(heavyTenant, results.get(1).tenantId());
        assertFalse(results.get(1).isPlaced());
    }

    private PlacementConstraints request(UUID tenantId, int gpus, int priority) {
        return new PlacementConstraints(
                UUID.randomUUID(),
                tenantId,
                "H100-SXM5",
                gpus,
                81920L,
                16000,
                65536L,
                "us-east-1",
                null,
                false,
                true,
                priority,
                new BigDecimal("5.00"),
                null
        );
    }
}