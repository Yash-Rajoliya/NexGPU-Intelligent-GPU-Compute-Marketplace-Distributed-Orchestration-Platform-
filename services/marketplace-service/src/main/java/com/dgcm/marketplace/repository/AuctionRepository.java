package com.dgcm.marketplace.repository;

import com.dgcm.marketplace.domain.Auction;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuctionRepository extends JpaRepository<Auction, UUID> {
    List<Auction> findAllByGpuModelAndRegionAndStatus(
            String gpuModel, String region, Auction.Status status);

    List<Auction> findAllByStatusAndEndsAtBefore(
            Auction.Status status, Instant cutoff);

    List<Auction> findAllByProviderIdAndStatus(
            UUID providerId, Auction.Status status);
}