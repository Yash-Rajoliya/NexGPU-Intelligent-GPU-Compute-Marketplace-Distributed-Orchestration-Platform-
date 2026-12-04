package com.dgcm.capacity.service;

import com.dgcm.capacity.domain.CapacityReservation;
import com.dgcm.capacity.domain.Gpu;
import com.dgcm.capacity.exception.ClusterNotFoundException;
import com.dgcm.capacity.repository.ClusterRepository;
import com.dgcm.capacity.repository.GpuRepository;
import com.dgcm.capacity.repository.ReservationRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {
    private final ReservationRepository reservations;
    private final ClusterRepository clusters;
    private final GpuRepository gpus;
    private final CapacityEventPublisher events;

    public ReservationService(ReservationRepository reservations,
            ClusterRepository clusters, GpuRepository gpus,
            CapacityEventPublisher events) {
        this.reservations = reservations;
        this.clusters = clusters;
        this.gpus = gpus;
        this.events = events;
    }

    @Transactional
    public CapacityReservation reserve(UUID workloadId, UUID providerId,
            UUID clusterId, int gpuCount, Instant expiresAt) {
        var cluster = clusters.findById(clusterId)
                .orElseThrow(() -> new ClusterNotFoundException(clusterId));

        if (!cluster.getProviderId().equals(providerId)) {
            throw new IllegalArgumentException("Cluster/provider mismatch");
        }

        if (gpuCount < 1 || expiresAt == null || !expiresAt.isAfter(Instant.now())) {
            throw new IllegalArgumentException("Invalid reservation request");
        }

        // Lock candidate inventory before counting it to reduce concurrent
        // over-reservation. For high-volume scheduling, use a dedicated
        // atomic capacity ledger or allocation transaction.
        List<Gpu> available = gpus.findAllByClusterIdAndStatus(
                clusterId, Gpu.Status.AVAILABLE);

        if (available.size() < gpuCount) {
            throw new IllegalStateException("Insufficient available GPUs");
        }

        CapacityReservation reservation = reservations.save(
                CapacityReservation.create(
                        workloadId, providerId, clusterId, gpuCount, expiresAt));

        events.publish("capacity.reservation.created", reservation.getId(),
                java.util.Map.of(
                        "reservationId", reservation.getId().toString(),
                        "workloadId", workloadId.toString(),
                        "clusterId", clusterId.toString(),
                        "gpuCount", gpuCount));
        return reservation;
    }

    @Transactional
    public CapacityReservation confirm(UUID reservationId) {
        CapacityReservation reservation = reservations.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));
        reservation.confirm();
        events.publish("capacity.reservation.confirmed", reservationId,
                java.util.Map.of("reservationId", reservationId.toString()));
        return reservation;
    }

    @Transactional
    public CapacityReservation release(UUID reservationId) {
        CapacityReservation reservation = reservations.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));
        reservation.release();
        events.publish("capacity.reservation.released", reservationId,
                java.util.Map.of("reservationId", reservationId.toString()));
        return reservation;
    }

    @Transactional
    public int expireReservations(Instant now) {
        List<CapacityReservation> expired =
                reservations.findAllByStatusAndExpiresAtBefore(
                        CapacityReservation.Status.HELD, now);
        expired.forEach(reservation -> {
            reservation.expireIfDue(now);
            events.publish("capacity.reservation.expired", reservation.getId(),
                    java.util.Map.of(
                            "reservationId", reservation.getId().toString()));
        });
        return expired.size();
    }
}