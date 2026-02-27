package com.digitaladdress.domain.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "api_credentials")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiCredential {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "api_key", unique = true, nullable = false, length = 64)
    private String apiKey;

    @Column(name = "api_key_prefix", nullable = false, length = 12)
    private String apiKeyPrefix;

    @Column(name = "api_secret_hash", nullable = false)
    private String apiSecretHash;

    @Column(name = "environment", length = 10)
    @Builder.Default
    private String environment = "LIVE";

    @Column(name = "is_active")
    @Builder.Default
    private boolean active = true;

    @Column(name = "last_used_at")
    private OffsetDateTime lastUsedAt;

    @Column(name = "expires_at")
    private OffsetDateTime expiresAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;
}
