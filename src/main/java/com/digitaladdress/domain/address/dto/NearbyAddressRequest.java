package com.digitaladdress.domain.address.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class NearbyAddressRequest {

    @NotNull
    @DecimalMin("-90.0") @DecimalMax("90.0")
    private Double latitude;

    @NotNull
    @DecimalMin("-180.0") @DecimalMax("180.0")
    private Double longitude;

    @Min(1) @Max(50000)
    private Double radiusMeters = 500.0;

    @Min(1) @Max(100)
    private Integer limit = 10;
}
