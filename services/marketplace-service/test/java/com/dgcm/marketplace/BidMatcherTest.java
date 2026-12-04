package com.dgcm.marketplace;

import com.dgcm.marketplace.auction.BidMatcher;
import com.dgcm.marketplace.domain.Ask;
import com.dgcm.marketplace.domain.Bid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BidMatcherTest {

    private BidMatcher bidMatcher;

    @BeforeEach
    void setUp() {
        bidMatcher = new BidMatcher();
    }

    @Test
    void respectsAllOrNothingBidWhenSupplyInsufficient() {
        Instant now = Instant.now();
        Bid allOrNothingBid = new Bid();
        allOrNothingBid.setId(UUID.randomUUID());
        allOrNothingBid.setTenantId(UUID.randomUUID());
        allOrNothingBid.setGpuModel("H100-SXM5");
        allOrNothingBid.setGpuCount(8);
        allOrNothingBid.setFilledGpuCount(0);
        allOrNothingBid.setMaximumPricePerGpuHour(new BigDecimal("5.00"));
        allOrNothingBid.setAllowPartialFill(false);

        Ask smallAsk = new Ask(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "us-east-1",
                "H100-SXM5",
                4,
                0,
                new BigDecimal("3.00"),
                "USD",
                now
        );

        List<BidMatcher.MatchResult> matches = bidMatcher.matchBidsToAsks(
                List.of(allOrNothingBid),
                List.of(smallAsk)
        );

        assertTrue(matches.isEmpty());
    }
}