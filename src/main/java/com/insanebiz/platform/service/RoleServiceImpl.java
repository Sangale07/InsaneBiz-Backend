package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.RoleRequest;
import com.insanebiz.platform.dto.response.RoleResponse;
import com.insanebiz.platform.entity.RecordStatus;
import com.insanebiz.platform.entity.Role;
import com.insanebiz.platform.exception.AuthorizationException;
import com.insanebiz.platform.exception.BusinessException;
import com.insanebiz.platform.exception.ResourceNotFoundException;
import com.insanebiz.platform.repository.RoleRepository;
import com.insanebiz.platform.util.AuditLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of RoleService.
 * Manages global role creation, retrieval, and updates.
 * All operations require SuperAdmin access.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final AuditLogger auditLogger;

    @Override
    @Transactional
    public RoleResponse createRole(RoleRequest request) {
        log.info("Creating role with name: {}", request.getName());

        // Validate SuperAdmin access
        validateSuperAdminAccess();

        // Validate unique name globally
        roleRepository.findAll().stream()
                .filter(role -> role.getName().equalsIgnoreCase(request.getName()))
                .findFirst()
                .ifPresent(existing -> {
                    throw new BusinessException(
                            "DUPLICATE_ROLE_NAME",
                            "Role name " + request.getName() + " already exists"
                    );
                });

        // Create role entity
        Role role = new Role();
        role.setName(request.getName());
        role.setHierarchyLevel(request.getHierarchyLevel());
        role.setCanApproveLeave(request.getCanApproveLeave() != null ? request.getCanApproveLeave() : false);
        role.setCanApproveAsset(request.getCanApproveAsset() != null ? request.getCanApproveAsset() : false);
        role.setCanApproveReimbursement(request.getCanApproveReimbursement() != null ? request.getCanApproveReimbursement() : false);
        role.setCanApproveTravel(request.getCanApproveTravel() != null ? request.getCanApproveTravel() : false);
        role.setStatus(RecordStatus.ACTIVE);

        Role savedRole = roleRepository.save(role);
        log.info("Role created with ID: {}", savedRole.getId());

        // Log audit entry (no tenant ID for global roles)
        auditLogger.logCreate(
                null,
                "Role",
                savedRole.getId().toString(),
                savedRole,
                getCurrentUserId(),
                "Role created"
        );

        return mapToResponse(savedRole);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> getRoles(RecordStatus status) {
        log.debug("Retrieving roles with status {}", status);

        List<Role> roles;
        if (status != null) {
            roles = roleRepository.findByStatus(status);
        } else {
            roles = roleRepository.findAll();
        }

        return roles.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RoleResponse updateRole(Integer roleId, RoleRequest request) {
        log.info("Updating role {}", roleId);

        // Validate SuperAdmin access
        validateSuperAdminAccess();

        // Find existing role
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Role not found with ID: " + roleId
                ));

        // Store old values for audit
        Role oldRole = new Role();
        oldRole.setName(role.getName());
        oldRole.setHierarchyLevel(role.getHierarchyLevel());
        oldRole.setCanApproveLeave(role.getCanApproveLeave());
        oldRole.setCanApproveAsset(role.getCanApproveAsset());
        oldRole.setCanApproveReimbursement(role.getCanApproveReimbursement());
        oldRole.setCanApproveTravel(role.getCanApproveTravel());

        // Check if name is being changed and validate uniqueness
        if (!role.getName().equalsIgnoreCase(request.getName())) {
            roleRepository.findAll().stream()
                    .filter(r -> r.getName().equalsIgnoreCase(request.getName()) && !r.getId().equals(roleId))
                    .findFirst()
                    .ifPresent(existing -> {
                        throw new BusinessException(
                                "DUPLICATE_ROLE_NAME",
                                "Role name " + request.getName() + " already exists"
                        );
                    });
            role.setName(request.getName());
        }

        // Update role fields
        role.setHierarchyLevel(request.getHierarchyLevel());
        role.setCanApproveLeave(request.getCanApproveLeave() != null ? request.getCanApproveLeave() : false);
        role.setCanApproveAsset(request.getCanApproveAsset() != null ? request.getCanApproveAsset() : false);
        role.setCanApproveReimbursement(request.getCanApproveReimbursement() != null ? request.getCanApproveReimbursement() : false);
        role.setCanApproveTravel(request.getCanApproveTravel() != null ? request.getCanApproveTravel() : false);

        Role updatedRole = roleRepository.save(role);
        log.info("Role {} updated successfully", roleId);

        // Log audit entry
        auditLogger.logUpdate(
                null,
                "Role",
                roleId.toString(),
                oldRole,
                updatedRole,
                getCurrentUserId(),
                "Role updated"
        );

        return mapToResponse(updatedRole);
    }

    /**
     * Validates that the current user has SuperAdmin access.
     */
    private void validateSuperAdminAccess() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthorizationException("AUTHENTICATION_REQUIRED", "Authentication required");
        }

        // Check if user has SuperAdmin role
        boolean isSuperAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_SUPER_ADMIN"));

        if (!isSuperAdmin) {
            throw new AuthorizationException("SUPER_ADMIN_REQUIRED", "SuperAdmin access required for role management");
        }
    }

    /**
     * Gets the current user ID from security context.
     */
    private Integer getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails) {
            // This is a simplified approach - in real implementation, extract user ID from UserDetails
            return null;
        }
        return null;
    }

    /**
     * Maps Role entity to RoleResponse DTO.
     */
    private RoleResponse mapToResponse(Role role) {
        RoleResponse response = new RoleResponse();
        response.setId(role.getId());
        response.setName(role.getName());
        response.setHierarchyLevel(role.getHierarchyLevel());
        response.setCanApproveLeave(role.getCanApproveLeave());
        response.setCanApproveAsset(role.getCanApproveAsset());
        response.setCanApproveReimbursement(role.getCanApproveReimbursement());
        response.setCanApproveTravel(role.getCanApproveTravel());
        response.setStatus(role.getStatus());
        response.setCreatedAt(role.getCreatedAt());
        response.setUpdatedAt(role.getUpdatedAt());
        return response;
    }
}
