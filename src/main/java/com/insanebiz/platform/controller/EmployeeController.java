package com.insanebiz.platform.controller;

import com.insanebiz.platform.dto.request.OnboardEmployeeRequest;
import com.insanebiz.platform.dto.response.BulkOnboardResponse;
import com.insanebiz.platform.dto.response.EffectivePermissionsResponse;
import com.insanebiz.platform.dto.response.EmployeeResponse;
import com.insanebiz.platform.entity.EmployeeStatus;
import com.insanebiz.platform.entity.UserType;
import com.insanebiz.platform.exception.TenantAccessDeniedException;
import com.insanebiz.platform.security.CustomUserDetails;
import com.insanebiz.platform.service.EmployeeService;
import com.insanebiz.platform.service.PermissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Controller for employee management within a tenant.
 * Handles employee onboarding, bulk uploads, queries, updates, and permission resolution.
 * All endpoints enforce tenant isolation except for SuperAdmin.
 */
@RestController
@RequestMapping("/api/v1/tenants/{tid}/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final PermissionService permissionService;

    /**
     * Retrieves all employees for a tenant with pagination and filters.
     * Supports filtering by office, department, and status.
     * Validates tenant isolation.
     *
     * @param tid            The tenant ID from path
     * @param officeId       Optional office filter
     * @param departmentId   Optional department filter
     * @param status         Optional status filter
     * @param pageable       Pagination parameters
     * @param authentication The authentication object
     * @return 200 OK with paginated employee responses
     */
    @GetMapping
    public ResponseEntity<Page<EmployeeResponse>> getEmployees(
            @PathVariable Integer tid,
            @RequestParam(required = false) Integer officeId,
            @RequestParam(required = false) Integer departmentId,
            @RequestParam(required = false) EmployeeStatus status,
            @PageableDefault(size = 20) Pageable pageable,
            org.springframework.security.core.Authentication authentication) {
        
        validateTenantAccess(tid, authentication);
        
        Page<EmployeeResponse> employees = employeeService.getEmployees(
            tid, officeId, departmentId, status, pageable
        );
        return ResponseEntity.ok(employees);
    }

    /**
     * Onboards a new employee.
     * Generates employee ID, creates user account, and optionally assigns reporting manager.
     * Validates tenant isolation and all required references.
     *
     * @param tid            The tenant ID from path
     * @param request        The employee onboarding request
     * @param authentication The authentication object
     * @return 201 Created with employee response
     */
    @PostMapping
    public ResponseEntity<EmployeeResponse> onboardEmployee(
            @PathVariable Integer tid,
            @Valid @RequestBody OnboardEmployeeRequest request,
            org.springframework.security.core.Authentication authentication) {
        
        validateTenantAccess(tid, authentication);
        
        EmployeeResponse response = employeeService.onboardEmployee(tid, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Bulk onboard employees from CSV file.
     * Parses CSV, validates all rows, and processes in batches.
     * Returns summary with success/failure details per row.
     *
     * @param tid            The tenant ID from path
     * @param csvFile        The CSV file containing employee data
     * @param authentication The authentication object
     * @return 200 OK with bulk onboard response
     */
    @PostMapping("/bulk")
    public ResponseEntity<BulkOnboardResponse> bulkOnboardEmployees(
            @PathVariable Integer tid,
            @RequestParam("file") MultipartFile csvFile,
            org.springframework.security.core.Authentication authentication) {
        
        validateTenantAccess(tid, authentication);
        
        BulkOnboardResponse response = employeeService.bulkOnboardEmployees(tid, csvFile);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves a specific employee by ID.
     * Returns employee details with nested department, designation, role, office, and manager.
     * Validates tenant isolation.
     *
     * @param tid            The tenant ID from path
     * @param id             The employee ID
     * @param authentication The authentication object
     * @return 200 OK with employee response
     */
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployee(
            @PathVariable Integer tid,
            @PathVariable Long id,
            org.springframework.security.core.Authentication authentication) {
        
        validateTenantAccess(tid, authentication);
        
        EmployeeResponse response = employeeService.getEmployee(tid, id);
        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing employee.
     * Prevents changes to critical fields like tenantId, employeeIdGenerated, isMasterAdmin.
     * Logs audit entry with old and new values.
     *
     * @param tid            The tenant ID from path
     * @param id             The employee ID
     * @param request        The employee update request
     * @param authentication The authentication object
     * @return 200 OK with updated employee response
     */
    @PatchMapping("/{id}")
    public ResponseEntity<EmployeeResponse> updateEmployee(
            @PathVariable Integer tid,
            @PathVariable Long id,
            @Valid @RequestBody OnboardEmployeeRequest request,
            org.springframework.security.core.Authentication authentication) {
        
        validateTenantAccess(tid, authentication);
        
        EmployeeResponse response = employeeService.updateEmployee(tid, id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves effective permissions for an employee.
     * Merges designation module permissions with user-level overrides.
     * User overrides take precedence over designation defaults.
     *
     * @param tid            The tenant ID from path
     * @param id             The employee ID
     * @param authentication The authentication object
     * @return 200 OK with effective permissions response
     */
    @GetMapping("/{id}/permissions")
    public ResponseEntity<EffectivePermissionsResponse> getEmployeePermissions(
            @PathVariable Integer tid,
            @PathVariable Long id,
            org.springframework.security.core.Authentication authentication) {
        
        validateTenantAccess(tid, authentication);
        
        EffectivePermissionsResponse response = permissionService.resolvePermissions(tid, id);
        return ResponseEntity.ok(response);
    }

    /**
     * Validates that the authenticated user has access to the requested tenant.
     * SuperAdmin users can access any tenant.
     * Other users can only access their own tenant.
     *
     * @param requestedTenantId The tenant ID from the request path
     * @param authentication    The authentication object
     * @throws TenantAccessDeniedException if user doesn't have access to the tenant
     */
    private void validateTenantAccess(Integer requestedTenantId, org.springframework.security.core.Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new TenantAccessDeniedException("User is not authenticated");
        }
        
        // Check if user has SUPER_ADMIN role
        boolean isSuperAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_SUPER_ADMIN"));
        
        // SuperAdmin can access any tenant
        if (isSuperAdmin) {
            return;
        }
        
        // For other users, get tenant ID from TenantContext (set by JWT filter)
        Integer userTenantId = com.insanebiz.platform.security.TenantContext.getTenantId();
        
        // Other users can only access their own tenant
        if (userTenantId == null || !requestedTenantId.equals(userTenantId)) {
            throw new TenantAccessDeniedException(
                "Access denied: User cannot access resources of tenant " + requestedTenantId
            );
        }
    }
}
