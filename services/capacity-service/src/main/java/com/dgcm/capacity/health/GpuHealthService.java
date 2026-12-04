package com.dgcm.capacity.health;

import com.dgcm.capacity.domain.GpuDevice;
import com.dgcm.capacity.events.CapacityEventPublisher;
import com.dgcm.capacity.repository.GpuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class GpuHealthService {

    private final GpuRepository gpuRepository;
    private final FaultDetector faultDetector;
    private final HealthScorer healthScorer;
    private final CapacityEventPublisher eventPublisher;

    public GpuHealthService(
            GpuRepository gpuRepository,
            FaultDetector faultDetector,
            HealthScorer healthScorer,
            CapacityEventPublisher eventPublisher
    ) {
        this.gpuRepository = gpuRepository;
        this.faultDetector = faultDetector;
        this.healthScorer = healthScorer;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public GpuDevice reportTelemetry(
            UUID gpuId,
            Double temperatureCelsius,
            Double powerWatts,
            Long eccErrors
    ) {
        GpuDevice gpu = gpuRepository.findById(gpuId)
                .orElseThrow(() -> new NoSuchElementException("GPU not found: " + gpuId));

        if (temperatureCelsius != null) {
            gpu.setTemperatureCelsius(temperatureCelsius);
        }
        if (powerWatts != null) {
            gpu.setPowerWatts(powerWatts);
        }
        if (eccErrors != null) {
            gpu.setEccErrors(eccErrors);
        }

        String previousHealth = gpu.getHealthState();
        FaultDetector.FaultReport report = faultDetector.evaluateGpu(gpu);
        healthScorer.scoreGpu(gpu, Instant.now());

        gpu.setHealthState(report.recommendedStatus());
        if (!report.allocatable() && "AVAILABLE".equalsIgnoreCase(gpu.getAllocationState())) {
            gpu.setAllocationState("QUARANTINED");
        }

        GpuDevice saved = gpuRepository.save(gpu);
        if (!report.healthy() && !report.recommendedStatus().equalsIgnoreCase(previousHealth) && eventPublisher != null) {
            String primaryReason = report.reasons().isEmpty() ? "GPU fault detected" : report.reasons().get(0);
            eventPublisher.publishGpuFaultDetected(saved, primaryReason, report.recommendedStatus());
        }
        return saved;
    }
}