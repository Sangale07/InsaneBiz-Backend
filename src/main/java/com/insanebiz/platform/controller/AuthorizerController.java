package com.insanebiz.platform.controller;

import com.insanebiz.platform.dto.request.CreateAuthorizerRequest;
import com.insanebiz.platform.dto.response.AuthorizerResponse;
import com.insanebiz.platform.entity.ApprovalType;
import com.insanebiz.platform.entity.UserType;
import com.insanebiz.platform.exception.TenantAccessDeniedException;
import com.insanebiz.platform.security.CustomUserDetails;
import com.insanebiz.platform.service.AuthorizerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for authorizer management within a tenant.
 * Handles explicit approval authority assignments for employees.
 * All endpoints enforce tenant isolation except for SuperAdmin.
 */
@RestController
@RequestMapping("/api/v1/tenants/{tid}/authorizers")
@RequiredArgsConstructor
public class AuthorizerController {

    private final AuthorizerService authorizerService;

    /**
     * Creates a new authorizer entry for an employee.
     * Validates employee exists, enforces unique constraint, and validates effective dates.
     * Supports approval types: Leave, Asset, Reimbursement, Travel, All.
     *
     * @param tid         The tenant ID from path
     * @param request     The authorizer creation request
     * @param userDetails The authenticated user details
     * @return 201 Created with authorizer response
     */
    @PostMapping
    public ResponseEntity<AuthorizerResponse> createAuthorizer(
            @PathVariable Integer tid,
            @Valid @RequestBody CreateAuthorizerRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        AuthorizerResponse response = authorizerService.createAuthorizer(
            tid, request, userDetails.getId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves all active authorizers for a tenant.
     * Filters by current date between effective dates.
     * Can be filtered by approval type.
     *
     * @param tid          The tenant ID from path
     * @param approvalType Optional approval type filter
     * @param userDetails  The authenticated user details
     * @return 200 OK with list of active authorizers
     */
    @GetMapping
    public ResponseEntity<List<AuthorizerResponse>> getActiveAuthorizers(
            @PathVariable Integer tid,
            @RequestParam(required = false) ApprovalType approvalType,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        List<AuthorizerResponse> authorizers = 
            authorizerService.getActiveAuthorizers(tid, approvalType);
        return ResponseEntity.ok(authorizers);
    }

    /**
     * Deactivates an authorizer by setting status to INACTIVE.
     * Validates tenant isolation before allowing deactivation.
     *
     * @param tid         The tenant ID from path
     * @param id          The authorizer ID
     * @param userDetails The authenticated user details
     * @return 204 No Content on successful deactivation
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateAuthorizer(
            @PathVariable Integer tid,
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        authorizerService.deactivateAuthorizer(tid, id, userDetails.getId());
        return ResponseEntity.noContent().build();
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
