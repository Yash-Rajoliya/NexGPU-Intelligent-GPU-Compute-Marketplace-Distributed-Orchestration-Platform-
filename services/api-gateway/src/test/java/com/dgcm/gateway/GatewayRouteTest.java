package com.dgcm.gateway;

import com.dgcm.gateway.config.GatewayConfig;
import com.dgcm.gateway.config.RateLimitConfig;
import com.dgcm.gateway.config.SecurityConfig;
import com.dgcm.gateway.filters.AuthenticationFilter;
import com.dgcm.gateway.filters.CorrelationIdFilter;
import com.dgcm.gateway.filters.LoggingFilter;
import com.dgcm.gateway.filters.RateLimitFilter;
import com.dgcm.gateway.handlers.GatewayFallbackHandler;
import com.dgcm.gateway.handlers.GlobalErrorHandler;
import com.dgcm.gateway.routes.GatewayRoutes;
import com.dgcm.gateway.security.JwtValidator;
import com.dgcm.gateway.security.TenantResolver;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest
@Import({
        GatewayConfig.class,
        SecurityConfig.class,
        RateLimitConfig.class,
        GatewayRoutes.class,
        CorrelationIdFilter.class,
        AuthenticationFilter.class,
        RateLimitFilter.class,
        LoggingFilter.class,
        JwtValidator.class,
        TenantResolver.class,
        GlobalErrorHandler.class,
        GatewayFallbackHandler.class
})
class GatewayRouteTest {

    private static final String TEST_SECRET = "test-signing-key-for-dgcm-api-gateway-2026-secret-key";
    private static MockWebServer mockUpstream;

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ReactiveStringRedisTemplate redisTemplate;

    @BeforeAll
    static void startServer() throws IOException {
        mockUpstream = new MockWebServer();
        mockUpstream.start();
    }

    @AfterAll
    static void stopServer() throws IOException {
        mockUpstream.shutdown();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        String baseUrl = mockUpstream.url("/").toString();
        registry.add("dgcm.gateway.services.identity-url", () -> baseUrl);
        registry.add("dgcm.gateway.services.workload-url", () -> baseUrl);
        registry.add("dgcm.gateway.services.marketplace-url", () -> baseUrl);
        registry.add("dgcm.gateway.services.capacity-url", () -> baseUrl);
        registry.add("dgcm.gateway.services.checkpoint-url", () -> baseUrl);
        registry.add("dgcm.gateway.services.billing-url", () -> baseUrl);
        registry.add("dgcm.security.jwt-secret", () -> TEST_SECRET);
        registry.add("dgcm.security.issuer", () -> "dgcm-identity-service");
        registry.add("dgcm.security.audience", () -> "dgcm-api");
    }

    @Test
    void routesAuthenticatedWorkloadRequestAndPropagatesHeaders() throws Exception {
        when(redisTemplate.execute(any(RedisScript.class), any(), any()))
                .thenReturn(Flux.just(List.of(1L, 239L)));

        mockUpstream.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"ok\":true}"));

        String tenantId = "11111111-1111-4111-8111-111111111101";
        String token = createToken("user-1", tenantId, List.of("WORKLOAD_OPERATOR"));

        webTestClient.get()
                .uri("/api/v1/workloads")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header("X-Correlation-Id", "corr-123")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("X-Correlation-Id", "corr-123");

        var recorded = mockUpstream.takeRequest();
        org.assertj.core.api.Assertions.assertThat(recorded.getHeader("X-Tenant-Id")).isEqualTo(tenantId);
        org.assertj.core.api.Assertions.assertThat(recorded.getHeader("X-User-Id")).isEqualTo("user-1");
        org.assertj.core.api.Assertions.assertThat(recorded.getHeader("X-Correlation-Id")).isEqualTo("corr-123");
    }

    @Test
    void fallbackEndpointReturns503WithCorrelationIdAndRetryAfter() {
        webTestClient.get()
                .uri("/fallback/workload")
                .header("X-Correlation-Id", "corr-fb-789")
                .exchange()
                .expectStatus().isEqualTo(503)
                .expectHeader().valueEquals("X-Correlation-Id", "corr-fb-789")
                .expectHeader().valueEquals("Retry-After", "10")
                .expectBody()
                .jsonPath("$.error").isEqualTo("SERVICE_UNAVAILABLE")
                .jsonPath("$.service").isEqualTo("workload")
                .jsonPath("$.correlationId").isEqualTo("corr-fb-789");
    }

    private String createToken(String subject, String tenantId, List<String> roles) {
        SecretKey key = Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        return Jwts.builder()
                .subject(subject)
                .issuer("dgcm-identity-service")
                .audience().add("dgcm-api").and()
                .claim("tenant_id", tenantId)
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + Duration.ofHours(1).toMillis()))
                .signWith(key)
                .compact();
    }
}