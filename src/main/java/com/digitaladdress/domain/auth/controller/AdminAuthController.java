package com.digitaladdress.domain.auth.controller;

import com.digitaladdress.common.response.ApiResponse;
import com.digitaladdress.domain.auth.dto.AdminLoginRequest;
import com.digitaladdress.domain.auth.dto.AdminLoginResponse;
import com.digitaladdress.domain.auth.dto.ChangePasswordRequest;
import com.digitaladdress.domain.auth.service.AdminAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/auth")
@RequiredArgsConstructor
@Tag(name = "Admin Auth", description = "Admin authentication endpoints")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    @PostMapping("/login")
    @Operation(summary = "Admin login — returns a JWT Bearer token")
    public ResponseEntity<ApiResponse<AdminLoginResponse>> login(
            @Valid @RequestBody AdminLoginRequest request) {

        try {
            AdminLoginResponse response = adminAuthService.login(request);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("INVALID_CREDENTIALS", ex.getMessage()));
        }
    }

    @PostMapping("/change-password")
    @Operation(summary = "Change admin password — requires current password to confirm identity")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {

        try {
            adminAuthService.changePassword(request);
            return ResponseEntity.ok(ApiResponse.success("Password changed successfully"));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("INVALID_CREDENTIALS", ex.getMessage()));
        }
    }
}
