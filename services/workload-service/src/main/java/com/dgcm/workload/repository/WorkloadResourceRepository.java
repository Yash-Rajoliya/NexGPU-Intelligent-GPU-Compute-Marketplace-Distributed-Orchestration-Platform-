package com.dgcm.workload.repository;

import java.util.Optional;
import java.util.UUID;

import com.dgcm.workload.domain.WorkloadResource;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkloadResourceRepository
        extends JpaRepository<WorkloadResource, UUID> {

    Optional<WorkloadResource> findByWorkloadId(
        UUID workloadId
    );
}