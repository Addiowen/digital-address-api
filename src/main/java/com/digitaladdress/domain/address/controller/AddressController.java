package com.digitaladdress.domain.address.controller;

import com.digitaladdress.common.response.ApiResponse;
import com.digitaladdress.domain.address.dto.AddressResponse;
import com.digitaladdress.domain.address.dto.CreateAddressRequest;
import com.digitaladdress.domain.address.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/addresses")
@RequiredArgsConstructor
@Tag(name = "Addresses", description = "Digital address management endpoints")
@SecurityRequirement(name = "ApiKeyAuth")
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    @Operation(summary = "Create a new digital address",
               description = "Creates a permanent, unique address code for a GPS location")
    public ResponseEntity<ApiResponse<AddressResponse>> createAddress(
            @Valid @RequestBody CreateAddressRequest request,
            @AuthenticationPrincipal UUID tenantId) {

        AddressResponse response = addressService.createAddress(request, tenantId);
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(ApiResponse.success(response));
    }

    @GetMapping("/{addressCode}")
    @Operation(summary = "Retrieve address by code",
               description = "Returns full address details for a given address code")
    public ResponseEntity<ApiResponse<AddressResponse>> getAddress(
            @PathVariable @Parameter(description = "Address code e.g. NRB-KAS-04F3A")
            String addressCode) {

        return ResponseEntity.ok(ApiResponse.success(
            addressService.getByCode(addressCode.toUpperCase())));
    }

    @GetMapping("/nearest")
    @Operation(summary = "Find nearest address to coordinates")
    public ResponseEntity<ApiResponse<AddressResponse>> getNearestAddress(
            @RequestParam double lat,
            @RequestParam double lng) {

        return ResponseEntity.ok(ApiResponse.success(
            addressService.getNearestAddress(lat, lng)));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find addresses within a radius",
               description = "Returns all addresses within the given radius sorted by distance")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getNearbyAddresses(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "500") double radiusMeters,
            @RequestParam(defaultValue = "10") int limit) {

        List<AddressResponse> results =
            addressService.getNearbyAddresses(lat, lng, radiusMeters, limit);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping
    @Operation(summary = "List addresses for authenticated tenant")
    public ResponseEntity<ApiResponse<Page<AddressResponse>>> listAddresses(
            @AuthenticationPrincipal UUID tenantId,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<AddressResponse> results = addressService.getAddressesByTenant(
            tenantId,
            PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @DeleteMapping("/{addressCode}")
    @Operation(summary = "Soft-delete an address")
    public ResponseEntity<ApiResponse<String>> deleteAddress(
            @PathVariable String addressCode,
            @AuthenticationPrincipal UUID tenantId) {

        addressService.softDeleteAddress(addressCode.toUpperCase(), tenantId);
        return ResponseEntity.ok(ApiResponse.success("Address deactivated successfully"));
    }
}
