package com.dgcm.checkpoint.checkpoint;

import com.dgcm.checkpoint.events.CheckpointEventPublisher;
import com.dgcm.checkpoint.storage.ArtifactRepository;
import com.dgcm.checkpoint.storage.CheckpointRepository;
import com.dgcm.checkpoint.storage.CheckpointRepository.CheckpointRecord;
import com.dgcm.checkpoint.storage.ObjectStorageClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class CheckpointManager {

    public record CreateCheckpointCommand(
            UUID workloadId,
            UUID tenantId,
            UUID nodeId,
            String idempotencyKey,
            int epoch,
            long stepNumber,
            String storageUri,
            String checksumSha256,
            long sizeBytes
    ) {}

    private final CheckpointRepository checkpointRepository;
    private final ArtifactRepository artifactRepository;
    private final ObjectStorageClient objectStorageClient;
    private final CheckpointValidator checkpointValidator;
    private final CheckpointEventPublisher eventPublisher;

    public CheckpointManager(
            CheckpointRepository checkpointRepository,
            ArtifactRepository artifactRepository,
            ObjectStorageClient objectStorageClient,
            CheckpointValidator checkpointValidator,
            CheckpointEventPublisher eventPublisher
    ) {
        this.checkpointRepository = checkpointRepository;
        this.artifactRepository = artifactRepository;
        this.objectStorageClient = objectStorageClient;
        this.checkpointValidator = checkpointValidator;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public CheckpointRecord createAndVerifyCheckpoint(CreateCheckpointCommand cmd) {
        Objects.requireNonNull(cmd, "CreateCheckpointCommand is required");
        Objects.requireNonNull(cmd.workloadId(), "workloadId is required");
        Objects.requireNonNull(cmd.tenantId(), "tenantId is required");

        String normalizedKey = (cmd.idempotencyKey() != null && !cmd.idempotencyKey().isBlank())
                ? cmd.idempotencyKey().trim()
                : null;

        if (normalizedKey != null) {
            Optional<CheckpointRecord> existingOpt =
                    checkpointRepository.findByWorkloadIdAndIdempotencyKey(cmd.workloadId(), normalizedKey);
            if (existingOpt.isPresent()) {
                CheckpointRecord existing = existingOpt.get();
                // Re-verify if previously stuck in CREATED; never overwrite VERIFIED or CORRUPTED records
                if (!"CREATED".equalsIgnoreCase(existing.getStatus())) {
                    return existing;
                }
                CheckpointValidator.ValidationResult recheck = checkpointValidator.validate(existing);
                existing.setStatus(recheck.valid() ? "VERIFIED" : "CORRUPTED");
                return checkpointRepository.save(existing);
            }
        }

        String uri = cmd.storageUri();
        String checksum = cmd.checksumSha256();
        long sizeBytes = cmd.sizeBytes();

        if (uri == null || uri.isBlank()) {
            byte[] syntheticPayload = ("ckpt:" + cmd.workloadId() + ":" + cmd.epoch() + ":" + cmd.stepNumber())
                    .getBytes(StandardCharsets.UTF_8);
            ObjectStorageClient.StoredObjectMetadata stored = objectStorageClient.putObject(
                    cmd.workloadId(),
                    cmd.epoch(),
                    "model-step-" + cmd.stepNumber() + ".safetensors",
                    syntheticPayload
            );
            uri = stored.uri();
            checksum = stored.sha256();
            sizeBytes = stored.sizeBytes();
        }

        CheckpointRecord record = new CheckpointRecord();
        record.setWorkloadId(cmd.workloadId());
        record.setTenantId(cmd.tenantId());
        record.setNodeId(cmd.nodeId());
        record.setIdempotencyKey(normalizedKey);
        record.setEpoch(cmd.epoch());
        record.setStepNumber(cmd.stepNumber());
        record.setStorageUri(uri);
        record.setChecksumSha256(checksum);
        record.setSizeBytes(sizeBytes);
        record.setStatus("CREATED");

        CheckpointRecord saved = checkpointRepository.save(record);
        if (eventPublisher != null) {
            eventPublisher.publishCheckpointCreated(saved);
        }

        CheckpointValidator.ValidationResult validation = checkpointValidator.validate(saved);
        if (validation.valid()) {
            saved.setStatus("VERIFIED");
            saved = checkpointRepository.save(saved);

            if (artifactRepository.findByCheckpointIdOrderByShardIndexAsc(saved.getId()).isEmpty()) {
                ArtifactRepository.CheckpointArtifact artifact = new ArtifactRepository.CheckpointArtifact();
                artifact.setCheckpointId(saved.getId());
                artifact.setShardIndex(0);
                artifact.setObjectKey(saved.getStorageUri());
                artifact.setChecksumSha256(saved.getChecksumSha256());
                artifact.setSizeBytes(saved.getSizeBytes());
                artifact.setVerified(true);
                artifactRepository.save(artifact);
            }

            if (eventPublisher != null) {
                eventPublisher.publishCheckpointVerified(saved);
            }
        } else {
            saved.setStatus("CORRUPTED");
            saved = checkpointRepository.save(saved);
            if (eventPublisher != null) {
                eventPublisher.publishCheckpointFailed(saved, String.join("; ", validation.errors()));
            }
        }

        return saved;
    }
}