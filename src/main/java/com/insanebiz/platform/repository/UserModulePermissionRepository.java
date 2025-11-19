package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.UserModulePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for UserModulePermission entity operations.
 * Provides methods for user-specific permission overrides.
 */
@Repository
public interface UserModulePermissionRepository extends JpaRepository<UserModulePermission, Integer> {

    /**
     * Find all permission overrides for a user within a tenant.
     */
    List<UserModulePermission> findByTenantIdAndUserId(Integer tenantId, Integer userId);

    /**
     * Find specific permission override for a user and module.
     */
    Optional<UserModulePermission> findByTenantIdAndUserIdAndModuleName(
            Integer tenantId, Integer userId, String moduleName);
}
