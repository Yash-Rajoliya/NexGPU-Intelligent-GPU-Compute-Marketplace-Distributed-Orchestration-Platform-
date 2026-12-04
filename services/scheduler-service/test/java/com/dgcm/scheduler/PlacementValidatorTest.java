package com.dgcm.scheduler;

import com.dgcm.scheduler.placement.PlacementConstraints;
import com.dgcm.scheduler.placement.PlacementDecision;
import com.dgcm.scheduler.placement.PlacementValidator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PlacementValidatorTest {

    @Test
    void rejectsGangDecisionThatSpansMultipleClusters() {
        PlacementValidator validator = new PlacementValidator();
        UUID workloadId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();

        PlacementConstraints constraints = new PlacementConstraints(
                workloadId,
                tenantId,
                "H100-SXM5",
                8,
                81920L,
                32000,
                131072L,
                "us-east-1",
                null,
                true,
                false,
                75,
                new BigDecimal("4.00"),
                null
        );

        PlacementDecision invalidCrossCluster = PlacementDecision.placed(
                workloadId,
                tenantId,
                "GANG_BIN_PACK",
                List.of(
                        new PlacementDecision.NodeAllocation(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "us-east-1", 4, BigDecimal.ONE, 90.0),
                        new PlacementDecision.NodeAllocation(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "us-east-1", 4, BigDecimal.ONE, 90.0)
                ),
                List.of(),
                90.0
        );

        PlacementValidator.ValidationResult result = validator.validateDecision(constraints, invalidCrossCluster, null);
        assertFalse(result.valid());
    }

    @Test
    void rejectsNodeWithInsufficientGpuMemory() {
        PlacementValidator validator = new PlacementValidator();
        PlacementConstraints constraints = new PlacementConstraints(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "A100-80GB",
                2,
                81920L,
                8000,
                32768L,
                "us-east-1",
                null,
                false,
                true,
                50,
                new BigDecimal("4.00"),
                null
        );

        PlacementConstraints.NodeCandidate lowVramNode = new PlacementConstraints.NodeCandidate(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "us-east-1",
                "rack-1",
                "A100-80GB",
                "nvlink",
                4,
                4,
                40960L,
                32000,
                131072L,
                new BigDecimal("2.00"),
                95.0,
                true,
                true,
                List.of()
        );

        assertFalse(validator.isNodeEligible(constraints, lowVramNode));
    }
}