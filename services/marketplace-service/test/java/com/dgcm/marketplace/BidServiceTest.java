package com.dgcm.marketplace;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.dgcm.marketplace.api.model.BidRequest;
import com.dgcm.marketplace.domain.Bid;
import com.dgcm.marketplace.repository.BidRepository;
import com.dgcm.marketplace.service.BidService;
import com.dgcm.marketplace.service.BidService.CapacityClientFacade;
import com.dgcm.marketplace.service.MarketplaceEventPublisher;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class BidServiceTest {
    private BidRepository repository;
    private CapacityClientFacade capacity;
    private MarketplaceEventPublisher events;
    private BidService service;

    @BeforeEach
    void setUp() {
        repository = mock(BidRepository.class);
        capacity = mock(CapacityClientFacade.class);
        events = mock(MarketplaceEventPublisher.class);
        service = new BidService(repository, capacity, events);
    }

    @Test
    void submitPersistsBidAndPublishesEvent() {
        UUID tenantId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        BidRequest request = new BidRequest(
                UUID.randomUUID(), null, "H100", "ap-south-1", 2,
                new BigDecimal("3.50"), Instant.now().plusSeconds(600), Map.of());

        when(repository.save(any(Bid.class))).thenAnswer(invocation -> {
            Bid bid = invocation.getArgument(0);
            return bid;
        });

        Bid result = service.submit(tenantId, userId, request);

        assertEquals(tenantId, result.getTenantId());
        assertEquals("H100", result.getGpuModel());
        assertEquals(Bid.Status.SUBMITTED, result.getStatus());
        verify(repository).save(any(Bid.class));
        verify(events).publish(eq("bid.submitted"), any(), eq(tenantId), anyMap());
    }

    @Test
    void submitRejectsExpiredBid() {
        BidRequest request = new BidRequest(
                UUID.randomUUID(), null, "H100", "ap-south-1", 1,
                BigDecimal.ONE, Instant.now().minusSeconds(1), Map.of());

        assertThrows(RuntimeException.class,
                () -> service.submit(UUID.randomUUID(), UUID.randomUUID(), request));
        verify(repository, never()).save(any());
        verifyNoInteractions(events);
    }
}