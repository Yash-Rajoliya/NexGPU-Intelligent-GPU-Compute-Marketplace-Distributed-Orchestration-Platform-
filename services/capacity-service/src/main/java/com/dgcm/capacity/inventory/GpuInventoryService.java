package com.dgcm.capacity.inventory;

import com.dgcm.capacity.domain.ComputeNode;
import com.dgcm.capacity.domain.GpuDevice;
import com.dgcm.capacity.domain.GpuType;
import com.dgcm.capacity.repository.GpuRepository;
import com.dgcm.capacity.repository.NodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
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
        int existingCount = gpuRepository.findByNodeIdOrderByDeviceIndexAsc(nodeId).size();

        List<GpuDevice> created = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            GpuDevice gpu = new GpuDevice();
            gpu.setNodeId(node.getId());
            gpu.setClusterId(node.getClusterId());
            gpu.setProviderId(node.getProviderId());
            gpu.setDeviceIndex(existingCount + i);
            gpu.setGpuUuid("GPU-" + UUID.randomUUID());
            gpu.setGpuModel(resolvedType.getModelCode());
            gpu.setMemoryMb(effectiveMemory);
            gpu.setAllocationState("AVAILABLE");
            gpu.setHealthState("HEALTHY");
            created.add(gpuRepository.save(gpu));
        }

        int totalGpus = existingCount + count;
        long availableGpus = gpuRepository.findByNodeIdOrderByDeviceIndexAsc(nodeId).stream()
                .filter(GpuDevice::isAllocatable)
                .count();
        node.setGpuCount(totalGpus);
        node.setAvailableGpus((int) availableGpus);
        nodeRepository.save(node);

        return created;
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
        if (!gpu.isAllocatable()) {
            throw new IllegalStateException("GPU is not allocatable: " + gpuId);
        }
        gpu.setAllocationState("RESERVED");
        gpu.setReservedWorkloadId(workloadId);
        return gpuRepository.save(gpu);
    }

    @Transactional
    public GpuDevice releaseGpu(UUID gpuId) {
        GpuDevice gpu = gpuRepository.findById(gpuId)
                .orElseThrow(() -> new NoSuchElementException("GPU not found: " + gpuId));
        gpu.setAllocationState("AVAILABLE");
        gpu.setReservedWorkloadId(null);
        return gpuRepository.save(gpu);
    }
}