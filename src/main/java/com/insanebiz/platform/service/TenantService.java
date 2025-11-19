package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.ProvisionTenantRequest;
import com.insanebiz.platform.dto.request.TenantConfigRequest;
import com.insanebiz.platform.dto.response.TenantResponse;

/**
 * Service interface for tenant management.
 * Handles tenant provisioning, configuration, and lifecycle management.
 */
public interface TenantService {

    /**
     * Provisions a new tenant with master admin and initial setup.
     * Creates tenant, initializes sequence, creates head office (if multi-office enabled),
     * and creates master admin employee and user.
     *
     * @param request The tenant provisioning request
     * @return The created tenant response
     * @throws com.insanebiz.platform.exception.InvalidTenantCodeException if tenant code already exists
     */
    TenantResponse provisionTenant(ProvisionTenantRequest request);

    /**
     * Retrieves tenant details by tenant ID.
     * Enforces tenant isolation for non-SuperAdmin users.
     *
     * @param tenantId The tenant ID
     * @return The tenant response
     * @throws com.insanebiz.platform.exception.TenantNotFoundException if tenant not found
     * @throws com.insanebiz.platform.exception.TenantAccessDeniedException if access denied
     */
    TenantResponse getTenant(Integer tenantId);

    /**
     * Updates tenant configuration settings.
     * Validates module names and logs audit entry.
     *
     * @param tenantId The tenant ID
     * @param request  The configuration update request
     * @return The updated tenant response
     * @throws com.insanebiz.platform.exception.TenantNotFoundException if tenant not found
     * @throws com.insanebiz.platform.exception.BusinessException if validation fails
     */
    TenantResponse updateTenantConfig(Integer tenantId, TenantConfigRequest request);

    /**
     * Retrieves all tenants.
     * SuperAdmin-only operation.
     *
     * @return List of all tenant responses
     */
    java.util.List<TenantResponse> getAllTenants();
}
