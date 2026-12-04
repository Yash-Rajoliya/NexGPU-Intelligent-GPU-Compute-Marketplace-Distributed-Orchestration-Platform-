package com.dgcm.capacity.aggregation;

import com.dgcm.capacity.domain.ProviderCluster;
import com.dgcm.capacity.repository.ClusterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RegionCapacityAggregator {

    private final ClusterRepository clusterRepository;
    private final CapacityAggregator capacityAggregator;

    public RegionCapacityAggregator(
            ClusterRepository clusterRepository,
            CapacityAggregator capacityAggregator
    ) {
        this.clusterRepository = clusterRepository;
        this.capacityAggregator = capacityAggregator;
    }

    @Transactional(readOnly = true)
    public Map<String, CapacityAggregator.AggregatedCapacity> aggregateByRegion() {
        List<ProviderCluster> all = clusterRepository.findAll();
        return all.stream()
                .filter(Objects::nonNull)
                .filter(c -> !"DECOMMISSIONED".equalsIgnoreCase(c.getStatus()))
                .collect(Collectors.groupingBy(
                        c -> (c.getRegionCode() != null && !c.getRegionCode().isBlank())
                                ? c.getRegionCode().trim().toLowerCase(Locale.ROOT)
                                : "unknown",
                        Collectors.collectingAndThen(Collectors.toList(), capacityAggregator::aggregate)
                ));
    }

    @Transactional(readOnly = true)
    public CapacityAggregator.AggregatedCapacity aggregateForRegion(String regionCode) {
        String normalizedRegion = (regionCode != null && !regionCode.isBlank())
                ? regionCode.trim().toLowerCase(Locale.ROOT)
                : "unknown";
        return capacityAggregator.aggregate(clusterRepository.findByRegionCodeIgnoreCase(normalizedRegion));
    }
}