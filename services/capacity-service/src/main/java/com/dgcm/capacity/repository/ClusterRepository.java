package com.dgcm.capacity.repository;

import com.dgcm.capacity.domain.ProviderCluster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClusterRepository extends JpaRepository<ProviderCluster, UUID> {

    Optional<ProviderCluster> findByClusterKey(String clusterKey);

    List<ProviderCluster> findByProviderId(UUID providerId);

    List<ProviderCluster> findByRegionCodeIgnoreCase(String regionCode);
}