package com.insanebiz.platform.controller;

import com.insanebiz.platform.dto.request.RoleRequest;
import com.insanebiz.platform.dto.response.RoleResponse;
import com.insanebiz.platform.entity.RecordStatus;
import com.insanebiz.platform.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Role controller for SuperAdmin operations.
 * Handles global role management across all tenants.
 * All endpoints require SUPER_ADMIN role.
 */
@RestController
@RequestMapping("/api/v1/admin/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    /**
     * Creates a new global role.
     * Roles are shared across all tenants.
     *
     * @param request The role creation request
     * @return 201 Created with role response
     */
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<RoleResponse> createRole(@Valid @RequestBody RoleRequest request) {
        RoleResponse response = roleService.createRole(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves all roles.
     * Optionally filtered by status.
     *
     * @param status Optional status filter (ACTIVE or INACTIVE)
     * @return 200 OK with list of role responses
     */
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<RoleResponse>> getAllRoles(
            @RequestParam(required = false) RecordStatus status) {
        List<RoleResponse> roles = roleService.getRoles(status);
        return ResponseEntity.ok(roles);
    }
}
