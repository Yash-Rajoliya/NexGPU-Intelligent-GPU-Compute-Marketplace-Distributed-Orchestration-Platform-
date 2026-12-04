package com.dgcm.marketplace.application;

import com.dgcm.marketplace.auction.BidValidator;
import com.dgcm.marketplace.domain.Bid;
import com.dgcm.marketplace.events.BidEventPublisher;
import com.dgcm.marketplace.repository.BidRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Service
public class BidService {

    private final BidRepository bidRepository;
    private final BidValidator bidValidator;
    private final BidEventPublisher bidEventPublisher;

    public BidService(
            BidRepository bidRepository,
            BidValidator bidValidator,
            BidEventPublisher bidEventPublisher
    ) {
        this.bidRepository = bidRepository;
        this.bidValidator = bidValidator;
        this.bidEventPublisher = bidEventPublisher;
    }

    @Transactional
    public Bid submitBid(
            UUID tenantId,
            UUID userId,
            UUID workloadId,
            String gpuModel,
            String regionCode,
            int gpuCount,
            BigDecimal maxPricePerGpuHour,
            String currency,
            boolean allowPartialFill,
            Instant expiresAt,
            String idempotencyKey
    ) {
        Objects.requireNonNull(tenantId, "tenantId is required");

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = bidRepository.findByTenantIdAndIdempotencyKey(tenantId, idempotencyKey.trim());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        Bid bid = new Bid();
        bid.setTenantId(tenantId);
        bid.setUserId(userId);
        bid.setWorkloadId(workloadId);
        bid.setGpuModel(gpuModel != null ? gpuModel.trim() : null);
        bid.setRegionCode(regionCode != null && !regionCode.isBlank() ? regionCode.trim().toLowerCase() : null);
        bid.setGpuCount(gpuCount);
        bid.setFilledGpuCount(0);
        bid.setMaximumPricePerGpuHour(maxPricePerGpuHour);
        bid.setCurrency(currency != null && !currency.isBlank() ? currency.trim().toUpperCase() : "USD");
        bid.setAllowPartialFill(allowPartialFill);
        bid.setStatus("ACTIVE");
        bid.setIdempotencyKey(idempotencyKey != null && !idempotencyKey.isBlank() ? idempotencyKey.trim() : null);
        bid.setExpiresAt(expiresAt);

        bidValidator.validateBid(bid, BigDecimal.ZERO, Instant.now());

        Bid saved = bidRepository.save(bid);
        if (bidEventPublisher != null) {
            bidEventPublisher.publishBidSubmitted(saved);
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Bid> listBids(UUID tenantId) {
        return bidRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
    }

    @Transactional(readOnly = true)
    public Bid getBid(UUID bidId, UUID tenantId) {
        return bidRepository.findByIdAndTenantId(bidId, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Bid not found: " + bidId));
    }

    @Transactional
    public Bid cancelBid(UUID bidId, UUID tenantId) {
        Bid bid = getBid(bidId, tenantId);
        if (!"FILLED".equalsIgnoreCase(bid.getStatus()) && !"CANCELLED".equalsIgnoreCase(bid.getStatus())) {
            bid.setStatus("CANCELLED");
            return bidRepository.save(bid);
        }
        return bid;
    }
}