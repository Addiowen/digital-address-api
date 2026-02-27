package com.digitaladdress.domain.address.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AddressResponse {

    private UUID id;
    private UUID tenantId;
    private String addressCode;

    private BigDecimal latitude;
    private BigDecimal longitude;

    private String country;
    private String county;
    private String subCounty;
    private String ward;
    private String estateArea;

    private String landmark;
    private String buildingName;
    private String floorNumber;
    private String houseNumber;
    private String streetName;
    private String description;
    private String gatePhotoUrl;
    private String plusCode;

    private String status;
    private boolean verified;
    private Integer verificationCount;
    private Integer failedDeliveryCount;
    private BigDecimal deliverySuccessRate;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    // Computed / convenience fields
    private String shareableLink;
    private String googleMapsUrl;
    private String qrCodeUrl;
    private Double distanceMeters;  // present in radius search results
}
