package com.dgcm.gateway.client;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@Component
public class IdentityClient {

    private final WebClient client;

    public IdentityClient(
            WebClient.Builder builder,
            @Value("${clients.identity.base-url:http://identity-service:8080}")
            String baseUrl) {

        this.client = builder
            .baseUrl(baseUrl)
            .build();
    }

    public Mono<TokenIdentity> validateToken(String token) {
        return client.get()
            .uri("/internal/v1/auth/introspect")
            .headers(headers -> headers.setBearerAuth(token))
            .retrieve()
            .bodyToMono(TokenIdentity.class)
            .onErrorReturn(new TokenIdentity(
                false,
                null,
                null,
                List.of()
            ));
    }

    public record TokenIdentity(
        boolean authenticated,
        UUID userId,
        UUID tenantId,
        List<String> roles
    ) {}
}