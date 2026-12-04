package com.dgcm.checkpoint.service;

import com.dgcm.checkpoint.client.ObjectStorageClient;
import com.dgcm.checkpoint.domain.Checkpoint;
import com.dgcm.checkpoint.domain.CheckpointStatus;
import com.dgcm.checkpoint.exception.CheckpointNotFoundException;
import com.dgcm.checkpoint.repository.CheckpointRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class CheckpointService {

    private final CheckpointRepository checkpoints;
    private final ObjectStorageClient storage;

    public CheckpointService(
            CheckpointRepository checkpoints,
            ObjectStorageClient storage) {
        this.checkpoints = checkpoints;
        this.storage = storage;
    }

    @Transactional
    public Checkpoint create(
            UUID tenantId,
            UUID workloadId,
            byte[] payload) {
        if (payload == null || payload.length == 0) {
            throw new IllegalArgumentException("Checkpoint payload is required");
        }

        UUID checkpointId = UUID.randomUUID();
        String objectKey = "tenants/%s/workloads/%s/checkpoints/%s".formatted(
                tenantId, workloadId, checkpointId);
        String checksum = sha256(payload);

        Checkpoint checkpoint = Checkpoint.create(
                checkpointId, tenantId, workloadId, objectKey,
                payload.length, checksum);
        checkpoint.markUploading();
        checkpoints.save(checkpoint);

        try {
            storage.put(objectKey, payload, checksum);
            checkpoint.markAvailable();
            return checkpoints.save(checkpoint);
        } catch (RuntimeException exception) {
            checkpoint.markFailed();
            checkpoints.save(checkpoint);
            throw exception;
        }
    }

    @Transactional
    public byte[] download(UUID tenantId, UUID checkpointId) {
        Checkpoint checkpoint = checkpoints.findByIdAndTenantId(
                        checkpointId, tenantId)
                .orElseThrow(() -> new CheckpointNotFoundException(
                        "Checkpoint not found: " + checkpointId));

        if (checkpoint.getStatus() != CheckpointStatus.AVAILABLE) {
            throw new IllegalStateException("Checkpoint is not available");
        }

        byte[] payload = storage.get(checkpoint.getObjectKey());
        if (!sha256(payload).equalsIgnoreCase(checkpoint.getChecksumSha256())) {
            throw new IllegalStateException(
                    "Checkpoint checksum validation failed");
        }
        return payload;
    }

    @Transactional
    public void delete(UUID tenantId, UUID checkpointId) {
        Checkpoint checkpoint = checkpoints.findByIdAndTenantId(
                        checkpointId, tenantId)
                .orElseThrow(() -> new CheckpointNotFoundException(
                        "Checkpoint not found: " + checkpointId));

        if (checkpoint.getStatus() == CheckpointStatus.DELETED) {
            return;
        }

        storage.delete(checkpoint.getObjectKey());
        checkpoint.markDeleted();
        checkpoints.save(checkpoint);
    }

    private static String sha256(byte[] payload) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(payload));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}