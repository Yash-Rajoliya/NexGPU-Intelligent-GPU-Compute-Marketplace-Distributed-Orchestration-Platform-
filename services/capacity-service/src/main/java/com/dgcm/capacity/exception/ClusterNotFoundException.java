package com.dgcm.capacity.exception;

import java.util.UUID;

public class ClusterNotFoundException extends RuntimeException {
    public ClusterNotFoundException(UUID id) {
        super("Cluster not found: " + id);
    }
}