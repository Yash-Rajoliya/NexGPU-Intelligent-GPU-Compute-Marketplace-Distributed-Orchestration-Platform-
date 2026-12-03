package com.dgcm.gateway.filters;

import com.dgcm.gateway.config.RateLimitConfig;
import com.dgcm.gateway.security.TenantResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@Component
public class RateLimitFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    private static final String TOKEN_BUCKET_LUA = """
            local key = KEYS[1]
            local capacity = tonumber(ARGV[1])
            local refill_tokens = tonumber(ARGV[2])
            local window_seconds = tonumber(ARGV[3])
            local now_seconds = tonumber(ARGV[4])

            local data = redis.call('HMGET', key, 'tokens', 'last_refill')
            local tokens = tonumber(data[1])
            local last_refill = tonumber(data[2])

            if tokens == nil or last_refill == nil then
                tokens = capacity
                last_refill = now_seconds
            elseif now_seconds > last_refill then
                local elapsed = now_seconds - last_refill
                local added = (elapsed / window_seconds) * refill_tokens
                tokens = math.min(capacity, tokens + added)
                last_refill = now_seconds
            end

            local allowed = 0
            if tokens >= 1 then
                tokens = tokens - 1
                allowed = 1
            end

            local ttl = math.max(window_seconds * 2, 60)
            redis.call('HMSET', key, 'tokens', tostring(tokens), 'last_refill', tostring(last_refill))
            redis.call('EXPIRE', key, ttl)

            return {allowed, math.floor(tokens)}
            """;

    private final RateLimitConfig rateLimitConfig;
    private final TenantResolver tenantResolver;
    private final ReactiveStringRedisTemplate redisTemplate;
    private final RedisScript<List> rateLimitScript;

    public RateLimitFilter(
            RateLimitConfig rateLimitConfig,
            TenantResolver tenantResolver,
            ReactiveStringRedisTemplate redisTemplate
    ) {
        this.rateLimitConfig = rateLimitConfig;
        this.tenantResolver = tenantResolver;
        this.redisTemplate = redisTemplate;
        this.rateLimitScript = RedisScript.of(TOKEN_BUCKET_LUA, List.class);
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!rateLimitConfig.enabled() || exchange.getRequest().getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        String path = exchange.getRequest().getURI().getPath();
        if (path.startsWith("/actuator/") || path.startsWith("/fallback")) {
            return chain.filter(exchange);
        }

        String tenantId = exchange.getAttribute(AuthenticationFilter.TENANT_ATTR);
        String clientKey = tenantResolver.resolveRateLimitClientKey(exchange, tenantId);
        String routeBucket = resolveRouteBucket(path);
        String redisKey = rateLimitConfig.keyPrefix() + clientKey + ":" + routeBucket;

        int capacity = Math.max(1, rateLimitConfig.defaultCapacity() * rateLimitConfig.burstMultiplier());
        int refillTokens = Math.max(1, rateLimitConfig.defaultRefillTokens());
        long windowSeconds = Math.max(1L, rateLimitConfig.defaultRefillPeriod().toSeconds());
        long nowSeconds = Instant.now().getEpochSecond();

        return redisTemplate.execute(
                        rateLimitScript,
                        List.of(redisKey),
                        List.of(
                                String.valueOf(capacity),
                                String.valueOf(refillTokens),
                                String.valueOf(windowSeconds),
                                String.valueOf(nowSeconds)
                        )
                )
                .next()
                .flatMap(result -> {
                    long allowed = result != null && !result.isEmpty()
                            ? parseLongSafe(result.get(0), 1L)
                            : 1L;
                    long remaining = result != null && result.size() > 1
                            ? Math.max(0L, parseLongSafe(result.get(1), 0L))
                            : 0L;

                    if (!exchange.getResponse().isCommitted()) {
                        exchange.getResponse().getHeaders().set("X-RateLimit-Limit", String.valueOf(capacity));
                        exchange.getResponse().getHeaders().set("X-RateLimit-Remaining", String.valueOf(remaining));
                    }

                    if (allowed == 1L) {
                        return chain.filter(exchange);
                    }

                    if (exchange.getResponse().isCommitted()) {
                        return Mono.empty();
                    }

                    exchange.getResponse().getHeaders().set("X-RateLimit-Retry-After-Seconds", String.valueOf(windowSeconds));
                    exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                    exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                    String correlationId = exchange.getAttributeOrDefault(CorrelationIdFilter.CORRELATION_ATTR, "");
                    String body = String.format(
                            "{\"error\":\"RATE_LIMIT_EXCEEDED\",\"message\":\"Rate limit exceeded for key %s\",\"status\":429,\"retryAfterSeconds\":%d,\"correlationId\":\"%s\"}",
                            escapeJson(clientKey),
                            windowSeconds,
                            escapeJson(correlationId)
                    );
                    var buffer = exchange.getResponse().bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
                    return exchange.getResponse().writeWith(Mono.just(buffer));
                })
                .onErrorResume(ex -> {
                    String correlationId = exchange.getAttributeOrDefault(CorrelationIdFilter.CORRELATION_ATTR, "");
                    log.warn("rate_limit_redis_fallback key={} correlation_id={} reason={}",
                            redisKey, correlationId, ex.getMessage());
                    return chain.filter(exchange);
                });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }

    private long parseLongSafe(Object raw, long fallback) {
        if (raw == null) {
            return fallback;
        }
        try {
            return Long.parseLong(raw.toString());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private String resolveRouteBucket(String path) {
        if (path == null || path.isBlank()) {
            return "default";
        }
        String[] parts = path.split("/");
        if (parts.length >= 4 && "api".equals(parts[1]) && !parts[3].isBlank()) {
            return parts[3].trim().toLowerCase();
        }
        return "default";
    }

    private String escapeJson(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}