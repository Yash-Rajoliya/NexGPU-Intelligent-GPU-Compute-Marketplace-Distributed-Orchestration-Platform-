package com.dgcm.capacity.health;

import com.dgcm.capacity.domain.ComputeNode;
import com.dgcm.capacity.domain.GpuDevice;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
public class HealthScorer {

    public double scoreGpu(GpuDevice gpu, Instant now) {
        if (gpu == null) {
            return 0.0;
        }
        double score = 100.0;
        if ("FAULTY".equalsIgnoreCase(gpu.getHealthState()) || "UNHEALTHY".equalsIgnoreCase(gpu.getHealthState())) {
            score -= 70.0;
        } else if ("DEGRADED".equalsIgnoreCase(gpu.getHealthState())) {
            score -= 25.0;
        }
        if (gpu.getTemperatureCelsius() != null) {
            if (gpu.getTemperatureCelsius() >= 92.0) {
                score -= 35.0;
            } else if (gpu.getTemperatureCelsius() >= 82.0) {
                score -= 15.0;
            }
        }
        if (gpu.getEccErrors() != null && gpu.getEccErrors() > 0) {
            score -= Math.min(30.0, gpu.getEccErrors() * 5.0);
        }
        return Math.max(0.0, Math.min(100.0, score));
    }

    public double scoreNode(ComputeNode node, List<GpuDevice> gpus, Instant now) {
        if (node == null) {
            return 0.0;
        }
        double score = 100.0;
        Instant effectiveNow = now != null ? now : Instant.now();

        if (node.getLastHeartbeatAt() == null) {
            score -= 40.0;
        } else {
            long ageSeconds = Duration.between(node.getLastHeartbeatAt(), effectiveNow).getSeconds();
            if (ageSeconds > 120) {
                score -= 60.0;
            } else if (ageSeconds > 45) {
                score -= 25.0;
            }
        }

        if (!node.isAllocatable()) {
            score -= 20.0;
        }

        if (gpus != null && !gpus.isEmpty()) {
            double avgGpuScore = gpus.stream()
                    .mapToDouble(g -> scoreGpu(g, effectiveNow))
                    .average()
                    .orElse(100.0);
            score = (score * 0.5) + (avgGpuScore * 0.5);
        }

        return Math.max(0.0, Math.min(100.0, Math.round(score * 100.0) / 100.0));
    }
}