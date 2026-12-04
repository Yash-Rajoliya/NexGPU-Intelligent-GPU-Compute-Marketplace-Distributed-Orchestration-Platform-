package com.dgcm.checkpoint.exception;

public class CheckpointNotFoundException extends RuntimeException {

    public CheckpointNotFoundException(String message) {
        super(message);
    }
}