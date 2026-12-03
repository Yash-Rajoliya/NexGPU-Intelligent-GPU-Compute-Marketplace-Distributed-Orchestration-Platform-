package com.dgcm.workload;

import static org.junit.jupiter.api.Assertions.*;

import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadStatus;
import com.dgcm.workload.exception.InvalidWorkloadStateException;
import com.dgcm.workload.service.WorkloadStateMachine;

import org.junit.jupiter.api.Test;

class WorkloadStateMachineTest {

    private final WorkloadStateMachine stateMachine =
        new WorkloadStateMachine();

    @Test
    void submittedCanTransitionToQueued() {
        Workload workload = new Workload();

        workload.setStatus(
            WorkloadStatus.SUBMITTED);

        stateMachine.transition(
            workload,
            WorkloadStatus.QUEUED);

        assertEquals(
            WorkloadStatus.QUEUED,
            workload.getStatus());
    }

    @Test
    void queuedCanTransitionToScheduling() {
        Workload workload = new Workload();

        workload.setStatus(
            WorkloadStatus.QUEUED);

        stateMachine.transition(
            workload,
            WorkloadStatus.SCHEDULING);

        assertEquals(
            WorkloadStatus.SCHEDULING,
            workload.getStatus());
    }

    @Test
    void runningCanComplete() {
        Workload workload = new Workload();

        workload.setStatus(
            WorkloadStatus.RUNNING);

        stateMachine.transition(
            workload,
            WorkloadStatus.COMPLETED);

        assertEquals(
            WorkloadStatus.COMPLETED,
            workload.getStatus());

        assertNotNull(
            workload.getCompletedAt());
    }

    @Test
    void completedCannotBeRestarted() {
        Workload workload = new Workload();

        workload.setStatus(
            WorkloadStatus.COMPLETED);

        assertThrows(
            InvalidWorkloadStateException.class,
            () -> stateMachine.transition(
                workload,
                WorkloadStatus.RUNNING));
    }

    @Test
    void runningCanBePreempted() {
        Workload workload = new Workload();

        workload.setStatus(
            WorkloadStatus.RUNNING);

        stateMachine.transition(
            workload,
            WorkloadStatus.PREEMPTING);

        assertEquals(
            WorkloadStatus.PREEMPTING,
            workload.getStatus());
    }
}