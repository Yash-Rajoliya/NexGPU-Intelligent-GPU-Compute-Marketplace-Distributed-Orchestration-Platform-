package com.dgcm.marketplace.pricing;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class SupplyDemandCalculator {

    public double calculateUtilizationPct(int totalGpus, int availableGpus) {
        if (totalGpus <= 0) {
            return 0.0;
        }
        int clampedAvailable = Math.max(0, Math.min(totalGpus, availableGpus));
        double used = totalGpus - clampedAvailable;
        double pct = (used / totalGpus) * 100.0;
        return Math.round(pct * 100.0) / 100.0;
    }

    public BigDecimal calculateDemandRatio(int totalBidGpus, int availableGpus) {
        if (availableGpus <= 0) {
            return totalBidGpus > 0 ? new BigDecimal("3.0000") : BigDecimal.ONE;
        }
        return BigDecimal.valueOf(Math.max(0, totalBidGpus))
                .divide(BigDecimal.valueOf(availableGpus), 4, RoundingMode.HALF_UP);
    }
}