package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.OnboardEmployeeRequest;
import com.insanebiz.platform.dto.response.BulkOnboardResponse;
import com.insanebiz.platform.dto.response.EmployeeResponse;
import com.insanebiz.platform.entity.EmployeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Service interface for employee management operations.
 * Handles employee onboarding, queries, and updates with tenant isolation.
 */
public interface EmployeeService {

    /**
     * Onboard a new employee with all validations and setup.
     *
     * @param tenantId The tenant ID
     * @param request  The employee onboarding request
     * @return The created employee response with nested data
     */
    EmployeeResponse onboardEmployee(Integer tenantId, OnboardEmployeeRequest request);

    /**
     * Bulk onboard employees from CSV file.
     *
     * @param tenantId The tenant ID
     * @param csvFile  The CSV file containing employee data
     * @return Bulk onboard response with success/failure summary
     */
    BulkOnboardResponse bulkOnboardEmployees(Integer tenantId, MultipartFile csvFile);

    /**
     * Get employee by ID with tenant isolation.
     *
     * @param tenantId   The tenant ID
     * @param employeeId The employee ID
     * @return The employee response
     * @throws com.insanebiz.platform.exception.EmployeeNotFoundException if not found
     */
    EmployeeResponse getEmployee(Integer tenantId, Long employeeId);

    /**
     * Get all employees for a tenant with pagination and filters.
     *
     * @param tenantId     The tenant ID
     * @param officeId     Optional office filter
     * @param departmentId Optional department filter
     * @param status       Optional status filter
     * @param pageable     Pagination parameters
     * @return Page of employee responses
     */
    Page<EmployeeResponse> getEmployees(Integer tenantId, Integer officeId, 
                                       Integer departmentId, EmployeeStatus status, 
                                       Pageable pageable);

    /**
     * Get all employees for a specific office.
     *
     * @param tenantId The tenant ID
     * @param officeId The office ID
     * @return List of employee responses
     */
    List<EmployeeResponse> getEmployeesByOffice(Integer tenantId, Integer officeId);

    /**
     * Update employee basic information.
     *
     * @param tenantId   The tenant ID
     * @param employeeId The employee ID
     * @param request    The update request
     * @return The updated employee response
     */
    EmployeeResponse updateEmployee(Integer tenantId, Long employeeId, OnboardEmployeeRequest request);
}
