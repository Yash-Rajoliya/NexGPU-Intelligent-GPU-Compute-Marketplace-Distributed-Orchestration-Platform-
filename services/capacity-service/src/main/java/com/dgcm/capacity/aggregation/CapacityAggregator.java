package com.dgcm.capacity.aggregation;

import com.dgcm.capacity.domain.ProviderCluster;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CapacityAggregator {

    public record AggregatedCapacity(
            int clusterCount,
            int totalNodes,
            int healthyNodes,
            int totalGpus,
            int availableGpus,
            double utilizationPct
    ) {}

    public AggregatedCapacity aggregate(List<ProviderCluster> clusters) {
        if (clusters == null || clusters.isEmpty()) {
            return new AggregatedCapacity(0, 0, 0, 0, 0, 0.0);
        }
        int totalNodes = clusters.stream().mapToInt(ProviderCluster::getTotalNodes).sum();
        int healthyNodes = clusters.stream().mapToInt(ProviderCluster::getHealthyNodes).sum();
        int totalGpus = clusters.stream().mapToInt(ProviderCluster::getTotalGpus).sum();
        int availableGpus = clusters.stream().mapToInt(ProviderCluster::getAvailableGpus).sum();
        double utilization = totalGpus > 0
                ? Math.round(((double) (totalGpus - availableGpus) / totalGpus) * 10000.0) / 100.0
                : 0.0;
        return new AggregatedCapacity(clusters.size(), totalNodes, healthyNodes, totalGpus, availableGpus, utilization);
    }
}