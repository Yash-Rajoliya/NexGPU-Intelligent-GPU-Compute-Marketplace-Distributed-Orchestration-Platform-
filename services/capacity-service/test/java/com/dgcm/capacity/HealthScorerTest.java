package com.dgcm.capacity;

import com.dgcm.capacity.domain.ComputeNode;
import com.dgcm.capacity.domain.GpuDevice;
import com.dgcm.capacity.health.HealthScorer;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HealthScorerTest {

    @Test
    void penalizesStaleHeartbeatAndFaultyGpu() {
        HealthScorer scorer = new HealthScorer();
        Instant now = Instant.now();

        ComputeNode node = new ComputeNode();
        node.setAllocatable(true);
        node.setLastHeartbeatAt(now.minusSeconds(180));

        GpuDevice faultyGpu = new GpuDevice();
        faultyGpu.setHealthState("FAULTY");
        faultyGpu.setTemperatureCelsius(95.0);
        faultyGpu.setEccErrors(12L);

        double score = scorer.scoreNode(node, List.of(faultyGpu), now);
        assertTrue(score < 40.0);
    }
}