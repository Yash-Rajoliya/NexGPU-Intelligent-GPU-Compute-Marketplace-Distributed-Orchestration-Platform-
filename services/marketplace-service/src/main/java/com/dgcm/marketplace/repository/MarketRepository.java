package com.dgcm.marketplace.repository;

import com.dgcm.marketplace.domain.Market;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MarketRepository extends JpaRepository<Market, UUID> {

    Optional<Market> findByMarketKey(String marketKey);

    Optional<Market> findFirstByGpuModelIgnoreCaseAndRegionCodeIgnoreCase(String gpuModel, String regionCode);

    List<Market> findByGpuModelIgnoreCase(String gpuModel);

    List<Market> findByStatus(String status);
}