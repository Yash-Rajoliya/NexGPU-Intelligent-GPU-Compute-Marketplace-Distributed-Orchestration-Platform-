package com.dgcm.gateway;

import com.dgcm.gateway.config.RateLimitConfig;
import com.dgcm.gateway.config.SecurityConfig;
import com.dgcm.gateway.filters.AuthenticationFilter;
import com.dgcm.gateway.filters.CorrelationIdFilter;
import com.dgcm.gateway.filters.RateLimitFilter;
import com.dgcm.gateway.security.TenantResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RateLimitFilterTest {

    @Mock
    private ReactiveStringRedisTemplate redisTemplate;

    private RateLimitFilter rateLimitFilter;

    @BeforeEach
    void setUp() {
        RateLimitConfig rateLimitConfig = new RateLimitConfig(
                true,
                10,
                10,
                Duration.ofMinutes(1),
                1,
                "dgcm:rl:"
        );
        SecurityConfig securityConfig = new SecurityConfig(
                true,
                "unit-test-secret-key-for-dgcm-gateway-256-bit-minimum",
                "dgcm-identity-service",
                "dgcm-api",
                30L,
                "X-Tenant-Id",
                "X-User-Id",
                "X-Roles",
                List.of()
        );
        TenantResolver tenantResolver = new TenantResolver(securityConfig);
        rateLimitFilter = new RateLimitFilter(rateLimitConfig, tenantResolver, redisTemplate);
    }

    @Test
    void allowsRequestWhenRedisTokenBucketPermits() {
        when(redisTemplate.execute(any(RedisScript.class), any(), any()))
                .thenReturn(Flux.just(List.of(1L, 9L)));

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/workloads").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        exchange.getAttributes().put(AuthenticationFilter.TENANT_ATTR, "tenant-alpha");

        StepVerifier.create(correlationIdFilterOrDirect(exchange))
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isNull();
        assertThat(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Remaining")).isEqualTo("9");
        assertThat(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Limit")).isEqualTo("10");
    }

    @Test
    void returns429WhenRedisTokenBucketExhausted() {
        when(redisTemplate.execute(any(RedisScript.class), any(), any()))
                .thenReturn(Flux.just(List.of(0L, 0L)));

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/bids").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        exchange.getAttributes().put(AuthenticationFilter.TENANT_ATTR, "tenant-alpha");

        StepVerifier.create(correlationIdFilterOrDirect(exchange))
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Retry-After-Seconds")).isEqualTo("60");
    }

    @Test
    void failsOpenWhenRedisErrors() {
        when(redisTemplate.execute(any(RedisScript.class), any(), any()))
                .thenReturn(Flux.error(new RuntimeException("Redis unavailable")));

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/workloads").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        exchange.getAttributes().put(AuthenticationFilter.TENANT_ATTR, "tenant-alpha");

        StepVerifier.create(correlationIdFilterOrDirect(exchange))
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isNull();
    }

    private Mono<Void> correlationIdFilterOrDirect(MockServerWebExchange exchange) {
        CorrelationIdFilter corrFilter = new CorrelationIdFilter();
        return corrFilter.filter(exchange, ex -> rateLimitFilter.filter(ex, nextEx -> Mono.empty()));
    }
}