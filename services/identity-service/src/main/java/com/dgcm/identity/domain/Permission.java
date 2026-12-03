package com.dgcm.identity.domain;

import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(
    name = "permissions",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_permissions_name",
        columnNames = "name"
    )
)
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(length = 255)
    private String description;

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}