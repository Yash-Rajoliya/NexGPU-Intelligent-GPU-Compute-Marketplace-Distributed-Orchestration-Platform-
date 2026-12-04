package com.dgcm.marketplace.application;

import com.dgcm.marketplace.domain.Market;
import com.dgcm.marketplace.domain.Price;
import com.dgcm.marketplace.pricing.DynamicPricingService;
import com.dgcm.marketplace.pricing.PriceHistoryService;
import com.dgcm.marketplace.repository.MarketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class MarketService {

    private final MarketRepository marketRepository;
    private final DynamicPricingService dynamicPricingService;
    private final PriceHistoryService priceHistoryService;

    public MarketService(
            MarketRepository marketRepository,
            DynamicPricingService dynamicPricingService,
            PriceHistoryService priceHistoryService
    ) {
        this.marketRepository = marketRepository;
        this.dynamicPricingService = dynamicPricingService;
        this.priceHistoryService = priceHistoryService;
    }

    @Transactional(readOnly = true)
    public List<Market> listMarkets() {
        return marketRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Market getMarket(UUID marketId) {
        return marketRepository.findById(marketId)
                .orElseThrow(() -> new NoSuchElementException("Market not found: " + marketId));
    }

    @Transactional
    public Price refreshPrice(String gpuModel, String regionCode, int activeBidGpus) {
        Market market = marketRepository
                .findFirstByGpuModelIgnoreCaseAndRegionCodeIgnoreCase(gpuModel, regionCode)
                .orElseThrow(() -> new NoSuchElementException("Market not found for model=" + gpuModel + ", region=" + regionCode));

        Price updated = dynamicPricingService.recalculatePrice(market, activeBidGpus, null);
        marketRepository.save(market);
        return updated;
    }

    public List<Price> getPriceHistory(String gpuModel, String regionCode, int limit) {
        return priceHistoryService.getHistory(gpuModel, regionCode, limit);
    }
}