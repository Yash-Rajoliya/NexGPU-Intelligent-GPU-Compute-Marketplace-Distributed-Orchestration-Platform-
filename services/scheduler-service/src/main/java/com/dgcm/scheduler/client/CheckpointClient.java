package com.dgcm.scheduler.client;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CheckpointClient {
    private final RestClient client;

    public CheckpointClient(RestClient.Builder builder,
            @Value("${clients.checkpoint.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public boolean requestCheckpoint(UUID workloadId, String reason) {
        try {
            CheckpointResponse response = client.post()
                .uri("/v1/checkpoints")
                .body(new CheckpointRequest(workloadId, reason))
                .retrieve()
                .body(CheckpointResponse.class);
            return response != null && response.checkpointId() != null;
        } catch (RestClientException ex) {
            return false;
        }
    }

    public record CheckpointRequest(UUID workloadId, String reason) {}
    public record CheckpointResponse(UUID checkpointId, String status, String objectUri) {}
}