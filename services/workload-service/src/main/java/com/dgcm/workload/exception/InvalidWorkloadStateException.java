package com.dgcm.workload.exception;

public class InvalidWorkloadStateException
        extends RuntimeException {

    public InvalidWorkloadStateException(
            String message) {
        super(message);
    }
}