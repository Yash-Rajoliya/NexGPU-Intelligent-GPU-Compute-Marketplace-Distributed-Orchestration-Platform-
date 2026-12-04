package com.dgcm.capacity.inventory;

import com.dgcm.capacity.domain.ComputeNode;
import com.dgcm.capacity.domain.GpuDevice;
import com.dgcm.capacity.domain.GpuType;
import com.dgcm.capacity.repository.GpuRepository;
import com.dgcm.capacity.repository.NodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Service
public class GpuInventoryService {

    private final GpuRepository gpuRepository;
    private final NodeRepository nodeRepository;

    public GpuInventoryService(GpuRepository gpuRepository, NodeRepository nodeRepository) {
        this.gpuRepository = gpuRepository;
        this.nodeRepository = nodeRepository;
    }

    @Transactional
    public List<GpuDevice> attachGpusToNode(UUID nodeId, int count, String gpuModel, Long memoryMb) {
        Objects.requireNonNull(nodeId, "nodeId is required");
        if (count <= 0) {
            throw new IllegalArgumentException("GPU count must be positive");
        }
        ComputeNode node = nodeRepository.findById(nodeId)
                .orElseThrow(() -> new NoSuchElementException("Node not found: " + nodeId));

        GpuType resolvedType = GpuType.fromModel(gpuModel != null && !gpuModel.isBlank() ? gpuModel : node.getGpuModel());
        long effectiveMemory = (memoryMb != null && memoryMb > 0) ? memoryMb : resolvedType.getDefaultMemoryMb();
        List<GpuDevice> existingDevices = gpuRepository.findByNodeIdOrderByDeviceIndexAsc(nodeId);
        int nextIndex = existingDevices.stream()
                .mapToInt(GpuDevice::getDeviceIndex)
                .max()
                .orElse(-1) + 1;

        Instant now = Instant.now();
        List<GpuDevice> discovered = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int candidateIndex = nextIndex + i;
            String candidateUuid = "GPU-" + nodeId + "-" + candidateIndex;
            GpuDevice gpu = gpuRepository.findByGpuUuidIgnoreCase(candidateUuid)
                    .or(() -> gpuRepository.findByNodeIdAndDeviceIndex(nodeId, candidateIndex))
                    .orElseGet(GpuDevice::new);

            gpu.setNodeId(node.getId());
            gpu.setClusterId(node.getClusterId());
            gpu.setProviderId(node.getProviderId());
            gpu.setDeviceIndex(candidateIndex);
            if (gpu.getGpuUuid() == null || gpu.getGpuUuid().isBlank()) {
                gpu.setGpuUuid(candidateUuid.toUpperCase(Locale.ROOT));
            }
            gpu.setGpuModel(resolvedType.getModelCode());
            gpu.setMemoryMb(effectiveMemory);
            if (gpu.getAllocationState() == null || gpu.getAllocationState().isBlank()) {
                gpu.setAllocationState("AVAILABLE");
            }
            if (gpu.getHealthState() == null || gpu.getHealthState().isBlank()) {
                gpu.setHealthState("HEALTHY");
            }
            gpu.setLastSeenAt(now);
            discovered.add(gpuRepository.save(gpu));
        }

        reconcileNodeCounts(node);
        return discovered;
    }

    @Transactional
    public void reconcileNodeCounts(ComputeNode node) {
        List<GpuDevice> allOnNode = gpuRepository.findByNodeIdOrderByDeviceIndexAsc(node.getId());
        int totalCount = allOnNode.size();
        int availableCount = (int) allOnNode.stream()
                .filter(g -> g.isAllocatable() && node.isHealthy())
                .count();
        node.setGpuCount(totalCount);
        node.setAvailableGpus(availableCount);
        nodeRepository.save(node);
    }

    @Transactional(readOnly = true)
    public List<GpuDevice> listGpus(UUID nodeId) {
        if (nodeId != null) {
            return gpuRepository.findByNodeIdOrderByDeviceIndexAsc(nodeId);
        }
        return gpuRepository.findAll();
    }

    @Transactional
    public GpuDevice reserveGpu(UUID gpuId, UUID workloadId) {
        GpuDevice gpu = gpuRepository.findById(gpuId)
                .orElseThrow(() -> new NoSuchElementException("GPU not found: " + gpuId));
        if (workloadId != null && workloadId.equals(gpu.getReservedWorkloadId())
                && "RESERVED".equalsIgnoreCase(gpu.getAllocationState())) {
            return gpu;
        }
        if (!gpu.isAllocatable()) {
            throw new IllegalStateException("GPU is not allocatable: " + gpuId);
        }
        ComputeNode node = nodeRepository.findById(gpu.getNodeId()).orElse(null);
        if (node != null && !node.isHealthy()) {
            throw new IllegalStateException("Cannot reserve GPU on unhealthy node: " + node.getId());
        }
        gpu.setAllocationState("RESERVED");
        gpu.setReservedWorkloadId(workloadId);
        GpuDevice saved = gpuRepository.save(gpu);
        if (node != null) {
            reconcileNodeCounts(node);
        }
        return saved;
    }

    @Transactional
    public GpuDevice releaseGpu(UUID gpuId) {
        GpuDevice gpu = gpuRepository.findById(gpuId)
                .orElseThrow(() -> new NoSuchElementException("GPU not found: " + gpuId));
        if ("AVAILABLE".equalsIgnoreCase(gpu.getAllocationState()) && gpu.getReservedWorkloadId() == null) {
            return gpu;
        }
        gpu.setAllocationState("AVAILABLE");
        gpu.setReservedWorkloadId(null);
        GpuDevice saved = gpuRepository.save(gpu);
        nodeRepository.findById(gpu.getNodeId()).ifPresent(this::reconcileNodeCounts);
        return saved;
    }
}