package com.dgcm.gateway.service;

import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class RouteService {

    private final Map<String, String> routes = Map.of(
        "identity", "http://identity-service:8080",
        "workload", "http://workload-service:8080",
        "marketplace", "http://marketplace-service:8080",
        "capacity", "http://capacity-service:8080",
        "scheduler", "http://scheduler-service:8080",
        "checkpoint", "http://checkpoint-service:8080",
        "billing", "http://billing-service:8080"
    );

    public Optional<String> resolve(String service) {
        return Optional.ofNullable(routes.get(service));
    }

    public Map<String, String> allRoutes() {
        return routes;
    }
}