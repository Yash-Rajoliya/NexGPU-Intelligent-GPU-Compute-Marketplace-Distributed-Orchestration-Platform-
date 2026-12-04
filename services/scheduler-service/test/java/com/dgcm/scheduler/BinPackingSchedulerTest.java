package com.dgcm.scheduler;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.dgcm.scheduler.api.model.PlacementRequest;
import com.dgcm.scheduler.api.model.PlacementRequest.Candidate;
import com.dgcm.scheduler.api.scheduling.BinPackingScheduler;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BinPackingSchedulerTest {

    @Test
    void selectsCandidateWithLeastRemainingGpuCapacity() {
        BinPackingScheduler scheduler = new BinPackingScheduler();
        Candidate fitsTightly = new Candidate(
            UUID.randomUUID(), "A100", 2, new BigDecimal("2.00"),
            "region-a", false, null, null, null);
        Candidate hasMoreCapacity = new Candidate(
            UUID.randomUUID(), "A100", 8, new BigDecimal("1.00"),
            "region-a", false, null, null, null);

        PlacementRequest request = new PlacementRequest(
            UUID.randomUUID(), UUID.randomUUID(), "A100", 2,
            new BigDecimal("3.00"), "region-a", "BIN_PACKING",
            true, null, null, null, List.of(hasMoreCapacity, fitsTightly));

        assertEquals(fitsTightly.clusterId(), scheduler.select(request).clusterId());
    }
}