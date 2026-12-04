package com.dgcm.capacity.aggregation;

import com.dgcm.capacity.domain.ProviderCluster;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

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

        List<ProviderCluster> activeClusters = clusters.stream()
                .filter(Objects::nonNull)
                .filter(c -> !"DECOMMISSIONED".equalsIgnoreCase(c.getStatus()))
                .toList();

        if (activeClusters.isEmpty()) {
            return new AggregatedCapacity(0, 0, 0, 0, 0, 0.0);
        }

        int totalNodes = activeClusters.stream().mapToInt(c -> Math.max(0, c.getTotalNodes())).sum();
        int healthyNodes = activeClusters.stream().mapToInt(c -> Math.max(0, c.getHealthyNodes())).sum();
        int totalGpus = activeClusters.stream().mapToInt(c -> Math.max(0, c.getTotalGpus())).sum();
        int availableGpus = activeClusters.stream().mapToInt(c -> Math.max(0, c.getAvailableGpus())).sum();
        int clampedAvailable = Math.min(totalGpus, availableGpus);

        double utilization = totalGpus > 0
                ? Math.round(((double) (totalGpus - clampedAvailable) / totalGpus) * 10000.0) / 100.0
                : 0.0;

        return new AggregatedCapacity(
                activeClusters.size(),
                totalNodes,
                healthyNodes,
                totalGpus,
                clampedAvailable,
                utilization
        );
    }
}