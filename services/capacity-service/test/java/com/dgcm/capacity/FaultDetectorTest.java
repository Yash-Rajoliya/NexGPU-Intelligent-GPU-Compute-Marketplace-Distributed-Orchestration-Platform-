package com.dgcm.capacity;

import com.dgcm.capacity.domain.ComputeNode;
import com.dgcm.capacity.domain.GpuDevice;
import com.dgcm.capacity.health.FaultDetector;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FaultDetectorTest {

    @Test
    void flagsGpuAsFaultyOnThermalCritical() {
        FaultDetector detector = new FaultDetector();
        GpuDevice gpu = new GpuDevice();
        gpu.setHealthState("HEALTHY");
        gpu.setTemperatureCelsius(94.5);
        gpu.setEccErrors(0L);

        FaultDetector.FaultReport report = detector.evaluateGpu(gpu);
        assertFalse(report.healthy());
        assertFalse(report.allocatable());
        assertEquals("FAULTY", report.recommendedStatus());
    }

    @Test
    void flagsNodeAsUnhealthyWhenHeartbeatStale() {
        FaultDetector detector = new FaultDetector();
        Instant now = Instant.now();

        ComputeNode node = new ComputeNode();
        node.setAllocatable(true);
        node.setLastHeartbeatAt(now.minusSeconds(150));

        FaultDetector.FaultReport report = detector.evaluateNode(node, List.of(), now);
        assertFalse(report.healthy());
        assertFalse(report.allocatable());
        assertEquals("UNHEALTHY", report.recommendedStatus());
    }
}