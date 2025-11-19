package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.Tenant;
import com.insanebiz.platform.entity.TenantStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Tenant entity operations.
 * Provides methods for tenant lookup and status-based queries.
 */
@Repository
public interface TenantRepository extends JpaRepository<Tenant, Integer> {

    /**
     * Find tenant by unique tenant code.
     */
    Optional<Tenant> findByTenantCode(String tenantCode);

    /**
     * Find all tenants with a specific status.
     */
    List<Tenant> findByTenantStatus(TenantStatus tenantStatus);
}
