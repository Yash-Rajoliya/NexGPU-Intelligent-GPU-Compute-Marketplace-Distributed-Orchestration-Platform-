package com.dgcm.checkpoint.checkpoint;

import com.dgcm.checkpoint.storage.CheckpointRepository.CheckpointRecord;
import com.dgcm.checkpoint.storage.ObjectStorageClient;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class CheckpointValidator {

    private final ObjectStorageClient objectStorageClient;

    public CheckpointValidator(ObjectStorageClient objectStorageClient) {
        this.objectStorageClient = objectStorageClient;
    }

    public record ValidationResult(boolean valid, List<String> errors) {
        public static ValidationResult ok() {
            return new ValidationResult(true, List.of());
        }

        public static ValidationResult invalid(List<String> errors) {
            return new ValidationResult(false, List.copyOf(errors));
        }
    }

    public ValidationResult validate(CheckpointRecord record) {
        List<String> errors = new ArrayList<>();
        if (record == null) {
            return ValidationResult.invalid(List.of("Checkpoint record is null"));
        }
        if (record.getWorkloadId() == null) {
            errors.add("workloadId is required");
        }
        if (record.getTenantId() == null) {
            errors.add("tenantId is required");
        }
        if (record.getEpoch() < 0) {
            errors.add("epoch cannot be negative");
        }
        if (record.getStepNumber() < 0) {
            errors.add("stepNumber cannot be negative");
        }
        if (record.getStorageUri() == null || record.getStorageUri().isBlank()) {
            errors.add("storageUri is required");
        }
        if (record.getChecksumSha256() == null || !record.getChecksumSha256().matches("^[a-fA-F0-9]{16,128}$")) {
            errors.add("checksumSha256 is missing or malformed");
        }
        if (record.getSizeBytes() <= 0) {
            errors.add("sizeBytes must be positive");
        }

        if (errors.isEmpty() && record.getStorageUri() != null) {
            Optional<ObjectStorageClient.StoredObjectMetadata> storedOpt =
                    objectStorageClient.headObject(record.getStorageUri());
            if (storedOpt.isPresent()) {
                ObjectStorageClient.StoredObjectMetadata stored = storedOpt.get();
                if (!record.getChecksumSha256().equalsIgnoreCase(stored.sha256())) {
                    errors.add("Checksum mismatch for uri=" + record.getStorageUri());
                }
                if (record.getSizeBytes() != stored.sizeBytes()) {
                    errors.add("Size mismatch for uri=" + record.getStorageUri());
                }
            } else if (!objectStorageClient.verifyObjectIntegrity(
                    record.getStorageUri(),
                    record.getChecksumSha256(),
                    record.getSizeBytes()
            )) {
                errors.add("Object storage artifact verification failed for uri=" + record.getStorageUri());
            }
        }

        return errors.isEmpty() ? ValidationResult.ok() : ValidationResult.invalid(errors);
    }
}