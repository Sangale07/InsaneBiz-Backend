package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.Office;
import com.insanebiz.platform.entity.RecordStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Office entity operations.
 * Provides methods for office lookup with tenant isolation.
 */
@Repository
public interface OfficeRepository extends JpaRepository<Office, Integer> {

    /**
     * Find all offices for a tenant with a specific status.
     */
    List<Office> findByTenantIdAndStatus(Integer tenantId, RecordStatus status);

    /**
     * Find office by tenant ID and office code.
     */
    Optional<Office> findByTenantIdAndOfficeCode(Integer tenantId, String officeCode);
}
