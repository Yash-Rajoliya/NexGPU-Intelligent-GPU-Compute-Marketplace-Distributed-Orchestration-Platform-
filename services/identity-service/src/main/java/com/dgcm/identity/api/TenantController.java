package com.dgcm.identity.api;

import java.util.UUID;

import com.dgcm.identity.api.model.TenantResponse;
import com.dgcm.identity.repository.TenantRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {

    private final TenantRepository tenantRepository;

    public TenantController(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<TenantResponse> currentTenant(
            Authentication authentication) {

        UUID tenantId =
            UUID.fromString(
                authentication.getDetails().toString());

        return tenantRepository.findById(tenantId)
            .map(TenantResponse::from)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{tenantId}")
    public ResponseEntity<TenantResponse> getTenant(
            @PathVariable UUID tenantId) {

        return tenantRepository.findById(tenantId)
            .map(TenantResponse::from)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}