package com.digitaladdress.domain.tenant.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "tenants")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "business_name", nullable = false)
    private String businessName;

    @Column(name = "business_email", unique = true, nullable = false)
    private String businessEmail;

    @Column(name = "business_phone")
    private String businessPhone;

    @Column(name = "country_code", length = 2)
    @Builder.Default
    private String countryCode = "KE";

    @Column(name = "tier")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Tier tier = Tier.STARTER;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private TenantStatus status = TenantStatus.ACTIVE;

    @Column(name = "monthly_quota")
    @Builder.Default
    private Integer monthlyQuota = 1000;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

    public enum Tier {
        STARTER, GROWTH, ENTERPRISE
    }

    public enum TenantStatus {
        ACTIVE, SUSPENDED, PENDING
    }
}
