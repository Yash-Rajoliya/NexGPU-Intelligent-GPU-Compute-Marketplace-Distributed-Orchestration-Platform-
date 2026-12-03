package com.dgcm.workload.client;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@Component
public class SchedulerClient {

    private final WebClient client;

    public SchedulerClient(
            WebClient.Builder builder,
            @Value("${clients.scheduler.base-url:http://scheduler-service:8080}")
            String baseUrl) {

        this.client = builder
            .baseUrl(baseUrl)
            .build();
    }

    public Mono<PlacementResponse> requestPlacement(
            UUID workloadId,
            UUID tenantId) {

        return client.post()
            .uri("/internal/v1/scheduler/placements")
            .header("X-Tenant-ID", tenantId.toString())
            .bodyValue(
                new PlacementRequest(
                    workloadId,
                    tenantId))
            .retrieve()
            .bodyToMono(PlacementResponse.class);
    }

    public record PlacementRequest(
        UUID workloadId,
        UUID tenantId
    ) {}

    public record PlacementResponse(
        UUID placementId,
        String status
    ) {}
}