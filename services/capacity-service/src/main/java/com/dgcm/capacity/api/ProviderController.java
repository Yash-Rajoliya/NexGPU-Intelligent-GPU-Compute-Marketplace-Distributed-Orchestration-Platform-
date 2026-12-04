package com.dgcm.capacity.api;

import com.dgcm.capacity.api.model.ProviderRequest;
import com.dgcm.capacity.domain.Provider;
import com.dgcm.capacity.service.ProviderService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/providers")
public class ProviderController {
    private final ProviderService providerService;

    public ProviderController(ProviderService providerService) {
        this.providerService = providerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Provider register(@Valid @RequestBody ProviderRequest request) {
        return providerService.register(request);
    }

    @GetMapping("/{providerId}")
    public Provider get(@PathVariable UUID providerId) {
        return providerService.get(providerId);
    }

    @PutMapping("/{providerId}")
    public Provider update(
            @PathVariable UUID providerId,
            @Valid @RequestBody ProviderRequest request) {
        return providerService.update(providerId, request);
    }

    @PostMapping("/{providerId}/heartbeat")
    public Provider heartbeat(@PathVariable UUID providerId) {
        return providerService.recordHeartbeat(providerId);
    }
}