package com.dgcm.workload.api;

import com.dgcm.workload.api.model.WorkloadResponse;
import com.dgcm.workload.api.model.WorkloadStatusUpdateRequest;
import com.dgcm.workload.application.WorkloadApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workloads/{workloadId}/status")
public class WorkloadStatusController {

    private final WorkloadApplicationService workloadApplicationService;

    public WorkloadStatusController(WorkloadApplicationService workloadApplicationService) {
        this.workloadApplicationService = workloadApplicationService;
    }

    @GetMapping
    public ResponseEntity<WorkloadResponse> getStatus(
            @PathVariable UUID workloadId,
            Authentication authentication
    ) {
        UUID tenantId = extractTenantId(authentication);
        return ResponseEntity.ok(workloadApplicationService.getWorkload(workloadId, tenantId));
    }

    @PatchMapping
    public ResponseEntity<WorkloadResponse> transitionStatus(
            @PathVariable UUID workloadId,
            @RequestBody WorkloadStatusUpdateRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            Authentication authentication
    ) {
        UUID tenantId = extractTenantId(authentication);
        WorkloadResponse response = workloadApplicationService.transitionStatus(
                workloadId,
                tenantId,
                request,
                idempotencyKey
        );
        return ResponseEntity.ok(response);
    }

    private UUID extractTenantId(Authentication authentication) {
        if (authentication == null || authentication.getDetails() == null) {
            throw new IllegalArgumentException("Missing authenticated tenant context");
        }
        return UUID.fromString(authentication.getDetails().toString());
    }
}