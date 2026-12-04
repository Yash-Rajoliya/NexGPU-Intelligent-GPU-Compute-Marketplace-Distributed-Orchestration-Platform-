package com.dgcm.marketplace.application;

import com.dgcm.marketplace.auction.BidValidator;
import com.dgcm.marketplace.domain.Bid;
import com.dgcm.marketplace.events.BidEventPublisher;
import com.dgcm.marketplace.repository.BidRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class BidService {

    private final BidRepository bidRepository;
    private final BidValidator bidValidator;
    private final BidEventPublisher bidEventPublisher;
    private final ConcurrentHashMap<String, ReentrantLock> bidLocks = new ConcurrentHashMap<>();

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

        String normalizedKey = (idempotencyKey != null && !idempotencyKey.isBlank()) ? idempotencyKey.trim() : null;
        if (normalizedKey != null) {
            var existing = bidRepository.findByTenantIdAndIdempotencyKey(tenantId, normalizedKey);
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
        bid.setIdempotencyKey(normalizedKey);
        bid.setExpiresAt(expiresAt);

        bidValidator.validateBid(bid, BigDecimal.ZERO, Instant.now());

        try {
            Bid saved = bidRepository.save(bid);
            if (bidEventPublisher != null) {
                bidEventPublisher.publishBidSubmitted(saved);
            }
            return saved;
        } catch (DataIntegrityViolationException ex) {
            if (normalizedKey != null) {
                return bidRepository.findByTenantIdAndIdempotencyKey(tenantId, normalizedKey)
                        .orElseThrow(() -> ex);
            }
            throw ex;
        }
    }

    @Transactional
    public Bid recordFill(UUID bidId, UUID tenantId, int matchedGpus) {
        Objects.requireNonNull(bidId, "bidId is required");
        Objects.requireNonNull(tenantId, "tenantId is required");

        ReentrantLock lock = bidLocks.computeIfAbsent(bidId.toString(), k -> new ReentrantLock());
        lock.lock();
        try {
            Bid bid = getBid(bidId, tenantId);
            if ("CANCELLED".equalsIgnoreCase(bid.getStatus())) {
                throw new IllegalStateException("Cannot apply fill to cancelled bid: " + bidId);
            }
            bid.applyFill(matchedGpus);
            return bidRepository.save(bid);
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new IllegalStateException("Concurrent bid update conflict for bidId=" + bidId + "; retry", ex);
        } finally {
            lock.unlock();
            if (!lock.hasQueuedThreads()) {
                bidLocks.remove(bidId.toString(), lock);
            }
        }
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
        ReentrantLock lock = bidLocks.computeIfAbsent(bidId.toString(), k -> new ReentrantLock());
        lock.lock();
        try {
            Bid bid = getBid(bidId, tenantId);
            if (!"FILLED".equalsIgnoreCase(bid.getStatus()) && !"CANCELLED".equalsIgnoreCase(bid.getStatus())) {
                bid.setStatus("CANCELLED");
                return bidRepository.save(bid);
            }
            return bid;
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new IllegalStateException("Concurrent bid cancellation conflict for bidId=" + bidId + "; retry", ex);
        } finally {
            lock.unlock();
            if (!lock.hasQueuedThreads()) {
                bidLocks.remove(bidId.toString(), lock);
            }
        }
    }
}