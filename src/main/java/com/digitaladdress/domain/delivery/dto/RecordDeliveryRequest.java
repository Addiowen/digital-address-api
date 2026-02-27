package com.digitaladdress.domain.delivery.dto;

import com.digitaladdress.domain.delivery.entity.DeliveryEvent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class RecordDeliveryRequest {

    @NotNull(message = "Outcome is required")
    private DeliveryEvent.DeliveryOutcome outcome;

    private String deliveryReference;
    private String failureReason;
    private String courierAgentId;
    private String notes;
    private OffsetDateTime deliveredAt;
}
