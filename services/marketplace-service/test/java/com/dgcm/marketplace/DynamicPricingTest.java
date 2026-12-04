package com.dgcm.marketplace;

import com.dgcm.marketplace.domain.Market;
import com.dgcm.marketplace.domain.MarketTier;
import com.dgcm.marketplace.domain.Price;
import com.dgcm.marketplace.pricing.DynamicPricingService;
import com.dgcm.marketplace.pricing.PriceHistoryService;
import com.dgcm.marketplace.pricing.SupplyDemandCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DynamicPricingTest {

    private DynamicPricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new DynamicPricingService(
                new SupplyDemandCalculator(),
                new PriceHistoryService(),
                null
        );
    }

    @Test
    void appliesSurgeMultiplierAtHighUtilization() {
        Market market = new Market();
        market.setId(UUID.randomUUID());
        market.setMarketKey("h100-us-east-1");
        market.setGpuModel("H100-SXM5");
        market.setRegionCode("us-east-1");
        market.setPricingTier(MarketTier.SPOT);
        market.setBasePricePerGpuHour(new BigDecimal("3.00"));
        market.setCurrentPricePerGpuHour(new BigDecimal("2.10"));
        market.setCurrency("USD");
        market.setTotalGpus(100);
        market.setAvailableGpus(10); // 90% utilization

        Price updated = pricingService.recalculatePrice(market, 20, null);

        assertEquals(90.0, updated.utilizationPct());
        assertTrue(updated.currentPricePerGpuHour().compareTo(updated.previousPricePerGpuHour()) > 0);
        assertEquals(0, updated.surgeMultiplier().compareTo(new BigDecimal("1.35")));
    }
}