package com.dgcm.billing.billing;

import com.dgcm.billing.domain.UsageRecord;
import com.dgcm.billing.events.BillingEventPublisher;
import com.dgcm.billing.repository.UsageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class UsageMeter {

    public record MeterUsageCommand(
            String idempotencyKey,
            UUID tenantId,
            UUID workloadId,
            UUID nodeId,
            String gpuModel,
            int gpuCount,
            Instant windowStart,
            Instant windowEnd,
            String pricingTier,
            BigDecimal agreedRatePerGpuHour,
            String currency
    ) {}

    private final UsageRepository usageRepository;
    private final CostCalculator costCalculator;
    private final BillingEventPublisher eventPublisher;

    public UsageMeter(
            UsageRepository usageRepository,
            CostCalculator costCalculator,
            BillingEventPublisher eventPublisher
    ) {
        this.usageRepository = usageRepository;
        this.costCalculator = costCalculator;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public UsageRecord recordUsage(MeterUsageCommand cmd) {
        Objects.requireNonNull(cmd, "MeterUsageCommand is required");
        Objects.requireNonNull(cmd.tenantId(), "tenantId is required");
        Objects.requireNonNull(cmd.workloadId(), "workloadId is required");
        Objects.requireNonNull(cmd.windowStart(), "windowStart is required");
        Objects.requireNonNull(cmd.windowEnd(), "windowEnd is required");

        if (cmd.windowEnd().isBefore(cmd.windowStart())) {
            throw new IllegalArgumentException("windowEnd must not precede windowStart");
        }

        String idemKey = (cmd.idempotencyKey() != null && !cmd.idempotencyKey().isBlank())
                ? cmd.idempotencyKey().trim()
                : cmd.workloadId() + ":" + cmd.windowStart().toEpochMilli() + ":" + cmd.windowEnd().toEpochMilli();

        var existing = usageRepository.findByIdempotencyKey(idemKey);
        if (existing.isPresent()) {
            return existing.get();
        }

        long durationSeconds = Duration.between(cmd.windowStart(), cmd.windowEnd()).getSeconds();
        String model = (cmd.gpuModel() != null && !cmd.gpuModel().isBlank()) ? cmd.gpuModel().trim() : "H100-SXM5";
        CostCalculator.CostBreakdown breakdown = costCalculator.calculate(
                cmd.gpuCount(),
                durationSeconds,
                model,
                cmd.pricingTier(),
                cmd.agreedRatePerGpuHour()
        );

        UsageRecord record = new UsageRecord();
        record.setIdempotencyKey(idemKey);
        record.setTenantId(cmd.tenantId());
        record.setWorkloadId(cmd.workloadId());
        record.setNodeId(cmd.nodeId());
        record.setGpuModel(model);
        record.setGpuCount(cmd.gpuCount());
        record.setDurationSeconds(durationSeconds);
        record.setGpuHours(breakdown.gpuHours());
        record.setUnitRatePerGpuHour(breakdown.unitRatePerGpuHour());
        record.setComputedCost(breakdown.totalCost());
        record.setCurrency(cmd.currency() != null ? cmd.currency() : "USD");
        record.setPricingTier(cmd.pricingTier() != null ? cmd.pricingTier() : "ON_DEMAND");
        record.setWindowStart(cmd.windowStart());
        record.setWindowEnd(cmd.windowEnd());
        record.setBilled(false);

        UsageRecord saved = usageRepository.save(record);
        if (eventPublisher != null) {
            eventPublisher.publishUsageMetered(saved);
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public List<UsageRecord> getUsageForWindow(UUID tenantId, Instant start, Instant end) {
        return usageRepository.findByTenantIdAndWindowStartGreaterThanEqualAndWindowEndLessThanEqualOrderByWindowStartAsc(
                tenantId,
                start,
                end
        );
    }

    @Transactional(readOnly = true)
    public List<UsageRecord> getUsageByWorkload(UUID workloadId) {
        return usageRepository.findByWorkloadIdOrderByWindowStartAsc(workloadId);
    }
}