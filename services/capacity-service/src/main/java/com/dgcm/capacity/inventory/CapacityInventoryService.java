package com.dgcm.capacity.inventory;

import com.dgcm.capacity.aggregation.CapacityAggregator;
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
    private final CapacityAggregator capacityAggregator;
    private final CapacityEventPublisher eventPublisher;

    public CapacityInventoryService(
            ClusterRepository clusterRepository,
            NodeRepository nodeRepository,
            GpuRepository gpuRepository,
            CapacityRepository capacityRepository,
            CapacityAggregator capacityAggregator,
            CapacityEventPublisher eventPublisher
    ) {
        this.clusterRepository = clusterRepository;
        this.nodeRepository = nodeRepository;
        this.gpuRepository = gpuRepository;
        this.capacityRepository = capacityRepository;
        this.capacityAggregator = capacityAggregator;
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
                boolean nodeCanServe = node.isHealthy();

                for (GpuDevice gpu : gpus) {
                    clusterTotal++;
                    if (!gpu.isHealthy()) {
                        unhealthyGpus++;
                        continue;
                    }
                    if ("RESERVED".equalsIgnoreCase(gpu.getAllocationState())) {
                        reservedGpus++;
                        continue;
                    }
                    if (!nodeCanServe) {
                        unhealthyGpus++;
                        continue;
                    }
                    if (gpu.isAllocatable()) {
                        nodeAvail++;
                        clusterAvailable++;
                    }
                }

                node.setGpuCount(gpus.size());
                node.setAvailableGpus(nodeCanServe ? nodeAvail : 0);
                if (nodeCanServe) {
                    healthyNodeCount++;
                }
                nodeRepository.save(node);
            }

            cluster.setTotalNodes(nodes.size());
            cluster.setHealthyNodes(healthyNodeCount);
            cluster.setTotalGpus(clusterTotal);
            cluster.setAvailableGpus(clusterAvailable);
            clusterRepository.save(cluster);
        }

        CapacityAggregator.AggregatedCapacity aggregated = capacityAggregator.aggregate(matchingClusters);

        CapacitySnapshot snapshot = new CapacitySnapshot();
        snapshot.setRegionCode(normalizedRegion);
        snapshot.setGpuModel(normalizedModel);
        snapshot.setTotalGpus(aggregated.totalGpus());
        snapshot.setAvailableGpus(aggregated.availableGpus());
        snapshot.setReservedGpus(reservedGpus);
        snapshot.setUnhealthyGpus(unhealthyGpus);
        snapshot.setUtilizationPct(aggregated.utilizationPct());
        snapshot.setCapturedAt(Instant.now());

        CapacitySnapshot saved = capacityRepository.save(snapshot);
        if (eventPublisher != null) {
            eventPublisher.publishCapacityUpdated(
                    normalizedRegion,
                    normalizedModel,
                    saved.getTotalGpus(),
                    saved.getAvailableGpus()
            );
        }
        return saved;
    }
}