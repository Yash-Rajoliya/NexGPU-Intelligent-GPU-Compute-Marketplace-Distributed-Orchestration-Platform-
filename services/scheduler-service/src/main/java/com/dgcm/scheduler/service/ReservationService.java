package com.dgcm.scheduler.service;

import com.dgcm.scheduler.api.model.PlacementRequest;
import com.dgcm.scheduler.api.model.PlacementResponse;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Reservation placement delegates selection to the scheduling service.
 * A durable capacity hold must be confirmed by the capacity service before
 * this result is treated as an allocation.
 */
@Service
public class ReservationService {
    private final SchedulingService schedulingService;
    private final CapacityReservationFacade capacity;

    public ReservationService(
            SchedulingService schedulingService, CapacityReservationFacade capacity) {
        this.schedulingService = schedulingService;
        this.capacity = capacity;
    }

    public PlacementResponse scheduleReserved(
            PlacementRequest request, String reservationId, Instant expiresAt) {
        if (reservationId == null || reservationId.isBlank()
                || expiresAt == null || !expiresAt.isAfter(Instant.now())) {
            throw new IllegalArgumentException("A valid, unexpired reservation is required");
        }
        if (!capacity.validateReservation(reservationId, request.workloadId(), expiresAt)) {
            throw new IllegalStateException("Capacity reservation could not be validated");
        }
        PlacementRequest reservedRequest = new PlacementRequest(
            request.workloadId(), request.tenantId(), request.gpuModel(), request.gpuCount(),
            request.maxHourlyPrice(), request.region(), "RESERVATION",
            request.checkpointable(), reservationId, request.deadline(),
            request.requiredTopology(), request.candidates());
        return schedulingService.schedule(reservedRequest);
    }

    public interface CapacityReservationFacade {
        boolean validateReservation(String reservationId, UUID workloadId, Instant expiresAt);
    }
}