package com.dgcm.scheduler.queues;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.PriorityBlockingQueue;

@Component
public class PriorityQueueManager {

    private static final Comparator<WorkloadQueue> ENTRY_ORDER = Comparator
            .comparingInt(WorkloadQueue::priorityScore).reversed()
            .thenComparing(WorkloadQueue::enqueuedAt, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(WorkloadQueue::workloadId, Comparator.nullsLast(Comparator.naturalOrder()));

    private final PriorityBlockingQueue<WorkloadQueue> queue = new PriorityBlockingQueue<>(64, ENTRY_ORDER);
    private final ConcurrentHashMap<UUID, WorkloadQueue> index = new ConcurrentHashMap<>();
    private final Object lock = new Object();

    public boolean enqueue(WorkloadQueue entry) {
        if (entry == null || entry.workloadId() == null) {
            return false;
        }
        synchronized (lock) {
            if (index.putIfAbsent(entry.workloadId(), entry) != null) {
                return false;
            }
            queue.offer(entry);
            return true;
        }
    }

    public Optional<WorkloadQueue> pollNext() {
        synchronized (lock) {
            while (true) {
                WorkloadQueue next = queue.poll();
                if (next == null) {
                    return Optional.empty();
                }
                if (index.remove(next.workloadId(), next)) {
                    return Optional.of(next);
                }
            }
        }
    }

    public boolean remove(UUID workloadId) {
        if (workloadId == null) {
            return false;
        }
        synchronized (lock) {
            WorkloadQueue existing = index.remove(workloadId);
            if (existing != null) {
                queue.remove(existing);
                return true;
            }
            return false;
        }
    }

    public int size() {
        synchronized (lock) {
            return index.size();
        }
    }

    public List<WorkloadQueue> snapshot() {
        synchronized (lock) {
            List<WorkloadQueue> list = new ArrayList<>(index.values());
            list.sort(ENTRY_ORDER);
            return list;
        }
    }
}