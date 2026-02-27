package com.digitaladdress.domain.admin.controller;

import com.digitaladdress.common.response.ApiResponse;
import com.digitaladdress.domain.address.dto.AddressResponse;
import com.digitaladdress.domain.admin.dto.CreateTenantRequest;
import com.digitaladdress.domain.admin.dto.TenantResponse;
import com.digitaladdress.domain.admin.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin portal endpoints (JWT required)")
@SecurityRequirement(name = "BearerAuth")
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/tenants")
    @Operation(summary = "Onboard a new business tenant")
    public ResponseEntity<ApiResponse<TenantResponse>> createTenant(
            @Valid @RequestBody CreateTenantRequest request) {
        TenantResponse response = adminService.createTenant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping("/tenants")
    @Operation(summary = "List all tenants with usage stats")
    public ResponseEntity<ApiResponse<Page<TenantResponse>>> listTenants(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            adminService.listTenants(PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/tenants/{tenantId}")
    @Operation(summary = "Get tenant details")
    public ResponseEntity<ApiResponse<TenantResponse>> getTenant(@PathVariable String tenantId) {
        return ResponseEntity.ok(ApiResponse.success(
            adminService.getTenant(java.util.UUID.fromString(tenantId))));
    }

    @PatchMapping("/tenants/{tenantId}/suspend")
    @Operation(summary = "Suspend a tenant account")
    public ResponseEntity<ApiResponse<String>> suspendTenant(@PathVariable String tenantId) {
        adminService.suspendTenant(java.util.UUID.fromString(tenantId));
        return ResponseEntity.ok(ApiResponse.success("Tenant suspended"));
    }


    @GetMapping("/addresses")
    @Operation(summary = "List all addresses across all tenants (admin view)",
               description = "Returns all addresses platform-wide. Optionally filter by tenantId.")
    public ResponseEntity<ApiResponse<Page<AddressResponse>>> listAllAddresses(
            @RequestParam(required = false) String tenantId,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        java.util.UUID tenantUuid = tenantId != null ? java.util.UUID.fromString(tenantId) : null;
        return ResponseEntity.ok(ApiResponse.success(
            adminService.listAllAddresses(tenantUuid, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

        @GetMapping("/stats")
    @Operation(summary = "Platform-wide statistics")
    public ResponseEntity<ApiResponse<Object>> getPlatformStats() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getPlatformStats()));
    }
}
