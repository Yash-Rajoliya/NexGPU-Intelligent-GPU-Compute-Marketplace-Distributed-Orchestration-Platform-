package com.dgcm.checkpoint.api;

import com.dgcm.checkpoint.recovery.RecoveryExecutor;
import com.dgcm.checkpoint.recovery.RecoveryPlanner;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recovery")
public class RecoveryController {

    public record RecoverWorkloadRequest(
            UUID workloadId,
            UUID tenantId,
            UUID targetNodeId
    ) {}

    private final RecoveryPlanner recoveryPlanner;
    private final RecoveryExecutor recoveryExecutor;

    public RecoveryController(
            RecoveryPlanner recoveryPlanner,
            RecoveryExecutor recoveryExecutor
    ) {
        this.recoveryPlanner = recoveryPlanner;
        this.recoveryExecutor = recoveryExecutor;
    }

    @GetMapping("/plan/{workloadId}")
    public ResponseEntity<RecoveryPlanner.RecoveryPlan> plan(
            @PathVariable UUID workloadId,
            @RequestParam("tenantId") UUID tenantId,
            @RequestParam(value = "targetNodeId", required = false) UUID targetNodeId
    ) {
        return ResponseEntity.ok(recoveryPlanner.buildPlan(workloadId, tenantId, targetNodeId));
    }

    @PostMapping
    public ResponseEntity<RecoveryExecutor.RecoveryOutcome> recover(@RequestBody RecoverWorkloadRequest request) {
        return ResponseEntity.ok(recoveryExecutor.recoverWorkload(
                request.workloadId(),
                request.tenantId(),
                request.targetNodeId()
        ));
    }

    @GetMapping("/{workloadId}")
    public ResponseEntity<RecoveryExecutor.RecoveryOutcome> getLastOutcome(@PathVariable UUID workloadId) {
        RecoveryExecutor.RecoveryOutcome outcome = recoveryExecutor.getLastRecovery(workloadId);
        return outcome != null ? ResponseEntity.ok(outcome) : ResponseEntity.notFound().build();
    }
}