package com.dgcm.capacity.service;

import com.dgcm.capacity.api.model.ProviderRequest;
import com.dgcm.capacity.domain.Provider;
import com.dgcm.capacity.exception.ProviderNotFoundException;
import com.dgcm.capacity.repository.ProviderRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProviderService {
    private final ProviderRepository providers;
    private final CapacityEventPublisher events;

    public ProviderService(
            ProviderRepository providers,
            CapacityEventPublisher events) {
        this.providers = providers;
        this.events = events;
    }

    @Transactional
    public Provider register(ProviderRequest request) {
        if (providers.findByProviderKey(request.providerKey()).isPresent()) {
            throw new IllegalArgumentException("Provider key already exists");
        }

        Provider provider = providers.save(Provider.create(
                request.providerKey().trim(),
                request.displayName().trim(),
                request.region().trim(),
                request.agentEndpoint(),
                request.capabilities()));

        events.publish("provider.registered", provider.getId(),
                java.util.Map.of(
                        "providerId", provider.getId().toString(),
                        "region", provider.getRegion(),
                        "status", provider.getStatus().name()));
        return provider;
    }

    @Transactional(readOnly = true)
    public Provider get(UUID id) {
        return providers.findById(id)
                .orElseThrow(() -> new ProviderNotFoundException(id));
    }

    @Transactional
    public Provider update(UUID id, ProviderRequest request) {
        Provider provider = providers.findByIdForUpdate(id)
                .orElseThrow(() -> new ProviderNotFoundException(id));

        if (!provider.getProviderKey().equals(request.providerKey())
                && providers.findByProviderKey(request.providerKey()).isPresent()) {
            throw new IllegalArgumentException("Provider key already exists");
        }

        provider.update(request.displayName().trim(),
                request.region().trim(), request.agentEndpoint(),
                request.capabilities());

        events.publish("provider.updated", id,
                java.util.Map.of("providerId", id.toString()));
        return provider;
    }

    @Transactional
    public Provider recordHeartbeat(UUID id) {
        Provider provider = providers.findByIdForUpdate(id)
                .orElseThrow(() -> new ProviderNotFoundException(id));
        provider.heartbeat();
        return provider;
    }

    @Transactional
    public int markStaleProvidersOffline(Instant heartbeatDeadline) {
        var stale = providers.findAllByStatusAndLastHeartbeatAtBefore(
                Provider.Status.ACTIVE, heartbeatDeadline);
        stale.forEach(provider -> {
            provider.markOffline();
            events.publish("provider.offline", provider.getId(),
                    java.util.Map.of("providerId", provider.getId().toString()));
        });
        return stale.size();
    }
}