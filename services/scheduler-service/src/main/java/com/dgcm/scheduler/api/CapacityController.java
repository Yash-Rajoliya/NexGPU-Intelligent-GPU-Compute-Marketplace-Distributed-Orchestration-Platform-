package com.dgcm.scheduler.api;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/scheduler/capacity")
public class CapacityController {
    private final CapacityLookup capacityLookup;

    public CapacityController(CapacityLookup capacityLookup) {
        this.capacityLookup = capacityLookup;
    }

    @GetMapping
    public CapacityLookup.CapacitySnapshot getCapacity(
            @RequestParam(required = false) String gpuModel,
            @RequestParam(required = false) String region) {
        return capacityLookup.lookup(gpuModel, region);
    }

    @Component
    public static class CapacityLookup {
        private final RestClient client;

        public CapacityLookup(
                RestClient.Builder builder,
                @Value("${clients.capacity.base-url:http://capacity-service:8080}")
                String baseUrl) {
            this.client = builder.baseUrl(baseUrl).build();
        }

        public CapacitySnapshot lookup(String gpuModel, String region) {
            try {
                CapacitySnapshot result = client.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/v1/capacity")
                                .queryParamIfPresent("gpuModel",
                                        java.util.Optional.ofNullable(gpuModel))
                                .queryParamIfPresent("region",
                                        java.util.Optional.ofNullable(region))
                                .build())
                        .retrieve()
                        .body(CapacitySnapshot.class);

                if (result == null) {
                    throw new IllegalStateException("Capacity service returned no response");
                }
                return result;
            } catch (RestClientException ex) {
                throw new IllegalStateException("Capacity service is unavailable", ex);
            }
        }

        public record CapacitySnapshot(
                java.util.UUID clusterId,
                String gpuModel,
                String region,
                int totalGpuCount,
                int availableGpuCount,
                int allocatedGpuCount,
                int unhealthyGpuCount,
                java.time.Instant observedAt) {}
    }
}