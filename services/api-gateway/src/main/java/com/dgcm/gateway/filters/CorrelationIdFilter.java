package com.dgcm.gateway.filters;

import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class CorrelationIdFilter implements GlobalFilter, Ordered {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    public static final String REQUEST_ID_HEADER = "X-Request-Id";
    public static final String CORRELATION_ATTR = "dgcm.correlationId";
    public static final String REQUEST_ATTR = "dgcm.requestId";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        String correlationId = sanitizeId(firstNonBlank(
                request.getHeaders().getFirst(CORRELATION_ID_HEADER),
                request.getHeaders().getFirst(REQUEST_ID_HEADER),
                UUID.randomUUID().toString()
        ));
        String requestId = sanitizeId(firstNonBlank(
                request.getHeaders().getFirst(REQUEST_ID_HEADER),
                UUID.randomUUID().toString()
        ));

        exchange.getAttributes().put(CORRELATION_ATTR, correlationId);
        exchange.getAttributes().put(REQUEST_ATTR, requestId);

        ServerHttpRequest mutatedRequest = request.mutate()
                .headers(headers -> {
                    headers.set(CORRELATION_ID_HEADER, correlationId);
                    headers.set(REQUEST_ID_HEADER, requestId);
                })
                .build();

        exchange.getResponse().beforeCommit(() -> {
            exchange.getResponse().getHeaders().set(CORRELATION_ID_HEADER, correlationId);
            exchange.getResponse().getHeaders().set(REQUEST_ID_HEADER, requestId);
            return Mono.empty();
        });

        MDC.put("correlationId", correlationId);
        MDC.put("requestId", requestId);

        return chain.filter(exchange.mutate().request(mutatedRequest).build())
                .doFinally(signalType -> {
                    MDC.remove("correlationId");
                    MDC.remove("requestId");
                });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    private String sanitizeId(String value) {
        if (value == null || value.isBlank()) {
            return UUID.randomUUID().toString();
        }
        String trimmed = value.trim().replaceAll("[\\r\\n]", "");
        return trimmed.length() > 128 ? trimmed.substring(0, 128) : trimmed;
    }

    private String firstNonBlank(String a, String b, String fallback) {
        if (a != null && !a.isBlank()) {
            return a.trim();
        }
        if (b != null && !b.isBlank()) {
            return b.trim();
        }
        return fallback;
    }

    private String firstNonBlank(String a, String fallback) {
        if (a != null && !a.isBlank()) {
            return a.trim();
        }
        return fallback;
    }
}