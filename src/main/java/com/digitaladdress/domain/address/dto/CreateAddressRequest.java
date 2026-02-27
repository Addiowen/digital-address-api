package com.digitaladdress.domain.address.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateAddressRequest {

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
    @DecimalMax(value = "90.0",  message = "Latitude must be <= 90")
    private BigDecimal latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
    @DecimalMax(value = "180.0",  message = "Longitude must be <= 180")
    private BigDecimal longitude;

    @NotBlank(message = "County is required")
    @Size(max = 100)
    private String county;

    @NotBlank(message = "Sub-county is required")
    @Size(max = 100)
    private String subCounty;

    @Size(max = 100)
    private String ward;

    @Size(max = 150)
    private String estateArea;

    @Size(max = 255)
    private String landmark;

    @Size(max = 150)
    private String buildingName;

    @Size(max = 20)
    private String floorNumber;

    @Size(max = 50)
    private String houseNumber;

    @Size(max = 150)
    private String streetName;

    @Size(max = 2000)
    private String description;

    @Size(max = 500)
    @Pattern(regexp = "^(https?)://.*", message = "Gate photo URL must be a valid HTTP/S URL")
    private String gatePhotoUrl;
}
