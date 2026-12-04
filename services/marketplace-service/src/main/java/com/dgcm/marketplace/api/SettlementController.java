package com.dgcm.marketplace.api;

import com.dgcm.marketplace.domain.Settlement;
import com.dgcm.marketplace.service.SettlementService;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/settlements")
public class SettlementController {
    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @GetMapping("/{settlementId}")
    public Settlement get(@PathVariable UUID settlementId) {
        return settlementService.get(settlementId);
    }

    @PostMapping("/{settlementId}/finalize")
    public Settlement finalizeSettlement(
            @PathVariable UUID settlementId) {
        return settlementService.finalizeSettlement(settlementId);
    }
}