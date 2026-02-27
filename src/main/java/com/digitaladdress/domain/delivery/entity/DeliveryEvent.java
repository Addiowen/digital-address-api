package com.digitaladdress.domain.delivery.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Point;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "delivery_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "address_id", nullable = false)
    private UUID addressId;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "delivery_reference", length = 100)
    private String deliveryReference;

    @Column(name = "outcome", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private DeliveryOutcome outcome;

    @Column(name = "failure_reason", length = 255)
    private String failureReason;

    @Column(name = "delivery_location", columnDefinition = "GEOMETRY(POINT, 4326)")
    private Point deliveryLocation;

    @Column(name = "accuracy_meters", precision = 8, scale = 2)
    private BigDecimal accuracyMeters;

    @Column(name = "courier_agent_id", length = 100)
    private String courierAgentId;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "delivered_at")
    private OffsetDateTime deliveredAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    public enum DeliveryOutcome {
        SUCCESS, FAILED, PARTIAL, RETURNED
    }
}
