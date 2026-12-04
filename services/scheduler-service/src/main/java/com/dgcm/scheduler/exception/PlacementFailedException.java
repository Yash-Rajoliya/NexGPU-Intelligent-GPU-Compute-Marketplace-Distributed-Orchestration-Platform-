package com.dgcm.scheduler.exception;

public class PlacementFailedException extends RuntimeException {
    public PlacementFailedException(String message) {
        super(message);
    }

    public PlacementFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}