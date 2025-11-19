package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.response.EffectivePermissionsResponse;

/**
 * Service interface for permission resolution and management.
 * Handles merging designation-level and user-level permissions.
 */
public interface PermissionService {

    /**
     * Resolve effective permissions for an employee.
     * Merges designation module permissions with user-level overrides.
     * User overrides take precedence over designation defaults.
     *
     * @param tenantId   The tenant ID
     * @param employeeId The employee ID
     * @return EffectivePermissionsResponse containing module → permission flags map
     */
    EffectivePermissionsResponse resolvePermissions(Integer tenantId, Long employeeId);

    /**
     * Invalidate permission cache for all employees with a specific designation.
     * Should be called when designation permissions are updated.
     *
     * @param tenantId      The tenant ID
     * @param designationId The designation ID
     */
    void invalidatePermissionCache(Integer tenantId, Integer designationId);
}
