package com.digitaladdress.domain.auth.service;

import com.digitaladdress.domain.auth.dto.AdminLoginRequest;
import com.digitaladdress.domain.auth.dto.AdminLoginResponse;
import com.digitaladdress.domain.auth.dto.ChangePasswordRequest;
import com.digitaladdress.domain.auth.entity.AdminUser;
import com.digitaladdress.domain.auth.repository.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class AdminAuthService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder     passwordEncoder;
    private final JwtService          jwtService;

    @Transactional
    public AdminLoginResponse login(AdminLoginRequest request) {

        AdminUser admin = adminUserRepository
                .findByEmailAndActiveTrue(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new org.springframework.security.authentication
                        .BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), admin.getPasswordHash())) {
            log.warn("Failed login attempt for email: {}", request.getEmail());
            throw new org.springframework.security.authentication
                    .BadCredentialsException("Invalid email or password");
        }

        // Stamp last login
        admin.setLastLoginAt(OffsetDateTime.now());
        adminUserRepository.save(admin);

        String token = jwtService.generateToken(admin.getEmail(), admin.getRole(), admin.getFullName());

        log.info("Admin login successful: {} ({})", admin.getEmail(), admin.getRole());

        return AdminLoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationMs() / 1000)
                .email(admin.getEmail())
                .fullName(admin.getFullName())
                .role(admin.getRole())
                .build();
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {

        AdminUser admin = adminUserRepository
                .findByEmailAndActiveTrue(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new org.springframework.security.authentication
                        .BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), admin.getPasswordHash())) {
            log.warn("Failed password change attempt for email: {}", request.getEmail());
            throw new org.springframework.security.authentication
                    .BadCredentialsException("Invalid email or password");
        }

        admin.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        adminUserRepository.save(admin);

        log.info("Password changed successfully for admin: {}", admin.getEmail());
    }
}
