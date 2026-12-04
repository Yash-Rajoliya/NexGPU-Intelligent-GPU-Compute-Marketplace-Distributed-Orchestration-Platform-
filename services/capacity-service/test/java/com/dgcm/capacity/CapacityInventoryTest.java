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
        c1.setTotalNodes(4);
        c1.setHealthyNodes(4);
        c1.setTotalGpus(32);
        c1.setAvailableGpus(8);

        ProviderCluster c2 = new ProviderCluster();
        c2.setId(UUID.randomUUID());
        c2.setRegionCode("us-east-1");
        c2.setTotalNodes(2);
        c2.setHealthyNodes(1);
        c2.setTotalGpus(16);
        c2.setAvailableGpus(4);

        CapacityAggregator.AggregatedCapacity result = aggregator.aggregate(List.of(c1, c2));

        assertEquals(2, result.clusterCount());
        assertEquals(6, result.totalNodes());
        assertEquals(5, result.healthyNodes());
        assertEquals(48, result.totalGpus());
        assertEquals(12, result.availableGpus());
        assertEquals(75.0, result.utilizationPct());
    }
}