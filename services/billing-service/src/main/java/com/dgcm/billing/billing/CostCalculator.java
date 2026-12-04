package com.dgcm.billing.billing;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Map;

@Component
public class CostCalculator {

    private static final BigDecimal SECONDS_PER_HOUR = new BigDecimal("3600");

    private static final Map<String, BigDecimal> DEFAULT_RATES_USD = Map.of(
            "H100-SXM5", new BigDecimal("3.490000"),
            "H100-PCIE", new BigDecimal("2.890000"),
            "H200-SXM5", new BigDecimal("4.250000"),
            "A100-80GB", new BigDecimal("2.100000"),
            "A100-40GB", new BigDecimal("1.550000"),
            "L40S", new BigDecimal("1.250000"),
            "L4", new BigDecimal("0.750000"),
            "T4", new BigDecimal("0.450000")
    );

    public record CostBreakdown(
            BigDecimal gpuHours,
            BigDecimal unitRatePerGpuHour,
            BigDecimal totalCost
    ) {}

    public BigDecimal resolveHourlyRate(String gpuModel, String pricingTier, BigDecimal overrideRate) {
        if (overrideRate != null && overrideRate.compareTo(BigDecimal.ZERO) > 0) {
            return overrideRate.setScale(6, RoundingMode.HALF_UP);
        }
        String normalizedModel = gpuModel != null ? gpuModel.trim().toUpperCase(Locale.ROOT) : "H100-SXM5";
        BigDecimal base = DEFAULT_RATES_USD.getOrDefault(normalizedModel, new BigDecimal("2.000000"));
        String tier = pricingTier != null ? pricingTier.trim().toUpperCase(Locale.ROOT) : "ON_DEMAND";
        BigDecimal multiplier = switch (tier) {
            case "SPOT", "PREEMPTIBLE" -> new BigDecimal("0.60");
            case "RESERVED_1Y" -> new BigDecimal("0.75");
            case "RESERVED_3Y" -> new BigDecimal("0.55");
            default -> BigDecimal.ONE;
        };
        return base.multiply(multiplier).setScale(6, RoundingMode.HALF_UP);
    }

    public CostBreakdown calculate(
            int gpuCount,
            long durationSeconds,
            String gpuModel,
            String pricingTier,
            BigDecimal overrideRate
    ) {
        if (gpuCount <= 0) {
            throw new IllegalArgumentException("gpuCount must be positive");
        }
        if (durationSeconds < 0) {
            throw new IllegalArgumentException("durationSeconds cannot be negative");
        }
        BigDecimal gpuHours = BigDecimal.valueOf((long) gpuCount * durationSeconds)
                .divide(SECONDS_PER_HOUR, 6, RoundingMode.HALF_UP);
        BigDecimal rate = resolveHourlyRate(gpuModel, pricingTier, overrideRate);
        BigDecimal cost = gpuHours.multiply(rate).setScale(6, RoundingMode.HALF_UP);
        return new CostBreakdown(gpuHours, rate, cost);
    }
}