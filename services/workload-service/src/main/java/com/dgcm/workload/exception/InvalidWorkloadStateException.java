package com.dgcm.workload.exception;

import com.dgcm.workload.domain.WorkloadStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class InvalidWorkloadStateException extends RuntimeException {

    private final WorkloadStatus currentStatus;
    private final WorkloadStatus targetStatus;

    public InvalidWorkloadStateException(String message) {
        super(message);
        this.currentStatus = null;
        this.targetStatus = null;
    }

    public InvalidWorkloadStateException(WorkloadStatus currentStatus, WorkloadStatus targetStatus, String message) {
        super(message);
        this.currentStatus = currentStatus;
        this.targetStatus = targetStatus;
    }

    public WorkloadStatus getCurrentStatus() {
        return currentStatus;
    }

    public WorkloadStatus getTargetStatus() {
        return targetStatus;
    }
}