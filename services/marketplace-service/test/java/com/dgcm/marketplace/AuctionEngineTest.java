package com.dgcm.marketplace;

import com.dgcm.marketplace.auction.AuctionEngine;
import com.dgcm.marketplace.auction.BidMatcher;
import com.dgcm.marketplace.auction.BidValidator;
import com.dgcm.marketplace.auction.ClearingPriceCalculator;
import com.dgcm.marketplace.auction.MarketWindow;
import com.dgcm.marketplace.domain.Ask;
import com.dgcm.marketplace.domain.Bid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AuctionEngineTest {

    private AuctionEngine auctionEngine;

    @BeforeEach
    void setUp() {
        auctionEngine = new AuctionEngine(
                new BidValidator(),
                new BidMatcher(),
                new ClearingPriceCalculator()
        );
    }

    @Test
    void clearsAuctionAtUniformPriceAndMatchesTopBids() {
        Instant now = Instant.now();
        MarketWindow window = new MarketWindow(
                UUID.randomUUID(),
                "H100-SXM5",
                "us-east-1",
                "SPOT",
                "CONTINUOUS_DOUBLE_AUCTION",
                now.minusSeconds(30),
                now.plusSeconds(30),
                "RUNNING"
        );

        Bid highBid = bid(UUID.randomUUID(), 4, "4.50", now.minusSeconds(10));
        Bid lowBid = bid(UUID.randomUUID(), 4, "2.80", now.minusSeconds(5));
        Ask ask = new Ask(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "us-east-1",
                "H100-SXM5",
                6,
                0,
                new BigDecimal("2.50"),
                "USD",
                now.minusSeconds(20)
        );

        AuctionEngine.AuctionClearingResult result = auctionEngine.clearAuction(
                window,
                List.of(highBid, lowBid),
                List.of(ask),
                new BigDecimal("1.00"),
                new BigDecimal("3.00"),
                now
        );

        assertEquals(6, result.clearedGpuCount());
        assertEquals(2, result.winningBidCount());
        assertEquals(0, result.clearingPricePerGpuHour().compareTo(new BigDecimal("2.80")));
    }

    private Bid bid(UUID tenantId, int count, String maxPrice, Instant createdAt) {
        Bid b = new Bid();
        b.setId(UUID.randomUUID());
        b.setTenantId(tenantId);
        b.setGpuModel("H100-SXM5");
        b.setRegionCode("us-east-1");
        b.setGpuCount(count);
        b.setFilledGpuCount(0);
        b.setMaximumPricePerGpuHour(new BigDecimal(maxPrice));
        b.setCurrency("USD");
        b.setAllowPartialFill(true);
        b.setStatus("ACTIVE");
        try {
            var field = Bid.class.getDeclaredField("createdAt");
            field.setAccessible(true);
            field.set(b, createdAt);
        } catch (ReflectiveOperationException ignored) {
        }
        return b;
    }
}