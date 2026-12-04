package com.dgcm.marketplace.events;

import com.dgcm.marketplace.domain.Bid;
import com.dgcm.marketplace.domain.Reservation;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class BidEventPublisher {

    private final MarketEventPublisher marketEventPublisher;

    public BidEventPublisher(MarketEventPublisher marketEventPublisher) {
        this.marketEventPublisher = marketEventPublisher;
    }

    public void publishBidSubmitted(Bid bid) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("submitted_by_user_id", bid.getUserId() != null ? bid.getUserId().toString() : null);
        data.put("workload_id", bid.getWorkloadId() != null ? bid.getWorkloadId().toString() : null);
        data.put("auction_id", bid.getAuctionId() != null ? bid.getAuctionId().toString() : null);
        data.put("region_code", bid.getRegionCode());
        data.put("gpu_model", bid.getGpuModel());
        data.put("gpu_count", bid.getGpuCount());
        data.put("maximum_price_per_gpu_hour", bid.getMaximumPricePerGpuHour());
        data.put("currency", bid.getCurrency());
        data.put("allow_partial_fill", bid.isAllowPartialFill());
        data.put("status", bid.getStatus());
        data.put("expires_at", bid.getExpiresAt() != null ? bid.getExpiresAt().toString() : null);

        marketEventPublisher.publish(
                "market.bid.submitted",
                bid.getId().toString(),
                bid.getTenantId().toString(),
                data
        );
    }

    public void publishBidMatched(
            Bid bid,
            UUID providerId,
            UUID clusterId,
            int matchedGpus,
            BigDecimal matchedPrice
    ) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("match_id", UUID.randomUUID().toString());
        data.put("auction_id", bid.getAuctionId() != null ? bid.getAuctionId().toString() : null);
        data.put("workload_id", bid.getWorkloadId() != null ? bid.getWorkloadId().toString() : null);
        data.put("provider_id", providerId != null ? providerId.toString() : null);
        data.put("cluster_id", clusterId != null ? clusterId.toString() : null);
        data.put("region_code", bid.getRegionCode());
        data.put("gpu_model", bid.getGpuModel());
        data.put("matched_gpu_count", matchedGpus);
        data.put("total_filled_gpu_count", bid.getFilledGpuCount());
        data.put("remaining_gpu_count", bid.remainingGpuCount());
        data.put("matched_price_per_gpu_hour", matchedPrice);
        data.put("currency", bid.getCurrency());
        data.put("bid_status", bid.getStatus());
        data.put("matched_at", Instant.now().toString());

        marketEventPublisher.publish(
                "market.bid.matched",
                bid.getId().toString(),
                bid.getTenantId().toString(),
                data
        );
    }

    public void publishReservationCreated(Reservation reservation) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("workload_id", reservation.getWorkloadId() != null ? reservation.getWorkloadId().toString() : null);
        data.put("bid_id", reservation.getBidId() != null ? reservation.getBidId().toString() : null);
        data.put("provider_id", reservation.getProviderId().toString());
        data.put("cluster_id", reservation.getClusterId() != null ? reservation.getClusterId().toString() : null);
        data.put("gpu_id", reservation.getGpuId() != null ? reservation.getGpuId().toString() : null);
        data.put("gpu_count", reservation.getGpuCount());
        data.put("agreed_price_per_gpu_hour", reservation.getAgreedPricePerGpuHour());
        data.put("currency", reservation.getCurrency());
        data.put("status", reservation.getStatus());
        data.put("reserved_at", reservation.getReservedAt().toString());
        data.put("expires_at", reservation.getExpiresAt() != null ? reservation.getExpiresAt().toString() : null);

        marketEventPublisher.publish(
                "market.reservation.created",
                reservation.getId().toString(),
                reservation.getTenantId().toString(),
                data
        );
    }
}