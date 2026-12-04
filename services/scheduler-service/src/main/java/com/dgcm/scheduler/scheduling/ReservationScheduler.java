package com.dgcm.scheduler.api.scheduling;

import com.dgcm.scheduler.api.model.PlacementRequest;
import com.dgcm.scheduler.api.model.PlacementRequest.Candidate;
import java.time.Instant;
import java.util.Comparator;
import org.springframework.stereotype.Component;

/**
 * Selects candidates that advertise capacity reserved for the requested
 * reservation ID and whose reservation window covers the requested start.
 */
@Component
public class ReservationScheduler {

    public Candidate select(PlacementRequest request) {
        if (request == null || request.candidates() == null
                || request.reservationId() == null || request.reservationId().isBlank()) {
            throw new IllegalArgumentException("A reservation ID and candidates are required");
        }

        Instant now = Instant.now();
        return request.candidates().stream()
            .filter(c -> c != null && c.clusterId() != null)
            .filter(c -> request.reservationId().equals(c.reservationId()))
            .filter(c -> c.reservationExpiresAt() != null && c.reservationExpiresAt().isAfter(now))
            .filter(c -> c.gpuModel().equalsIgnoreCase(request.gpuModel()))
            .filter(c -> c.availableGpuCount() >= request.gpuCount())
            .filter(c -> c.hourlyPrice().compareTo(request.maxHourlyPrice()) <= 0)
            .min(Comparator.comparing(Candidate::reservationExpiresAt)
                .thenComparing(Candidate::hourlyPrice))
            .orElseThrow(() -> new IllegalStateException("No eligible reserved candidate"));
    }
}