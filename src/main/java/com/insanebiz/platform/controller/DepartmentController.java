package com.insanebiz.platform.controller;

import com.insanebiz.platform.dto.request.DepartmentRequest;
import com.insanebiz.platform.dto.response.DepartmentResponse;
import com.insanebiz.platform.entity.RecordStatus;
import com.insanebiz.platform.entity.UserType;
import com.insanebiz.platform.exception.TenantAccessDeniedException;
import com.insanebiz.platform.security.CustomUserDetails;
import com.insanebiz.platform.service.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for department management within a tenant.
 * Handles creation, retrieval, and updates of departments.
 * All endpoints enforce tenant isolation except for SuperAdmin.
 */
@RestController
@RequestMapping("/api/v1/tenants/{tid}/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    /**
     * Retrieves all departments for a tenant.
     * Validates tenant isolation - users can only access their own tenant's departments.
     * SuperAdmin can access any tenant's departments.
     *
     * @param tid         The tenant ID from path
     * @param status      Optional status filter
     * @param userDetails The authenticated user details
     * @return 200 OK with list of department responses
     */
    @GetMapping
    public ResponseEntity<List<DepartmentResponse>> getDepartments(
            @PathVariable Integer tid,
            @RequestParam(required = false) RecordStatus status,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        List<DepartmentResponse> departments = departmentService.getDepartments(tid, status);
        return ResponseEntity.ok(departments);
    }

    /**
     * Creates a new department for a tenant.
     * Validates tenant isolation and department code uniqueness.
     *
     * @param tid         The tenant ID from path
     * @param request     The department creation request
     * @param userDetails The authenticated user details
     * @return 201 Created with department response
     */
    @PostMapping
    public ResponseEntity<DepartmentResponse> createDepartment(
            @PathVariable Integer tid,
            @Valid @RequestBody DepartmentRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        DepartmentResponse response = departmentService.createDepartment(tid, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Updates an existing department.
     * Validates tenant isolation before allowing update.
     *
     * @param tid         The tenant ID from path
     * @param id          The department ID
     * @param request     The department update request
     * @param userDetails The authenticated user details
     * @return 200 OK with updated department response
     */
    @PatchMapping("/{id}")
    public ResponseEntity<DepartmentResponse> updateDepartment(
            @PathVariable Integer tid,
            @PathVariable Integer id,
            @Valid @RequestBody DepartmentRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        DepartmentResponse response = departmentService.updateDepartment(tid, id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Validates that the authenticated user has access to the requested tenant.
     * SuperAdmin users can access any tenant.
     * Other users can only access their own tenant.
     *
     * @param requestedTenantId The tenant ID from the request path
     * @param userDetails       The authenticated user details
     * @throws TenantAccessDeniedException if user doesn't have access to the tenant
     */
    private void validateTenantAccess(Integer requestedTenantId, CustomUserDetails userDetails) {
        // SuperAdmin can access any tenant
        if (userDetails.getUserType() == UserType.SUPER_ADMIN) {
            return;
        }
        
        // Other users can only access their own tenant
        if (!requestedTenantId.equals(userDetails.getTenantId())) {
            throw new TenantAccessDeniedException(
                "Access denied: User cannot access resources of tenant " + requestedTenantId
            );
        }
    }
}
