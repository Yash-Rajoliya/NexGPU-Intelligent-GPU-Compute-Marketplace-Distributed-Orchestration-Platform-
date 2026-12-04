package com.dgcm.scheduler.state;

import com.dgcm.scheduler.placement.PlacementDecision;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SchedulerState {

    private final Map<UUID, PlacementDecision> decisionsByWorkload = new ConcurrentHashMap<>();
    private final Map<UUID, SchedulingLease> leasesByWorkload = new ConcurrentHashMap<>();
    private final String instanceId = "scheduler-" + UUID.randomUUID().toString().substring(0, 8);

    public boolean tryAcquireLease(UUID workloadId, Duration ttl) {
        Instant now = Instant.now();
        SchedulingLease acquired = leasesByWorkload.compute(workloadId, (id, existing) -> {
            if (existing == null || existing.isExpiredAt(now)) {
                return SchedulingLease.acquire(workloadId, instanceId, ttl);
            }
            return existing;
        });
        return acquired != null && instanceId.equals(acquired.holderInstanceId());
    }

    public void releaseLease(UUID workloadId) {
        leasesByWorkload.remove(workloadId);
    }

    public void recordDecision(PlacementDecision decision) {
        if (decision != null && decision.workloadId() != null) {
            decisionsByWorkload.put(decision.workloadId(), decision);
        }
    }

    public Optional<PlacementDecision> getDecision(UUID workloadId) {
        return Optional.ofNullable(decisionsByWorkload.get(workloadId));
    }

    public Collection<PlacementDecision> allDecisions() {
        return decisionsByWorkload.values();
    }
}