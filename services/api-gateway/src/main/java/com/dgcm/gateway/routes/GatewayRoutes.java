package com.dgcm.gateway.routes;

import com.dgcm.gateway.config.GatewayConfig;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutes {

    @Bean
    public RouteLocator dgcmRouteLocator(RouteLocatorBuilder builder, GatewayConfig gatewayConfig) {
        var targets = gatewayConfig.services();
        return builder.routes()
                .route("identity-service", r -> r
                        .path("/api/v1/identity/**", "/api/v1/auth/**")
                        .filters(f -> f
                                .circuitBreaker(c -> c
                                        .setName("identityCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/identity"))
                                .retry(retry -> retry.setRetries(2)))
                        .uri(targets.identityUrl()))
                .route("workload-service", r -> r
                        .path("/api/v1/workloads/**", "/api/v1/placements/**")
                        .filters(f -> f
                                .circuitBreaker(c -> c
                                        .setName("workloadCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/workload"))
                                .retry(retry -> retry.setRetries(1)))
                        .uri(targets.workloadUrl()))
                .route("marketplace-service", r -> r
                        .path("/api/v1/market/**", "/api/v1/bids/**", "/api/v1/auctions/**", "/api/v1/reservations/**")
                        .filters(f -> f
                                .circuitBreaker(c -> c
                                        .setName("marketplaceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/marketplace"))
                                .retry(retry -> retry.setRetries(1)))
                        .uri(targets.marketplaceUrl()))
                .route("capacity-service", r -> r
                        .path("/api/v1/capacity/**", "/api/v1/providers/**", "/api/v1/clusters/**", "/api/v1/gpus/**")
                        .filters(f -> f
                                .circuitBreaker(c -> c
                                        .setName("capacityCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/capacity"))
                                .retry(retry -> retry.setRetries(2)))
                        .uri(targets.capacityUrl()))
                .route("checkpoint-service", r -> r
                        .path("/api/v1/checkpoints/**", "/api/v1/migrations/**", "/api/v1/recoveries/**")
                        .filters(f -> f
                                .circuitBreaker(c -> c
                                        .setName("checkpointCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/checkpoint"))
                                .retry(retry -> retry.setRetries(1)))
                        .uri(targets.checkpointUrl()))
                .route("billing-service", r -> r
                        .path("/api/v1/billing/**", "/api/v1/usage/**", "/api/v1/invoices/**", "/api/v1/ledger/**")
                        .filters(f -> f
                                .circuitBreaker(c -> c
                                        .setName("billingCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/billing"))
                                .retry(retry -> retry.setRetries(1)))
                        .uri(targets.billingUrl()))
                .build();
    }
}