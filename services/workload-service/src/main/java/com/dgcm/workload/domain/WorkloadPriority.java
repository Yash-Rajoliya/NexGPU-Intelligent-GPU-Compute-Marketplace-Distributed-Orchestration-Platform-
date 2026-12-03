package com.dgcm.workload.domain;

public enum WorkloadPriority {

    LOW(20),
    NORMAL(50),
    HIGH(75),
    CRITICAL(100);

    private final int weight;

    WorkloadPriority(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}