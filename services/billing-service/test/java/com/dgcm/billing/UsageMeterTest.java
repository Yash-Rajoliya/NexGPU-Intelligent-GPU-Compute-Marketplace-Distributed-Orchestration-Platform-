package com.dgcm.billing;

import com.dgcm.billing.billing.CostCalculator;
import com.dgcm.billing.billing.UsageMeter;
import com.dgcm.billing.domain.UsageRecord;
import com.dgcm.billing.repository.UsageRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.default_schema="
})
class UsageMeterTest {

    @Autowired
    private UsageRepository usageRepository;

    @Test
    void recordsUsageIdempotentlyByKey() {
        UsageMeter meter = new UsageMeter(usageRepository, new CostCalculator(), null);

        UUID tenantId = UUID.randomUUID();
        UUID workloadId = UUID.randomUUID();
        Instant start = Instant.parse("2026-12-01T10:00:00Z");
        Instant end = Instant.parse("2026-12-01T11:00:00Z");

        UsageMeter.MeterUsageCommand cmd = new UsageMeter.MeterUsageCommand(
                "meter-key-1",
                tenantId,
                workloadId,
                UUID.randomUUID(),
                "H100-SXM5",
                8,
                start,
                end,
                "ON_DEMAND",
                new BigDecimal("3.00"),
                "USD"
        );

        UsageRecord first = meter.recordUsage(cmd);
        UsageRecord duplicate = meter.recordUsage(cmd);

        assertEquals(first.getId(), duplicate.getId());
        assertEquals(new BigDecimal("8.000000"), first.getGpuHours());
        assertEquals(new BigDecimal("24.000000"), first.getComputedCost());
    }
}