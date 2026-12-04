package com.dgcm.marketplace.pricing;

import com.dgcm.marketplace.domain.Market;
import com.dgcm.marketplace.domain.MarketTier;
import com.dgcm.marketplace.domain.Price;
import com.dgcm.marketplace.events.MarketEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Service
public class DynamicPricingService {

    private static final BigDecimal MIN_MULTIPLIER = new BigDecimal("0.40");
    private static final BigDecimal MAX_MULTIPLIER = new BigDecimal("4.00");
    private static final BigDecimal SURGE_THRESHOLD_PCT = new BigDecimal("85.0");
    private static final BigDecimal SURGE_STEP = new BigDecimal("1.35");

    private final SupplyDemandCalculator supplyDemandCalculator;
    private final PriceHistoryService priceHistoryService;
    private final MarketEventPublisher marketEventPublisher;

    public DynamicPricingService(
            SupplyDemandCalculator supplyDemandCalculator,
            PriceHistoryService priceHistoryService,
            MarketEventPublisher marketEventPublisher
    ) {
        this.supplyDemandCalculator = supplyDemandCalculator;
        this.priceHistoryService = priceHistoryService;
        this.marketEventPublisher = marketEventPublisher;
    }

    public Price recalculatePrice(Market market, int activeBidGpus, BigDecimal clearingPriceOverride) {
        double utilPct = supplyDemandCalculator.calculateUtilizationPct(
                market.getTotalGpus(),
                market.getAvailableGpus()
        );
        BigDecimal demandRatio = supplyDemandCalculator.calculateDemandRatio(
                activeBidGpus,
                market.getAvailableGpus()
        );

        MarketTier tier = market.getPricingTier() != null ? market.getPricingTier() : MarketTier.SPOT;
        BigDecimal base = market.getBasePricePerGpuHour();
        BigDecimal previous = market.getCurrentPricePerGpuHour();

        BigDecimal multiplier = tier.getDefaultMultiplier()
                .add(BigDecimal.valueOf(utilPct).divide(BigDecimal.valueOf(100.0), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("0.60")))
                .add(demandRatio.subtract(BigDecimal.ONE).max(BigDecimal.ZERO).multiply(new BigDecimal("0.20")));

        BigDecimal surgeMultiplier = BigDecimal.ONE;
        if (BigDecimal.valueOf(utilPct).compareTo(SURGE_THRESHOLD_PCT) >= 0) {
            surgeMultiplier = SURGE_STEP;
            multiplier = multiplier.multiply(surgeMultiplier);
        }

        if (multiplier.compareTo(MIN_MULTIPLIER) < 0) {
            multiplier = MIN_MULTIPLIER;
        } else if (multiplier.compareTo(MAX_MULTIPLIER) > 0) {
            multiplier = MAX_MULTIPLIER;
        }

        BigDecimal computed = clearingPriceOverride != null
                ? clearingPriceOverride.setScale(8, RoundingMode.HALF_UP)
                : base.multiply(multiplier).setScale(8, RoundingMode.HALF_UP);

        if (computed.compareTo(BigDecimal.ZERO) < 0) {
            computed = BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP);
        }

        Price price = new Price(
                market.getGpuModel(),
                market.getRegionCode(),
                tier,
                previous,
                computed,
                market.getCurrency(),
                utilPct,
                surgeMultiplier,
                Instant.now()
        );

        market.setCurrentPricePerGpuHour(computed);
        priceHistoryService.record(price);
        if (marketEventPublisher != null) {
            marketEventPublisher.publishPriceUpdated(price, market);
        }
        return price;
    }
}