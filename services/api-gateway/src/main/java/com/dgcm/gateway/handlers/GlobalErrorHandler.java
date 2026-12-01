package com.dgcm.gateway.handlers;

import com.dgcm.gateway.filters.CorrelationIdFilter;
import com.dgcm.gateway.security.JwtValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.TimeoutException;

@Component
@Order(-2)
public class GlobalErrorHandler implements ErrorWebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalErrorHandler.class);

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        var response = exchange.getResponse();
        if (response.isCommitted()) {
            return Mono.error(ex);
        }

        HttpStatus status = resolveHttpStatus(ex);
        String errorCode = resolveErrorCode(ex, status);
        String message = ex.getMessage() != null && !ex.getMessage().isBlank()
                ? ex.getMessage()
                : status.getReasonPhrase();
        String correlationId = exchange.getAttributeOrDefault(CorrelationIdFilter.CORRELATION_ATTR, "");
        String path = exchange.getRequest().getURI().getRawPath();

        if (status.is5xxServerError()) {
            log.error("gateway_error status={} code={} path={} correlation_id={}", status.value(), errorCode, path, correlationId, ex);
        } else {
            log.warn("gateway_client_error status={} code={} path={} correlation_id={} message={}", status.value(), errorCode, path, correlationId, message);
        }

        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String payload = String.format(
                "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\",\"correlationId\":\"%s\"}",
                Instant.now().toString(),
                status.value(),
                escapeJson(errorCode),
                escapeJson(message),
                escapeJson(path),
                escapeJson(correlationId)
        );
        var buffer = response.bufferFactory().wrap(payload.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    private HttpStatus resolveHttpStatus(Throwable ex) {
        if (ex instanceof JwtValidator.InvalidTokenException) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (ex instanceof TimeoutException) {
            return HttpStatus.GATEWAY_TIMEOUT;
        }
        if (ex instanceof ResponseStatusException rse) {
            HttpStatus resolved = HttpStatus.resolve(rse.getStatusCode().value());
            return resolved != null ? resolved : HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return HttpStatus.BAD_GATEWAY;
    }

    private String resolveErrorCode(Throwable ex, HttpStatus status) {
        if (ex instanceof JwtValidator.InvalidTokenException) {
            return "UNAUTHORIZED";
        }
        if (ex instanceof TimeoutException) {
            return "UPSTREAM_TIMEOUT";
        }
        return status.name();
    }

    private String escapeJson(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}