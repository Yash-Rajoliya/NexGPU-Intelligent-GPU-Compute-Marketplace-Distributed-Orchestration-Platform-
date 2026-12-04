package com.dgcm.capacity.api.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Map;

public record ProviderRequest(
        @NotBlank @Size(max = 120) String providerKey,
        @NotBlank @Size(max = 200) String displayName,
        @NotBlank @Size(max = 120) String region,
        @NotBlank @Size(max = 300) String agentEndpoint,
        @NotNull Map<String, String> capabilities) {}