package com.dgcm.gateway.handlers;

import com.dgcm.gateway.filters.CorrelationIdFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

@RestController
public class GatewayFallbackHandler {

    private static final Set<String> KNOWN_SERVICES = Set.of(
            "identity",
            "workload",
            "marketplace",
            "capacity",
            "checkpoint",
            "billing"
    );

    @RequestMapping(
            value = {"/fallback", "/fallback/{service}"},
            method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.DELETE},
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity> fallback(
            @PathVariable(value = "service", required = false) String service,
            ServerWebExchange exchange
    ) {
        String normalized = (service != null && !service.isBlank())
                ? service.trim().toLowerCase()
                : "upstream";
        String targetService = KNOWN_SERVICES.contains(normalized) ? normalized : "upstream";
        String correlationId = exchange.getAttributeOrDefault(CorrelationIdFilter.CORRELATION_ATTR, "");
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .header("Retry-After", "10")
                .body(Map.of(
                        "timestamp", Instant.now().toString(),
                        "status", HttpStatus.SERVICE_UNAVAILABLE.value(),
                        "error", "SERVICE_UNAVAILABLE",
                        "service", targetService,
                        "message", "Upstream service '" + targetService + "' is temporarily unavailable",
                        "retryAfterSeconds", 10,
                        "correlationId", correlationId
                ));
    }
}