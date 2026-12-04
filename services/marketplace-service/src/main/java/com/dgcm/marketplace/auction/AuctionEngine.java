package com.dgcm.marketplace.auction;

import com.dgcm.marketplace.domain.Ask;
import com.dgcm.marketplace.domain.Bid;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class AuctionEngine {

    private final BidValidator bidValidator;
    private final BidMatcher bidMatcher;
    private final ClearingPriceCalculator clearingPriceCalculator;

    public AuctionEngine(
            BidValidator bidValidator,
            BidMatcher bidMatcher,
            ClearingPriceCalculator clearingPriceCalculator
    ) {
        this.bidValidator = bidValidator;
        this.bidMatcher = bidMatcher;
        this.clearingPriceCalculator = clearingPriceCalculator;
    }

    public record AuctionClearingResult(
            UUID auctionId,
            String gpuModel,
            String regionCode,
            BigDecimal clearingPricePerGpuHour,
            int clearedGpuCount,
            int winningBidCount,
            List<BidMatcher.MatchResult> matches,
            Instant clearedAt
    ) {}

    public AuctionClearingResult clearAuction(
            MarketWindow window,
            List<Bid> bids,
            List<Ask> asks,
            BigDecimal reservePrice,
            BigDecimal fallbackPrice,
            Instant now
    ) {
        if (bids != null) {
            for (Bid bid : bids) {
                bidValidator.validateBid(bid, reservePrice, null);
            }
        }

        int totalSupply = asks == null ? 0 : asks.stream().mapToInt(Ask::remainingGpuCount).sum();
        BigDecimal clearingPrice = clearingPriceCalculator.calculateUniformClearingPrice(
                bids,
                asks,
                totalSupply,
                fallbackPrice
        );

        List<BidMatcher.MatchResult> rawMatches = bidMatcher.matchBidsToAsks(bids, asks);
        List<BidMatcher.MatchResult> uniformMatches = rawMatches.stream()
                .map(m -> new BidMatcher.MatchResult(
                        m.bidId(),
                        m.tenantId(),
                        m.providerId(),
                        m.clusterId(),
                        m.matchedGpus(),
                        clearingPrice
                ))
                .toList();

        int clearedGpus = uniformMatches.stream().mapToInt(BidMatcher.MatchResult::matchedGpus).sum();
        Map<UUID, Integer> gpusByBid = uniformMatches.stream()
                .collect(Collectors.groupingBy(
                        BidMatcher.MatchResult::bidId,
                        Collectors.summingInt(BidMatcher.MatchResult::matchedGpus)
                ));

        return new AuctionClearingResult(
                window != null ? window.auctionId() : UUID.randomUUID(),
                window != null ? window.gpuModel() : "unknown",
                window != null ? window.regionCode() : null,
                clearingPrice,
                clearedGpus,
                gpusByBid.size(),
                uniformMatches,
                now != null ? now : Instant.now()
        );
    }
}