package com.dgcm.identity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(
    name = "users",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_users_tenant_email",
            columnNames = {"tenant_id", "email"})
    },
    indexes = {
        @Index(
            name = "idx_users_tenant_id",
            columnList = "tenant_id"),
        @Index(
            name = "idx_users_external_subject",
            columnList = "external_subject")
    }
)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "external_subject", length = 255)
    private String externalSubject;

    @Column(nullable = false, length = 320)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "display_name", nullable = false, length = 255)
    private String displayName;

    @Column(nullable = false, length = 32)
    private String status = "ACTIVE";

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        if (this.email != null) {
            this.email = this.email.trim().toLowerCase(Locale.ROOT);
        }
        if (this.status == null || this.status.isBlank()) {
            this.status = "ACTIVE";
        } else {
            this.status = this.status.trim().toUpperCase(Locale.ROOT);
        }
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        if (this.email != null) {
            this.email = this.email.trim().toLowerCase(Locale.ROOT);
        }
        if (this.status != null && !this.status.isBlank()) {
            this.status = this.status.trim().toUpperCase(Locale.ROOT);
        }
        updatedAt = Instant.now();
    }

    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status);
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getExternalSubject() {
        return externalSubject;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getStatus() {
        return status;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public void setExternalSubject(String externalSubject) {
        this.externalSubject = externalSubject;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim().toLowerCase(Locale.ROOT) : null;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void setStatus(String status) {
        this.status = status != null ? status.trim().toUpperCase(Locale.ROOT) : "ACTIVE";
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles != null ? roles : new HashSet<>();
    }
}
```[cite: 13]

`services/identity-service/src/main/java/com/dgcm/identity/domain/Provider.java`

```java
package com.dgcm.identity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(
    name = "providers",
    indexes = {
        @Index(name = "idx_providers_tenant_id", columnList = "tenant_id"),
        @Index(name = "idx_providers_provider_key", columnList = "provider_key", unique = true),
        @Index(name = "idx_providers_region_status", columnList = "region_code, status")
    }
)
public class Provider {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "provider_key", nullable = false, unique = true, length = 128)
    private String providerKey;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 2048)
    private String endpoint;

    @Column(name = "region_code", length = 64)
    private String regionCode;

    @Column(nullable = false, length = 32)
    private String status = "REGISTERING";

    @Column(name = "trust_level", nullable = false, length = 32)
    private String trustLevel = "STANDARD";

    @Column(name = "credential_hash", length = 255)
    private String credentialHash;

    @Column(name = "last_heartbeat_at")
    private Instant lastHeartbeatAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        if (this.providerKey != null) {
            this.providerKey = this.providerKey.trim().toLowerCase(Locale.ROOT);
        }
        if (this.status == null || this.status.isBlank()) {
            this.status = "REGISTERING";
        } else {
            this.status = this.status.trim().toUpperCase(Locale.ROOT);
        }
        if (this.trustLevel == null || this.trustLevel.isBlank()) {
            this.trustLevel = "STANDARD";
        } else {
            this.trustLevel = this.trustLevel.trim().toUpperCase(Locale.ROOT);
        }
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        if (this.providerKey != null) {
            this.providerKey = this.providerKey.trim().toLowerCase(Locale.ROOT);
        }
        if (this.status != null && !this.status.isBlank()) {
            this.status = this.status.trim().toUpperCase(Locale.ROOT);
        }
        if (this.trustLevel != null && !this.trustLevel.isBlank()) {
            this.trustLevel = this.trustLevel.trim().toUpperCase(Locale.ROOT);
        }
        updatedAt = Instant.now();
    }

    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status) || "DEGRADED".equalsIgnoreCase(status);
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getProviderKey() {
        return providerKey;
    }

    public String getName() {
        return name;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public String getStatus() {
        return status;
    }

    public String getTrustLevel() {
        return trustLevel;
    }

    public String getCredentialHash() {
        return credentialHash;
    }

    public Instant getLastHeartbeatAt() {
        return lastHeartbeatAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public void setProviderKey(String providerKey) {
        this.providerKey = providerKey != null ? providerKey.trim().toLowerCase(Locale.ROOT) : null;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode != null ? regionCode.trim().toLowerCase(Locale.ROOT) : null;
    }

    public void setStatus(String status) {
        this.status = status != null ? status.trim().toUpperCase(Locale.ROOT) : "REGISTERING";
    }

    public void setTrustLevel(String trustLevel) {
        this.trustLevel = trustLevel != null ? trustLevel.trim().toUpperCase(Locale.ROOT) : "STANDARD";
    }

    public void setCredentialHash(String credentialHash) {
        this.credentialHash = credentialHash;
    }

    public void setLastHeartbeatAt(Instant lastHeartbeatAt) {
        this.lastHeartbeatAt = lastHeartbeatAt;
    }
}