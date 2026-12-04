package com.dgcm.capacity.repository;

import com.dgcm.capacity.domain.ComputeNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NodeRepository extends JpaRepository<ComputeNode, UUID> {

    Optional<ComputeNode> findByClusterIdAndNodeNameIgnoreCase(UUID clusterId, String nodeName);

    List<ComputeNode> findByClusterId(UUID clusterId);

    List<ComputeNode> findByRegionCodeIgnoreCase(String regionCode);

    List<ComputeNode> findByHealthStatusNot(String healthStatus);
}