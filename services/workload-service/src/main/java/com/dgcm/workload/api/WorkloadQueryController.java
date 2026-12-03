package com.dgcm.workload.api;

import java.util.List;
import java.util.UUID;

import com.dgcm.workload.api.model.WorkloadResponse;
import com.dgcm.workload.service.WorkloadQueryService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/workloads")
public class WorkloadQueryController {

    private final WorkloadQueryService queryService;

    public WorkloadQueryController(
            WorkloadQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public ResponseEntity<List<WorkloadResponse>> list(
            Authentication authentication,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "50") int limit) {

        UUID tenantId =
            UUID.fromString(authentication.getDetails().toString());

        int boundedLimit =
            Math.max(1, Math.min(limit, 100));

        return ResponseEntity.ok(
            queryService.list(
                tenantId,
                status,
                boundedLimit));
    }
}