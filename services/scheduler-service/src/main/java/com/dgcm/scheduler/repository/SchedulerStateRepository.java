package com.dgcm.scheduler.repository;

import com.dgcm.scheduler.domain.SchedulerState;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SchedulerStateRepository extends JpaRepository<SchedulerState, UUID> {
    List<SchedulerState> findTop100ByStateAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(
        String state, Instant now);
}