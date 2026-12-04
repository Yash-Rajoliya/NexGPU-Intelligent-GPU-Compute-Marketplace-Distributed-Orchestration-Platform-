package com.dgcm.marketplace.application;

import com.dgcm.marketplace.domain.Reservation;
import com.dgcm.marketplace.events.BidEventPublisher;
import com.dgcm.marketplace.repository.ReservationRepository;
import org.springframework.dao.DataIntegrityViolationException;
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

    private static final List<String> ACTIVE_STATUSES = List.of("RESERVED", "ACTIVE");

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

        String normalizedKey = (idempotencyKey != null && !idempotencyKey.isBlank()) ? idempotencyKey.trim() : null;
        if (normalizedKey != null) {
            var byKey = reservationRepository.findByTenantIdAndIdempotencyKey(tenantId, normalizedKey);
            if (byKey.isPresent()) {
                return byKey.get();
            }
        }

        if (workloadId != null) {
            var existingForWorkload = reservationRepository.findByWorkloadIdAndStatusIn(workloadId, ACTIVE_STATUSES);
            for (Reservation existing : existingForWorkload) {
                if (tenantId.equals(existing.getTenantId())
                        && providerId.equals(existing.getProviderId())
                        && Objects.equals(bidId, existing.getBidId())) {
                    return existing;
                }
            }
        }

        if (bidId != null) {
            var existingForBid = reservationRepository.findByBidIdAndProviderIdAndStatusIn(bidId, providerId, ACTIVE_STATUSES);
            if (existingForBid.isPresent()) {
                return existingForBid.get();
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
        reservation.setIdempotencyKey(normalizedKey);
        reservation.setReservedAt(Instant.now());
        reservation.setExpiresAt(expiresAt);

        try {
            Reservation saved = reservationRepository.save(reservation);
            if (bidEventPublisher != null) {
                bidEventPublisher.publishReservationCreated(saved);
            }
            return saved;
        } catch (DataIntegrityViolationException ex) {
            if (normalizedKey != null) {
                return reservationRepository.findByTenantIdAndIdempotencyKey(tenantId, normalizedKey)
                        .orElseThrow(() -> ex);
            }
            if (bidId != null) {
                return reservationRepository.findByBidIdAndProviderIdAndStatusIn(bidId, providerId, ACTIVE_STATUSES)
                        .orElseThrow(() -> ex);
            }
            throw ex;
        }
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