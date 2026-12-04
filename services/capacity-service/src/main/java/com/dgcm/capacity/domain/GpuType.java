package com.dgcm.capacity.domain;

import java.util.Locale;

public enum GpuType {
    NVIDIA_H100_SXM5("H100-SXM5", 81920L, "Hopper"),
    NVIDIA_H100_PCIE("H100-PCIE", 81920L, "Hopper"),
    NVIDIA_A100_80GB("A100-80GB", 81920L, "Ampere"),
    NVIDIA_A100_40GB("A100-40GB", 40960L, "Ampere"),
    NVIDIA_L40S("L40S", 49152L, "Ada"),
    NVIDIA_RTX_4090("RTX-4090", 24576L, "Ada"),
    GENERIC_GPU("GENERIC-GPU", 24576L, "Unknown");

    private final String modelCode;
    private final long defaultMemoryMb;
    private final String architecture;

    GpuType(String modelCode, long defaultMemoryMb, String architecture) {
        this.modelCode = modelCode;
        this.defaultMemoryMb = defaultMemoryMb;
        this.architecture = architecture;
    }

    public String getModelCode() {
        return modelCode;
    }

    public long getDefaultMemoryMb() {
        return defaultMemoryMb;
    }

    public String getArchitecture() {
        return architecture;
    }

    public static GpuType fromModel(String rawModel) {
        if (rawModel == null || rawModel.isBlank()) {
            return GENERIC_GPU;
        }
        String normalized = rawModel.trim().toUpperCase(Locale.ROOT).replace('_', '-');
        for (GpuType type : values()) {
            if (type.modelCode.equalsIgnoreCase(normalized) || type.name().equalsIgnoreCase(rawModel.trim())) {
                return type;
            }
        }
        return GENERIC_GPU;
    }
}