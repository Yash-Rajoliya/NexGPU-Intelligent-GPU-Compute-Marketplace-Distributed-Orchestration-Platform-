package com.dgcm.marketplace.service;

import com.dgcm.marketplace.api.model.BidRequest;
import com.dgcm.marketplace.domain.Bid;
import com.dgcm.marketplace.exception.InvalidBidException;
import com.dgcm.marketplace.repository.BidRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BidService {
    private final BidRepository bids;
    private final CapacityClientFacade capacity;
    private final MarketplaceEventPublisher events;

    public BidService(BidRepository bids, CapacityClientFacade capacity,
                      MarketplaceEventPublisher events) {
        this.bids = bids;
        this.capacity = capacity;
        this.events = events;
    }

    @Transactional
    public Bid submit(UUID tenantId, UUID userId, BidRequest request) {
        if (tenantId == null || userId == null) {
            throw new InvalidBidException("Tenant and user context are required");
        }
        if (!request.expiresAt().isAfter(Instant.now())) {
            throw new InvalidBidException("Bid expiry must be in the future");
        }
        if (request.gpuCount() < 1 || request.maxPricePerGpuHour().signum() <= 0) {
            throw new InvalidBidException("GPU count and bid price must be positive");
        }
        if (request.auctionId() != null) {
            var auction = capacity.validateAuctionCapacity(
                    request.gpuModel(), request.region(), request.gpuCount());
            if (!auction) {
                throw new InvalidBidException("Requested GPU capacity is unavailable");
            }
        }

        Bid bid = Bid.create(
                tenantId, request.workloadId(), request.auctionId(),
                request.gpuModel().trim(), request.region().trim(),
                request.gpuCount(), request.maxPricePerGpuHour(),
                request.expiresAt());
        Bid saved = bids.save(bid);
        events.publish("bid.submitted", saved.getId(), tenantId,
                java.util.Map.of(
                        "bidId", saved.getId().toString(),
                        "workloadId", saved.getWorkloadId().toString(),
                        "gpuModel", saved.getGpuModel(),
                        "region", saved.getRegion(),
                        "gpuCount", saved.getGpuCount()));
        return saved;
    }

    @Transactional(readOnly = true)
    public Bid get(UUID bidId) {
        return bids.findById(bidId)
                .orElseThrow(() -> new InvalidBidException("Bid not found"));
    }

    @Transactional
    public Bid cancel(UUID bidId, UUID tenantId) {
        Bid bid = bids.findByIdForUpdate(bidId)
                .orElseThrow(() -> new InvalidBidException("Bid not found"));
        if (!bid.getTenantId().equals(tenantId)) {
            throw new InvalidBidException("Bid does not belong to this tenant");
        }
        bid.cancel();
        events.publish("bid.cancelled", bid.getId(), tenantId,
                java.util.Map.of("bidId", bid.getId().toString()));
        return bid;
    }

    /**
     * Kept as an interface so capacity validation can be mocked in tests.
     * The production implementation is the CapacityClient bean.
     */
    public interface CapacityClientFacade {
        boolean validateAuctionCapacity(String gpuModel, String region, int count);
    }
}