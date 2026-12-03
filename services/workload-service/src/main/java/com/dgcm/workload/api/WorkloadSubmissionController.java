package com.dgcm.workload.api;

import java.util.UUID;

import jakarta.validation.Valid;

import com.dgcm.workload.api.model.WorkloadRequest;
import com.dgcm.workload.api.model.WorkloadResponse;
import com.dgcm.workload.service.WorkloadSubmissionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/workloads")
public class WorkloadSubmissionController {

    private final WorkloadSubmissionService submissionService;

    public WorkloadSubmissionController(
            WorkloadSubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping
    public ResponseEntity<WorkloadResponse> submit(
            @Valid @RequestBody WorkloadRequest request,
            Authentication authentication) {

        UUID tenantId =
            UUID.fromString(authentication.getDetails().toString());

        UUID userId =
            UUID.fromString(authentication.getName());

        WorkloadResponse response =
            submissionService.submit(
                tenantId,
                userId,
                request);

        return ResponseEntity
            .status(HttpStatus.ACCEPTED)
            .body(response);
    }
}