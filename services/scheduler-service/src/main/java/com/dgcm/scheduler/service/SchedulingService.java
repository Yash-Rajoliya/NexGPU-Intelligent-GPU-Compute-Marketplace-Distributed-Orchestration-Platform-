package com.dgcm.scheduler.service;

import com.dgcm.scheduler.api.model.PlacementRequest;
import com.dgcm.scheduler.api.model.PlacementRequest.Candidate;
import com.dgcm.scheduler.api.model.PlacementResponse;
import com.dgcm.scheduler.api.scheduling.BinPackingScheduler;
import com.dgcm.scheduler.api.scheduling.FairShareScheduler;
import com.dgcm.scheduler.api.scheduling.ReservationScheduler;
import com.dgcm.scheduler.api.scheduling.SpotScheduler;
import com.dgcm.scheduler.api.scheduling.TopologyAwareScheduler;
import com.dgcm.scheduler.domain.Placement;
import com.dgcm.scheduler.domain.SchedulerState;
import com.dgcm.scheduler.exception.PlacementFailedException;
import com.dgcm.scheduler.repository.SchedulerStateRepository;
import java.time.Instant;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SchedulingService {
    private final PlacementService placementService;
    private final SchedulerStateRepository stateRepository;
    private final SchedulerEventPublisher events;
    private final FairShareScheduler fairShare;
    private final BinPackingScheduler binPacking;
    private final TopologyAwareScheduler topologyAware;
    private final SpotScheduler spot;
    private final ReservationScheduler reservation;

    public SchedulingService(
            PlacementService placementService,
            SchedulerStateRepository stateRepository,
            SchedulerEventPublisher events,
            FairShareScheduler fairShare,
            BinPackingScheduler binPacking,
            TopologyAwareScheduler topologyAware,
            SpotScheduler spot,
            ReservationScheduler reservation) {
        this.placementService = placementService;
        this.stateRepository = stateRepository;
        this.events = events;
        this.fairShare = fairShare;
        this.binPacking = binPacking;
        this.topologyAware = topologyAware;
        this.spot = spot;
        this.reservation = reservation;
    }

    @Transactional
    public PlacementResponse schedule(PlacementRequest request) {
        if (request == null) throw new IllegalArgumentException("Placement request is required");
        if (request.candidates().isEmpty()) {
            throw new PlacementFailedException("No capacity candidates were supplied");
        }

        Candidate selected;
        String strategy = request.strategy() == null ? "BIN_PACKING"
            : request.strategy().toUpperCase(Locale.ROOT);

        try {
            selected = switch (strategy) {
                case "FAIR_SHARE" -> fairShare.select(request);
                case "TOPOLOGY_AWARE" -> topologyAware.select(request);
                case "SPOT" -> spot.select(request);
                case "RESERVATION" -> reservation.select(request);
                case "BIN_PACKING", "DEFAULT" -> binPacking.select(request);
                default -> throw new PlacementFailedException("Unknown strategy: " + strategy);
            };
        } catch (IllegalStateException ex) {
            recordFailure(request, ex.getMessage());
            throw new PlacementFailedException(ex.getMessage(), ex);
        }

        Placement placement = Placement.create(
            request.workloadId(), request.tenantId(), selected.clusterId(),
            request.gpuModel(), request.gpuCount(), selected.hourlyPrice(),
            "Selected by " + strategy);
        Placement saved = placementService.create(placement);

        SchedulerState state = stateRepository.findById(request.workloadId())
            .orElseGet(() -> SchedulerState.create(request.workloadId()));
        state.markScheduled(saved.getPlacementId());
        stateRepository.save(state);

        events.publishPlacementCreated(saved, strategy);
        return placementService.toResponse(saved, strategy);
    }

    private void recordFailure(PlacementRequest request, String reason) {
        SchedulerState state = stateRepository.findById(request.workloadId())
            .orElseGet(() -> SchedulerState.create(request.workloadId()));
        state.markFailed(reason, Instant.now().plusSeconds(10));
        stateRepository.save(state);
        events.publishPlacementFailed(request.workloadId(), reason);
    }
}