package com.dgcm.gateway.filters;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);
    private static final String START_TIME_ATTR = "dgcm.requestStartTimeMs";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startTime = System.currentTimeMillis();
        exchange.getAttributes().put(START_TIME_ATTR, startTime);

        String method = exchange.getRequest().getMethod() != null
                ? exchange.getRequest().getMethod().name()
                : "UNKNOWN";
        String path = exchange.getRequest().getURI().getRawPath();
        String correlationId = exchange.getAttributeOrDefault(CorrelationIdFilter.CORRELATION_ATTR, "none");
        String tenantId = exchange.getAttributeOrDefault(AuthenticationFilter.TENANT_ATTR, "anonymous");

        return chain.filter(exchange).doFinally(signalType -> {
            long durationMs = System.currentTimeMillis() - startTime;
            HttpStatusCode statusCode = exchange.getResponse().getStatusCode();
            int status = statusCode != null ? statusCode.value() : 0;

            log.info(
                    "gateway_access method={} path={} status={} duration_ms={} tenant_id={} correlation_id={} signal={}",
                    method,
                    path,
                    status,
                    durationMs,
                    tenantId,
                    correlationId,
                    signalType
            );
        });
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 10;
    }
}