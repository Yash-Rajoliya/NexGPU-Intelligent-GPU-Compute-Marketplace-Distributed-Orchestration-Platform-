package com.dgcm.capacity.inventory;

import com.dgcm.capacity.domain.ComputeNode;
import com.dgcm.capacity.domain.ProviderCluster;
import com.dgcm.capacity.repository.ClusterRepository;
import com.dgcm.capacity.repository.NodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Service
public class NodeInventoryService {

    private final NodeRepository nodeRepository;
    private final ClusterRepository clusterRepository;

    public NodeInventoryService(NodeRepository nodeRepository, ClusterRepository clusterRepository) {
        this.nodeRepository = nodeRepository;
        this.clusterRepository = clusterRepository;
    }

    @Transactional
    public ComputeNode registerNode(
            UUID clusterId,
            String nodeName,
            String regionCode,
            String gpuModel,
            int gpuCount,
            int cpuCores,
            long memoryMb
    ) {
        Objects.requireNonNull(clusterId, "clusterId is required");
        ProviderCluster cluster = clusterRepository.findById(clusterId)
                .orElseThrow(() -> new NoSuchElementException("Cluster not found: " + clusterId));

        ComputeNode node = new ComputeNode();
        node.setClusterId(cluster.getId());
        node.setProviderId(cluster.getProviderId());
        node.setNodeName(nodeName != null && !nodeName.isBlank() ? nodeName.trim() : "node-" + UUID.randomUUID().toString().substring(0, 8));
        node.setRegionCode(regionCode != null && !regionCode.isBlank()
                ? regionCode.trim().toLowerCase(Locale.ROOT)
                : cluster.getRegionCode());
        node.setGpuModel(gpuModel != null && !gpuModel.isBlank() ? gpuModel.trim() : cluster.getGpuModel());
        node.setGpuCount(Math.max(0, gpuCount));
        node.setAvailableGpus(Math.max(0, gpuCount));
        node.setCpuCores(Math.max(1, cpuCores));
        node.setMemoryMb(Math.max(512L, memoryMb));
        node.setHealthStatus("HEALTHY");
        node.setHealthScore(100.0);
        node.setAllocatable(true);
        node.setLastHeartbeatAt(Instant.now());

        return nodeRepository.save(node);
    }

    @Transactional(readOnly = true)
    public List<ComputeNode> listNodes(UUID clusterId) {
        if (clusterId != null) {
            return nodeRepository.findByClusterId(clusterId);
        }
        return nodeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ComputeNode getNode(UUID nodeId) {
        return nodeRepository.findById(nodeId)
                .orElseThrow(() -> new NoSuchElementException("Node not found: " + nodeId));
    }
}