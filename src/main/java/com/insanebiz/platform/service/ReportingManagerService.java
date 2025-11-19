package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.AssignManagerRequest;
import com.insanebiz.platform.dto.response.ReportingManagerResponse;

import java.util.List;

/**
 * Service interface for reporting manager relationship management.
 * Handles manager assignment, cycle detection, and history tracking.
 */
public interface ReportingManagerService {

    /**
     * Assign a reporting manager to an employee.
     *
     * @param tenantId The tenant ID
     * @param request  The manager assignment request
     * @return The created reporting manager response
     */
    ReportingManagerResponse assignManager(Integer tenantId, AssignManagerRequest request);

    /**
     * Get manager history for an employee.
     *
     * @param tenantId   The tenant ID
     * @param employeeId The employee ID
     * @return List of reporting manager responses ordered by effective date
     */
    List<ReportingManagerResponse> getManagerHistory(Integer tenantId, Long employeeId);

    /**
     * Validate that assigning a manager doesn't create a circular reporting chain.
     *
     * @param tenantId   The tenant ID
     * @param employeeId The employee ID
     * @param managerId  The proposed manager ID
     * @throws com.insanebiz.platform.exception.CircularReportingException if cycle detected
     */
    void validateNoCycle(Integer tenantId, Long employeeId, Long managerId);
}
