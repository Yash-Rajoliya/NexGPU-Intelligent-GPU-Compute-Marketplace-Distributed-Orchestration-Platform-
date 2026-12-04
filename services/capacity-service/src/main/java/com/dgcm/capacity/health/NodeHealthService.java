package com.dgcm.capacity.health;

import com.dgcm.capacity.domain.ComputeNode;
import com.dgcm.capacity.domain.GpuDevice;
import com.dgcm.capacity.events.CapacityEventPublisher;
import com.dgcm.capacity.repository.GpuRepository;
import com.dgcm.capacity.repository.NodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class NodeHealthService {

    private final NodeRepository nodeRepository;
    private final GpuRepository gpuRepository;
    private final FaultDetector faultDetector;
    private final HealthScorer healthScorer;
    private final CapacityEventPublisher eventPublisher;

    public NodeHealthService(
            NodeRepository nodeRepository,
            GpuRepository gpuRepository,
            FaultDetector faultDetector,
            HealthScorer healthScorer,
            CapacityEventPublisher eventPublisher
    ) {
        this.nodeRepository = nodeRepository;
        this.gpuRepository = gpuRepository;
        this.faultDetector = faultDetector;
        this.healthScorer = healthScorer;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ComputeNode recordHeartbeat(UUID nodeId) {
        ComputeNode node = nodeRepository.findById(nodeId)
                .orElseThrow(() -> new NoSuchElementException("Compute node not found: " + nodeId));

        Instant now = Instant.now();
        String previousStatus = node.getHealthStatus();
        node.setLastHeartbeatAt(now);

        List<GpuDevice> gpus = gpuRepository.findByNodeIdOrderByDeviceIndexAsc(nodeId);
        FaultDetector.FaultReport report = faultDetector.evaluateNode(node, gpus, now);
        double score = healthScorer.scoreNode(node, gpus, now);

        node.setHealthStatus(report.recommendedStatus());
        node.setHealthScore(score);
        if (!report.allocatable()) {
            node.setAllocatable(false);
        }

        ComputeNode saved = nodeRepository.save(node);
        if (!report.recommendedStatus().equalsIgnoreCase(previousStatus) && eventPublisher != null) {
            eventPublisher.publishNodeHealthChanged(saved, previousStatus, report.reasons());
        }
        return saved;
    }

    @Transactional
    public ComputeNode setAllocatable(UUID nodeId, boolean allocatable) {
        ComputeNode node = nodeRepository.findById(nodeId)
                .orElseThrow(() -> new NoSuchElementException("Compute node not found: " + nodeId));
        node.setAllocatable(allocatable);
        return nodeRepository.save(node);
    }
}