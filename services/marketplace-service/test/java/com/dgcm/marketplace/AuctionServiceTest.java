package com.dgcm.marketplace;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.dgcm.marketplace.domain.Auction;
import com.dgcm.marketplace.repository.AuctionRepository;
import com.dgcm.marketplace.service.AuctionService;
import com.dgcm.marketplace.service.ClearingPriceService;
import com.dgcm.marketplace.service.MarketplaceEventPublisher;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuctionServiceTest {
    private AuctionRepository repository;
    private MarketplaceEventPublisher events;
    private ClearingPriceService clearingPrice;
    private AuctionService service;

    @BeforeEach
    void setUp() {
        repository = mock(AuctionRepository.class);
        events = mock(MarketplaceEventPublisher.class);
        clearingPrice = mock(ClearingPriceService.class);
        service = new AuctionService(repository, events, clearingPrice);
    }

    @Test
    void createPersistsAuction() {
        when(repository.save(any(Auction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Auction auction = service.create(
                UUID.randomUUID(), "H100", "ap-south-1", 8,
                new BigDecimal("2.00"), Instant.now().minusSeconds(5),
                Instant.now().plusSeconds(300));

        assertEquals(Auction.Status.OPEN, auction.getStatus());
        assertEquals(8, auction.getGpuCount());
        verify(repository).save(any(Auction.class));
        verify(events).publish(eq("auction.started"), any(), any(), anyMap());
    }

    @Test
    void closeCalculatesPriceAndChangesState() {
        Auction auction = Auction.create(
                UUID.randomUUID(), "H100", "ap-south-1", 4,
                BigDecimal.ONE, Instant.now().minusSeconds(20),
                Instant.now().plusSeconds(60));
        when(repository.findById(any())).thenReturn(Optional.of(auction));
        when(clearingPrice.calculateForAuction(any())).thenReturn(new BigDecimal("1.50"));

        Auction closed = service.close(UUID.randomUUID());

        assertEquals(Auction.Status.CLOSED, closed.getStatus());
        assertEquals(new BigDecimal("1.50"), closed.getClearingPricePerGpuHour());
    }
}