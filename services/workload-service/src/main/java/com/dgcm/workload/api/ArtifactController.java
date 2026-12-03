package com.dgcm.workload.api;

import com.dgcm.workload.api.model.ArtifactRequest;
import com.dgcm.workload.api.model.ArtifactResponse;
import com.dgcm.workload.application.ArtifactService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workloads/{workloadId}/artifacts")
public class ArtifactController {

    private final ArtifactService artifactService;

    public ArtifactController(ArtifactService artifactService) {
        this.artifactService = artifactService;
    }

    @PostMapping
    public ResponseEntity<ArtifactResponse> registerArtifact(
            @PathVariable UUID workloadId,
            @RequestBody ArtifactRequest request,
            Authentication authentication
    ) {
        UUID tenantId = extractTenantId(authentication);
        ArtifactResponse response = artifactService.registerArtifact(workloadId, tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ArtifactResponse>> listArtifacts(
            @PathVariable UUID workloadId,
            Authentication authentication
    ) {
        UUID tenantId = extractTenantId(authentication);
        return ResponseEntity.ok(artifactService.listArtifacts(workloadId, tenantId));
    }

    @GetMapping("/{artifactId}")
    public ResponseEntity<ArtifactResponse> getArtifact(
            @PathVariable UUID workloadId,
            @PathVariable UUID artifactId,
            Authentication authentication
    ) {
        UUID tenantId = extractTenantId(authentication);
        return ResponseEntity.ok(artifactService.getArtifact(workloadId, artifactId, tenantId));
    }

    @DeleteMapping("/{artifactId}")
    public ResponseEntity<Void> deleteArtifact(
            @PathVariable UUID workloadId,
            @PathVariable UUID artifactId,
            Authentication authentication
    ) {
        UUID tenantId = extractTenantId(authentication);
        artifactService.deleteArtifact(workloadId, artifactId, tenantId);
        return ResponseEntity.noContent().build();
    }

    private UUID extractTenantId(Authentication authentication) {
        if (authentication == null || authentication.getDetails() == null) {
            throw new IllegalArgumentException("Missing authenticated tenant context");
        }
        return UUID.fromString(authentication.getDetails().toString());
    }
}