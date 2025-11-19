package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.DesignationModulePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for DesignationModulePermission entity operations.
 * Provides methods for permission lookup by designation and module.
 */
@Repository
public interface DesignationModulePermissionRepository extends JpaRepository<DesignationModulePermission, Integer> {

    /**
     * Find all permissions for a tenant and designation.
     */
    List<DesignationModulePermission> findByTenantIdAndDesignationId(Integer tenantId, Integer designationId);

    /**
     * Find specific permission for a tenant, designation, and module.
     */
    Optional<DesignationModulePermission> findByTenantIdAndDesignationIdAndModuleName(
            Integer tenantId, Integer designationId, String moduleName);
}
