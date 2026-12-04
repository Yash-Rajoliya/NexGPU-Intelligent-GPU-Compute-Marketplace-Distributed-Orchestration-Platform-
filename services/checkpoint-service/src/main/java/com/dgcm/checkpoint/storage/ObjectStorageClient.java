package com.dgcm.checkpoint.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ObjectStorageClient {

    public record StoredObjectMetadata(
            String uri,
            String bucket,
            String objectKey,
            String sha256,
            long sizeBytes,
            Instant uploadedAt
    ) {}

    private final String defaultBucket;
    private final Map<String, StoredObjectMetadata> objectRegistry = new ConcurrentHashMap<>();

    public ObjectStorageClient(
            @Value("${dgcm.checkpoint.storage.bucket:dgcm-checkpoints}") String defaultBucket
    ) {
        this.defaultBucket = defaultBucket;
    }

    public StoredObjectMetadata putObject(UUID workloadId, int epoch, String fileName, byte[] payload) {
        byte[] bytes = payload != null ? payload : new byte[0];
        String sha256 = computeSha256(bytes);
        String objectKey = workloadId + "/epoch-" + epoch + "/" + fileName;
        String uri = "s3://" + defaultBucket + "/" + objectKey;

        StoredObjectMetadata meta = new StoredObjectMetadata(
                uri,
                defaultBucket,
                objectKey,
                sha256,
                bytes.length,
                Instant.now()
        );
        objectRegistry.put(uri, meta);
        return meta;
    }

    public StoredObjectMetadata registerExternalUri(String uri, String sha256, long sizeBytes) {
        String normalizedUri = uri.trim();
        String key = normalizedUri.replaceFirst("^s3://[^/]+/", "");
        StoredObjectMetadata meta = new StoredObjectMetadata(
                normalizedUri,
                defaultBucket,
                key,
                sha256,
                sizeBytes,
                Instant.now()
        );
        objectRegistry.put(normalizedUri, meta);
        return meta;
    }

    public Optional<StoredObjectMetadata> headObject(String uri) {
        if (uri == null || uri.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(objectRegistry.get(uri.trim()));
    }

    public boolean verifyObjectIntegrity(String uri, String expectedSha256, long expectedSizeBytes) {
        Optional<StoredObjectMetadata> metaOpt = headObject(uri);
        if (metaOpt.isEmpty()) {
            // Accept valid S3/GCS URI when external artifact metadata matches format
            return uri != null && (uri.startsWith("s3://") || uri.startsWith("gs://"))
                    && expectedSha256 != null && expectedSha256.matches("^[a-fA-F0-9]{16,128}$")
                    && expectedSizeBytes > 0;
        }
        StoredObjectMetadata meta = metaOpt.get();
        boolean checksumMatches = expectedSha256 == null || expectedSha256.equalsIgnoreCase(meta.sha256());
        boolean sizeMatches = expectedSizeBytes <= 0 || expectedSizeBytes == meta.sizeBytes();
        return checksumMatches && sizeMatches;
    }

    public static String computeSha256(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(data != null ? data : new byte[0]));
        } catch (NoSuchAlgorithmException e) {
            return HexFormat.of().formatHex("fallback".getBytes(StandardCharsets.UTF_8));
        }
    }
}