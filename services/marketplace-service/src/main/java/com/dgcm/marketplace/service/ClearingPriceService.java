package com.dgcm.marketplace.service;

import com.dgcm.marketplace.domain.Bid;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class MatchingEngine {
    private static final Comparator<Bid> BID_PRIORITY =
            Comparator.comparing(Bid::getMaxPricePerGpuHour).reversed()
                    .thenComparing(Bid::getCreatedAt);

    public Optional<Bid> selectWinningBid(
            List<Bid> eligibleBids, int availableGpuCount) {
        if (eligibleBids == null || availableGpuCount < 1) {
            return Optional.empty();
        }

        return eligibleBids.stream()
                .filter(b -> b.getStatus() == Bid.Status.SUBMITTED)
                .filter(b -> b.getExpiresAt().isAfter(java.time.Instant.now()))
                .filter(b -> b.getGpuCount() <= availableGpuCount)
                .sorted(BID_PRIORITY)
                .findFirst();
    }

    public boolean isPriceCompatible(BigDecimal bidPrice,
                                     BigDecimal minimumPrice) {
        return bidPrice != null && minimumPrice != null
                && bidPrice.compareTo(minimumPrice) >= 0;
    }
}