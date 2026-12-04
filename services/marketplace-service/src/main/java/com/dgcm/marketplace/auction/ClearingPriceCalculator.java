package com.dgcm.marketplace.auction;

import com.dgcm.marketplace.domain.Ask;
import com.dgcm.marketplace.domain.Bid;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

@Component
public class ClearingPriceCalculator {

    public BigDecimal calculateUniformClearingPrice(
            List<Bid> bids,
            List<Ask> asks,
            int totalSupplyGpus,
            BigDecimal fallbackPrice
    ) {
        if (totalSupplyGpus <= 0 || bids == null || bids.isEmpty()) {
            return fallbackPrice != null ? fallbackPrice.setScale(8, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP);
        }

        List<Bid> sortedBids = bids.stream()
                .filter(b -> b.remainingGpuCount() > 0)
                .sorted(Comparator.comparing(Bid::getMaximumPricePerGpuHour).reversed()
                        .thenComparing(Bid::getCreatedAt))
                .toList();

        if (sortedBids.isEmpty()) {
            return fallbackPrice != null ? fallbackPrice.setScale(8, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP);
        }

        int cumulativeDemand = 0;
        BigDecimal marginalPrice = sortedBids.get(0).getMaximumPricePerGpuHour();
        for (Bid bid : sortedBids) {
            int take = Math.min(bid.remainingGpuCount(), Math.max(0, totalSupplyGpus - cumulativeDemand));
            if (take > 0) {
                cumulativeDemand += take;
                marginalPrice = bid.getMaximumPricePerGpuHour();
            }
            if (cumulativeDemand >= totalSupplyGpus) {
                break;
            }
        }

        if (asks != null && !asks.isEmpty()) {
            BigDecimal lowestAsk = asks.stream()
                    .filter(a -> a.remainingGpuCount() > 0 && a.minimumPricePerGpuHour() != null)
                    .map(Ask::minimumPricePerGpuHour)
                    .min(BigDecimal::compareTo)
                    .orElse(null);
            if (lowestAsk != null && marginalPrice.compareTo(lowestAsk) < 0) {
                return fallbackPrice != null ? fallbackPrice.setScale(8, RoundingMode.HALF_UP) : lowestAsk.setScale(8, RoundingMode.HALF_UP);
            }
        }

        return marginalPrice.setScale(8, RoundingMode.HALF_UP);
    }
}