package com.digitaladdress.domain.delivery.repository;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class DeliveryStats {
    private Long       successCount;
    private Long       failureCount;
    private BigDecimal successRate;
}
