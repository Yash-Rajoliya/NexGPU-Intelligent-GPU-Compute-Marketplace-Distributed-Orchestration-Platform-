package com.dgcm.checkpoint.api.storage;

import java.io.IOException;
import java.net.URI;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriUtils;

/**
 * HTTP object-storage adapter.
 *
 * The configured endpoint must implement the documented object operations:
 * PUT /objects/{key}, GET /objects/{key}, and HEAD /objects/{key}.
 * Use an authenticated gateway or presigned object-store URLs in deployments.
 */
@Component
public class ObjectStorageClient {
    private final RestClient client;
    private final String publicUriPrefix;

    public ObjectStorageClient(
            RestClient.Builder builder,
            @Value("${checkpoint.storage.endpoint}") String endpoint,
            @Value("${checkpoint.storage.public-uri-prefix}") String publicUriPrefix) {
        this.client = builder.baseUrl(endpoint).build();
        this.publicUriPrefix = publicUriPrefix.endsWith("/")
            ? publicUriPrefix : publicUriPrefix + "/";
    }

    public String upload(String key, byte[] content, String contentType) {
        if (key == null || key.isBlank() || content == null || content.length == 0) {
            throw new IllegalArgumentException("Object key and non-empty content are required");
        }

        try {
            client.put()
                .uri(objectPath(key))
                .contentType(MediaType.parseMediaType(
                    contentType == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : contentType))
                .body(new ByteArrayResource(content))
                .retrieve()
                .toBodilessEntity();
            return sha256(content);
        } catch (RestClientException ex) {
            throw new IllegalStateException("Checkpoint object upload failed", ex);
        }
    }

    public byte[] download(String key) {
        try {
            byte[] bytes = client.get()
                .uri(objectPath(key))
                .retrieve()
                .body(byte[].class);
            if (bytes == null || bytes.length == 0) {
                throw new IllegalStateException("Stored checkpoint object is empty");
            }
            return bytes;
        } catch (RestClientException ex) {
            throw new IllegalStateException("Checkpoint object download failed", ex);
        }
    }

    public Optional<String> findKeyByPrefix(String prefix) {
        /*
         * This intentionally does not perform a storage listing. A production
         * implementation should resolve checkpoint IDs from a metadata database
         * and retrieve the exact object key instead of relying on object prefixes.
         */
        if (prefix == null || prefix.isBlank()) return Optional.empty();
        String marker = prefix.replaceAll("[^A-Za-z0-9/_-]", "");
        if (!marker.equals(prefix)) return Optional.empty();

        try {
            client.head().uri(objectPath(prefix + "checkpoint.bin"))
                .retrieve().toBodilessEntity();
            return Optional.of(prefix + "checkpoint.bin");
        } catch (RestClientException ex) {
            return Optional.empty();
        }
    }

    public String objectUri(String key) {
        return publicUriPrefix + key;
    }

    private URI objectPath(String key) {
        String[] segments = key.split("/");
        String encoded = java.util.Arrays.stream(segments)
            .map(s -> UriUtils.encodePathSegment(s, java.nio.charset.StandardCharsets.UTF_8))
            .collect(java.util.stream.Collectors.joining("/"));
        return URI.create("/objects/" + encoded);
    }

    private String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}