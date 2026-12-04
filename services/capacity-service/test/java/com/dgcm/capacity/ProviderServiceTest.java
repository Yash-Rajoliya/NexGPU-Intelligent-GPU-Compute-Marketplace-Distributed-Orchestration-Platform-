package com.dgcm.capacity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.dgcm.capacity.api.model.ProviderRequest;
import com.dgcm.capacity.domain.Provider;
import com.dgcm.capacity.repository.ProviderRepository;
import com.dgcm.capacity.service.CapacityEventPublisher;
import com.dgcm.capacity.service.ProviderService;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProviderServiceTest {
    private ProviderRepository repository;
    private CapacityEventPublisher events;
    private ProviderService service;

    @BeforeEach
    void setUp() {
        repository = mock(ProviderRepository.class);
        events = mock(CapacityEventPublisher.class);
        service = new ProviderService(repository, events);
    }

    @Test
    void registerPersistsProviderAndPublishesEvent() {
        ProviderRequest request = new ProviderRequest(
                "provider-a", "Provider A", "ap-south-1",
                "https://agent.example.invalid", Map.of("gpu", "H100"));

        when(repository.findByProviderKey("provider-a"))
                .thenReturn(Optional.empty());
        when(repository.save(any(Provider.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Provider result = service.register(request);

        assertEquals("provider-a", result.getProviderKey());
        assertEquals(Provider.Status.PENDING, result.getStatus());
        verify(repository).save(any(Provider.class));
        verify(events).publish(eq("provider.registered"), any(), anyMap());
    }

    @Test
    void registerRejectsDuplicateProviderKey() {
        ProviderRequest request = new ProviderRequest(
                "provider-a", "Provider A", "ap-south-1",
                "https://agent.example.invalid", Map.of());

        when(repository.findByProviderKey("provider-a"))
                .thenReturn(Optional.of(Provider.create(
                        "provider-a", "Existing", "ap-south-1", null, Map.of())));

        assertThrows(IllegalArgumentException.class,
                () -> service.register(request));
        verify(repository, never()).save(any());
    }

    @Test
    void getThrowsWhenProviderDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.get(id));
    }
}