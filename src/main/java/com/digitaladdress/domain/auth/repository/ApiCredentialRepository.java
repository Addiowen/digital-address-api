package com.digitaladdress.domain.auth.repository;

import com.digitaladdress.domain.auth.entity.ApiCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApiCredentialRepository extends JpaRepository<ApiCredential, UUID> {
    Optional<ApiCredential> findByApiKeyAndActiveTrue(String apiKey);
    List<ApiCredential> findAllByTenantId(UUID tenantId);
}
