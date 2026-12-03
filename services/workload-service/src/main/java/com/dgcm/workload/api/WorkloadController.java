//   package com.dgcm.workload.api;

import java.util.UUID;

import com.dgcm.workload.api.model.WorkloadResponse;
import com.dgcm.workload.service.WorkloadService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/workloads")
public class WorkloadController {

    private final WorkloadService workloadService;

    public WorkloadController(
            WorkloadService workloadService) {
        this.workloadService = workloadService;
    }

    @GetMapping("/{workloadId}")
    public ResponseEntity<WorkloadResponse> getWorkload(
            @PathVariable UUID workloadId,
            Authentication authentication) {

        UUID tenantId =
            UUID.fromString(authentication.getDetails().toString());

        return ResponseEntity.ok(
            workloadService.get(
                workloadId,
                tenantId));
    }
}