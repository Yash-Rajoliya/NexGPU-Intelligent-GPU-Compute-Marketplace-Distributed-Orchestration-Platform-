package com.dgcm.marketplace.api.model;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record BidRequest(
        @NotNull UUID workloadId,
        UUID auctionId,
        @NotBlank String gpuModel,
        @NotBlank String region,
        @Min(1) int gpuCount,
        @NotNull @DecimalMin("0.000001")
        BigDecimal maxPricePerGpuHour,
        @NotNull Instant expiresAt,
        Map<String, String> constraints) {}