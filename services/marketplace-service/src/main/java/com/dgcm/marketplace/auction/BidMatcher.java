package com.dgcm.marketplace.auction;

import com.dgcm.marketplace.domain.Ask;
import com.dgcm.marketplace.domain.Bid;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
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

    private static final Comparator<Bid> BID_ORDER = Comparator
            .comparing(Bid::getMaximumPricePerGpuHour, Comparator.nullsFirst(BigDecimal::compareTo))
            .reversed()
            .thenComparing(b -> Objects.requireNonNullElse(b.getCreatedAt(), Instant.EPOCH))
            .thenComparing(b -> Objects.requireNonNullElse(b.getId(), new UUID(0L, 0L)));

    private static final Comparator<Ask> ASK_ORDER = Comparator
            .comparing(Ask::minimumPricePerGpuHour, Comparator.nullsLast(BigDecimal::compareTo))
            .thenComparing(a -> Objects.requireNonNullElse(a.createdAt(), Instant.EPOCH))
            .thenComparing(a -> Objects.requireNonNullElse(a.askId(), new UUID(0L, 0L)));

    public List<MatchResult> matchBidsToAsks(List<Bid> bids, List<Ask> asks) {
        return matchBidsToAsks(bids, asks, Instant.now());
    }

    public List<MatchResult> matchBidsToAsks(List<Bid> bids, List<Ask> asks, Instant now) {
        if (bids == null || bids.isEmpty() || asks == null || asks.isEmpty()) {
            return List.of();
        }

        Instant effectiveNow = now != null ? now : Instant.now();

        List<Bid> sortedBids = bids.stream()
                .filter(Objects::nonNull)
                .filter(b -> !"CANCELLED".equalsIgnoreCase(b.getStatus()))
                .filter(b -> !"FILLED".equalsIgnoreCase(b.getStatus()))
                .filter(b -> !b.isExpiredAt(effectiveNow))
                .filter(b -> b.remainingGpuCount() > 0 && b.getMaximumPricePerGpuHour() != null)
                .sorted(BID_ORDER)
                .toList();

        List<Ask> workingAsks = asks.stream()
                .filter(Objects::nonNull)
                .filter(a -> a.remainingGpuCount() > 0 && a.minimumPricePerGpuHour() != null)
                .sorted(ASK_ORDER)
                .toList();

        if (sortedBids.isEmpty() || workingAsks.isEmpty()) {
            return List.of();
        }

        int[] askAllocated = new int[workingAsks.size()];
        List<MatchResult> matches = new ArrayList<>();

        for (Bid bid : sortedBids) {
            int needed = bid.remainingGpuCount();
            if (needed <= 0) {
                continue;
            }

            List<Integer> eligibleAskIndices = new ArrayList<>();
            int totalEligibleSupply = 0;

            for (int i = 0; i < workingAsks.size(); i++) {
                Ask ask = workingAsks.get(i);
                if (!isCompatible(bid, ask)) {
                    continue;
                }
                int rem = ask.remainingGpuCount() - askAllocated[i];
                if (rem > 0 && bid.getMaximumPricePerGpuHour().compareTo(ask.minimumPricePerGpuHour()) >= 0) {
                    eligibleAskIndices.add(i);
                    totalEligibleSupply += rem;
                }
            }

            // All-or-nothing bids require full remaining GPU quantity to be satisfiable
            if (!bid.isAllowPartialFill() && totalEligibleSupply < needed) {
                continue;
            }

            int matchedForBid = 0;
            for (int idx : eligibleAskIndices) {
                if (matchedForBid >= needed) {
                    break;
                }
                Ask ask = workingAsks.get(idx);
                int rem = ask.remainingGpuCount() - askAllocated[idx];
                if (rem <= 0) {
                    continue;
                }
                int take = Math.min(needed - matchedForBid, rem);
                askAllocated[idx] += take;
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

    private boolean isCompatible(Bid bid, Ask ask) {
        if (bid.getGpuModel() != null && !bid.getGpuModel().isBlank()
                && ask.gpuModel() != null && !ask.gpuModel().isBlank()) {
            if (!bid.getGpuModel().equalsIgnoreCase(ask.gpuModel())) {
                return false;
            }
        }
        if (bid.getRegionCode() != null && !bid.getRegionCode().isBlank()
                && ask.regionCode() != null && !ask.regionCode().isBlank()) {
            if (!bid.getRegionCode().equalsIgnoreCase(ask.regionCode())) {
                return false;
            }
        }
        return true;
    }
}