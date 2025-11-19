package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.RoleRequest;
import com.insanebiz.platform.dto.response.RoleResponse;
import com.insanebiz.platform.entity.RecordStatus;

import java.util.List;

/**
 * Service interface for role management operations.
 * Handles creation, retrieval, and updates of global roles.
 * Roles are shared across all tenants and managed by SuperAdmin only.
 */
public interface RoleService {

    /**
     * Creates a new global role.
     * SuperAdmin-only operation.
     *
     * @param request The role creation request
     * @return The created role response
     */
    RoleResponse createRole(RoleRequest request);

    /**
     * Retrieves all roles filtered by status.
     *
     * @param status The role status filter (optional)
     * @return List of role responses
     */
    List<RoleResponse> getRoles(RecordStatus status);

    /**
     * Updates an existing role.
     * SuperAdmin-only operation.
     *
     * @param roleId  The role ID
     * @param request The role update request
     * @return The updated role response
     */
    RoleResponse updateRole(Integer roleId, RoleRequest request);
}
