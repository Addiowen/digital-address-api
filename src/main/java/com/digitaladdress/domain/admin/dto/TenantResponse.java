package com.digitaladdress.domain.admin.dto;

import com.digitaladdress.domain.auth.service.ApiKeyService;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TenantResponse {
    private UUID   tenantId;
    private String businessName;
    private String businessEmail;
    private String businessPhone;
    private String tier;
    private String status;
    private Integer monthlyQuota;
    private Long   totalAddresses;
    private Long   verifiedAddresses;
    private OffsetDateTime createdAt;

    // Only present at creation
    private ApiKeyService.ApiKeyCreationResult credentials;
    private ApiKeyService.ApiKeyCreationResult sandboxCredentials;
}
