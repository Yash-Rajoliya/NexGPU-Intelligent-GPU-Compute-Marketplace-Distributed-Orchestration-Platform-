package com.dgcm.marketplace.auction;

import com.dgcm.marketplace.domain.Market;
import com.dgcm.marketplace.events.AuctionEventPublisher;
import com.dgcm.marketplace.pricing.DynamicPricingService;
import com.dgcm.marketplace.repository.MarketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class AuctionScheduler {

    private static final Logger log = LoggerFactory.getLogger(AuctionScheduler.class);

    private final MarketRepository marketRepository;
    private final DynamicPricingService dynamicPricingService;
    private final AuctionEventPublisher auctionEventPublisher;

    public AuctionScheduler(
            MarketRepository marketRepository,
            DynamicPricingService dynamicPricingService,
            AuctionEventPublisher auctionEventPublisher
    ) {
        this.marketRepository = marketRepository;
        this.dynamicPricingService = dynamicPricingService;
        this.auctionEventPublisher = auctionEventPublisher;
    }

    @Scheduled(fixedDelayString = "${dgcm.marketplace.clearing-interval-ms:5000}")
    public void runClearingCycle() {
        List<Market> openMarkets = marketRepository.findByStatus("OPEN");
        for (Market market : openMarkets) {
            try {
                Instant now = Instant.now();
                UUID auctionId = market.getActiveAuctionId() != null ? market.getActiveAuctionId() : UUID.randomUUID();
                market.setActiveAuctionId(auctionId);

                dynamicPricingService.recalculatePrice(market, 0, null);
                marketRepository.save(market);

                if (auctionEventPublisher != null) {
                    auctionEventPublisher.publishAuctionCleared(
                            auctionId,
                            market.getRegionCode(),
                            market.getGpuModel(),
                            0,
                            0,
                            market.getCurrentPricePerGpuHour(),
                            market.getCurrency(),
                            now
                    );
                    UUID nextAuctionId = UUID.randomUUID();
                    market.setActiveAuctionId(nextAuctionId);
                    marketRepository.save(market);
                    auctionEventPublisher.publishAuctionOpened(
                            nextAuctionId,
                            market.getRegionCode(),
                            market.getGpuModel(),
                            Math.max(1, market.getAvailableGpus()),
                            market.getPricingTier().name(),
                            "CONTINUOUS_DOUBLE_AUCTION",
                            BigDecimal.ZERO,
                            market.getCurrency(),
                            now,
                            now.plus(Duration.ofSeconds(30))
                    );
                }
            } catch (Exception ex) {
                log.error("Error running auction clearing cycle for market={}", market.getMarketKey(), ex);
            }
        }
    }
}