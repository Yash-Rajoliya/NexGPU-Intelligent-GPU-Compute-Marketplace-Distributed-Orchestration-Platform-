package com.dgcm.marketplace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class DynamicPricingService {
    private static final BigDecimal MIN_MULTIPLIER = new BigDecimal("0.50");
    private static final BigDecimal MAX_MULTIPLIER = new BigDecimal("3.00");

    public BigDecimal calculate(
            BigDecimal basePrice,
            int availableGpuCount,
            int requestedGpuCount,
            double demandSignal) {
        if (basePrice == null || basePrice.signum() < 0
                || availableGpuCount < 0 || requestedGpuCount < 0
                || !Double.isFinite(demandSignal) || demandSignal < 0) {
            throw new IllegalArgumentException("Invalid pricing inputs");
        }

        double scarcity = requestedGpuCount == 0
                ? 0.0
                : (double) requestedGpuCount / Math.max(1, availableGpuCount);
        double rawMultiplier = 1.0 + Math.min(1.5, scarcity * 0.5)
                + Math.min(0.5, demandSignal * 0.1);
        BigDecimal multiplier = BigDecimal.valueOf(rawMultiplier)
                .max(MIN_MULTIPLIER).min(MAX_MULTIPLIER);

        return basePrice.multiply(multiplier)
                .setScale(6, RoundingMode.HALF_UP);
    }
}