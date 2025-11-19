package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.CreateAuthorizerRequest;
import com.insanebiz.platform.dto.response.AuthorizerResponse;
import com.insanebiz.platform.entity.*;
import com.insanebiz.platform.exception.BusinessException;
import com.insanebiz.platform.exception.EmployeeNotFoundException;
import com.insanebiz.platform.exception.ResourceNotFoundException;
import com.insanebiz.platform.repository.AuthorizerRepository;
import com.insanebiz.platform.repository.DepartmentRepository;
import com.insanebiz.platform.repository.DesignationRepository;
import com.insanebiz.platform.repository.EmployeeRepository;
import com.insanebiz.platform.util.AuditLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of AuthorizerService.
 * Manages explicit approval authorities for employees.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthorizerServiceImpl implements AuthorizerService {

    private final AuthorizerRepository authorizerRepository;
    private final EmployeeRepository employeeRepository;
    private final DesignationRepository designationRepository;
    private final DepartmentRepository departmentRepository;
    private final AuditLogger auditLogger;

    @Override
    @Transactional
    public AuthorizerResponse createAuthorizer(Integer tenantId, CreateAuthorizerRequest request, Integer performedBy) {
        log.info("Creating authorizer for employee {} in tenant {} with approval type {}", 
                 request.getEmployeeId(), tenantId, request.getApprovalType());

        // Validate employee exists and is active
        Employee employee = employeeRepository.findByIdAndTenantId(request.getEmployeeId(), tenantId)
                .orElseThrow(() -> new EmployeeNotFoundException(tenantId, request.getEmployeeId()));

        if (employee.getStatus() != EmployeeStatus.ACTIVE) {
            throw new BusinessException("INACTIVE_EMPLOYEE", 
                    "Cannot create authorizer for inactive employee");
        }

        // Validate effectiveFrom is not after effectiveTo
        if (request.getEffectiveTo() != null && 
            request.getEffectiveFrom().isAfter(request.getEffectiveTo())) {
            throw new BusinessException("INVALID_DATE_RANGE", 
                    "Effective from date cannot be after effective to date");
        }

        // Check for existing active authorizer with same tenant, employee, and approval type
        Optional<Authorizer> existingAuthorizer = authorizerRepository
                .findActiveByTenantIdAndEmployeeIdAndApprovalType(
                        tenantId, 
                        request.getEmployeeId(), 
                        request.getApprovalType(), 
                        LocalDate.now());

        if (existingAuthorizer.isPresent()) {
            throw new BusinessException("DUPLICATE_AUTHORIZER",
                    "Active authorizer already exists for employee " + request.getEmployeeId() + 
                    " with approval type " + request.getApprovalType());
        }

        // Create authorizer entity
        Authorizer authorizer = new Authorizer();
        authorizer.setTenantId(tenantId);
        authorizer.setEmployeeId(request.getEmployeeId());
        authorizer.setApprovalType(request.getApprovalType());
        authorizer.setEffectiveFrom(request.getEffectiveFrom());
        authorizer.setEffectiveTo(request.getEffectiveTo());
        authorizer.setStatus(RecordStatus.ACTIVE);

        // Set optional designation and department if provided
        if (request.getDesignationId() != null) {
            Designation designation = designationRepository.findById(request.getDesignationId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Designation with ID " + request.getDesignationId() + " not found"));
            authorizer.setDesignation(designation);
        }

        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Department with ID " + request.getDepartmentId() + " not found"));
            authorizer.setDepartment(department);
        }

        // Save authorizer
        Authorizer savedAuthorizer = authorizerRepository.save(authorizer);

        // Log audit entry
        Map<String, Object> auditData = new HashMap<>();
        auditData.put("authorizerId", savedAuthorizer.getId());
        auditData.put("employeeId", savedAuthorizer.getEmployeeId());
        auditData.put("approvalType", savedAuthorizer.getApprovalType().name());
        auditData.put("effectiveFrom", savedAuthorizer.getEffectiveFrom().toString());
        if (savedAuthorizer.getEffectiveTo() != null) {
            auditData.put("effectiveTo", savedAuthorizer.getEffectiveTo().toString());
        }

        auditLogger.logCreate(
                tenantId,
                "Authorizer",
                savedAuthorizer.getId().toString(),
                auditData,
                performedBy,
                "Authorizer created for employee " + employee.getEmployeeIdGenerated()
        );

        log.info("Successfully created authorizer {} for employee {} in tenant {}", 
                 savedAuthorizer.getId(), request.getEmployeeId(), tenantId);

        return mapToResponse(savedAuthorizer, employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuthorizerResponse> getActiveAuthorizers(Integer tenantId, ApprovalType approvalType) {
        log.info("Retrieving active authorizers for tenant {} with approval type {}", tenantId, approvalType);

        List<Authorizer> authorizers;
        
        if (approvalType != null) {
            authorizers = authorizerRepository.findActiveByTenantIdAndApprovalType(
                    tenantId, approvalType, LocalDate.now());
        } else {
            // If no approval type specified, get all active authorizers for the tenant
            authorizers = authorizerRepository.findAll().stream()
                    .filter(a -> a.getTenantId().equals(tenantId))
                    .filter(a -> a.getStatus() == RecordStatus.ACTIVE)
                    .filter(a -> !a.getEffectiveFrom().isAfter(LocalDate.now()))
                    .filter(a -> a.getEffectiveTo() == null || !a.getEffectiveTo().isBefore(LocalDate.now()))
                    .collect(Collectors.toList());
        }

        return authorizers.stream()
                .map(authorizer -> {
                    Employee employee = employeeRepository.findById(authorizer.getEmployeeId())
                            .orElse(null);
                    return mapToResponse(authorizer, employee);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deactivateAuthorizer(Integer tenantId, Long authorizerId, Integer performedBy) {
        log.info("Deactivating authorizer {} in tenant {}", authorizerId, tenantId);

        Authorizer authorizer = authorizerRepository.findById(authorizerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authorizer with ID " + authorizerId + " not found"));

        // Validate tenant isolation
        if (!authorizer.getTenantId().equals(tenantId)) {
            throw new ResourceNotFoundException(
                    "Authorizer with ID " + authorizerId + " not found in tenant " + tenantId);
        }

        // Capture old state for audit
        Map<String, Object> oldState = new HashMap<>();
        oldState.put("authorizerId", authorizer.getId());
        oldState.put("status", authorizer.getStatus().name());
        oldState.put("employeeId", authorizer.getEmployeeId());
        oldState.put("approvalType", authorizer.getApprovalType().name());

        // Set status to INACTIVE
        authorizer.setStatus(RecordStatus.INACTIVE);
        authorizerRepository.save(authorizer);

        // Capture new state for audit
        Map<String, Object> newState = new HashMap<>();
        newState.put("authorizerId", authorizer.getId());
        newState.put("status", authorizer.getStatus().name());

        // Log audit entry
        auditLogger.logUpdate(
                tenantId,
                "Authorizer",
                authorizerId.toString(),
                oldState,
                newState,
                performedBy,
                "Authorizer deactivated"
        );

        log.info("Successfully deactivated authorizer {} in tenant {}", authorizerId, tenantId);
    }

    /**
     * Maps Authorizer entity to AuthorizerResponse DTO.
     */
    private AuthorizerResponse mapToResponse(Authorizer authorizer, Employee employee) {
        AuthorizerResponse response = new AuthorizerResponse();
        response.setId(authorizer.getId());
        response.setTenantId(authorizer.getTenantId());
        response.setApprovalType(authorizer.getApprovalType());
        response.setEffectiveFrom(authorizer.getEffectiveFrom());
        response.setEffectiveTo(authorizer.getEffectiveTo());
        response.setStatus(authorizer.getStatus());
        response.setCreatedAt(authorizer.getCreatedAt());
        response.setUpdatedAt(authorizer.getUpdatedAt());

        // Set employee details
        if (employee != null) {
            AuthorizerResponse.EmployeeDetails employeeDetails = new AuthorizerResponse.EmployeeDetails();
            employeeDetails.setId(employee.getId());
            employeeDetails.setEmployeeIdGenerated(employee.getEmployeeIdGenerated());
            employeeDetails.setFirstName(employee.getFirstName());
            employeeDetails.setLastName(employee.getLastName());
            employeeDetails.setEmail(employee.getEmail());
            response.setEmployee(employeeDetails);
        }

        // Set designation name if available
        if (authorizer.getDesignation() != null) {
            response.setDesignationName(authorizer.getDesignation().getName());
        }

        // Set department name if available
        if (authorizer.getDepartment() != null) {
            response.setDepartmentName(authorizer.getDepartment().getName());
        }

        return response;
    }
}
