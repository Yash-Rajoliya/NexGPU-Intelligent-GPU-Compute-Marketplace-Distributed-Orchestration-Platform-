package com.dgcm.billing;

import com.dgcm.billing.billing.CostCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CostCalculatorTest {

    @Test
    void calculatesGpuHoursAndTieredCostsAccurately() {
        CostCalculator calculator = new CostCalculator();

        // 4x H100-SXM5 for 30 minutes (1800s) = 2.0 GPU-hours @ $3.49/hr = $6.98
        CostCalculator.CostBreakdown onDemand = calculator.calculate(
                4,
                1800L,
                "H100-SXM5",
                "ON_DEMAND",
                null
        );
        assertEquals(new BigDecimal("2.000000"), onDemand.gpuHours());
        assertEquals(new BigDecimal("3.490000"), onDemand.unitRatePerGpuHour());
        assertEquals(new BigDecimal("6.980000"), onDemand.totalCost());

        // Spot tier applies 0.60 multiplier -> $2.094000/hr * 2.0 = $4.188000
        CostCalculator.CostBreakdown spot = calculator.calculate(
                4,
                1800L,
                "H100-SXM5",
                "SPOT",
                null
        );
        assertEquals(new BigDecimal("2.094000"), spot.unitRatePerGpuHour());
        assertEquals(new BigDecimal("4.188000"), spot.totalCost());
    }
}