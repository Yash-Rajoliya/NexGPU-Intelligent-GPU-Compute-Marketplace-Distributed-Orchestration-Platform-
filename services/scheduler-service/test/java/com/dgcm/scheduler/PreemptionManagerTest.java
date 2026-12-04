package com.dgcm.scheduler;

import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.scheduling.PreemptionManager;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PreemptionManagerTest {

    @Test
    void preemptsLowerPriorityPreemptibleWorkloadsToSatisfyHighPriorityDemand() {
        PreemptionManager manager = new PreemptionManager();

        UUID victimId = UUID.randomUUID();
        PlacementConstraints.RunningAllocation lowSpot = new PlacementConstraints.RunningAllocation(
                victimId,
                UUID.randomUUID(),
                4,
                20,
                true,
                Instant.now().minusSeconds(60)
        );

        PlacementConstraints.NodeCandidate node = new PlacementConstraints.NodeCandidate(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "us-east-1",
                "rack-1",
                "H100-SXM5",
                "nvlink",
                4,
                0,
                81920L,
                64000,
                524288L,
                new BigDecimal("3.00"),
                98.0,
                true,
                true,
                List.of(lowSpot)
        );

        PlacementConstraints highPriority = new PlacementConstraints(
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
                false,
                90,
                new BigDecimal("5.00"),
                null
        );

        PreemptionManager.PreemptionPlan plan = manager.planPreemption(highPriority, List.of(node));

        assertEquals(List.of(victimId), plan.victimWorkloadIds());
        assertEquals(4, plan.reclaimedGpus());
        assertEquals(4, plan.augmentedNodes().get(0).availableGpus());
    }

    @Test
    void doesNotPreemptWhenPriorityAdvantageIsInsufficient() {
        PreemptionManager manager = new PreemptionManager();

        PlacementConstraints.RunningAllocation peerWorkload = new PlacementConstraints.RunningAllocation(
                UUID.randomUUID(),
                UUID.randomUUID(),
                4,
                55,
                true,
                Instant.now().minusSeconds(60)
        );

        PlacementConstraints.NodeCandidate node = new PlacementConstraints.NodeCandidate(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "us-east-1",
                "rack-1",
                "H100-SXM5",
                "nvlink",
                4,
                0,
                81920L,
                64000,
                524288L,
                new BigDecimal("3.00"),
                98.0,
                true,
                true,
                List.of(peerWorkload)
        );

        PlacementConstraints slightlyHigher = new PlacementConstraints(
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
                false,
                60,
                new BigDecimal("5.00"),
                null
        );

        PreemptionManager.PreemptionPlan plan = manager.planPreemption(slightlyHigher, List.of(node));

        assertTrue(plan.victimWorkloadIds().isEmpty());
        assertEquals(0, plan.reclaimedGpus());
    }
}