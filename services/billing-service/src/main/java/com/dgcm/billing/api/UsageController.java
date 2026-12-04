package com.dgcm.billing.api;

import com.dgcm.billing.billing.BillingEngine;
import com.dgcm.billing.billing.UsageMeter;
import com.dgcm.billing.domain.UsageRecord;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/billing/usage")
public class UsageController {

    private final UsageMeter usageMeter;
    private final BillingEngine billingEngine;

    public UsageController(UsageMeter usageMeter, BillingEngine billingEngine) {
        this.usageMeter = usageMeter;
        this.billingEngine = billingEngine;
    }

    @PostMapping
    public ResponseEntity<UsageRecord> recordUsage(@RequestBody UsageMeter.MeterUsageCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usageMeter.recordUsage(command));
    }

    @PostMapping("/settle")
    public ResponseEntity<BillingEngine.MeterAndSettleResult> meterAndSettle(
            @RequestBody UsageMeter.MeterUsageCommand command
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(billingEngine.meterAndSettleUsage(command));
    }

    @GetMapping("/tenants/{tenantId}")
    public ResponseEntity<List<UsageRecord>> getTenantUsage(
            @PathVariable UUID tenantId,
            @RequestParam("start") Instant start,
            @RequestParam("end") Instant end
    ) {
        return ResponseEntity.ok(usageMeter.getUsageForWindow(tenantId, start, end));
    }

    @GetMapping("/workloads/{workloadId}")
    public ResponseEntity<List<UsageRecord>> getWorkloadUsage(@PathVariable UUID workloadId) {
        return ResponseEntity.ok(usageMeter.getUsageByWorkload(workloadId));
    }
}