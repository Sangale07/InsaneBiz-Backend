package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.DesignationPermissionRequest;
import com.insanebiz.platform.dto.request.DesignationRequest;
import com.insanebiz.platform.dto.response.DepartmentResponse;
import com.insanebiz.platform.dto.response.DesignationPermissionResponse;
import com.insanebiz.platform.dto.response.DesignationResponse;
import com.insanebiz.platform.dto.response.RoleResponse;
import com.insanebiz.platform.entity.*;
import com.insanebiz.platform.exception.BusinessException;
import com.insanebiz.platform.exception.ResourceNotFoundException;
import com.insanebiz.platform.exception.TenantAccessDeniedException;
import com.insanebiz.platform.repository.DepartmentRepository;
import com.insanebiz.platform.repository.DesignationModulePermissionRepository;
import com.insanebiz.platform.repository.DesignationRepository;
import com.insanebiz.platform.repository.RoleRepository;
import com.insanebiz.platform.security.TenantContext;
import com.insanebiz.platform.util.AuditLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of DesignationService.
 * Manages designation creation, retrieval, and permission management with tenant isolation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DesignationServiceImpl implements DesignationService {

    private final DesignationRepository designationRepository;
    private final DepartmentRepository departmentRepository;
    private final RoleRepository roleRepository;
    private final DesignationModulePermissionRepository permissionRepository;
    private final AuditLogger auditLogger;
    private final PermissionService permissionService;

    @Override
    @Transactional
    public DesignationResponse createDesignation(Integer tenantId, DesignationRequest request) {
        log.info("Creating designation {} for tenant {}", request.getName(), tenantId);

        // Validate tenant access
        validateTenantAccess(tenantId);

        // Validate department exists and is active
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with ID: " + request.getDepartmentId()
                ));

        if (!department.getTenantId().equals(tenantId)) {
            throw new TenantAccessDeniedException(
                    "Department " + request.getDepartmentId() + " does not belong to tenant " + tenantId
            );
        }

        if (department.getStatus() != RecordStatus.ACTIVE) {
            throw new BusinessException(
                    "INACTIVE_DEPARTMENT",
                    "Department " + department.getName() + " is not active"
            );
        }

        // Validate role exists and is active
        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Role not found with ID: " + request.getRoleId()
                ));

        if (role.getStatus() != RecordStatus.ACTIVE) {
            throw new BusinessException(
                    "INACTIVE_ROLE",
                    "Role " + role.getName() + " is not active"
            );
        }

        // Create designation entity
        Designation designation = new Designation();
        designation.setTenantId(tenantId);
        designation.setDepartment(department);
        designation.setRole(role);
        designation.setName(request.getName());
        designation.setStatus(RecordStatus.ACTIVE);

        Designation savedDesignation = designationRepository.save(designation);
        log.info("Designation created with ID: {}", savedDesignation.getId());

        // Seed designation module permissions from department module access
        seedDesignationPermissions(tenantId, savedDesignation, department, role);

        // Log audit entry
        auditLogger.logCreate(
                tenantId,
                "Designation",
                savedDesignation.getId().toString(),
                savedDesignation,
                getCurrentUserId(),
                "Designation created with auto-seeded permissions"
        );

        return mapToResponse(savedDesignation, department, role);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DesignationResponse> getDesignations(Integer tenantId) {
        log.debug("Retrieving designations for tenant {}", tenantId);

        // Validate tenant access
        validateTenantAccess(tenantId);

        List<Designation> designations = designationRepository.findAll().stream()
                .filter(d -> d.getTenantId().equals(tenantId))
                .collect(Collectors.toList());

        return designations.stream()
                .map(d -> mapToResponse(d, d.getDepartment(), d.getRole()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DesignationPermissionResponse> getDesignationPermissions(Integer tenantId, Integer designationId) {
        log.debug("Retrieving permissions for designation {} in tenant {}", designationId, tenantId);

        // Validate tenant access
        validateTenantAccess(tenantId);

        // Validate designation exists and belongs to tenant
        Designation designation = designationRepository.findById(designationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Designation not found with ID: " + designationId
                ));

        if (!designation.getTenantId().equals(tenantId)) {
            throw new TenantAccessDeniedException(
                    "Designation " + designationId + " does not belong to tenant " + tenantId
            );
        }

        List<DesignationModulePermission> permissions = 
                permissionRepository.findByTenantIdAndDesignationId(tenantId, designationId);

        return permissions.stream()
                .map(this::mapPermissionToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public List<DesignationPermissionResponse> updateDesignationPermissions(
            Integer tenantId, 
            Integer designationId, 
            List<DesignationPermissionRequest> permissions) {
        
        log.info("Updating permissions for designation {} in tenant {}", designationId, tenantId);

        // Validate tenant access
        validateTenantAccess(tenantId);

        // Validate designation exists and belongs to tenant
        Designation designation = designationRepository.findById(designationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Designation not found with ID: " + designationId
                ));

        if (!designation.getTenantId().equals(tenantId)) {
            throw new TenantAccessDeniedException(
                    "Designation " + designationId + " does not belong to tenant " + tenantId
            );
        }

        List<DesignationModulePermission> updatedPermissions = new ArrayList<>();

        for (DesignationPermissionRequest permRequest : permissions) {
            // Find or create permission record
            DesignationModulePermission permission = permissionRepository
                    .findByTenantIdAndDesignationIdAndModuleName(tenantId, designationId, permRequest.getModuleName())
                    .orElseGet(() -> {
                        DesignationModulePermission newPerm = new DesignationModulePermission();
                        newPerm.setTenantId(tenantId);
                        newPerm.setDesignationId(designationId);
                        newPerm.setModuleName(permRequest.getModuleName());
                        return newPerm;
                    });

            // Store old values for audit
            DesignationModulePermission oldPermission = new DesignationModulePermission();
            oldPermission.setCanView(permission.getCanView());
            oldPermission.setCanCreate(permission.getCanCreate());
            oldPermission.setCanEdit(permission.getCanEdit());
            oldPermission.setCanApply(permission.getCanApply());
            oldPermission.setCanPrint(permission.getCanPrint());
            oldPermission.setCanApprove(permission.getCanApprove());

            // Update permission flags
            permission.setCanView(permRequest.getCanView());
            permission.setCanCreate(permRequest.getCanCreate());
            permission.setCanEdit(permRequest.getCanEdit());
            permission.setCanApply(permRequest.getCanApply());
            permission.setCanPrint(permRequest.getCanPrint());
            permission.setCanApprove(permRequest.getCanApprove());

            DesignationModulePermission savedPermission = permissionRepository.save(permission);
            updatedPermissions.add(savedPermission);

            // Log audit entry for each permission change
            auditLogger.logUpdate(
                    tenantId,
                    "DesignationModulePermission",
                    savedPermission.getId().toString(),
                    oldPermission,
                    savedPermission,
                    getCurrentUserId(),
                    "Designation permission updated for module: " + permRequest.getModuleName()
            );
        }

        log.info("Updated {} permissions for designation {}", updatedPermissions.size(), designationId);
        
        // Invalidate permission cache for all employees with this designation
        permissionService.invalidatePermissionCache(tenantId, designationId);
        log.info("Permission cache invalidated for designation {}", designationId);

        return updatedPermissions.stream()
                .map(this::mapPermissionToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Seeds designation module permissions based on department module access and role approval flags.
     */
    private void seedDesignationPermissions(Integer tenantId, Designation designation, 
                                           Department department, Role role) {
        log.debug("Seeding permissions for designation {} from department {}", 
                designation.getId(), department.getId());

        List<String> moduleAccess = department.getModuleAccess();
        if (moduleAccess == null || moduleAccess.isEmpty()) {
            log.warn("Department {} has no module access defined", department.getId());
            return;
        }

        for (String moduleName : moduleAccess) {
            DesignationModulePermission permission = new DesignationModulePermission();
            permission.setTenantId(tenantId);
            permission.setDesignationId(designation.getId());
            permission.setModuleName(moduleName);

            // Set default permission flags based on role approval flags
            // Basic view and create access for all modules
            permission.setCanView(true);
            permission.setCanCreate(true);
            permission.setCanEdit(true);
            permission.setCanApply(true);
            permission.setCanPrint(true);

            // Set approval flag based on role's approval capabilities
            // This is a simplified logic - in real implementation, you might have module-specific logic
            boolean canApprove = role.getCanApproveLeave() || 
                               role.getCanApproveAsset() || 
                               role.getCanApproveReimbursement() || 
                               role.getCanApproveTravel();
            permission.setCanApprove(canApprove);

            permissionRepository.save(permission);
        }

        log.info("Seeded {} permissions for designation {}", moduleAccess.size(), designation.getId());
    }

    /**
     * Validates tenant access for non-SuperAdmin users.
     */
    private void validateTenantAccess(Integer tenantId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return; // Let Spring Security handle authentication
        }

        // SuperAdmin can access all tenants
        if (authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_SUPER_ADMIN"))) {
            return;
        }

        // For other users, validate tenant ID matches
        Integer contextTenantId = TenantContext.getTenantId();
        if (contextTenantId == null || !contextTenantId.equals(tenantId)) {
            throw new TenantAccessDeniedException(
                    "Access denied to tenant: " + tenantId
            );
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
     * Maps Designation entity to DesignationResponse DTO.
     */
    private DesignationResponse mapToResponse(Designation designation, Department department, Role role) {
        DesignationResponse response = new DesignationResponse();
        response.setId(designation.getId());
        response.setTenantId(designation.getTenantId());
        response.setName(designation.getName());
        response.setStatus(designation.getStatus());
        response.setCreatedAt(designation.getCreatedAt());
        response.setUpdatedAt(designation.getUpdatedAt());

        // Map department
        DepartmentResponse deptResponse = new DepartmentResponse();
        deptResponse.setId(department.getId());
        deptResponse.setTenantId(department.getTenantId());
        deptResponse.setName(department.getName());
        deptResponse.setCode(department.getCode());
        deptResponse.setModuleAccess(department.getModuleAccess());
        deptResponse.setStatus(department.getStatus());
        response.setDepartment(deptResponse);

        // Map role
        RoleResponse roleResponse = new RoleResponse();
        roleResponse.setId(role.getId());
        roleResponse.setName(role.getName());
        roleResponse.setHierarchyLevel(role.getHierarchyLevel());
        roleResponse.setCanApproveLeave(role.getCanApproveLeave());
        roleResponse.setCanApproveAsset(role.getCanApproveAsset());
        roleResponse.setCanApproveReimbursement(role.getCanApproveReimbursement());
        roleResponse.setCanApproveTravel(role.getCanApproveTravel());
        roleResponse.setStatus(role.getStatus());
        response.setRole(roleResponse);

        return response;
    }

    /**
     * Maps DesignationModulePermission entity to DesignationPermissionResponse DTO.
     */
    private DesignationPermissionResponse mapPermissionToResponse(DesignationModulePermission permission) {
        DesignationPermissionResponse response = new DesignationPermissionResponse();
        response.setId(permission.getId().longValue());
        response.setTenantId(permission.getTenantId());
        response.setDesignationId(permission.getDesignationId());
        response.setModuleName(permission.getModuleName());
        response.setCanView(permission.getCanView());
        response.setCanCreate(permission.getCanCreate());
        response.setCanEdit(permission.getCanEdit());
        response.setCanApply(permission.getCanApply());
        response.setCanPrint(permission.getCanPrint());
        response.setCanApprove(permission.getCanApprove());
        return response;
    }
}
