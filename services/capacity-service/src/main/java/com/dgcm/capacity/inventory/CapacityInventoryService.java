package com.dgcm.capacity.inventory;

import com.dgcm.capacity.domain.CapacitySnapshot;
import com.dgcm.capacity.domain.ComputeNode;
import com.dgcm.capacity.domain.GpuDevice;
import com.dgcm.capacity.domain.ProviderCluster;
import com.dgcm.capacity.events.CapacityEventPublisher;
import com.dgcm.capacity.repository.CapacityRepository;
import com.dgcm.capacity.repository.ClusterRepository;
import com.dgcm.capacity.repository.GpuRepository;
import com.dgcm.capacity.repository.NodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class CapacityInventoryService {

    private final ClusterRepository clusterRepository;
    private final NodeRepository nodeRepository;
    private final GpuRepository gpuRepository;
    private final CapacityRepository capacityRepository;
    private final CapacityEventPublisher eventPublisher;

    public CapacityInventoryService(
            ClusterRepository clusterRepository,
            NodeRepository nodeRepository,
            GpuRepository gpuRepository,
            CapacityRepository capacityRepository,
            CapacityEventPublisher eventPublisher
    ) {
        this.clusterRepository = clusterRepository;
        this.nodeRepository = nodeRepository;
        this.gpuRepository = gpuRepository;
        this.capacityRepository = capacityRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public CapacitySnapshot captureSnapshot(String regionCode, String gpuModel) {
        String normalizedRegion = (regionCode != null && !regionCode.isBlank())
                ? regionCode.trim().toLowerCase(Locale.ROOT)
                : "us-east-1";
        String normalizedModel = (gpuModel != null && !gpuModel.isBlank())
                ? gpuModel.trim()
                : "H100-SXM5";

        List<ProviderCluster> matchingClusters = clusterRepository.findByRegionCodeIgnoreCase(normalizedRegion).stream()
                .filter(c -> normalizedModel.equalsIgnoreCase(c.getGpuModel()))
                .toList();

        int totalGpus = 0;
        int availableGpus = 0;
        int reservedGpus = 0;
        int unhealthyGpus = 0;

        for (ProviderCluster cluster : matchingClusters) {
            List<ComputeNode> nodes = nodeRepository.findByClusterId(cluster.getId());
            int clusterTotal = 0;
            int clusterAvailable = 0;
            int healthyNodeCount = 0;

            for (ComputeNode node : nodes) {
                List<GpuDevice> gpus = gpuRepository.findByNodeIdOrderByDeviceIndexAsc(node.getId());
                int nodeAvail = 0;
                for (GpuDevice gpu : gpus) {
                    clusterTotal++;
                    if (!"HEALTHY".equalsIgnoreCase(gpu.getHealthState()) || "FAULTY".equalsIgnoreCase(gpu.getHealthState())) {
                        unhealthyGpus++;
                    } else if ("RESERVED".equalsIgnoreCase(gpu.getAllocationState())) {
                        reservedGpus++;
                    } else if (gpu.isAllocatable() && node.isHealthy()) {
                        nodeAvail++;
                        clusterAvailable++;
                    }
                }
                node.setAvailableGpus(nodeAvail);
                if (node.isHealthy()) {
                    healthyNodeCount++;
                }
                nodeRepository.save(node);
            }

            cluster.setTotalNodes(nodes.size());
            cluster.setHealthyNodes(healthyNodeCount);
            cluster.setTotalGpus(clusterTotal);
            cluster.setAvailableGpus(clusterAvailable);
            clusterRepository.save(cluster);

            totalGpus += clusterTotal;
            availableGpus += clusterAvailable;
        }

        double utilizationPct = totalGpus > 0
                ? Math.round(((double) (totalGpus - availableGpus) / totalGpus) * 10000.0) / 100.0
                : 0.0;

        CapacitySnapshot snapshot = new CapacitySnapshot();
        snapshot.setRegionCode(normalizedRegion);
        snapshot.setGpuModel(normalizedModel);
        snapshot.setTotalGpus(totalGpus);
        snapshot.setAvailableGpus(availableGpus);
        snapshot.setReservedGpus(reservedGpus);
        snapshot.setUnhealthyGpus(unhealthyGpus);
        snapshot.setUtilizationPct(utilizationPct);
        snapshot.setCapturedAt(Instant.now());

        CapacitySnapshot saved = capacityRepository.save(snapshot);
        if (eventPublisher != null) {
            eventPublisher.publishCapacityUpdated(normalizedRegion, normalizedModel, totalGpus, availableGpus);
        }
        return saved;
    }
}