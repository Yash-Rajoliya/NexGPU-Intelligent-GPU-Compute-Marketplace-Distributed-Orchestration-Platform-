package com.dgcm.workload.client;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@Component
public class CapacityClient {

    private final WebClient client;

    public CapacityClient(
            WebClient.Builder builder,
            @Value("${clients.capacity.base-url:http://capacity-service:8080}")
            String baseUrl) {

        this.client = builder
            .baseUrl(baseUrl)
            .build();
    }

    public Mono<CapacityResponse> validateCapacity(
            UUID tenantId,
            int gpuCount,
            long gpuMemoryMb,
            int cpuMillicores,
            long memoryMb) {

        return client.post()
            .uri("/internal/v1/capacity/validate")
            .header("X-Tenant-ID", tenantId.toString())
            .bodyValue(
                new CapacityRequest(
                    gpuCount,
                    gpuMemoryMb,
                    cpuMillicores,
                    memoryMb))
            .retrieve()
            .bodyToMono(CapacityResponse.class);
    }

    public record CapacityRequest(
        int gpuCount,
        long gpuMemoryMb,
        int cpuMillicores,
        long memoryMb
    ) {}

    public record CapacityResponse(
        boolean available,
        int matchingGpuCount
    ) {}
}