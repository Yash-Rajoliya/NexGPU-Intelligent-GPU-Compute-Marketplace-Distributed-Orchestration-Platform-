package com.dgcm.workload.client;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@Component
public class MarketplaceClient {

    private final WebClient client;

    public MarketplaceClient(
            WebClient.Builder builder,
            @Value("${clients.marketplace.base-url:http://marketplace-service:8080}")
            String baseUrl) {

        this.client = builder
            .baseUrl(baseUrl)
            .build();
    }

    public Mono<MatchResponse> findMatch(
            UUID workloadId,
            UUID tenantId) {

        return client.get()
            .uri(uriBuilder ->
                uriBuilder
                    .path("/internal/v1/marketplace/matches")
                    .queryParam("workloadId", workloadId)
                    .build())
            .header("X-Tenant-ID", tenantId.toString())
            .retrieve()
            .bodyToMono(MatchResponse.class);
    }

    public record MatchResponse(
        UUID matchId,
        UUID providerId,
        UUID clusterId,
        String status
    ) {}
}