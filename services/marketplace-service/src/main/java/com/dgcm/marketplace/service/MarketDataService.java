package com.dgcm.marketplace.service;

import com.dgcm.marketplace.api.model.MarketPriceResponse;
import com.dgcm.marketplace.domain.Auction;
import com.dgcm.marketplace.domain.MarketPrice;
import com.dgcm.marketplace.repository.AuctionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MarketDataService {
    private final AuctionRepository auctions;

    @PersistenceContext
    private EntityManager entityManager;

    public MarketDataService(AuctionRepository auctions) {
        this.auctions = auctions;
    }

    @Transactional(readOnly = true)
    public List<MarketPriceResponse> getPrices(String gpuModel, String region) {
        List<MarketPrice> prices = entityManager.createQuery(
                "select m from MarketPrice m "
                        + "where (:model is null or m.gpuModel = :model) "
                        + "and (:region is null or m.region = :region) "
                        + "order by m.observedAt desc",
                MarketPrice.class)
                .setParameter("model", gpuModel)
                .setParameter("region", region)
                .setMaxResults(100)
                .getResultList();

        return prices.stream().map(MarketPriceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BigDecimal getIndicativePrice(String gpuModel, String region) {
        return auctions.findAllByGpuModelAndRegionAndStatus(
                        gpuModel, region, Auction.Status.OPEN).stream()
                .map(Auction::getStartingPricePerGpuHour)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
    }
}