package com.dgcm.marketplace.repository;

import com.dgcm.marketplace.domain.Settlement;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettlementRepository extends JpaRepository<Settlement, UUID> {
    Optional<Settlement> findByMatchId(UUID matchId);

    List<Settlement> findAllByTenantIdAndStatus(
            UUID tenantId, Settlement.Status status);
}