package com.dgcm.gateway.filter;

import java.util.UUID;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class RequestTracingFilter implements GlobalFilter, Ordered {

    private static final String REQUEST_ID = "X-Request-ID";
    private static final String CORRELATION_ID = "X-Correlation-ID";

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String requestId = headerOrGenerate(exchange, REQUEST_ID);
        String correlationId = headerOrGenerate(exchange, CORRELATION_ID);

        ServerWebExchange tracedExchange = exchange.mutate()
            .request(exchange.getRequest().mutate()
                .header(REQUEST_ID, requestId)
                .header(CORRELATION_ID, correlationId)
                .build())
            .response(response -> {
                response.getHeaders().set(REQUEST_ID, requestId);
                response.getHeaders().set(CORRELATION_ID, correlationId);
            })
            .build();

        return chain.filter(tracedExchange);
    }

    private String headerOrGenerate(
            ServerWebExchange exchange,
            String header) {

        String value = exchange.getRequest()
            .getHeaders()
            .getFirst(header);

        return value == null || value.isBlank()
            ? UUID.randomUUID().toString()
            : value;
    }

    @Override
    public int getOrder() {
        return -200;
    }
}