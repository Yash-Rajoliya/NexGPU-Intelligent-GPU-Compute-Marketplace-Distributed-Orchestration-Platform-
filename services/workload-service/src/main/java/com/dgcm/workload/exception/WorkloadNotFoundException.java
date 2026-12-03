package com.dgcm.workload.exception;

import java.util.UUID;

public class WorkloadNotFoundException
        extends RuntimeException {

    public WorkloadNotFoundException(UUID workloadId) {
        super("Workload not found: " + workloadId);
    }
}