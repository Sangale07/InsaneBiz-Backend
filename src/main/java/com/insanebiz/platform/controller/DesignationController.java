package com.insanebiz.platform.controller;

import com.insanebiz.platform.dto.request.DesignationPermissionRequest;
import com.insanebiz.platform.dto.request.DesignationRequest;
import com.insanebiz.platform.dto.response.DesignationPermissionResponse;
import com.insanebiz.platform.dto.response.DesignationResponse;
import com.insanebiz.platform.entity.UserType;
import com.insanebiz.platform.exception.TenantAccessDeniedException;
import com.insanebiz.platform.security.CustomUserDetails;
import com.insanebiz.platform.service.DesignationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for designation management within a tenant.
 * Handles creation, retrieval, and permission management for designations.
 * All endpoints enforce tenant isolation except for SuperAdmin.
 */
@RestController
@RequestMapping("/api/v1/tenants/{tid}/designations")
@RequiredArgsConstructor
public class DesignationController {

    private final DesignationService designationService;

    /**
     * Retrieves all designations for a tenant.
     * Validates tenant isolation - users can only access their own tenant's designations.
     * SuperAdmin can access any tenant's designations.
     *
     * @param tid         The tenant ID from path
     * @param userDetails The authenticated user details
     * @return 200 OK with list of designation responses
     */
    @GetMapping
    public ResponseEntity<List<DesignationResponse>> getDesignations(
            @PathVariable Integer tid,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        List<DesignationResponse> designations = designationService.getDesignations(tid);
        return ResponseEntity.ok(designations);
    }

    /**
     * Creates a new designation for a tenant.
     * Automatically seeds designation module permissions based on department module access.
     * Validates tenant isolation.
     *
     * @param tid         The tenant ID from path
     * @param request     The designation creation request
     * @param userDetails The authenticated user details
     * @return 201 Created with designation response
     */
    @PostMapping
    public ResponseEntity<DesignationResponse> createDesignation(
            @PathVariable Integer tid,
            @Valid @RequestBody DesignationRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        DesignationResponse response = designationService.createDesignation(tid, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves designation module permissions for a specific designation.
     * Returns all module permissions with their flags.
     *
     * @param tid         The tenant ID from path
     * @param id          The designation ID
     * @param userDetails The authenticated user details
     * @return 200 OK with list of designation permission responses
     */
    @GetMapping("/{id}/permissions")
    public ResponseEntity<List<DesignationPermissionResponse>> getDesignationPermissions(
            @PathVariable Integer tid,
            @PathVariable Integer id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        List<DesignationPermissionResponse> permissions = 
            designationService.getDesignationPermissions(tid, id);
        return ResponseEntity.ok(permissions);
    }

    /**
     * Updates designation module permissions.
     * Invalidates permission cache for all employees with this designation.
     * Validates tenant isolation before allowing update.
     *
     * @param tid         The tenant ID from path
     * @param id          The designation ID
     * @param permissions List of permission updates
     * @param userDetails The authenticated user details
     * @return 200 OK with updated designation permission responses
     */
    @PutMapping("/{id}/permissions")
    public ResponseEntity<List<DesignationPermissionResponse>> updateDesignationPermissions(
            @PathVariable Integer tid,
            @PathVariable Integer id,
            @Valid @RequestBody List<DesignationPermissionRequest> permissions,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        List<DesignationPermissionResponse> responses = 
            designationService.updateDesignationPermissions(tid, id, permissions);
        return ResponseEntity.ok(responses);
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
