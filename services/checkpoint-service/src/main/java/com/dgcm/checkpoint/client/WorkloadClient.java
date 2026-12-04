package com.dgcm.checkpoint.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Component
public class WorkloadClient {

    private final RestClient client;

    public WorkloadClient(
            RestClient.Builder builder,
            @Value("${dgcm.clients.workload.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public String restore(
            UUID tenantId,
            UUID workloadId,
            byte[] checkpointPayload) {
        Map<?, ?> response = client.post()
                .uri("/internal/v1/workloads/{workloadId}/restore", workloadId)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Tenant-ID", tenantId.toString())
                .body(Map.of(
                        "checkpointPayload",
                        Base64.getEncoder().encodeToString(checkpointPayload)))
                .retrieve()
                .body(Map.class);

        if (response == null || response.get("operationId") == null) {
            throw new IllegalStateException(
                    "Workload service returned no recovery operation ID");
        }
        return response.get("operationId").toString();
    }
}