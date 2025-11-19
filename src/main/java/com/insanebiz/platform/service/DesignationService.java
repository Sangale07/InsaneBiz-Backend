package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.DesignationPermissionRequest;
import com.insanebiz.platform.dto.request.DesignationRequest;
import com.insanebiz.platform.dto.response.DesignationPermissionResponse;
import com.insanebiz.platform.dto.response.DesignationResponse;

import java.util.List;

/**
 * Service interface for designation management operations.
 * Handles creation, retrieval, and permission management for designations within a tenant.
 */
public interface DesignationService {

    /**
     * Creates a new designation for a tenant.
     * Automatically seeds designation module permissions based on department module access.
     *
     * @param tenantId The tenant ID
     * @param request  The designation creation request
     * @return The created designation response
     */
    DesignationResponse createDesignation(Integer tenantId, DesignationRequest request);

    /**
     * Retrieves all designations for a tenant.
     *
     * @param tenantId The tenant ID
     * @return List of designation responses
     */
    List<DesignationResponse> getDesignations(Integer tenantId);

    /**
     * Retrieves designation module permissions for a specific designation.
     *
     * @param tenantId      The tenant ID
     * @param designationId The designation ID
     * @return List of designation permission responses
     */
    List<DesignationPermissionResponse> getDesignationPermissions(Integer tenantId, Integer designationId);

    /**
     * Updates designation module permissions.
     * Invalidates permission cache for all employees with this designation.
     *
     * @param tenantId      The tenant ID
     * @param designationId The designation ID
     * @param permissions   List of permission updates
     * @return List of updated designation permission responses
     */
    List<DesignationPermissionResponse> updateDesignationPermissions(
            Integer tenantId, 
            Integer designationId, 
            List<DesignationPermissionRequest> permissions
    );
}
