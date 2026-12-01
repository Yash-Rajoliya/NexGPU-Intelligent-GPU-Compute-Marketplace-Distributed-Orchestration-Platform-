package com.dgcm.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "dgcm.rate-limit")
public record RateLimitConfig(
        boolean enabled,
        int defaultCapacity,
        int defaultRefillTokens,
        Duration defaultRefillPeriod,
        int burstMultiplier,
        String keyPrefix
) {
    public RateLimitConfig {
        defaultCapacity = defaultCapacity > 0 ? defaultCapacity : 120;
        defaultRefillTokens = defaultRefillTokens > 0 ? defaultRefillTokens : 120;
        defaultRefillPeriod = defaultRefillPeriod != null ? defaultRefillPeriod : Duration.ofMinutes(1);
        burstMultiplier = burstMultiplier >= 1 ? burstMultiplier : 2;
        keyPrefix = (keyPrefix != null && !keyPrefix.isBlank()) ? keyPrefix : "dgcm:rl:";
    }
}