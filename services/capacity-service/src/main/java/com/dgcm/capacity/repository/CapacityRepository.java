package com.dgcm.capacity.repository;

import com.dgcm.capacity.domain.CapacitySnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CapacityRepository extends JpaRepository<CapacitySnapshot, UUID> {

    List<CapacitySnapshot> findByRegionCodeIgnoreCaseOrderByCapturedAtDesc(String regionCode);

    Optional<CapacitySnapshot> findTopByRegionCodeIgnoreCaseAndGpuModelIgnoreCaseOrderByCapturedAtDesc(
            String regionCode,
            String gpuModel
    );
}