package com.dgcm.marketplace.api;

import com.dgcm.marketplace.application.ReservationService;
import com.dgcm.marketplace.domain.Reservation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    public record CreateReservationPayload(
            UUID workloadId,
            UUID bidId,
            UUID providerId,
            UUID clusterId,
            UUID gpuId,
            int gpuCount,
            BigDecimal agreedPricePerGpuHour,
            String currency,
            Instant expiresAt
    ) {}

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<Reservation> createReservation(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody CreateReservationPayload payload
    ) {
        Reservation created = reservationService.createReservation(
                tenantId,
                payload.workloadId(),
                payload.bidId(),
                payload.providerId(),
                payload.clusterId(),
                payload.gpuId(),
                payload.gpuCount(),
                payload.agreedPricePerGpuHour(),
                payload.currency(),
                payload.expiresAt(),
                idempotencyKey
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> listReservations(@RequestHeader("X-Tenant-Id") UUID tenantId) {
        return ResponseEntity.ok(reservationService.listReservations(tenantId));
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<Reservation> getReservation(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID reservationId
    ) {
        return ResponseEntity.ok(reservationService.getReservation(reservationId, tenantId));
    }

    @PostMapping("/{reservationId}/release")
    public ResponseEntity<Reservation> releaseReservation(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID reservationId
    ) {
        return ResponseEntity.ok(reservationService.releaseReservation(reservationId, tenantId));
    }
}