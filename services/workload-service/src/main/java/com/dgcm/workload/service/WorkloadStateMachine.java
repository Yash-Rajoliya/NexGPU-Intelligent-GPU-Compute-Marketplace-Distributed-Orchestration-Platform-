package com.dgcm.workload.service;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadStatus;
import com.dgcm.workload.exception.InvalidWorkloadStateException;

import org.springframework.stereotype.Component;

@Component
public class WorkloadStateMachine {

    private static final Map<
        WorkloadStatus,
        Set<WorkloadStatus>
    > TRANSITIONS = Map.of(

        WorkloadStatus.SUBMITTED,
        EnumSet.of(
            WorkloadStatus.QUEUED,
            WorkloadStatus.CANCELLED,
            WorkloadStatus.FAILED),

        WorkloadStatus.QUEUED,
        EnumSet.of(
            WorkloadStatus.SCHEDULING,
            WorkloadStatus.CANCELLED,
            WorkloadStatus.FAILED),

        WorkloadStatus.SCHEDULING,
        EnumSet.of(
            WorkloadStatus.PLACED,
            WorkloadStatus.QUEUED,
            WorkloadStatus.CANCELLED,
            WorkloadStatus.FAILED),

        WorkloadStatus.PLACED,
        EnumSet.of(
            WorkloadStatus.STARTING,
            WorkloadStatus.CANCELLED,
            WorkloadStatus.FAILED),

        WorkloadStatus.STARTING,
        EnumSet.of(
            WorkloadStatus.RUNNING,
            WorkloadStatus.FAILED,
            WorkloadStatus.CANCELLED),

        WorkloadStatus.RUNNING,
        EnumSet.of(
            WorkloadStatus.COMPLETED,
            WorkloadStatus.FAILED,
            WorkloadStatus.CANCELLED,
            WorkloadStatus.PREEMPTING,
            WorkloadStatus.CHECKPOINTING),

        WorkloadStatus.PREEMPTING,
        EnumSet.of(
            WorkloadStatus.PREEMPTED,
            WorkloadStatus.FAILED),

        WorkloadStatus.PREEMPTED,
        EnumSet.of(
            WorkloadStatus.RESUMING,
            WorkloadStatus.CANCELLED,
            WorkloadStatus.FAILED),

        WorkloadStatus.CHECKPOINTING,
        EnumSet.of(
            WorkloadStatus.RUNNING,
            WorkloadStatus.PREEMPTED,
            WorkloadStatus.MIGRATING,
            WorkloadStatus.FAILED),

        WorkloadStatus.MIGRATING,
        EnumSet.of(
            WorkloadStatus.RESUMING,
            WorkloadStatus.FAILED),

        WorkloadStatus.RESUMING,
        EnumSet.of(
            WorkloadStatus.RUNNING,
            WorkloadStatus.FAILED),

        WorkloadStatus.COMPLETED,
        EnumSet.noneOf(WorkloadStatus.class),

        WorkloadStatus.FAILED,
        EnumSet.noneOf(WorkloadStatus.class),

        WorkloadStatus.CANCELLED,
        EnumSet.noneOf(WorkloadStatus.class)
    );

    public void transition(
            Workload workload,
            WorkloadStatus target) {

        WorkloadStatus current =
            workload.getStatus();

        if (current == target) {
            return;
        }

        Set<WorkloadStatus> allowed =
            TRANSITIONS.getOrDefault(
                current,
                Set.of());

        if (!allowed.contains(target)) {
            throw new InvalidWorkloadStateException(
                "Invalid workload transition: " +
                current + " -> " + target);
        }

        workload.setStatus(target);

        switch (target) {
            case RUNNING ->
                workload.setStartedAt(
                    java.time.Instant.now());

            case COMPLETED,
                 FAILED,
                 CANCELLED ->
                workload.setCompletedAt(
                    java.time.Instant.now());

            default -> {
                // No additional timestamp mutation.
            }
        }
    }
}