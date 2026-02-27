package com.digitaladdress.domain.address.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.locationtech.jts.geom.Point;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "addresses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "address_code", unique = true, nullable = false, length = 20)
    private String addressCode;

    @Column(name = "location", columnDefinition = "GEOMETRY(POINT, 4326)")
    private Point location;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "altitude_meters", precision = 8, scale = 2)
    private BigDecimal altitudeMeters;

    @Column(name = "country", length = 100)
    private String country = "Kenya";

    @Column(name = "county", nullable = false, length = 100)
    private String county;

    @Column(name = "sub_county", nullable = false, length = 100)
    private String subCounty;

    @Column(name = "ward", length = 100)
    private String ward;

    @Column(name = "estate_area", length = 150)
    private String estateArea;

    @Column(name = "landmark", length = 255)
    private String landmark;

    @Column(name = "building_name", length = 150)
    private String buildingName;

    @Column(name = "floor_number", length = 20)
    private String floorNumber;

    @Column(name = "house_number", length = 50)
    private String houseNumber;

    @Column(name = "street_name", length = 150)
    private String streetName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "gate_photo_url", length = 500)
    private String gatePhotoUrl;

    @Column(name = "plus_code", length = 20)
    private String plusCode;

    @Column(name = "status", length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AddressStatus status = AddressStatus.ACTIVE;

    @Column(name = "is_verified")
    @Builder.Default
    private boolean verified = false;

    @Column(name = "verification_count")
    @Builder.Default
    private Integer verificationCount = 0;

    @Column(name = "failed_delivery_count")
    @Builder.Default
    private Integer failedDeliveryCount = 0;

    @Column(name = "delivery_success_rate", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal deliverySuccessRate = BigDecimal.ZERO;

    @Column(name = "created_by_user_id")
    private UUID createdByUserId;

    @Column(name = "source", length = 50)
    @Builder.Default
    private String source = "API";

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

    public enum AddressStatus {
        ACTIVE, INACTIVE, FLAGGED
    }
}
