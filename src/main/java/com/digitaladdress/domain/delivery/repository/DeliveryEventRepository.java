package com.digitaladdress.domain.delivery.repository;

import com.digitaladdress.domain.delivery.entity.DeliveryEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DeliveryEventRepository extends JpaRepository<DeliveryEvent, UUID> {

    List<DeliveryEvent> findAllByAddressIdOrderByCreatedAtDesc(UUID addressId);

    @Query("""
        SELECT new com.digitaladdress.domain.delivery.repository.DeliveryStats(
            COUNT(CASE WHEN d.outcome = 'SUCCESS' THEN 1 END),
            COUNT(CASE WHEN d.outcome != 'SUCCESS' THEN 1 END),
            CAST(COUNT(CASE WHEN d.outcome = 'SUCCESS' THEN 1 END) * 100.0 / NULLIF(COUNT(d), 0) AS java.math.BigDecimal)
        )
        FROM DeliveryEvent d WHERE d.addressId = :addressId
        """)
    DeliveryStats calculateStats(@Param("addressId") UUID addressId);

    long countByAddressIdAndOutcome(UUID addressId, DeliveryEvent.DeliveryOutcome outcome);
}
