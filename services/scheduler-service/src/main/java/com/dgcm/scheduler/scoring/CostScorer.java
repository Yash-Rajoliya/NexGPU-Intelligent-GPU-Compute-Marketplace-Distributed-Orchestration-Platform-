package com.dgcm.scheduler.scoring;

import com.dgcm.scheduler.placement.PlacementConstraints;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CostScorer {

    public double score(PlacementConstraints constraints, PlacementConstraints.NodeCandidate node) {
        BigDecimal nodePrice = node.hourlyPricePerGpu();
        if (nodePrice == null || nodePrice.compareTo(BigDecimal.ZERO) <= 0) {
            return 100.0;
        }
        BigDecimal budget = constraints.maxPricePerGpuHour();
        if (budget == null || budget.compareTo(BigDecimal.ZERO) <= 0) {
            // Normalize against reference $5.00/GPU-hr
            BigDecimal ratio = nodePrice.divide(new BigDecimal("5.00"), 4, RoundingMode.HALF_UP);
            double raw = 100.0 - (ratio.doubleValue() * 50.0);
            return Math.max(10.0, Math.min(100.0, raw));
        }
        if (nodePrice.compareTo(budget) > 0) {
            return 0.0;
        }
        BigDecimal savingsRatio = budget.subtract(nodePrice)
                .divide(budget, 4, RoundingMode.HALF_UP);
        return Math.max(0.0, Math.min(100.0, 50.0 + (savingsRatio.doubleValue() * 50.0)));
    }
}