package com.dgcm.workload.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class WorkloadNotFoundException extends RuntimeException {

    public WorkloadNotFoundException(String message) {
        super(message);
    }

    public WorkloadNotFoundException(UUID workloadId) {
        super("Workload not found: " + workloadId);
    }
}