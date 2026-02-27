package com.digitaladdress.domain.admin.service;

import com.digitaladdress.domain.address.dto.AddressResponse;
import com.digitaladdress.domain.address.service.AddressService;
import com.digitaladdress.domain.admin.dto.CreateTenantRequest;
import com.digitaladdress.domain.admin.dto.TenantResponse;
import com.digitaladdress.domain.address.repository.AddressRepository;
import com.digitaladdress.domain.auth.service.ApiKeyService;
import com.digitaladdress.domain.tenant.entity.Tenant;
import com.digitaladdress.domain.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class AdminService {

    private final TenantRepository  tenantRepository;
    private final AddressRepository addressRepository;
    private final AddressService     addressService;
    private final ApiKeyService     apiKeyService;

    @Transactional
    public TenantResponse createTenant(CreateTenantRequest req) {
        Tenant tenant = Tenant.builder()
            .businessName(req.getBusinessName())
            .businessEmail(req.getBusinessEmail().toLowerCase())
            .businessPhone(req.getBusinessPhone())
            .tier(Tenant.Tier.valueOf(req.getTier().toUpperCase()))
            .monthlyQuota(resolveQuota(req.getTier()))
            .build();

        Tenant saved = tenantRepository.save(tenant);

        ApiKeyService.ApiKeyCreationResult liveKey    = apiKeyService.createApiKey(saved.getId(), "LIVE");
        ApiKeyService.ApiKeyCreationResult sandboxKey = apiKeyService.createApiKey(saved.getId(), "SANDBOX");

        log.info("Tenant created: {} ({})", saved.getBusinessName(), saved.getId());

        return TenantResponse.builder()
            .tenantId(saved.getId())
            .businessName(saved.getBusinessName())
            .businessEmail(saved.getBusinessEmail())
            .tier(saved.getTier().name())
            .status(saved.getStatus().name())
            .monthlyQuota(saved.getMonthlyQuota())
            .createdAt(saved.getCreatedAt())
            .credentials(liveKey)
            .sandboxCredentials(sandboxKey)
            .build();
    }

    @Transactional(readOnly = true)
    public Page<TenantResponse> listTenants(Pageable pageable) {
        return tenantRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public TenantResponse getTenant(UUID tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
            .orElseThrow(() -> new RuntimeException("Tenant not found: " + tenantId));
        return toResponse(tenant);
    }

    @Transactional
    public void suspendTenant(UUID tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
            .orElseThrow(() -> new RuntimeException("Tenant not found: " + tenantId));
        tenant.setStatus(Tenant.TenantStatus.SUSPENDED);
        tenantRepository.save(tenant);
        log.info("Tenant suspended: {}", tenantId);
    }


    @Transactional(readOnly = true)
    public Page<AddressResponse> listAllAddresses(UUID tenantId, Pageable pageable) {
        if (tenantId != null) {
            return addressRepository.findAllForAdminByTenant(tenantId, pageable)
                .map(addressService::toResponsePublic);
        }
        return addressRepository.findAllForAdmin(pageable)
            .map(addressService::toResponsePublic);
    }

        @Transactional(readOnly = true)
    public Map<String, Object> getPlatformStats() {
        long totalTenants    = tenantRepository.count();
        long totalAddresses  = addressRepository.count();
        return Map.of(
            "totalTenants",   totalTenants,
            "totalAddresses", totalAddresses,
            "platform",       "Digital Address Kenya v1.0"
        );
    }

    private TenantResponse toResponse(Tenant t) {
        return TenantResponse.builder()
            .tenantId(t.getId())
            .businessName(t.getBusinessName())
            .businessEmail(t.getBusinessEmail())
            .businessPhone(t.getBusinessPhone())
            .tier(t.getTier().name())
            .status(t.getStatus().name())
            .monthlyQuota(t.getMonthlyQuota())
            .totalAddresses(addressRepository.countByTenantId(t.getId()))
            .verifiedAddresses(addressRepository.countVerifiedByTenantId(t.getId()))
            .createdAt(t.getCreatedAt())
            .build();
    }

    private int resolveQuota(String tier) {
        return switch (tier.toUpperCase()) {
            case "GROWTH"     -> 50000;
            case "ENTERPRISE" -> Integer.MAX_VALUE;
            default           -> 1000;
        };
    }
}
