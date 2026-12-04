package com.dgcm.scheduler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.dgcm.scheduler.api.model.PlacementRequest;
import com.dgcm.scheduler.api.model.PlacementRequest.Candidate;
import com.dgcm.scheduler.api.model.PlacementResponse;
import com.dgcm.scheduler.api.scheduling.*;
import com.dgcm.scheduler.domain.Placement;
import com.dgcm.scheduler.domain.SchedulerState;
import com.dgcm.scheduler.exception.PlacementFailedException;
import com.dgcm.scheduler.repository.SchedulerStateRepository;
import com.dgcm.scheduler.service.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SchedulingServiceTest {
    @Mock PlacementService placementService;
    @Mock SchedulerStateRepository stateRepository;
    @Mock SchedulerEventPublisher events;

    SchedulingService service;

    @BeforeEach
    void setUp() {
        service = new SchedulingService(
            placementService, stateRepository, events,
            new FairShareScheduler(), new BinPackingScheduler(),
            new TopologyAwareScheduler(), new SpotScheduler(),
            new ReservationScheduler());
    }

    @Test
    void selectsCheapestEligibleCandidateAndPublishesEvent() {
        UUID workload = UUID.randomUUID();
        UUID tenant = UUID.randomUUID();
        UUID clusterA = UUID.randomUUID();
        UUID clusterB = UUID.randomUUID();

        Candidate expensive = new Candidate(
            clusterA, "H100", 4, new BigDecimal("4.00"), "us-east-1",
            false, null, null, null);
        Candidate cheap = new Candidate(
            clusterB, "H100", 2, new BigDecimal("2.00"), "us-east-1",
            false, null, null, null);

        PlacementRequest request = new PlacementRequest(
            workload, tenant, "H100", 1, new BigDecimal("5.00"),
            "us-east-1", "BIN_PACKING", true, null, null, null,
            List.of(expensive, cheap));

        Placement saved = Placement.create(
            workload, tenant, clusterB, "H100", 1,
            new BigDecimal("2.00"), "Selected by BIN_PACKING");
        when(placementService.create(any(Placement.class))).thenReturn(saved);
        when(stateRepository.findById(workload)).thenReturn(Optional.empty());
        when(stateRepository.save(any(SchedulerState.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        PlacementResponse result = service.schedule(request);

        assertNotNull(result);
        assertEquals(clusterB, result.clusterId());
        assertEquals("BIN_PACKING", result.strategy());
        verify(events).publishPlacementCreated(saved, "BIN_PACKING");
        verify(stateRepository).save(any(SchedulerState.class));
    }

    @Test
    void rejectsWhenNoCandidatesExist() {
        PlacementRequest request = new PlacementRequest(
            UUID.randomUUID(), UUID.randomUUID(), "H100", 1,
            BigDecimal.TEN, null, "BIN_PACKING", true,
            null, null, null, List.of());

        assertThrows(PlacementFailedException.class, () -> service.schedule(request));
        verifyNoInteractions(placementService);
    }

    @Test
    void rejectsUnknownStrategy() {
        PlacementRequest request = new PlacementRequest(
            UUID.randomUUID(), UUID.randomUUID(), "H100", 1,
            BigDecimal.TEN, null, "MAGIC", true,
            null, null, null,
            List.of(new Candidate(UUID.randomUUID(), "H100", 1,
                BigDecimal.ONE, "region", false, null, null, null)));

        assertThrows(PlacementFailedException.class, () -> service.schedule(request));
    }
}