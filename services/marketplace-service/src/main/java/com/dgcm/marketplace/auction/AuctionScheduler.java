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
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class AuctionScheduler {

    private static final Logger log = LoggerFactory.getLogger(AuctionScheduler.class);
    private static final Duration WINDOW_DURATION = Duration.ofSeconds(30);

    private final MarketRepository marketRepository;
    private final DynamicPricingService dynamicPricingService;
    private final AuctionEventPublisher auctionEventPublisher;
    private final AtomicBoolean cycleRunning = new AtomicBoolean(false);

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
        if (!cycleRunning.compareAndSet(false, true)) {
            log.debug("Skipping overlapping auction clearing cycle");
            return;
        }
        try {
            List<Market> openMarkets = marketRepository.findByStatus("OPEN");
            for (Market market : openMarkets) {
                try {
                    Instant now = Instant.now();
                    UUID currentAuctionId = market.getActiveAuctionId() != null
                            ? market.getActiveAuctionId()
                            : UUID.randomUUID();

                    MarketWindow closingWindow = new MarketWindow(
                            currentAuctionId,
                            market.getGpuModel(),
                            market.getRegionCode(),
                            market.getPricingTier().name(),
                            "CONTINUOUS_DOUBLE_AUCTION",
                            now.minus(WINDOW_DURATION),
                            now,
                            "RUNNING"
                    ).transitionTo("CLEARING", now).transitionTo("COMPLETED", now);

                    dynamicPricingService.recalculatePrice(market, 0, null);
                    UUID nextAuctionId = UUID.randomUUID();
                    market.setActiveAuctionId(nextAuctionId);
                    marketRepository.save(market);

                    if (auctionEventPublisher != null) {
                        auctionEventPublisher.publishAuctionCleared(
                                closingWindow.auctionId(),
                                market.getRegionCode(),
                                market.getGpuModel(),
                                0,
                                0,
                                market.getCurrentPricePerGpuHour(),
                                market.getCurrency(),
                                now
                        );

                        MarketWindow nextWindow = new MarketWindow(
                                nextAuctionId,
                                market.getGpuModel(),
                                market.getRegionCode(),
                                market.getPricingTier().name(),
                                "CONTINUOUS_DOUBLE_AUCTION",
                                now,
                                now.plus(WINDOW_DURATION),
                                "SCHEDULED"
                        ).transitionTo("RUNNING", now);

                        auctionEventPublisher.publishAuctionOpened(
                                nextWindow.auctionId(),
                                market.getRegionCode(),
                                market.getGpuModel(),
                                Math.max(1, market.getAvailableGpus()),
                                nextWindow.pricingMode(),
                                nextWindow.mechanism(),
                                BigDecimal.ZERO,
                                market.getCurrency(),
                                nextWindow.opensAt(),
                                nextWindow.closesAt()
                        );
                    }
                } catch (Exception ex) {
                    log.error("Error running auction clearing cycle for market={}", market.getMarketKey(), ex);
                }
            }
        } finally {
            cycleRunning.set(false);
        }
    }
}