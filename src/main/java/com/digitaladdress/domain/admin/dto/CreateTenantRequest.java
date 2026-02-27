package com.digitaladdress.domain.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateTenantRequest {

    @NotBlank(message = "Business name is required")
    @Size(max = 255)
    private String businessName;

    @NotBlank(message = "Business email is required")
    @Email(message = "Must be a valid email address")
    private String businessEmail;

    @Size(max = 20)
    private String businessPhone;

    private String tier = "STARTER"; // STARTER | GROWTH | ENTERPRISE
}
