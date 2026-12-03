package com.dgcm.workload.application;

import com.dgcm.workload.api.model.ArtifactRequest;
import com.dgcm.workload.api.model.ArtifactResponse;
import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadArtifact;
import com.dgcm.workload.exception.InvalidWorkloadException;
import com.dgcm.workload.exception.WorkloadNotFoundException;
import com.dgcm.workload.repository.ArtifactRepository;
import com.dgcm.workload.repository.WorkloadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class ArtifactService {

    private static final Set<String> ALLOWED_ARTIFACT_TYPES = Set.of(
            "INPUT_DATASET",
            "MODEL_WEIGHTS",
            "CHECKPOINT",
            "OUTPUT_MODEL",
            "LOGS",
            "METRICS"
    );

    private final ArtifactRepository artifactRepository;
    private final WorkloadRepository workloadRepository;

    public ArtifactService(
            ArtifactRepository artifactRepository,
            WorkloadRepository workloadRepository
    ) {
        this.artifactRepository = artifactRepository;
        this.workloadRepository = workloadRepository;
    }

    @Transactional
    public ArtifactResponse registerArtifact(UUID workloadId, UUID tenantId, ArtifactRequest request) {
        Objects.requireNonNull(workloadId, "workloadId must not be null");
        Objects.requireNonNull(tenantId, "tenantId must not be null");
        if (request == null) {
            throw new InvalidWorkloadException("Artifact registration request must not be null");
        }

        Workload workload = workloadRepository.findByIdAndTenantId(workloadId, tenantId)
                .orElseThrow(() -> new WorkloadNotFoundException("Workload not found: " + workloadId));

        String artifactType = normalizeType(request.artifactType());
        if (!ALLOWED_ARTIFACT_TYPES.contains(artifactType)) {
            throw new InvalidWorkloadException("Unsupported artifact type: " + artifactType);
        }
        if (request.name() == null || request.name().isBlank()) {
            throw new InvalidWorkloadException("Artifact name must not be blank");
        }
        if (request.storageUri() == null || request.storageUri().isBlank()) {
            throw new InvalidWorkloadException("Artifact storageUri must not be blank");
        }
        if (request.sizeBytes() < 0) {
            throw new InvalidWorkloadException("Artifact sizeBytes must be non-negative");
        }

        WorkloadArtifact artifact = new WorkloadArtifact();
        artifact.setWorkloadId(workload.getId());
        artifact.setTenantId(tenantId);
        artifact.setName(request.name().trim());
        artifact.setArtifactType(artifactType);
        artifact.setStorageUri(request.storageUri().trim());
        artifact.setChecksum(request.checksum() != null ? request.checksum().trim() : null);
        artifact.setSizeBytes(request.sizeBytes());
        artifact.setContentType(request.contentType() != null ? request.contentType().trim() : "application/octet-stream");

        WorkloadArtifact saved = artifactRepository.save(artifact);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ArtifactResponse> listArtifacts(UUID workloadId, UUID tenantId) {
        Objects.requireNonNull(workloadId, "workloadId must not be null");
        Objects.requireNonNull(tenantId, "tenantId must not be null");

        if (workloadRepository.findByIdAndTenantId(workloadId, tenantId).isEmpty()) {
            throw new WorkloadNotFoundException("Workload not found: " + workloadId);
        }

        return artifactRepository.findByWorkloadIdAndTenantIdOrderByCreatedAtDesc(workloadId, tenantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ArtifactResponse getArtifact(UUID workloadId, UUID artifactId, UUID tenantId) {
        Objects.requireNonNull(workloadId, "workloadId must not be null");
        Objects.requireNonNull(artifactId, "artifactId must not be null");
        Objects.requireNonNull(tenantId, "tenantId must not be null");

        WorkloadArtifact artifact = artifactRepository.findByIdAndWorkloadIdAndTenantId(artifactId, workloadId, tenantId)
                .orElseThrow(() -> new WorkloadNotFoundException("Artifact not found: " + artifactId));
        return toResponse(artifact);
    }

    @Transactional
    public void deleteArtifact(UUID workloadId, UUID artifactId, UUID tenantId) {
        Objects.requireNonNull(workloadId, "workloadId must not be null");
        Objects.requireNonNull(artifactId, "artifactId must not be null");
        Objects.requireNonNull(tenantId, "tenantId must not be null");

        WorkloadArtifact artifact = artifactRepository.findByIdAndWorkloadIdAndTenantId(artifactId, workloadId, tenantId)
                .orElseThrow(() -> new WorkloadNotFoundException("Artifact not found: " + artifactId));
        artifactRepository.delete(artifact);
    }

    private String normalizeType(String rawType) {
        if (rawType == null || rawType.isBlank()) {
            throw new InvalidWorkloadException("Artifact type is required");
        }
        return rawType.trim().toUpperCase(Locale.ROOT);
    }

    private ArtifactResponse toResponse(WorkloadArtifact artifact) {
        return new ArtifactResponse(
                artifact.getId(),
                artifact.getWorkloadId(),
                artifact.getTenantId(),
                artifact.getName(),
                artifact.getArtifactType(),
                artifact.getStorageUri(),
                artifact.getChecksum(),
                artifact.getSizeBytes(),
                artifact.getContentType(),
                artifact.getCreatedAt()
        );
    }
}