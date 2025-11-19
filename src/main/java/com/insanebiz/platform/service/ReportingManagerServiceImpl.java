package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.AssignManagerRequest;
import com.insanebiz.platform.dto.response.ReportingManagerResponse;
import com.insanebiz.platform.entity.*;
import com.insanebiz.platform.exception.BusinessException;
import com.insanebiz.platform.exception.CircularReportingException;
import com.insanebiz.platform.exception.EmployeeNotFoundException;
import com.insanebiz.platform.repository.*;
import com.insanebiz.platform.security.TenantContext;
import com.insanebiz.platform.util.AuditLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

/**
 * Implementation of ReportingManagerService.
 * Handles manager assignment with cycle detection, history tracking, and auto-authorizer creation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportingManagerServiceImpl implements ReportingManagerService {

    private final ReportingManagerRepository reportingManagerRepository;
    private final EmployeeRepository employeeRepository;
    private final TenantRepository tenantRepository;
    private final AuthorizerRepository authorizerRepository;
    private final AuditLogger auditLogger;

    @Override
    @Transactional
    public ReportingManagerResponse assignManager(Integer tenantId, AssignManagerRequest request) {
        log.info("Assigning manager {} to employee {} in tenant {}", 
                request.getManagerId(), request.getEmployeeId(), tenantId);

        // Validate employee exists and is active
        Employee employee = employeeRepository.findByIdAndTenantId(request.getEmployeeId(), tenantId)
                .orElseThrow(() -> new EmployeeNotFoundException(tenantId, request.getEmployeeId()));

        if (employee.getStatus() != EmployeeStatus.ACTIVE) {
            throw new BusinessException("INACTIVE_EMPLOYEE", 
                    "Cannot assign manager to inactive employee");
        }

        // Validate manager exists and is active in same tenant
        Employee manager = employeeRepository.findByIdAndTenantId(request.getManagerId(), tenantId)
                .orElseThrow(() -> new EmployeeNotFoundException(tenantId, request.getManagerId()));

        if (manager.getStatus() != EmployeeStatus.ACTIVE) {
            throw new BusinessException("INACTIVE_MANAGER", 
                    "Cannot assign inactive employee as manager");
        }

        // Run cycle detection validation
        validateNoCycle(tenantId, request.getEmployeeId(), request.getManagerId());

        LocalDate today = LocalDate.now();
        Long oldManagerId = null;

        // Deactivate previous active ReportingManager record
        Optional<ReportingManager> existingManager = reportingManagerRepository
                .findActiveByTenantIdAndEmployeeId(tenantId, request.getEmployeeId(), today);

        if (existingManager.isPresent()) {
            ReportingManager oldMapping = existingManager.get();
            oldManagerId = oldMapping.getManagerId();
            oldMapping.setStatus(RecordStatus.INACTIVE);
            oldMapping.setEffectiveTo(today);
            reportingManagerRepository.save(oldMapping);
            log.debug("Deactivated previous manager mapping ID {} for employee {}", 
                    oldMapping.getId(), request.getEmployeeId());
        }

        // Create new ReportingManager record
        ReportingManager newMapping = new ReportingManager();
        newMapping.setTenantId(tenantId);
        newMapping.setEmployeeId(request.getEmployeeId());
        newMapping.setManagerId(request.getManagerId());
        newMapping.setEmployeeDesignationId(employee.getDesignation().getId());
        newMapping.setManagerDesignationId(manager.getDesignation().getId());
        newMapping.setDepartment(employee.getDepartment());
        newMapping.setHierarchyLevel(1);
        newMapping.setIsDefaultManager(true);
        newMapping.setEffectiveFrom(today);
        newMapping.setEffectiveTo(null);
        newMapping.setStatus(RecordStatus.ACTIVE);

        newMapping = reportingManagerRepository.save(newMapping);
        log.info("Created new manager mapping ID {} for employee {} -> manager {}", 
                newMapping.getId(), request.getEmployeeId(), request.getManagerId());

        // Update Employee.reportingManagerMappingId
        employee.setReportingManagerMappingId(newMapping.getId());
        employeeRepository.save(employee);

        // If tenant.autoAuthorizerForManager=true, create Authorizer entry for manager
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new BusinessException("TENANT_NOT_FOUND", 
                        "Tenant not found: " + tenantId));

        if (Boolean.TRUE.equals(tenant.getAutoAuthorizerForManager())) {
            createAutoAuthorizerForManager(tenantId, manager, today);
        }

        // Log audit entry with old and new manager IDs
        Map<String, Object> oldValueMap = new HashMap<>();
        if (oldManagerId != null) {
            oldValueMap.put("managerId", oldManagerId);
        }
        
        Map<String, Object> newValueMap = new HashMap<>();
        newValueMap.put("managerId", request.getManagerId());
        newValueMap.put("effectiveFrom", today);

        auditLogger.logUpdate(
                tenantId,
                "ReportingManager",
                request.getEmployeeId().toString(),
                oldManagerId != null ? oldValueMap : null,
                newValueMap,
                tenantId,  // performedBy should be the current user ID, using tenantId as placeholder
                "Manager assignment"
        );

        return buildReportingManagerResponse(newMapping, employee, manager);
    }

    @Override
    public List<ReportingManagerResponse> getManagerHistory(Integer tenantId, Long employeeId) {
        log.debug("Fetching manager history for employee {} in tenant {}", employeeId, tenantId);

        // Validate employee exists
        Employee employee = employeeRepository.findByIdAndTenantId(employeeId, tenantId)
                .orElseThrow(() -> new EmployeeNotFoundException(tenantId, employeeId));

        // Retrieve all ReportingManager records ordered by effectiveFrom descending
        List<ReportingManager> history = reportingManagerRepository
                .findByTenantIdAndEmployeeIdOrderByEffectiveFromDesc(tenantId, employeeId);

        // Build response with employee and manager details
        List<ReportingManagerResponse> responses = new ArrayList<>();
        for (ReportingManager rm : history) {
            Employee manager = employeeRepository.findById(rm.getManagerId())
                    .orElse(null);
            
            if (manager != null) {
                responses.add(buildReportingManagerResponse(rm, employee, manager));
            }
        }

        log.debug("Found {} manager history records for employee {}", responses.size(), employeeId);
        return responses;
    }

    @Override
    public void validateNoCycle(Integer tenantId, Long employeeId, Long managerId) {
        log.debug("Validating no cycle for employee {} -> manager {} in tenant {}", 
                employeeId, managerId, tenantId);

        // Use visited set to detect cycles
        Set<Long> visited = new HashSet<>();
        Long current = managerId;
        LocalDate today = LocalDate.now();

        // Walk up the manager chain
        while (current != null) {
            // If we encounter the employee in the manager's chain, it's a cycle
            if (current.equals(employeeId)) {
                log.warn("Circular reporting detected: employee {} is in manager {}'s chain", 
                        employeeId, managerId);
                throw new CircularReportingException(employeeId, managerId);
            }

            // If we've seen this manager before, there's a cycle but it doesn't involve the employee
            if (visited.contains(current)) {
                log.debug("Cycle detected in manager chain but doesn't involve employee {}", employeeId);
                break;
            }

            visited.add(current);

            // Get the current manager's manager
            Optional<ReportingManager> managerOfCurrent = reportingManagerRepository
                    .findActiveByTenantIdAndEmployeeId(tenantId, current, today);

            if (managerOfCurrent.isPresent()) {
                current = managerOfCurrent.get().getManagerId();
            } else {
                // Reached the top of the chain
                current = null;
            }
        }

        log.debug("No cycle detected for employee {} -> manager {}", employeeId, managerId);
    }

    /**
     * Creates an auto-authorizer entry for a manager if one doesn't already exist.
     */
    private void createAutoAuthorizerForManager(Integer tenantId, Employee manager, LocalDate effectiveFrom) {
        // Check if manager already has an ALL authorizer
        Optional<Authorizer> existingAuthorizer = authorizerRepository
                .findActiveByTenantIdAndEmployeeIdAndApprovalType(
                        tenantId, manager.getId(), ApprovalType.ALL, effectiveFrom);

        if (existingAuthorizer.isEmpty()) {
            Authorizer authorizer = new Authorizer();
            authorizer.setTenantId(tenantId);
            authorizer.setEmployeeId(manager.getId());
            authorizer.setDesignation(manager.getDesignation());
            authorizer.setDepartment(manager.getDepartment());
            authorizer.setApprovalType(ApprovalType.ALL);
            authorizer.setEffectiveFrom(effectiveFrom);
            authorizer.setEffectiveTo(null);
            authorizer.setStatus(RecordStatus.ACTIVE);

            authorizerRepository.save(authorizer);
            log.info("Created auto-authorizer for manager {} in tenant {}", manager.getId(), tenantId);
        } else {
            log.debug("Manager {} already has an active authorizer", manager.getId());
        }
    }

    /**
     * Builds a ReportingManagerResponse from entities.
     */
    private ReportingManagerResponse buildReportingManagerResponse(
            ReportingManager rm, Employee employee, Employee manager) {
        
        ReportingManagerResponse response = new ReportingManagerResponse();
        response.setId(rm.getId());
        response.setTenantId(rm.getTenantId());
        response.setHierarchyLevel(rm.getHierarchyLevel());
        response.setIsDefaultManager(rm.getIsDefaultManager());
        response.setEffectiveFrom(rm.getEffectiveFrom());
        response.setEffectiveTo(rm.getEffectiveTo());
        response.setStatus(rm.getStatus());
        response.setCreatedAt(rm.getCreatedAt());
        response.setUpdatedAt(rm.getUpdatedAt());

        // Build employee details
        ReportingManagerResponse.EmployeeDetails empDetails = 
                new ReportingManagerResponse.EmployeeDetails();
        empDetails.setId(employee.getId());
        empDetails.setEmployeeIdGenerated(employee.getEmployeeIdGenerated());
        empDetails.setFirstName(employee.getFirstName());
        empDetails.setLastName(employee.getLastName());
        empDetails.setEmail(employee.getEmail());
        empDetails.setDesignationName(employee.getDesignation().getName());
        empDetails.setDepartmentName(employee.getDepartment().getName());
        response.setEmployee(empDetails);

        // Build manager details
        ReportingManagerResponse.EmployeeDetails mgrDetails = 
                new ReportingManagerResponse.EmployeeDetails();
        mgrDetails.setId(manager.getId());
        mgrDetails.setEmployeeIdGenerated(manager.getEmployeeIdGenerated());
        mgrDetails.setFirstName(manager.getFirstName());
        mgrDetails.setLastName(manager.getLastName());
        mgrDetails.setEmail(manager.getEmail());
        mgrDetails.setDesignationName(manager.getDesignation().getName());
        mgrDetails.setDepartmentName(manager.getDepartment().getName());
        response.setManager(mgrDetails);

        return response;
    }
}
