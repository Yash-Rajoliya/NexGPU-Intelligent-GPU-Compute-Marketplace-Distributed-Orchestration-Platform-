package com.dgcm.capacity.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "gpu_health",
       indexes = @Index(name = "idx_gpu_health_gpu_observed",
               columnList = "gpu_id,observed_at"))
public class GpuHealth {
    public enum Status { HEALTHY, DEGRADED, UNHEALTHY, UNKNOWN }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "gpu_id", nullable = false)
    private UUID gpuId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(name = "temperature_celsius")
    private Double temperatureCelsius;

    @Column(name = "utilization_percent")
    private Double utilizationPercent;

    @Column(name = "memory_used_mib")
    private Long memoryUsedMiB;

    @Column(name = "error_code", length = 120)
    private String errorCode;

    @Column(name = "observed_at", nullable = false)
    private Instant observedAt = Instant.now();

    protected GpuHealth() {}

    public static GpuHealth create(UUID gpuId, Status status,
            Double temperatureCelsius, Double utilizationPercent,
            Long memoryUsedMiB, String errorCode) {
        if (utilizationPercent != null
                && (utilizationPercent < 0 || utilizationPercent > 100)) {
            throw new IllegalArgumentException("Utilization must be 0..100");
        }
        if (temperatureCelsius != null && temperatureCelsius < -50) {
            throw new IllegalArgumentException("Invalid GPU temperature");
        }
        if (memoryUsedMiB != null && memoryUsedMiB < 0) {
            throw new IllegalArgumentException("Memory usage cannot be negative");
        }

        GpuHealth health = new GpuHealth();
        health.gpuId = gpuId;
        health.status = status;
        health.temperatureCelsius = temperatureCelsius;
        health.utilizationPercent = utilizationPercent;
        health.memoryUsedMiB = memoryUsedMiB;
        health.errorCode = errorCode;
        health.observedAt = Instant.now();
        return health;
    }

    public UUID getId() { return id; }
    public UUID getGpuId() { return gpuId; }
    public Status getStatus() { return status; }
    public Double getTemperatureCelsius() { return temperatureCelsius; }
    public Double getUtilizationPercent() { return utilizationPercent; }
    public Long getMemoryUsedMiB() { return memoryUsedMiB; }
    public String getErrorCode() { return errorCode; }
    public Instant getObservedAt() { return observedAt; }
}