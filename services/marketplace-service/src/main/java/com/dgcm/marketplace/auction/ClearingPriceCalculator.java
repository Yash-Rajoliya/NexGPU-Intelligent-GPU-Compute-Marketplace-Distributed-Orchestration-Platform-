package com.dgcm.marketplace.auction;

import com.dgcm.marketplace.domain.Ask;
import com.dgcm.marketplace.domain.Bid;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class ClearingPriceCalculator {

    private static final Comparator<Bid> BID_PRIORITY_ORDER = Comparator
            .comparing(Bid::getMaximumPricePerGpuHour, Comparator.nullsFirst(BigDecimal::compareTo))
            .reversed()
            .thenComparing(b -> Objects.requireNonNullElse(b.getCreatedAt(), Instant.EPOCH))
            .thenComparing(b -> Objects.requireNonNullElse(b.getId(), new UUID(0L, 0L)));

    private static final Comparator<Ask> ASK_PRIORITY_ORDER = Comparator
            .comparing(Ask::minimumPricePerGpuHour, Comparator.nullsLast(BigDecimal::compareTo))
            .thenComparing(a -> Objects.requireNonNullElse(a.createdAt(), Instant.EPOCH))
            .thenComparing(a -> Objects.requireNonNullElse(a.askId(), new UUID(0L, 0L)));

    public BigDecimal calculateUniformClearingPrice(
            List<Bid> bids,
            List<Ask> asks,
            int totalSupplyGpus,
            BigDecimal fallbackPrice
    ) {
        BigDecimal scaleFallback = fallbackPrice != null
                ? fallbackPrice.setScale(8, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP);

        if (totalSupplyGpus <= 0 || bids == null || bids.isEmpty()) {
            return scaleFallback;
        }

        List<Bid> eligibleBids = bids.stream()
                .filter(Objects::nonNull)
                .filter(b -> !"CANCELLED".equalsIgnoreCase(b.getStatus()))
                .filter(b -> b.remainingGpuCount() > 0 && b.getMaximumPricePerGpuHour() != null)
                .sorted(BID_PRIORITY_ORDER)
                .toList();

        if (eligibleBids.isEmpty()) {
            return scaleFallback;
        }

        List<Ask> eligibleAsks = asks == null ? List.of() : asks.stream()
                .filter(Objects::nonNull)
                .filter(a -> a.remainingGpuCount() > 0 && a.minimumPricePerGpuHour() != null)
                .sorted(ASK_PRIORITY_ORDER)
                .toList();

        BigDecimal lowestAskPrice = eligibleAsks.isEmpty()
                ? null
                : eligibleAsks.get(0).minimumPricePerGpuHour();

        int remainingSupply = totalSupplyGpus;
        BigDecimal lastMatchedBidPrice = null;
        BigDecimal firstUnmatchedBidPrice = null;

        for (Bid bid : eligibleBids) {
            if (lowestAskPrice != null && bid.getMaximumPricePerGpuHour().compareTo(lowestAskPrice) < 0) {
                if (firstUnmatchedBidPrice == null) {
                    firstUnmatchedBidPrice = bid.getMaximumPricePerGpuHour();
                }
                continue;
            }

            if (remainingSupply > 0) {
                int take = Math.min(bid.remainingGpuCount(), remainingSupply);
                if (take > 0) {
                    remainingSupply -= take;
                    lastMatchedBidPrice = bid.getMaximumPricePerGpuHour();
                }
                if (bid.remainingGpuCount() > take && firstUnmatchedBidPrice == null) {
                    firstUnmatchedBidPrice = bid.getMaximumPricePerGpuHour();
                }
            } else if (firstUnmatchedBidPrice == null) {
                firstUnmatchedBidPrice = bid.getMaximumPricePerGpuHour();
            }
        }

        if (lastMatchedBidPrice == null) {
            return scaleFallback;
        }

        BigDecimal clearingCandidate;
        if (remainingSupply == 0 && firstUnmatchedBidPrice != null) {
            // Excess demand at marginal clearing boundary: midpoint between last accepted and first rejected bid
            clearingCandidate = lastMatchedBidPrice.add(firstUnmatchedBidPrice)
                    .divide(BigDecimal.valueOf(2), 8, RoundingMode.HALF_UP);
        } else {
            clearingCandidate = lastMatchedBidPrice;
        }

        if (lowestAskPrice != null && clearingCandidate.compareTo(lowestAskPrice) < 0) {
            clearingCandidate = lowestAskPrice;
        }

        return clearingCandidate.setScale(8, RoundingMode.HALF_UP);
    }
}