package com.dgcm.capacity.health;

import com.dgcm.capacity.domain.ComputeNode;
import com.dgcm.capacity.domain.GpuDevice;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public class FaultDetector {

    public record FaultReport(
            boolean healthy,
            boolean allocatable,
            String recommendedStatus,
            List<String> reasons
    ) {}

    public FaultReport evaluateGpu(GpuDevice gpu) {
        List<String> reasons = new ArrayList<>();
        boolean criticalFault = false;

        if (gpu == null) {
            return new FaultReport(false, false, "FAULTY", List.of("GPU device is null"));
        }
        if ("FAULTY".equalsIgnoreCase(gpu.getHealthState())) {
            criticalFault = true;
            reasons.add("GPU marked FAULTY");
        }
        if (gpu.getTemperatureCelsius() != null && gpu.getTemperatureCelsius() >= 92.0) {
            criticalFault = true;
            reasons.add("Thermal critical: " + gpu.getTemperatureCelsius() + "C");
        } else if (gpu.getTemperatureCelsius() != null && gpu.getTemperatureCelsius() >= 82.0) {
            reasons.add("Thermal elevated: " + gpu.getTemperatureCelsius() + "C");
        }
        if (gpu.getEccErrors() != null && gpu.getEccErrors() >= 10) {
            criticalFault = true;
            reasons.add("High ECC error count: " + gpu.getEccErrors());
        } else if (gpu.getEccErrors() != null && gpu.getEccErrors() > 0) {
            reasons.add("ECC errors detected: " + gpu.getEccErrors());
        }

        if (criticalFault) {
            return new FaultReport(false, false, "FAULTY", reasons);
        }
        if (!reasons.isEmpty()) {
            return new FaultReport(true, true, "DEGRADED", reasons);
        }
        return new FaultReport(true, true, "HEALTHY", List.of());
    }

    public FaultReport evaluateNode(ComputeNode node, List<GpuDevice> gpus, Instant now) {
        List<String> reasons = new ArrayList<>();
        boolean criticalFault = false;
        Instant effectiveNow = now != null ? now : Instant.now();

        if (node == null) {
            return new FaultReport(false, false, "UNHEALTHY", List.of("Node is null"));
        }

        if (node.getLastHeartbeatAt() == null) {
            criticalFault = true;
            reasons.add("No heartbeat received");
        } else {
            long secondsSinceHeartbeat = Duration.between(node.getLastHeartbeatAt(), effectiveNow).getSeconds();
            if (secondsSinceHeartbeat > 120) {
                criticalFault = true;
                reasons.add("Heartbeat stale (" + secondsSinceHeartbeat + "s)");
            } else if (secondsSinceHeartbeat > 45) {
                reasons.add("Heartbeat delayed (" + secondsSinceHeartbeat + "s)");
            }
        }

        if (gpus != null) {
            long faultyGpus = gpus.stream()
                    .filter(g -> !evaluateGpu(g).healthy())
                    .count();
            long degradedGpus = gpus.stream()
                    .filter(g -> evaluateGpu(g).healthy() && "DEGRADED".equals(evaluateGpu(g).recommendedStatus()))
                    .count();

            if (faultyGpus > 0 && faultyGpus >= gpus.size()) {
                criticalFault = true;
                reasons.add("All GPUs on node are faulty (" + faultyGpus + "/" + gpus.size() + ")");
            } else if (faultyGpus > 0) {
                reasons.add("Faulty GPU devices on node: " + faultyGpus);
            }
            if (degradedGpus > 0) {
                reasons.add("Degraded GPU devices on node: " + degradedGpus);
            }
        }

        if (criticalFault) {
            return new FaultReport(false, false, "UNHEALTHY", reasons);
        }
        if (!reasons.isEmpty()) {
            return new FaultReport(true, node.isAllocatable(), "DEGRADED", reasons);
        }
        return new FaultReport(true, node.isAllocatable(), "HEALTHY", List.of());
    }
}