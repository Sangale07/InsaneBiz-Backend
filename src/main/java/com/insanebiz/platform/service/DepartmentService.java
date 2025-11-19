package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.DepartmentRequest;
import com.insanebiz.platform.dto.response.DepartmentResponse;
import com.insanebiz.platform.entity.RecordStatus;

import java.util.List;

/**
 * Service interface for department management operations.
 * Handles creation, retrieval, and updates of departments within a tenant.
 */
public interface DepartmentService {

    /**
     * Creates a new department for a tenant.
     *
     * @param tenantId The tenant ID
     * @param request  The department creation request
     * @return The created department response
     */
    DepartmentResponse createDepartment(Integer tenantId, DepartmentRequest request);

    /**
     * Retrieves all departments for a tenant filtered by status.
     *
     * @param tenantId The tenant ID
     * @param status   The department status filter (optional)
     * @return List of department responses
     */
    List<DepartmentResponse> getDepartments(Integer tenantId, RecordStatus status);

    /**
     * Updates an existing department.
     *
     * @param tenantId     The tenant ID
     * @param departmentId The department ID
     * @param request      The department update request
     * @return The updated department response
     */
    DepartmentResponse updateDepartment(Integer tenantId, Integer departmentId, DepartmentRequest request);
}
