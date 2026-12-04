package com.dgcm.marketplace.service;

import com.dgcm.marketplace.domain.Auction;
import com.dgcm.marketplace.exception.AuctionNotFoundException;
import com.dgcm.marketplace.repository.AuctionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuctionService {
    private final AuctionRepository auctions;
    private final MarketplaceEventPublisher events;
    private final ClearingPriceService clearingPriceService;

    public AuctionService(AuctionRepository auctions,
                          MarketplaceEventPublisher events,
                          ClearingPriceService clearingPriceService) {
        this.auctions = auctions;
        this.events = events;
        this.clearingPriceService = clearingPriceService;
    }

    @Transactional
    public Auction create(UUID providerId, String gpuModel, String region,
                          int gpuCount, BigDecimal startingPrice,
                          Instant startsAt, Instant endsAt) {
        if (providerId == null || gpuModel == null || region == null
                || gpuCount < 1 || startingPrice == null
                || startingPrice.signum() <= 0) {
            throw new IllegalArgumentException("Invalid auction parameters");
        }
        Auction auction = auctions.save(Auction.create(
                providerId, gpuModel.trim(), region.trim(), gpuCount,
                startingPrice, startsAt, endsAt));

        String eventType = auction.getStatus() == Auction.Status.OPEN
                ? "auction.started" : "auction.created";
        events.publish(eventType, auction.getId(), providerId,
                java.util.Map.of(
                        "auctionId", auction.getId().toString(),
                        "gpuModel", auction.getGpuModel(),
                        "region", auction.getRegion(),
                        "status", auction.getStatus().name()));
        return auction;
    }

    @Transactional(readOnly = true)
    public Auction get(UUID auctionId) {
        return auctions.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException(auctionId));
    }

    @Transactional
    public Auction close(UUID auctionId) {
        Auction auction = auctions.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException(auctionId));
        BigDecimal clearingPrice =
                clearingPriceService.calculateForAuction(auctionId);
        auction.close(clearingPrice);
        events.publish("auction.completed", auction.getId(),
                auction.getProviderId(),
                java.util.Map.of(
                        "auctionId", auction.getId().toString(),
                        "status", auction.getStatus().name(),
                        "clearingPrice", clearingPrice == null
                                ? "0" : clearingPrice.toPlainString()));
        return auction;
    }
}