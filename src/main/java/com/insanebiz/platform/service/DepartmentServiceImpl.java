package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.DepartmentRequest;
import com.insanebiz.platform.dto.response.DepartmentResponse;
import com.insanebiz.platform.entity.Department;
import com.insanebiz.platform.entity.RecordStatus;
import com.insanebiz.platform.exception.BusinessException;
import com.insanebiz.platform.exception.ResourceNotFoundException;
import com.insanebiz.platform.exception.TenantAccessDeniedException;
import com.insanebiz.platform.repository.DepartmentRepository;
import com.insanebiz.platform.security.TenantContext;
import com.insanebiz.platform.util.AuditLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of DepartmentService.
 * Manages department creation, retrieval, and updates with tenant isolation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final AuditLogger auditLogger;

    // Valid module names for validation
    private static final List<String> VALID_MODULES = Arrays.asList(
            "HRMS", "CRM", "LEADS", "PROJECTS", "ASSETS", "EXPENSES"
    );

    @Override
    @Transactional
    public DepartmentResponse createDepartment(Integer tenantId, DepartmentRequest request) {
        log.info("Creating department with code {} for tenant {}", request.getCode(), tenantId);

        // Validate tenant access
        validateTenantAccess(tenantId);

        // Validate unique code within tenant
        departmentRepository.findByTenantIdAndCode(tenantId, request.getCode())
                .ifPresent(existing -> {
                    throw new BusinessException(
                            "DUPLICATE_DEPARTMENT_CODE",
                            "Department code " + request.getCode() + " already exists for this tenant"
                    );
                });

        // Validate module names
        validateModuleNames(request.getModuleAccess());

        // Create department entity
        Department department = new Department();
        department.setTenantId(tenantId);
        department.setName(request.getName());
        department.setCode(request.getCode());
        department.setModuleAccess(request.getModuleAccess());
        department.setStatus(RecordStatus.ACTIVE);

        Department savedDepartment = departmentRepository.save(department);
        log.info("Department created with ID: {}", savedDepartment.getId());

        // Log audit entry
        auditLogger.logCreate(
                tenantId,
                "Department",
                savedDepartment.getId().toString(),
                savedDepartment,
                getCurrentUserId(),
                "Department created"
        );

        return mapToResponse(savedDepartment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getDepartments(Integer tenantId, RecordStatus status) {
        log.debug("Retrieving departments for tenant {} with status {}", tenantId, status);

        // Validate tenant access
        validateTenantAccess(tenantId);

        List<Department> departments;
        if (status != null) {
            departments = departmentRepository.findByTenantIdAndStatus(tenantId, status);
        } else {
            // If no status filter, get all departments for tenant
            departments = departmentRepository.findAll().stream()
                    .filter(dept -> dept.getTenantId().equals(tenantId))
                    .collect(Collectors.toList());
        }

        return departments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DepartmentResponse updateDepartment(Integer tenantId, Integer departmentId, DepartmentRequest request) {
        log.info("Updating department {} for tenant {}", departmentId, tenantId);

        // Validate tenant access
        validateTenantAccess(tenantId);

        // Find existing department
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with ID: " + departmentId
                ));

        // Validate tenant ownership
        if (!department.getTenantId().equals(tenantId)) {
            throw new TenantAccessDeniedException(
                    "Department " + departmentId + " does not belong to tenant " + tenantId
            );
        }

        // Store old values for audit
        Department oldDepartment = new Department();
        oldDepartment.setName(department.getName());
        oldDepartment.setCode(department.getCode());
        oldDepartment.setModuleAccess(department.getModuleAccess());

        // Check if code is being changed and validate uniqueness
        if (!department.getCode().equals(request.getCode())) {
            departmentRepository.findByTenantIdAndCode(tenantId, request.getCode())
                    .ifPresent(existing -> {
                        throw new BusinessException(
                                "DUPLICATE_DEPARTMENT_CODE",
                                "Department code " + request.getCode() + " already exists for this tenant"
                        );
                    });
            department.setCode(request.getCode());
        }

        // Validate module names
        validateModuleNames(request.getModuleAccess());

        // Update department fields
        department.setName(request.getName());
        department.setModuleAccess(request.getModuleAccess());

        Department updatedDepartment = departmentRepository.save(department);
        log.info("Department {} updated successfully", departmentId);

        // Log audit entry
        auditLogger.logUpdate(
                tenantId,
                "Department",
                departmentId.toString(),
                oldDepartment,
                updatedDepartment,
                getCurrentUserId(),
                "Department updated"
        );

        return mapToResponse(updatedDepartment);
    }

    /**
     * Validates that all module names are valid.
     */
    private void validateModuleNames(List<String> moduleNames) {
        if (moduleNames == null || moduleNames.isEmpty()) {
            throw new BusinessException(
                    "INVALID_MODULE_ACCESS",
                    "Module access list cannot be empty"
            );
        }

        for (String moduleName : moduleNames) {
            if (!VALID_MODULES.contains(moduleName)) {
                throw new BusinessException(
                        "INVALID_MODULE",
                        "Invalid module name: " + moduleName +
                        ". Valid modules are: " + String.join(", ", VALID_MODULES)
                );
            }
        }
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
     * Maps Department entity to DepartmentResponse DTO.
     */
    private DepartmentResponse mapToResponse(Department department) {
        DepartmentResponse response = new DepartmentResponse();
        response.setId(department.getId());
        response.setTenantId(department.getTenantId());
        response.setName(department.getName());
        response.setCode(department.getCode());
        response.setModuleAccess(department.getModuleAccess());
        response.setStatus(department.getStatus());
        response.setCreatedAt(department.getCreatedAt());
        response.setUpdatedAt(department.getUpdatedAt());
        return response;
    }
}
