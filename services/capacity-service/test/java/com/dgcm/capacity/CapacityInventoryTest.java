package com.dgcm.capacity;

import com.dgcm.capacity.aggregation.CapacityAggregator;
import com.dgcm.capacity.domain.ProviderCluster;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CapacityInventoryTest {

    @Test
    void aggregatesClusterCapacityAndUtilization() {
        CapacityAggregator aggregator = new CapacityAggregator();

        ProviderCluster c1 = new ProviderCluster();
        c1.setId(UUID.randomUUID());
        c1.setRegionCode("us-east-1");
        c1.setStatus("ACTIVE");
        c1.setTotalNodes(4);
        c1.setHealthyNodes(4);
        c1.setTotalGpus(32);
        c1.setAvailableGpus(8);

        ProviderCluster c2 = new ProviderCluster();
        c2.setId(UUID.randomUUID());
        c2.setRegionCode("us-east-1");
        c2.setStatus("ACTIVE");
        c2.setTotalNodes(2);
        c2.setHealthyNodes(1);
        c2.setTotalGpus(16);
        c2.setAvailableGpus(4);

        ProviderCluster decommissioned = new ProviderCluster();
        decommissioned.setId(UUID.randomUUID());
        decommissioned.setRegionCode("us-east-1");
        decommissioned.setStatus("DECOMMISSIONED");
        decommissioned.setTotalNodes(8);
        decommissioned.setHealthyNodes(0);
        decommissioned.setTotalGpus(64);
        decommissioned.setAvailableGpus(64);

        CapacityAggregator.AggregatedCapacity result = aggregator.aggregate(List.of(c1, c2, decommissioned));

        assertEquals(2, result.clusterCount());
        assertEquals(6, result.totalNodes());
        assertEquals(5, result.healthyNodes());
        assertEquals(48, result.totalGpus());
        assertEquals(12, result.availableGpus());
        assertEquals(75.0, result.utilizationPct());
    }

    @Test
    void clampsAvailableGpusToTotalGpusInAggregation() {
        CapacityAggregator aggregator = new CapacityAggregator();

        ProviderCluster cluster = new ProviderCluster();
        cluster.setId(UUID.randomUUID());
        cluster.setRegionCode("us-west-2");
        cluster.setStatus("ACTIVE");
        cluster.setTotalNodes(1);
        cluster.setHealthyNodes(1);
        cluster.setTotalGpus(8);
        cluster.setAvailableGpus(12); // Stale/corrupted count

        CapacityAggregator.AggregatedCapacity result = aggregator.aggregate(List.of(cluster));

        assertEquals(8, result.totalGpus());
        assertEquals(8, result.availableGpus());
        assertEquals(0.0, result.utilizationPct());
    }
}