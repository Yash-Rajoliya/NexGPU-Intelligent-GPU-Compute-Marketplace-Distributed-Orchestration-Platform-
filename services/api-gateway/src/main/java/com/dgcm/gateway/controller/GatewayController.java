package com.dgcm.gateway.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GatewayController {

    @GetMapping("/api/v1")
    public ResponseEntity<Map<String, Object>> gatewayInfo() {
        return ResponseEntity.ok(Map.of(
            "service", "dynamic-gpu-marketplace-api-gateway",
            "version", "v1",
            "status", "UP"
        ));
    }
}