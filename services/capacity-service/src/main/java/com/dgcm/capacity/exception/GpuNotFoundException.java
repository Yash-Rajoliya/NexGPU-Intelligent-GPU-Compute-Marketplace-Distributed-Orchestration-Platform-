package com.dgcm.capacity.exception;

import java.util.UUID;

public class GpuNotFoundException extends RuntimeException {
    public GpuNotFoundException(UUID id) {
        super("GPU not found: " + id);
    }
}