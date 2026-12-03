package com.dgcm.workload.api;

import java.util.UUID;

import com.dgcm.workload.service.WorkloadCancellationService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/workloads")
public class WorkloadCancellationController {

    private final WorkloadCancellationService cancellationService;

    public WorkloadCancellationController(
            WorkloadCancellationService cancellationService) {
        this.cancellationService = cancellationService;
    }

    @PostMapping("/{workloadId}/cancel")
    public ResponseEntity<Void> cancel(
            @PathVariable UUID workloadId,
            Authentication authentication) {

        UUID tenantId =
            UUID.fromString(authentication.getDetails().toString());

        cancellationService.cancel(
            workloadId,
            tenantId);

        return ResponseEntity.accepted().build();
    }
}