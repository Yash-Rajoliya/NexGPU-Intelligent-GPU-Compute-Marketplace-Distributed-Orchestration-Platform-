package com.dgcm.marketplace.auction;

import com.dgcm.marketplace.domain.Ask;
import com.dgcm.marketplace.domain.Bid;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Component
public class BidMatcher {

    public record MatchResult(
            UUID bidId,
            UUID tenantId,
            UUID providerId,
            UUID clusterId,
            int matchedGpus,
            BigDecimal executionPricePerGpuHour
    ) {}

    public List<MatchResult> matchBidsToAsks(List<Bid> bids, List<Ask> asks) {
        if (bids == null || bids.isEmpty() || asks == null || asks.isEmpty()) {
            return List.of();
        }

        List<Bid> sortedBids = bids.stream()
                .filter(b -> b.remainingGpuCount() > 0)
                .sorted(Comparator.comparing(Bid::getMaximumPricePerGpuHour).reversed()
                        .thenComparing(Bid::getCreatedAt))
                .toList();

        List<Ask> workingAsks = asks.stream()
                .filter(a -> a.remainingGpuCount() > 0)
                .sorted(Comparator.comparing(Ask::minimumPricePerGpuHour)
                        .thenComparing(Ask::createdAt))
                .map(a -> a)
                .toList();

        int[] askAllocated = new int[workingAsks.size()];
        List<MatchResult> matches = new ArrayList<>();

        for (Bid bid : sortedBids) {
            int needed = bid.remainingGpuCount();
            if (needed <= 0) {
                continue;
            }

            int totalEligibleSupply = 0;
            for (int i = 0; i < workingAsks.size(); i++) {
                Ask ask = workingAsks.get(i);
                int rem = ask.remainingGpuCount() - askAllocated[i];
                if (rem > 0 && bid.getMaximumPricePerGpuHour().compareTo(ask.minimumPricePerGpuHour()) >= 0) {
                    totalEligibleSupply += rem;
                }
            }

            if (!bid.isAllowPartialFill() && totalEligibleSupply < needed) {
                continue;
            }

            int matchedForBid = 0;
            for (int i = 0; i < workingAsks.size() && matchedForBid < needed; i++) {
                Ask ask = workingAsks.get(i);
                int rem = ask.remainingGpuCount() - askAllocated[i];
                if (rem <= 0 || bid.getMaximumPricePerGpuHour().compareTo(ask.minimumPricePerGpuHour()) < 0) {
                    continue;
                }
                int take = Math.min(needed - matchedForBid, rem);
                askAllocated[i] += take;
                matchedForBid += take;

                matches.add(new MatchResult(
                        bid.getId(),
                        bid.getTenantId(),
                        ask.providerId(),
                        ask.clusterId(),
                        take,
                        ask.minimumPricePerGpuHour()
                ));
            }
        }

        return matches;
    }
}