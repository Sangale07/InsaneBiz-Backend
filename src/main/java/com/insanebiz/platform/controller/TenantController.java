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
 * REST controller for tenant management operations.
 * Handles tenant provisioning, configuration, and retrieval.
 */
@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    /**
     * Provisions a new tenant with master admin account.
     * SuperAdmin only operation.
     *
     * @param request The tenant provisioning request
     * @return 201 CREATED with tenant response
     */
    @PostMapping("/provision")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<TenantResponse> provisionTenant(@Valid @RequestBody ProvisionTenantRequest request) {
        TenantResponse response = tenantService.provisionTenant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves all tenants.
     * SuperAdmin only operation.
     *
     * @return 200 OK with list of tenants
     */
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<TenantResponse>> getAllTenants() {
        List<TenantResponse> tenants = tenantService.getAllTenants();
        return ResponseEntity.ok(tenants);
    }

    /**
     * Retrieves a specific tenant by ID.
     * SuperAdmin can access any tenant, others can only access their own.
     *
     * @param tenantId The tenant ID
     * @return 200 OK with tenant response
     */
    @GetMapping("/{tenantId}")
    public ResponseEntity<TenantResponse> getTenant(@PathVariable Integer tenantId) {
        TenantResponse response = tenantService.getTenant(tenantId);
        return ResponseEntity.ok(response);
    }

    /**
     * Updates tenant configuration.
     * SuperAdmin or MasterAdmin of the tenant can update.
     *
     * @param tenantId The tenant ID
     * @param request  The configuration update request
     * @return 200 OK with updated tenant response
     */
    @PutMapping("/{tenantId}/config")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MASTER_ADMIN')")
    public ResponseEntity<TenantResponse> updateTenantConfig(
            @PathVariable Integer tenantId,
            @Valid @RequestBody TenantConfigRequest request) {
        TenantResponse response = tenantService.updateTenantConfig(tenantId, request);
        return ResponseEntity.ok(response);
    }
}
