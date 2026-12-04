package com.dgcm.scheduler;

import static org.junit.jupiter.api.Assertions.*;

import com.dgcm.scheduler.api.model.PlacementRequest;
import com.dgcm.scheduler.api.model.PlacementRequest.Candidate;
import com.dgcm.scheduler.api.scheduling.FairShareScheduler;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class FairShareSchedulerTest {

    @Test
    void choosesEligibleCandidateWithLowestPrice() {
        FairShareScheduler scheduler = new FairShareScheduler();
        UUID tenant = UUID.randomUUID();
        Candidate expensive = new Candidate(
            UUID.randomUUID(), "H100", 4, new BigDecimal("3.00"),
            "region-a", false, null, null, null);
        Candidate cheap = new Candidate(
            UUID.randomUUID(), "H100", 2, new BigDecimal("1.00"),
            "region-a", false, null, null, null);

        PlacementRequest request = new PlacementRequest(
            UUID.randomUUID(), tenant, "H100", 1, new BigDecimal("4.00"),
            "region-a", "FAIR_SHARE", true, null, null, null,
            List.of(expensive, cheap));

        assertEquals(cheap.clusterId(), scheduler.select(request).clusterId());
    }

    @Test
    void rejectsWhenNoCandidateMeetsPriceLimit() {
        FairShareScheduler scheduler = new FairShareScheduler();
        PlacementRequest request = new PlacementRequest(
            UUID.randomUUID(), UUID.randomUUID(), "H100", 1,
            BigDecimal.ONE, null, "FAIR_SHARE", true, null, null, null,
            List.of(new Candidate(UUID.randomUUID(), "H100", 2,
                new BigDecimal("2.00"), "region-a", false, null, null, null)));

        assertThrows(IllegalStateException.class, () -> scheduler.select(request));
    }
}