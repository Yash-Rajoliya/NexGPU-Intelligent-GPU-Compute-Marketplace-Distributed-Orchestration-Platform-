package com.dgcm.capacity.service;

import com.dgcm.capacity.domain.Gpu;
import com.dgcm.capacity.domain.GpuHealth;
import com.dgcm.capacity.exception.GpuNotFoundException;
import com.dgcm.capacity.repository.GpuRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HealthMonitoringService {
    private final GpuRepository gpus;
    private final CapacityEventPublisher events;

    @PersistenceContext
    private EntityManager entityManager;

    public HealthMonitoringService(
            GpuRepository gpus,
            CapacityEventPublisher events) {
        this.gpus = gpus;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public GpuHealth getGpuHealth(UUID gpuId) {
        return entityManager.createQuery(
                "select h from GpuHealth h where h.gpuId = :gpuId "
                        + "order by h.observedAt desc",
                GpuHealth.class)
                .setParameter("gpuId", gpuId)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No health report for GPU " + gpuId));
    }

    @Transactional
    public GpuHealth recordGpuHealth(
            UUID gpuId,
            String status,
            Double temperatureCelsius,
            Double utilizationPercent,
            Long memoryUsedMiB,
            String errorCode) {
        Gpu gpu = gpus.findByIdForUpdate(gpuId)
                .orElseThrow(() -> new GpuNotFoundException(gpuId));

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Health status is required");
        }

        GpuHealth.Status healthStatus;
        try {
            healthStatus = GpuHealth.Status.valueOf(
                    status.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Unsupported GPU health status: " + status, ex);
        }

        GpuHealth health = GpuHealth.create(
                gpuId, healthStatus, temperatureCelsius,
                utilizationPercent, memoryUsedMiB, errorCode);

        entityManager.persist(health);

        if (healthStatus == GpuHealth.Status.UNHEALTHY) {
            gpu.markUnhealthy();
            events.publish("gpu.failed", gpuId,
                    java.util.Map.of(
                            "gpuId", gpuId.toString(),
                            "errorCode", errorCode == null ? "UNKNOWN" : errorCode));
        } else if (healthStatus == GpuHealth.Status.HEALTHY
                && gpu.getStatus() == Gpu.Status.UNHEALTHY) {
            events.publish("gpu.health.recovered", gpuId,
                    java.util.Map.of("gpuId", gpuId.toString()));
        }

        return health;
    }
}