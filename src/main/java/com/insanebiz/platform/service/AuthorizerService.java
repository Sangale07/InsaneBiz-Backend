package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.CreateAuthorizerRequest;
import com.insanebiz.platform.dto.response.AuthorizerResponse;
import com.insanebiz.platform.entity.ApprovalType;

import java.util.List;

/**
 * Service interface for managing authorizers.
 * Handles explicit approval authority assignments for employees.
 */
public interface AuthorizerService {

    /**
     * Creates a new authorizer entry for an employee.
     * Validates employee exists and is active, enforces unique constraint,
     * and validates effective date ranges.
     *
     * @param tenantId The tenant ID
     * @param request  The authorizer creation request
     * @param performedBy The user ID who is creating the authorizer
     * @return The created authorizer response
     * @throws com.insanebiz.platform.exception.EmployeeNotFoundException if employee not found
     * @throws com.insanebiz.platform.exception.BusinessException if validation fails
     */
    AuthorizerResponse createAuthorizer(Integer tenantId, CreateAuthorizerRequest request, Integer performedBy);

    /**
     * Retrieves all active authorizers for a tenant and approval type.
     * Filters by current date between effective dates.
     *
     * @param tenantId     The tenant ID
     * @param approvalType The approval type to filter by (optional)
     * @return List of active authorizers
     */
    List<AuthorizerResponse> getActiveAuthorizers(Integer tenantId, ApprovalType approvalType);

    /**
     * Deactivates an authorizer by setting status to INACTIVE.
     *
     * @param tenantId     The tenant ID
     * @param authorizerId The authorizer ID
     * @param performedBy  The user ID who is deactivating the authorizer
     * @throws com.insanebiz.platform.exception.ResourceNotFoundException if authorizer not found
     */
    void deactivateAuthorizer(Integer tenantId, Long authorizerId, Integer performedBy);
}
