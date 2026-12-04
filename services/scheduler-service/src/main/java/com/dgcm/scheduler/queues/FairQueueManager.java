package com.dgcm.scheduler.queues;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class FairQueueManager {

    private final Map<UUID, AtomicInteger> activeGpuAllocationByTenant = new ConcurrentHashMap<>();
    private final Map<UUID, Double> tenantWeight = new ConcurrentHashMap<>();

    public void setTenantWeight(UUID tenantId, double weight) {
        if (tenantId != null && weight > 0.0) {
            tenantWeight.put(tenantId, weight);
        }
    }

    public double getTenantWeight(UUID tenantId) {
        return tenantWeight.getOrDefault(tenantId, 1.0);
    }

    public int getAllocatedGpus(UUID tenantId) {
        if (tenantId == null) {
            return 0;
        }
        AtomicInteger counter = activeGpuAllocationByTenant.get(tenantId);
        return counter != null ? Math.max(0, counter.get()) : 0;
    }

    public double getWeightedShareRatio(UUID tenantId) {
        double weight = getTenantWeight(tenantId);
        return getAllocatedGpus(tenantId) / weight;
    }

    public void recordAllocation(UUID tenantId, int gpus) {
        if (tenantId != null && gpus > 0) {
            activeGpuAllocationByTenant
                    .computeIfAbsent(tenantId, id -> new AtomicInteger(0))
                    .addAndGet(gpus);
        }
    }

    public void releaseAllocation(UUID tenantId, int gpus) {
        if (tenantId != null && gpus > 0) {
            activeGpuAllocationByTenant.computeIfPresent(tenantId, (id, counter) -> {
                int updated = Math.max(0, counter.get() - gpus);
                counter.set(updated);
                return counter;
            });
        }
    }
}