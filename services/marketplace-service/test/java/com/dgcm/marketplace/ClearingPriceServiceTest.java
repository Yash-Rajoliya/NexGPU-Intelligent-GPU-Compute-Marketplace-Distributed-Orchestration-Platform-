package com.dgcm.marketplace;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.dgcm.marketplace.domain.Auction;
import com.dgcm.marketplace.domain.Bid;
import com.dgcm.marketplace.repository.AuctionRepository;
import com.dgcm.marketplace.repository.BidRepository;
import com.dgcm.marketplace.service.ClearingPriceService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ClearingPriceServiceTest {
    @Test
    void usesSecondHighestPriceWithStartingPriceFloor() {
        UUID auctionId = UUID.randomUUID();
        Auction auction = Auction.create(
                UUID.randomUUID(), "H100", "region-a", 4,
                new BigDecimal("1.00"), Instant.now().minusSeconds(10),
                Instant.now().plusSeconds(100));

        Bid first = Bid.create(UUID.randomUUID(), UUID.randomUUID(), auctionId,
                "H100", "region-a", 2, new BigDecimal("5.00"),
                Instant.now().plusSeconds(60));
        Bid second = Bid.create(UUID.randomUUID(), UUID.randomUUID(), auctionId,
                "H100", "region-a", 2, new BigDecimal("3.00"),
                Instant.now().plusSeconds(60));

        AuctionRepository auctions = mock(AuctionRepository.class);
        BidRepository bids = mock(BidRepository.class);
        when(auctions.findById(auctionId)).thenReturn(Optional.of(auction));
        when(bids.findAllByAuctionIdAndStatus(auctionId, Bid.Status.SUBMITTED))
                .thenReturn(List.of(first, second));

        BigDecimal result =
                new ClearingPriceService(auctions, bids).calculateForAuction(auctionId);

        assertEquals(new BigDecimal("3.00"), result);
    }

    @Test
    void returnsNullWhenThereAreNoEligibleBids() {
        UUID auctionId = UUID.randomUUID();
        Auction auction = Auction.create(
                UUID.randomUUID(), "H100", "region-a", 4,
                BigDecimal.ONE, Instant.now().minusSeconds(10),
                Instant.now().plusSeconds(100));
        AuctionRepository auctions = mock(AuctionRepository.class);
        BidRepository bids = mock(BidRepository.class);

        when(auctions.findById(auctionId)).thenReturn(Optional.of(auction));
        when(bids.findAllByAuctionIdAndStatus(auctionId, Bid.Status.SUBMITTED))
                .thenReturn(List.of());

        assertNull(new ClearingPriceService(auctions, bids)
                .calculateForAuction(auctionId));
    }
}