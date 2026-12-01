package com.dgcm.gateway.config;

import java.time.Duration;
import java.util.List;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

@Configuration
public class GatewayConfiguration {

    private static final String IDENTITY = "http://identity-service:8080";
    private static final String WORKLOAD = "http://workload-service:8080";
    private static final String MARKETPLACE = "http://marketplace-service:8080";
    private static final String CAPACITY = "http://capacity-service:8080";
    private static final String SCHEDULER = "http://scheduler-service:8080";
    private static final String CHECKPOINT = "http://checkpoint-service:8080";
    private static final String BILLING = "http://billing-service:8080";

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()

            .route("identity", route -> route
                .path("/api/v1/auth/**", "/api/v1/users/**", "/api/v1/tenants/**",
                      "/api/v1/api-keys/**")
                .filters(f -> f
                    .removeRequestHeader(HttpHeaders.COOKIE)
                    .retry(retry -> retry
                        .setRetries(2)
                        .setStatuses(HttpStatus.BAD_GATEWAY,
                                     HttpStatus.SERVICE_UNAVAILABLE)
                        .setMethods(org.springframework.http.HttpMethod.GET)))
                .uri(IDENTITY))

            .route("workload", route -> route
                .path("/api/v1/workloads/**")
                .filters(f -> f
                    .requestRateLimiter(config -> config
                        .setRateLimiter(null)))
                .uri(WORKLOAD))

            .route("marketplace", route -> route
                .path("/api/v1/marketplace/**",
                      "/api/v1/bids/**",
                      "/api/v1/auctions/**")
                .uri(MARKETPLACE))

            .route("capacity", route -> route
                .path("/api/v1/providers/**",
                      "/api/v1/clusters/**",
                      "/api/v1/gpus/**",
                      "/api/v1/capacity/**")
                .uri(CAPACITY))

            .route("scheduler", route -> route
                .path("/api/v1/scheduler/**")
                .uri(SCHEDULER))

            .route("checkpoint", route -> route
                .path("/api/v1/checkpoints/**",
                      "/api/v1/migrations/**")
                .uri(CHECKPOINT))

            .route("billing", route -> route
                .path("/api/v1/billing/**",
                      "/api/v1/usage/**",
                      "/api/v1/settlements/**")
                .uri(BILLING))

            .build();
    }

    @Bean
    public GlobalFilter removeSensitiveHeadersFilter() {
        return (exchange, chain) -> {
            var request = exchange.getRequest()
                .mutate()
                .headers(headers -> {
                    headers.remove(HttpHeaders.COOKIE);
                    headers.remove("X-Internal-User");
                })
                .build();

            return chain.filter(exchange.mutate().request(request).build());
        };
    }
}