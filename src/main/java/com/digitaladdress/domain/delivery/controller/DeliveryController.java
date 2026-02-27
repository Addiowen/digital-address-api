package com.digitaladdress.domain.delivery.controller;

import com.digitaladdress.common.response.ApiResponse;
import com.digitaladdress.domain.address.dto.AddressResponse;
import com.digitaladdress.domain.delivery.dto.RecordDeliveryRequest;
import com.digitaladdress.domain.delivery.service.DeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/addresses/{addressCode}/deliveries")
@RequiredArgsConstructor
@Tag(name = "Deliveries", description = "Delivery event recording and address verification")
@SecurityRequirement(name = "ApiKeyAuth")
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping
    @Operation(summary = "Record a delivery event",
               description = "Record a delivery attempt against an address. " +
                             "After 3 successful deliveries, the address is automatically verified.")
    public ResponseEntity<ApiResponse<AddressResponse>> recordDelivery(
            @PathVariable String addressCode,
            @Valid @RequestBody RecordDeliveryRequest request,
            @AuthenticationPrincipal UUID tenantId) {

        AddressResponse response = deliveryService.recordDelivery(
            addressCode.toUpperCase(), request, tenantId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
