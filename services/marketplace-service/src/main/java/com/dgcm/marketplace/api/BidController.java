package com.dgcm.marketplace.api;

import com.dgcm.marketplace.application.BidService;
import com.dgcm.marketplace.domain.Bid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/v1/bids")
public class BidController {

    public record SubmitBidPayload(
            UUID workloadId,
            String gpuModel,
            String regionCode,
            int gpuCount,
            BigDecimal maximumPricePerGpuHour,
            String currency,
            Boolean allowPartialFill,
            Instant expiresAt
    ) {}

    private final BidService bidService;

    public BidController(BidService bidService) {
        this.bidService = bidService;
    }

    @PostMapping
    public ResponseEntity<Bid> submitBid(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody SubmitBidPayload payload
    ) {
        UUID userId = parseUuidSafe(userIdHeader);
        Bid created = bidService.submitBid(
                tenantId,
                userId,
                payload.workloadId(),
                payload.gpuModel(),
                payload.regionCode(),
                payload.gpuCount(),
                payload.maximumPricePerGpuHour(),
                payload.currency(),
                payload.allowPartialFill() == null || payload.allowPartialFill(),
                payload.expiresAt(),
                idempotencyKey
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Bid>> listBids(@RequestHeader("X-Tenant-Id") UUID tenantId) {
        return ResponseEntity.ok(bidService.listBids(tenantId));
    }

    @GetMapping("/{bidId}")
    public ResponseEntity<Bid> getBid(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID bidId
    ) {
        return ResponseEntity.ok(bidService.getBid(bidId, tenantId));
    }

    @DeleteMapping("/{bidId}")
    public ResponseEntity<Bid> cancelBid(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID bidId
    ) {
        return ResponseEntity.ok(bidService.cancelBid(bidId, tenantId));
    }

    private UUID parseUuidSafe(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}