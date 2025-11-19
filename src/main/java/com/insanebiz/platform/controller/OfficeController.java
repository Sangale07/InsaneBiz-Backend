package com.insanebiz.platform.controller;

import com.insanebiz.platform.dto.request.OfficeRequest;
import com.insanebiz.platform.dto.response.OfficeResponse;
import com.insanebiz.platform.entity.RecordStatus;
import com.insanebiz.platform.entity.UserType;
import com.insanebiz.platform.exception.TenantAccessDeniedException;
import com.insanebiz.platform.security.CustomUserDetails;
import com.insanebiz.platform.service.OfficeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for office management within a tenant.
 * Handles creation, retrieval, and updates of office locations.
 * All endpoints enforce tenant isolation except for SuperAdmin.
 */
@RestController
@RequestMapping("/api/v1/tenants/{tid}/offices")
@RequiredArgsConstructor
public class OfficeController {

    private final OfficeService officeService;

    /**
     * Retrieves all offices for a tenant.
     * Validates tenant isolation - users can only access their own tenant's offices.
     * SuperAdmin can access any tenant's offices.
     *
     * @param tid         The tenant ID from path
     * @param status      Optional status filter
     * @param userDetails The authenticated user details
     * @return 200 OK with list of office responses
     */
    @GetMapping
    public ResponseEntity<List<OfficeResponse>> getOffices(
            @PathVariable Integer tid,
            @RequestParam(required = false) RecordStatus status,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        List<OfficeResponse> offices = officeService.getOffices(tid, status);
        return ResponseEntity.ok(offices);
    }

    /**
     * Creates a new office for a tenant.
     * Validates tenant isolation and office code uniqueness.
     *
     * @param tid         The tenant ID from path
     * @param request     The office creation request
     * @param userDetails The authenticated user details
     * @return 201 Created with office response
     */
    @PostMapping
    public ResponseEntity<OfficeResponse> createOffice(
            @PathVariable Integer tid,
            @Valid @RequestBody OfficeRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        OfficeResponse response = officeService.createOffice(tid, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Updates an existing office.
     * Validates tenant isolation before allowing update.
     *
     * @param tid         The tenant ID from path
     * @param id          The office ID
     * @param request     The office update request
     * @param userDetails The authenticated user details
     * @return 200 OK with updated office response
     */
    @PatchMapping("/{id}")
    public ResponseEntity<OfficeResponse> updateOffice(
            @PathVariable Integer tid,
            @PathVariable Integer id,
            @Valid @RequestBody OfficeRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        OfficeResponse response = officeService.updateOffice(tid, id, request);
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
