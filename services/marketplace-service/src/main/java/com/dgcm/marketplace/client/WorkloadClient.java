package com.dgcm.marketplace.client;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class WorkloadClient {
    private final RestClient client;

    public WorkloadClient(
            RestClient.Builder builder,
            @Value("${clients.workload.base-url:http://workload-service:8080}")
            String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public WorkloadSummary getWorkload(UUID workloadId) {
        try {
            return client.get()
                    .uri("/v1/workloads/{id}", workloadId)
                    .retrieve()
                    .body(WorkloadSummary.class);
        } catch (RestClientException ex) {
            throw new IllegalStateException("Could not retrieve workload " + workloadId, ex);
        }
    }

    public record WorkloadSummary(
            UUID id, UUID tenantId, String status, String gpuModel, int gpuCount) {}
}