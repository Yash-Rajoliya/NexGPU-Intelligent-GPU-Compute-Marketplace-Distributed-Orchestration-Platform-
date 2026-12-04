package com.dgcm.marketplace;

import static org.junit.jupiter.api.Assertions.*;

import com.dgcm.marketplace.domain.Bid;
import com.dgcm.marketplace.service.MatchingEngine;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MatchingEngineTest {
    private final MatchingEngine engine = new MatchingEngine();

    @Test
    void selectsHighestEligibleBid() {
        Bid lower = Bid.create(UUID.randomUUID(), UUID.randomUUID(), null,
                "H100", "region-a", 2, new BigDecimal("2.00"),
                Instant.now().plusSeconds(60));
        Bid higher = Bid.create(UUID.randomUUID(), UUID.randomUUID(), null,
                "H100", "region-a", 2, new BigDecimal("4.00"),
                Instant.now().plusSeconds(60));

        var result = engine.selectWinningBid(List.of(lower, higher), 2);

        assertTrue(result.isPresent());
        assertEquals(new BigDecimal("4.00"),
                result.get().getMaxPricePerGpuHour());
    }

    @Test
    void returnsEmptyWhenCapacityIsInsufficient() {
        Bid bid = Bid.create(UUID.randomUUID(), UUID.randomUUID(), null,
                "H100", "region-a", 4, new BigDecimal("4.00"),
                Instant.now().plusSeconds(60));

        assertTrue(engine.selectWinningBid(List.of(bid), 2).isEmpty());
    }
}