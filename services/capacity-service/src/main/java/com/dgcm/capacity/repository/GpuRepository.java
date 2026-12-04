package com.dgcm.capacity.repository;

import com.dgcm.capacity.domain.GpuDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GpuRepository extends JpaRepository<GpuDevice, UUID> {

    List<GpuDevice> findByNodeIdOrderByDeviceIndexAsc(UUID nodeId);

    Optional<GpuDevice> findByNodeIdAndDeviceIndex(UUID nodeId, int deviceIndex);

    List<GpuDevice> findByClusterId(UUID clusterId);

    List<GpuDevice> findByGpuModelIgnoreCase(String gpuModel);

    Optional<GpuDevice> findByGpuUuidIgnoreCase(String gpuUuid);
}