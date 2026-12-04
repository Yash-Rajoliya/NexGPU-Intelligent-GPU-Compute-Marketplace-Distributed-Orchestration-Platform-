package com.dgcm.marketplace;

import com.dgcm.marketplace.auction.ClearingPriceCalculator;
import com.dgcm.marketplace.domain.Bid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ClearingPriceCalculatorTest {

    private ClearingPriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ClearingPriceCalculator();
    }

    @Test
    void returnsFallbackWhenNoBidsPresent() {
        BigDecimal price = calculator.calculateUniformClearingPrice(
                List.of(),
                List.of(),
                16,
                new BigDecimal("2.50")
        );
        assertEquals(0, price.compareTo(new BigDecimal("2.50")));
    }

    @Test
    void computesMarginalPriceAcrossSortedBids() {
        Instant now = Instant.now();
        Bid b1 = new Bid();
        b1.setId(UUID.randomUUID());
        b1.setGpuCount(4);
        b1.setMaximumPricePerGpuHour(new BigDecimal("4.00"));

        Bid b2 = new Bid();
        b2.setId(UUID.randomUUID());
        b2.setGpuCount(4);
        b2.setMaximumPricePerGpuHour(new BigDecimal("3.20"));

        BigDecimal clearing = calculator.calculateUniformClearingPrice(
                List.of(b2, b1),
                List.of(),
                6,
                new BigDecimal("1.00")
        );
        assertEquals(0, clearing.compareTo(new BigDecimal("3.20")));
    }
}