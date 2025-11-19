package com.insanebiz.platform.controller;

import com.insanebiz.platform.dto.request.AssignManagerRequest;
import com.insanebiz.platform.dto.response.ReportingManagerResponse;
import com.insanebiz.platform.entity.UserType;
import com.insanebiz.platform.exception.TenantAccessDeniedException;
import com.insanebiz.platform.security.CustomUserDetails;
import com.insanebiz.platform.service.ReportingManagerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for reporting manager relationship management.
 * Handles manager assignment, queries, and history tracking.
 * All endpoints enforce tenant isolation except for SuperAdmin.
 */
@RestController
@RequestMapping("/api/v1/tenants/{tid}")
@RequiredArgsConstructor
public class ReportingManagerController {

    private final ReportingManagerService reportingManagerService;

    /**
     * Assigns a reporting manager to an employee.
     * Validates cycle detection, deactivates previous manager, and creates new mapping.
     * If auto-authorizer is enabled, creates authorizer entry for manager.
     *
     * @param tid         The tenant ID from path
     * @param request     The manager assignment request
     * @param userDetails The authenticated user details
     * @return 201 Created with reporting manager response
     */
    @PostMapping("/reporting-managers")
    public ResponseEntity<ReportingManagerResponse> assignManager(
            @PathVariable Integer tid,
            @Valid @RequestBody AssignManagerRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        ReportingManagerResponse response = reportingManagerService.assignManager(tid, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves reporting manager mappings for a tenant.
     * Can be filtered by employee ID to get specific employee's manager.
     *
     * @param tid         The tenant ID from path
     * @param employeeId  Optional employee ID filter
     * @param userDetails The authenticated user details
     * @return 200 OK with list of reporting manager responses
     */
    @GetMapping("/reporting-managers")
    public ResponseEntity<List<ReportingManagerResponse>> getReportingManagers(
            @PathVariable Integer tid,
            @RequestParam(required = false) Long employeeId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        if (employeeId != null) {
            // Return only the active manager for the specified employee
            List<ReportingManagerResponse> history = 
                reportingManagerService.getManagerHistory(tid, employeeId);
            // Filter to only active record (first one in the list)
            List<ReportingManagerResponse> activeManager = history.isEmpty() 
                ? List.of() 
                : List.of(history.get(0));
            return ResponseEntity.ok(activeManager);
        }
        
        // If no employeeId filter, return empty list (or implement a method to get all)
        return ResponseEntity.ok(List.of());
    }

    /**
     * Retrieves manager history for a specific employee.
     * Returns all reporting manager records ordered by effective date descending.
     * Includes both active and inactive manager relationships.
     *
     * @param tid         The tenant ID from path
     * @param id          The employee ID
     * @param userDetails The authenticated user details
     * @return 200 OK with list of reporting manager responses
     */
    @GetMapping("/employees/{id}/manager-history")
    public ResponseEntity<List<ReportingManagerResponse>> getManagerHistory(
            @PathVariable Integer tid,
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        List<ReportingManagerResponse> history = 
            reportingManagerService.getManagerHistory(tid, id);
        return ResponseEntity.ok(history);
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
