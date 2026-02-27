package com.digitaladdress.domain.tenant.repository;

import com.digitaladdress.domain.tenant.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    Optional<Tenant> findByBusinessEmailAndDeletedAtIsNull(String email);
    boolean existsByBusinessEmail(String email);
}
