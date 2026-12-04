package com.dgcm.capacity.repository;

import com.dgcm.capacity.domain.Provider;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProviderRepository extends JpaRepository<Provider, UUID> {
    Optional<Provider> findByProviderKey(String providerKey);

    List<Provider> findAllByStatusAndRegion(
            Provider.Status status, String region);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Provider p where p.id = :id")
    Optional<Provider> findByIdForUpdate(@Param("id") UUID id);

    List<Provider> findAllByStatusAndLastHeartbeatAtBefore(
            Provider.Status status, Instant cutoff);
}