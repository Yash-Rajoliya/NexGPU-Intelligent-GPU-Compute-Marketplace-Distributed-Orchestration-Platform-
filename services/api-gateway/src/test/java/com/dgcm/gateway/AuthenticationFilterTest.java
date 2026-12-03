package com.dgcm.gateway;

import com.dgcm.gateway.config.SecurityConfig;
import com.dgcm.gateway.filters.AuthenticationFilter;
import com.dgcm.gateway.filters.CorrelationIdFilter;
import com.dgcm.gateway.security.JwtValidator;
import com.dgcm.gateway.security.TenantResolver;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class AuthenticationFilterTest {

    private static final String SECRET = "unit-test-secret-key-for-dgcm-gateway-256-bit-minimum";

    private SecurityConfig securityConfig;
    private JwtValidator jwtValidator;
    private TenantResolver tenantResolver;
    private AuthenticationFilter authenticationFilter;
    private CorrelationIdFilter correlationIdFilter;

    @BeforeEach
    void setUp() {
        securityConfig = new SecurityConfig(
                true,
                SECRET,
                "dgcm-identity-service",
                "dgcm-api",
                0L,
                "X-Tenant-Id",
                "X-User-Id",
                "X-Roles",
                List.of("/actuator/health", "/api/v1/auth/login", "/fallback", "/fallback/**")
        );
        jwtValidator = new JwtValidator(securityConfig);
        tenantResolver = new TenantResolver(securityConfig);
        authenticationFilter = new AuthenticationFilter(securityConfig, jwtValidator, tenantResolver);
        correlationIdFilter = new CorrelationIdFilter();
    }

    @Test
    void rejectsMissingAuthorizationHeader() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/workloads").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        GatewayFilterChain chain = ex -> Mono.empty();

        StepVerifier.create(correlationIdFilter.filter(exchange, ex -> authenticationFilter.filter(ex, chain)))
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(exchange.getResponse().getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE)).contains("unauthorized");
    }

    @Test
    void rejectsExpiredTokenWithTokenExpiredError() {
        String tenantId = "11111111-1111-4111-8111-111111111101";
        String expiredToken = mintExpiredToken("user-expired", tenantId, List.of("MEMBER"));

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/workloads")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        StepVerifier.create(authenticationFilter.filter(exchange, ex -> Mono.empty()))
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(exchange.getResponse().getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE)).contains("token_expired");
    }

    @Test
    void rejectsTenantMismatchWhenHeaderDiffersFromJwtClaim() {
        String jwtTenant = "11111111-1111-4111-8111-111111111101";
        String otherTenant = "11111111-1111-4111-8111-111111111102";
        String token = mintToken("user-42", jwtTenant, List.of("MEMBER"));

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/bids")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header("X-Tenant-Id", otherTenant)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        StepVerifier.create(authenticationFilter.filter(exchange, ex -> Mono.empty()))
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void attachesResolvedTenantAndUserHeadersForValidToken() {
        String tenantId = "11111111-1111-4111-8111-111111111101";
        String token = mintToken("user-99", tenantId, List.of("ORG_ADMIN"));

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/workloads")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header("X-Tenant-Id", "spoofed-tenant")
                .header("X-User-Id", "spoofed-user")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        AtomicReference<String> forwardedTenant = new AtomicReference<>();
        AtomicReference<String> forwardedUser = new AtomicReference<>();

        GatewayFilterChain chain = ex -> {
            forwardedTenant.set(ex.getRequest().getHeaders().getFirst("X-Tenant-Id"));
            forwardedUser.set(ex.getRequest().getHeaders().getFirst("X-User-Id"));
            return Mono.empty();
        };

        StepVerifier.create(authenticationFilter.filter(exchange, chain))
                .verifyComplete();

        assertThat(forwardedTenant.get()).isEqualTo(tenantId);
        assertThat(forwardedUser.get()).isEqualTo("user-99");
    }

    private String mintToken(String sub, String tenantId, List<String> roles) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        return Jwts.builder()
                .subject(sub)
                .issuer("dgcm-identity-service")
                .audience().add("dgcm-api").and()
                .claim("tenant_id", tenantId)
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + Duration.ofMinutes(15).toMillis()))
                .signWith(key)
                .compact();
    }

    private String mintExpiredToken(String sub, String tenantId, List<String> roles) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        return Jwts.builder()
                .subject(sub)
                .issuer("dgcm-identity-service")
                .audience().add("dgcm-api").and()
                .claim("tenant_id", tenantId)
                .claim("roles", roles)
                .issuedAt(new Date(now.getTime() - Duration.ofHours(2).toMillis()))
                .expiration(new Date(now.getTime() - Duration.ofMinutes(5).toMillis()))
                .signWith(key)
                .compact();
    }
}