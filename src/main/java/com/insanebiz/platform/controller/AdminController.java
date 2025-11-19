package com.insanebiz.platform.controller;

import com.insanebiz.platform.dto.request.ProvisionTenantRequest;
import com.insanebiz.platform.dto.request.TenantConfigRequest;
import com.insanebiz.platform.dto.response.TenantResponse;
import com.insanebiz.platform.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin controller for SuperAdmin operations.
 * Handles tenant provisioning and management across all tenants.
 * All endpoints require SUPER_ADMIN role.
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TenantService tenantService;

    /**
     * Provisions a new tenant with master admin.
     * Creates tenant, initializes sequence, creates head office (if multi-office enabled),
     * and creates master admin employee and user.
     *
     * @param request The tenant provisioning request
     * @return 201 Created with tenant response
     */
    @PostMapping("/tenants")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<TenantResponse> provisionTenant(
            @Valid @RequestBody ProvisionTenantRequest request) {
        TenantResponse response = tenantService.provisionTenant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves all tenants.
     * SuperAdmin can view all tenants in the system.
     *
     * @return 200 OK with list of tenant responses
     */
    @GetMapping("/tenants")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<TenantResponse>> getAllTenants() {
        List<TenantResponse> tenants = tenantService.getAllTenants();
        return ResponseEntity.ok(tenants);
    }

    /**
     * Retrieves a specific tenant by ID.
     * SuperAdmin can view any tenant details.
     *
     * @param id The tenant ID
     * @return 200 OK with tenant response
     */
    @GetMapping("/tenants/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<TenantResponse> getTenant(@PathVariable Integer id) {
        TenantResponse response = tenantService.getTenant(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Updates tenant configuration.
     * SuperAdmin can update configuration for any tenant.
     *
     * @param id      The tenant ID
     * @param request The configuration update request
     * @return 200 OK with updated tenant response
     */
    @PatchMapping("/tenants/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<TenantResponse> updateTenantConfig(
            @PathVariable Integer id,
            @Valid @RequestBody TenantConfigRequest request) {
        TenantResponse response = tenantService.updateTenantConfig(id, request);
        return ResponseEntity.ok(response);
    }
}
