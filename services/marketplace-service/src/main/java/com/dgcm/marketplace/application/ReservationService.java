package com.dgcm.marketplace.application;

import com.dgcm.marketplace.domain.Reservation;
import com.dgcm.marketplace.events.BidEventPublisher;
import com.dgcm.marketplace.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final BidEventPublisher bidEventPublisher;

    public ReservationService(
            ReservationRepository reservationRepository,
            BidEventPublisher bidEventPublisher
    ) {
        this.reservationRepository = reservationRepository;
        this.bidEventPublisher = bidEventPublisher;
    }

    @Transactional
    public Reservation createReservation(
            UUID tenantId,
            UUID workloadId,
            UUID bidId,
            UUID providerId,
            UUID clusterId,
            UUID gpuId,
            int gpuCount,
            BigDecimal agreedPricePerGpuHour,
            String currency,
            Instant expiresAt,
            String idempotencyKey
    ) {
        Objects.requireNonNull(tenantId, "tenantId is required");
        Objects.requireNonNull(providerId, "providerId is required");

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = reservationRepository.findByTenantIdAndIdempotencyKey(tenantId, idempotencyKey.trim());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        Reservation reservation = new Reservation();
        reservation.setTenantId(tenantId);
        reservation.setWorkloadId(workloadId);
        reservation.setBidId(bidId);
        reservation.setProviderId(providerId);
        reservation.setClusterId(clusterId);
        reservation.setGpuId(gpuId);
        reservation.setGpuCount(Math.max(1, gpuCount));
        reservation.setAgreedPricePerGpuHour(agreedPricePerGpuHour != null ? agreedPricePerGpuHour : BigDecimal.ZERO);
        reservation.setCurrency(currency != null && !currency.isBlank() ? currency.trim().toUpperCase() : "USD");
        reservation.setStatus("RESERVED");
        reservation.setIdempotencyKey(idempotencyKey != null && !idempotencyKey.isBlank() ? idempotencyKey.trim() : null);
        reservation.setReservedAt(Instant.now());
        reservation.setExpiresAt(expiresAt);

        Reservation saved = reservationRepository.save(reservation);
        if (bidEventPublisher != null) {
            bidEventPublisher.publishReservationCreated(saved);
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Reservation> listReservations(UUID tenantId) {
        return reservationRepository.findByTenantIdOrderByReservedAtDesc(tenantId);
    }

    @Transactional(readOnly = true)
    public Reservation getReservation(UUID reservationId, UUID tenantId) {
        return reservationRepository.findByIdAndTenantId(reservationId, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Reservation not found: " + reservationId));
    }

    @Transactional
    public Reservation releaseReservation(UUID reservationId, UUID tenantId) {
        Reservation reservation = getReservation(reservationId, tenantId);
        if (!"RELEASED".equalsIgnoreCase(reservation.getStatus())) {
            reservation.setStatus("RELEASED");
            reservation.setReleasedAt(Instant.now());
            return reservationRepository.save(reservation);
        }
        return reservation;
    }
}