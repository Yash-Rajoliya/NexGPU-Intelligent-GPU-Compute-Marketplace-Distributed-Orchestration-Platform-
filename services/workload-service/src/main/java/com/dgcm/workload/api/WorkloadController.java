package com.dgcm.workload.api;

import com.dgcm.workload.api.model.WorkloadResponse;
import com.dgcm.workload.api.model.WorkloadSubmitRequest;
import com.dgcm.workload.application.WorkloadApplicationService;
import com.dgcm.workload.application.WorkloadCancellationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workloads")
public class WorkloadController {

    private final WorkloadApplicationService workloadApplicationService;
    private final WorkloadCancellationService workloadCancellationService;

    public WorkloadController(
            WorkloadApplicationService workloadApplicationService,
            WorkloadCancellationService workloadCancellationService
    ) {
        this.workloadApplicationService = workloadApplicationService;
        this.workloadCancellationService = workloadCancellationService;
    }

    @PostMapping
    public ResponseEntity<WorkloadResponse> submitWorkload(
            @RequestBody WorkloadSubmitRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            Authentication authentication
    ) {
        UUID tenantId = extractTenantId(authentication);
        UUID userId = extractPrincipalId(authentication);
        WorkloadResponse response = workloadApplicationService.submitWorkload(tenantId, userId, request, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{workloadId}")
    public ResponseEntity<WorkloadResponse> getWorkload(
            @PathVariable UUID workloadId,
            Authentication authentication
    ) {
        UUID tenantId = extractTenantId(authentication);
        return ResponseEntity.ok(workloadApplicationService.getWorkload(workloadId, tenantId));
    }

    @DeleteMapping("/{workloadId}")
    public ResponseEntity<WorkloadResponse> cancelWorkload(
            @PathVariable UUID workloadId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            Authentication authentication
    ) {
        UUID tenantId = extractTenantId(authentication);
        UUID userId = extractPrincipalId(authentication);
        WorkloadResponse response = workloadCancellationService.cancelWorkload(
                workloadId,
                tenantId,
                userId != null ? userId.toString() : "api-user",
                "Cancelled via workload API",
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

    private UUID extractPrincipalId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}