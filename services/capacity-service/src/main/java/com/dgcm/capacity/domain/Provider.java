package com.dgcm.capacity.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "providers",
       indexes = @Index(name = "idx_provider_status_region",
               columnList = "status,region"))
public class Provider {
    public enum Status { PENDING, ACTIVE, DEGRADED, OFFLINE, SUSPENDED }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "provider_key", nullable = false, unique = true, length = 120)
    private String providerKey;

    @Column(name = "display_name", nullable = false, length = 200)
    private String displayName;

    @Column(nullable = false, length = 120)
    private String region;

    @Column(name = "agent_endpoint", length = 300)
    private String agentEndpoint;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "capabilities", nullable = false, columnDefinition = "jsonb")
    private Map<String, String> capabilities = Map.of();

    @Column(name = "last_heartbeat_at")
    private Instant lastHeartbeatAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Version
    @JsonIgnore
    private long version;

    protected Provider() {}

    public static Provider create(String providerKey, String displayName,
            String region, String agentEndpoint, Map<String, String> capabilities) {
        Provider provider = new Provider();
        provider.providerKey = providerKey;
        provider.displayName = displayName;
        provider.region = region;
        provider.agentEndpoint = agentEndpoint;
        provider.capabilities = capabilities == null ? Map.of() : Map.copyOf(capabilities);
        provider.status = Status.PENDING;
        return provider;
    }

    public void update(String displayName, String region, String agentEndpoint,
                       Map<String, String> capabilities) {
        this.displayName = displayName;
        this.region = region;
        this.agentEndpoint = agentEndpoint;
        this.capabilities = capabilities == null ? Map.of() : Map.copyOf(capabilities);
    }

    public void heartbeat() {
        lastHeartbeatAt = Instant.now();
        if (status == Status.PENDING || status == Status.OFFLINE) {
            status = Status.ACTIVE;
        }
    }

    public void markOffline() {
        status = Status.OFFLINE;
    }

    public UUID getId() { return id; }
    public String getProviderKey() { return providerKey; }
    public String getDisplayName() { return displayName; }
    public String getRegion() { return region; }
    public String getAgentEndpoint() { return agentEndpoint; }
    public Status getStatus() { return status; }
    public Map<String, String> getCapabilities() { return capabilities; }
    public Instant getLastHeartbeatAt() { return lastHeartbeatAt; }
    public Instant getCreatedAt() { return createdAt; }
}