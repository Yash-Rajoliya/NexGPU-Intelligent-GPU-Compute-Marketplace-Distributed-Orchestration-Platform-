package com.dgcm.capacity.api;

import com.dgcm.capacity.service.HealthMonitoringService;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/health")
public class HealthController {
    private final HealthMonitoringService healthService;

    public HealthController(HealthMonitoringService healthService) {
        this.healthService = healthService;
    }

    @GetMapping("/gpus/{gpuId}")
    public Object gpuHealth(@PathVariable UUID gpuId) {
        return healthService.getGpuHealth(gpuId);
    }

    @PostMapping("/gpus/{gpuId}/report")
    public Object reportGpuHealth(
            @PathVariable UUID gpuId,
            @RequestBody HealthReport request) {
        return healthService.recordGpuHealth(
                gpuId,
                request.status(),
                request.temperatureCelsius(),
                request.utilizationPercent(),
                request.memoryUsedMiB(),
                request.errorCode());
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return Map.of(
                "status", "UP",
                "service", "capacity-service",
                "observedAt", Instant.now().toString());
    }

    public record HealthReport(
            String status,
            Double temperatureCelsius,
            Double utilizationPercent,
            Long memoryUsedMiB,
            String errorCode) {}
}