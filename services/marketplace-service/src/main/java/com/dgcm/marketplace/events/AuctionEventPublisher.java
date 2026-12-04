package com.dgcm.marketplace.events;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class AuctionEventPublisher {

    private final MarketEventPublisher marketEventPublisher;

    public AuctionEventPublisher(MarketEventPublisher marketEventPublisher) {
        this.marketEventPublisher = marketEventPublisher;
    }

    public void publishAuctionOpened(
            UUID auctionId,
            String regionCode,
            String gpuModel,
            int availableGpuCount,
            String pricingMode,
            String mechanism,
            BigDecimal reservePrice,
            String currency,
            Instant startsAt,
            Instant endsAt
    ) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("region_code", regionCode);
        data.put("gpu_model", gpuModel);
        data.put("available_gpu_count", availableGpuCount);
        data.put("pricing_mode", pricingMode);
        data.put("mechanism", mechanism);
        data.put("reserve_price_per_gpu_hour", reservePrice);
        data.put("currency", currency);
        data.put("starts_at", startsAt.toString());
        data.put("ends_at", endsAt.toString());
        data.put("status", "RUNNING");

        marketEventPublisher.publish("market.auction.opened", auctionId.toString(), null, data);
    }

    public void publishAuctionCleared(
            UUID auctionId,
            String regionCode,
            String gpuModel,
            int clearedGpuCount,
            int winningBidCount,
            BigDecimal clearingPrice,
            String currency,
            Instant clearedAt
    ) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("region_code", regionCode);
        data.put("gpu_model", gpuModel);
        data.put("cleared_gpu_count", clearedGpuCount);
        data.put("winning_bid_count", winningBidCount);
        data.put("clearing_price_per_gpu_hour", clearingPrice);
        data.put("currency", currency);
        data.put("cleared_at", clearedAt.toString());
        data.put("status", "COMPLETED");

        marketEventPublisher.publish("market.auction.cleared", auctionId.toString(), null, data);
    }
}