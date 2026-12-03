package com.dgcm.identity;

import com.dgcm.identity.application.ProviderIdentityService;
import com.dgcm.identity.domain.Provider;
import com.dgcm.identity.exception.AuthenticationException;
import com.dgcm.identity.repository.ProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderIdentityServiceTest {

    @Mock
    private ProviderRepository providerRepository;

    private ProviderIdentityService providerIdentityService;

    @BeforeEach
    void setUp() {
        providerIdentityService = new ProviderIdentityService(providerRepository);
    }

    @Test
    void registerOrUpdateRejectsProviderKeyConflictAcrossTenants() {
        UUID ownerTenant = UUID.randomUUID();
        UUID otherTenant = UUID.randomUUID();

        Provider existing = new Provider();
        existing.setId(UUID.randomUUID());
        existing.setTenantId(ownerTenant);
        existing.setProviderKey("aether-use1");
        existing.setName("Aether US East");
        existing.setStatus("ACTIVE");

        when(providerRepository.findByProviderKey("aether-use1"))
                .thenReturn(Optional.of(existing));

        assertThrows(
                AuthenticationException.class,
                () -> providerIdentityService.registerOrUpdateProvider(
                        otherTenant,
                        "AETHER-USE1",
                        "Conflict Provider",
                        "https://example.local",
                        "us-east-1",
                        "STANDARD"
                )
        );
    }

    @Test
    void issueAndVerifyProviderCredentialSucceedsForAuthorizedTenant() {
        UUID tenantId = UUID.randomUUID();
        UUID providerId = UUID.randomUUID();

        Provider provider = new Provider();
        provider.setId(providerId);
        provider.setTenantId(tenantId);
        provider.setProviderKey("aether-use1");
        provider.setName("Aether US East");
        provider.setStatus("ACTIVE");

        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(providerRepository.findByProviderKey("aether-use1")).thenReturn(Optional.of(provider));
        when(providerRepository.save(any(Provider.class))).thenAnswer(inv -> inv.getArgument(0));

        String secret = providerIdentityService.issueProviderCredential(providerId, tenantId, false);
        assertNotNull(secret);
        assertTrue(secret.startsWith("dgcm_prv_"));

        Provider verified = providerIdentityService.verifyProviderCredential("aether-use1", secret);
        assertEquals(providerId, verified.getId());
    }

    @Test
    void authorizeProviderAccessBlocksCrossTenantNonAdmin() {
        UUID ownerTenant = UUID.randomUUID();
        UUID intruderTenant = UUID.randomUUID();
        UUID providerId = UUID.randomUUID();

        Provider provider = new Provider();
        provider.setId(providerId);
        provider.setTenantId(ownerTenant);
        provider.setProviderKey("pacific-usw2");
        provider.setName("Pacific West");
        provider.setStatus("ACTIVE");

        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));

        assertThrows(
                AuthenticationException.class,
                () -> providerIdentityService.authorizeProviderAccess(providerId, intruderTenant, false)
        );
        assertDoesNotThrow(
                () -> providerIdentityService.authorizeProviderAccess(providerId, intruderTenant, true)
        );
    }
}