package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.AssignManagerRequest;
import com.insanebiz.platform.dto.response.ReportingManagerResponse;
import com.insanebiz.platform.entity.*;
import com.insanebiz.platform.exception.BusinessException;
import com.insanebiz.platform.exception.CircularReportingException;
import com.insanebiz.platform.exception.EmployeeNotFoundException;
import com.insanebiz.platform.repository.*;
import com.insanebiz.platform.util.AuditLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ReportingManagerService.
 * Tests cycle detection, manager assignment, history preservation, and auto-authorizer creation.
 */
@ExtendWith(MockitoExtension.class)
class ReportingManagerServiceTest {

    @Mock
    private ReportingManagerRepository reportingManagerRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private AuthorizerRepository authorizerRepository;

    // Create a stub for AuditLogger instead of mocking it
    private AuditLogger auditLogger;

    private ReportingManagerServiceImpl reportingManagerService;

    private static final Integer TEST_TENANT_ID = 1;
    private static final Long EMPLOYEE_ID = 100L;
    private static final Long MANAGER_ID = 200L;

    private Employee testEmployee;
    private Employee testManager;
    private Tenant testTenant;
    private Department testDepartment;
    private Designation testDesignation;
    private Role testRole;

    @BeforeEach
    void setUp() {
        // Create a stub AuditLogger that does nothing
        auditLogger = new AuditLogger(null, null) {
            @Override
            public void logUpdate(Integer tenantId, String entityType, String entityId, 
                                 Object oldValue, Object newValue, Integer performedBy, String notes) {
                // Do nothing - stub implementation
            }
        };

        // Manually instantiate the service with mocked dependencies
        reportingManagerService = new ReportingManagerServiceImpl(
                reportingManagerRepository,
                employeeRepository,
                tenantRepository,
                authorizerRepository,
                auditLogger
        );

        // Create test entities
        testDepartment = new Department();
        testDepartment.setId(5);
        testDepartment.setName("Engineering");

        testRole = new Role();
        testRole.setId(3);
        testRole.setName("Senior Engineer");

        testDesignation = new Designation();
        testDesignation.setId(10);
        testDesignation.setName("Senior Software Engineer");
        testDesignation.setDepartment(testDepartment);
        testDesignation.setRole(testRole);

        testEmployee = createEmployee(EMPLOYEE_ID, "John", "Doe");
        testManager = createEmployee(MANAGER_ID, "Jane", "Smith");

        testTenant = new Tenant();
        testTenant.setId(TEST_TENANT_ID);
        testTenant.setAutoAuthorizerForManager(true);
    }

    @Test
    void testAssignManager_Success() {
        AssignManagerRequest request = new AssignManagerRequest();
        request.setEmployeeId(EMPLOYEE_ID);
        request.setManagerId(MANAGER_ID);

        when(employeeRepository.findByIdAndTenantId(EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testEmployee));
        when(employeeRepository.findByIdAndTenantId(MANAGER_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testManager));
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(EMPLOYEE_ID), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        // Stub for cycle validation - manager has no manager
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(MANAGER_ID), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(tenantRepository.findById(TEST_TENANT_ID))
                .thenReturn(Optional.of(testTenant));
        when(authorizerRepository.findActiveByTenantIdAndEmployeeIdAndApprovalType(
                eq(TEST_TENANT_ID), eq(MANAGER_ID), eq(ApprovalType.ALL), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        ReportingManager savedMapping = new ReportingManager();
        savedMapping.setId(1L);
        savedMapping.setTenantId(TEST_TENANT_ID);
        savedMapping.setEmployeeId(EMPLOYEE_ID);
        savedMapping.setManagerId(MANAGER_ID);
        savedMapping.setStatus(RecordStatus.ACTIVE);
        savedMapping.setEffectiveFrom(LocalDate.now());

        when(reportingManagerRepository.save(any(ReportingManager.class)))
                .thenReturn(savedMapping);
        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(testEmployee);
        when(authorizerRepository.save(any(Authorizer.class)))
                .thenReturn(new Authorizer());

        ReportingManagerResponse response = reportingManagerService.assignManager(
                TEST_TENANT_ID, request);

        assertNotNull(response);
        assertEquals(TEST_TENANT_ID, response.getTenantId());
        assertEquals(RecordStatus.ACTIVE, response.getStatus());

        verify(reportingManagerRepository).save(any(ReportingManager.class));
        verify(employeeRepository).save(testEmployee);
        verify(authorizerRepository).save(any(Authorizer.class));
    }

    @Test
    void testAssignManager_WithExistingManager_DeactivatesOld() {
        AssignManagerRequest request = new AssignManagerRequest();
        request.setEmployeeId(EMPLOYEE_ID);
        request.setManagerId(MANAGER_ID);

        ReportingManager existingMapping = new ReportingManager();
        existingMapping.setId(99L);
        existingMapping.setTenantId(TEST_TENANT_ID);
        existingMapping.setEmployeeId(EMPLOYEE_ID);
        existingMapping.setManagerId(300L);
        existingMapping.setStatus(RecordStatus.ACTIVE);
        existingMapping.setEffectiveFrom(LocalDate.now().minusMonths(6));

        when(employeeRepository.findByIdAndTenantId(EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testEmployee));
        when(employeeRepository.findByIdAndTenantId(MANAGER_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testManager));
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(EMPLOYEE_ID), any(LocalDate.class)))
                .thenReturn(Optional.of(existingMapping));
        // Stub for cycle validation - manager has no manager
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(MANAGER_ID), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(tenantRepository.findById(TEST_TENANT_ID))
                .thenReturn(Optional.of(testTenant));
        when(authorizerRepository.findActiveByTenantIdAndEmployeeIdAndApprovalType(
                eq(TEST_TENANT_ID), eq(MANAGER_ID), eq(ApprovalType.ALL), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        ReportingManager newMapping = new ReportingManager();
        newMapping.setId(1L);
        newMapping.setTenantId(TEST_TENANT_ID);
        newMapping.setEmployeeId(EMPLOYEE_ID);
        newMapping.setManagerId(MANAGER_ID);
        newMapping.setStatus(RecordStatus.ACTIVE);
        newMapping.setEffectiveFrom(LocalDate.now());

        when(reportingManagerRepository.save(any(ReportingManager.class)))
                .thenReturn(existingMapping, newMapping);
        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(testEmployee);
        when(authorizerRepository.save(any(Authorizer.class)))
                .thenReturn(new Authorizer());

        reportingManagerService.assignManager(TEST_TENANT_ID, request);

        assertEquals(RecordStatus.INACTIVE, existingMapping.getStatus());
        assertNotNull(existingMapping.getEffectiveTo());
        verify(reportingManagerRepository, times(2)).save(any(ReportingManager.class));
    }

    @Test
    void testAssignManager_ThrowsException_WhenEmployeeNotFound() {
        AssignManagerRequest request = new AssignManagerRequest();
        request.setEmployeeId(EMPLOYEE_ID);
        request.setManagerId(MANAGER_ID);

        when(employeeRepository.findByIdAndTenantId(EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.empty());

        EmployeeNotFoundException exception = assertThrows(
                EmployeeNotFoundException.class,
                () -> reportingManagerService.assignManager(TEST_TENANT_ID, request)
        );

        assertNotNull(exception);
        verify(reportingManagerRepository, never()).save(any());
    }

    @Test
    void testAssignManager_ThrowsException_WhenManagerNotFound() {
        AssignManagerRequest request = new AssignManagerRequest();
        request.setEmployeeId(EMPLOYEE_ID);
        request.setManagerId(MANAGER_ID);

        when(employeeRepository.findByIdAndTenantId(EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testEmployee));
        when(employeeRepository.findByIdAndTenantId(MANAGER_ID, TEST_TENANT_ID))
                .thenReturn(Optional.empty());

        EmployeeNotFoundException exception = assertThrows(
                EmployeeNotFoundException.class,
                () -> reportingManagerService.assignManager(TEST_TENANT_ID, request)
        );

        assertNotNull(exception);
        verify(reportingManagerRepository, never()).save(any());
    }

    @Test
    void testAssignManager_ThrowsException_WhenEmployeeInactive() {
        testEmployee.setStatus(EmployeeStatus.INACTIVE);

        AssignManagerRequest request = new AssignManagerRequest();
        request.setEmployeeId(EMPLOYEE_ID);
        request.setManagerId(MANAGER_ID);

        when(employeeRepository.findByIdAndTenantId(EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testEmployee));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> reportingManagerService.assignManager(TEST_TENANT_ID, request)
        );

        assertTrue(exception.getMessage().contains("inactive employee"));
        verify(reportingManagerRepository, never()).save(any());
    }

    @Test
    void testAssignManager_ThrowsException_WhenManagerInactive() {
        testManager.setStatus(EmployeeStatus.INACTIVE);

        AssignManagerRequest request = new AssignManagerRequest();
        request.setEmployeeId(EMPLOYEE_ID);
        request.setManagerId(MANAGER_ID);

        when(employeeRepository.findByIdAndTenantId(EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testEmployee));
        when(employeeRepository.findByIdAndTenantId(MANAGER_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testManager));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> reportingManagerService.assignManager(TEST_TENANT_ID, request)
        );

        assertTrue(exception.getMessage().contains("inactive"));
        verify(reportingManagerRepository, never()).save(any());
    }

    @Test
    void testAssignManager_CreatesAutoAuthorizer_WhenEnabled() {
        testTenant.setAutoAuthorizerForManager(true);

        AssignManagerRequest request = new AssignManagerRequest();
        request.setEmployeeId(EMPLOYEE_ID);
        request.setManagerId(MANAGER_ID);

        when(employeeRepository.findByIdAndTenantId(EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testEmployee));
        when(employeeRepository.findByIdAndTenantId(MANAGER_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testManager));
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(EMPLOYEE_ID), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        // Stub for cycle validation - manager has no manager
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(MANAGER_ID), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(tenantRepository.findById(TEST_TENANT_ID))
                .thenReturn(Optional.of(testTenant));
        when(authorizerRepository.findActiveByTenantIdAndEmployeeIdAndApprovalType(
                eq(TEST_TENANT_ID), eq(MANAGER_ID), eq(ApprovalType.ALL), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        ReportingManager savedMapping = new ReportingManager();
        savedMapping.setId(1L);
        savedMapping.setTenantId(TEST_TENANT_ID);
        savedMapping.setEmployeeId(EMPLOYEE_ID);
        savedMapping.setManagerId(MANAGER_ID);
        savedMapping.setStatus(RecordStatus.ACTIVE);
        savedMapping.setEffectiveFrom(LocalDate.now());

        when(reportingManagerRepository.save(any(ReportingManager.class)))
                .thenReturn(savedMapping);
        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(testEmployee);
        when(authorizerRepository.save(any(Authorizer.class)))
                .thenReturn(new Authorizer());

        reportingManagerService.assignManager(TEST_TENANT_ID, request);

        verify(authorizerRepository).save(argThat(authorizer ->
                authorizer.getEmployeeId().equals(MANAGER_ID) &&
                authorizer.getApprovalType() == ApprovalType.ALL &&
                authorizer.getStatus() == RecordStatus.ACTIVE
        ));
    }

    @Test
    void testAssignManager_DoesNotCreateAuthorizer_WhenDisabled() {
        testTenant.setAutoAuthorizerForManager(false);

        AssignManagerRequest request = new AssignManagerRequest();
        request.setEmployeeId(EMPLOYEE_ID);
        request.setManagerId(MANAGER_ID);

        when(employeeRepository.findByIdAndTenantId(EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testEmployee));
        when(employeeRepository.findByIdAndTenantId(MANAGER_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testManager));
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(EMPLOYEE_ID), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        // Stub for cycle validation - manager has no manager
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(MANAGER_ID), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(tenantRepository.findById(TEST_TENANT_ID))
                .thenReturn(Optional.of(testTenant));

        ReportingManager savedMapping = new ReportingManager();
        savedMapping.setId(1L);
        savedMapping.setTenantId(TEST_TENANT_ID);
        savedMapping.setEmployeeId(EMPLOYEE_ID);
        savedMapping.setManagerId(MANAGER_ID);
        savedMapping.setStatus(RecordStatus.ACTIVE);
        savedMapping.setEffectiveFrom(LocalDate.now());

        when(reportingManagerRepository.save(any(ReportingManager.class)))
                .thenReturn(savedMapping);
        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(testEmployee);

        reportingManagerService.assignManager(TEST_TENANT_ID, request);

        verify(authorizerRepository, never()).save(any());
    }

    @Test
    void testValidateNoCycle_NoCycle() {
        Long employeeId = 100L;
        Long managerId = 200L;
        Long topManagerId = 300L;

        ReportingManager managerMapping = new ReportingManager();
        managerMapping.setEmployeeId(managerId);
        managerMapping.setManagerId(topManagerId);

        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(managerId), any(LocalDate.class)))
                .thenReturn(Optional.of(managerMapping));
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(topManagerId), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        assertDoesNotThrow(() ->
                reportingManagerService.validateNoCycle(TEST_TENANT_ID, employeeId, managerId)
        );
    }

    @Test
    void testValidateNoCycle_DirectCycle() {
        Long employeeId = 100L;
        Long managerId = 200L;

        ReportingManager managerMapping = new ReportingManager();
        managerMapping.setEmployeeId(managerId);
        managerMapping.setManagerId(employeeId);

        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(managerId), any(LocalDate.class)))
                .thenReturn(Optional.of(managerMapping));

        CircularReportingException exception = assertThrows(
                CircularReportingException.class,
                () -> reportingManagerService.validateNoCycle(TEST_TENANT_ID, employeeId, managerId)
        );

        assertNotNull(exception);
    }

    @Test
    void testValidateNoCycle_IndirectCycle() {
        Long employeeId = 100L;
        Long managerId = 200L;
        Long middleManagerId = 300L;

        ReportingManager managerMapping1 = new ReportingManager();
        managerMapping1.setEmployeeId(managerId);
        managerMapping1.setManagerId(middleManagerId);

        ReportingManager managerMapping2 = new ReportingManager();
        managerMapping2.setEmployeeId(middleManagerId);
        managerMapping2.setManagerId(employeeId);

        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(managerId), any(LocalDate.class)))
                .thenReturn(Optional.of(managerMapping1));
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(middleManagerId), any(LocalDate.class)))
                .thenReturn(Optional.of(managerMapping2));

        CircularReportingException exception = assertThrows(
                CircularReportingException.class,
                () -> reportingManagerService.validateNoCycle(TEST_TENANT_ID, employeeId, managerId)
        );

        assertNotNull(exception);
    }

    @Test
    void testValidateNoCycle_DeepChain() {
        Long employeeId = 100L;
        Long manager1 = 200L;
        Long manager2 = 300L;
        Long manager3 = 400L;
        Long manager4 = 500L;
        Long topManager = 600L;

        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(manager1), any(LocalDate.class)))
                .thenReturn(Optional.of(createReportingManager(manager1, manager2)));
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(manager2), any(LocalDate.class)))
                .thenReturn(Optional.of(createReportingManager(manager2, manager3)));
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(manager3), any(LocalDate.class)))
                .thenReturn(Optional.of(createReportingManager(manager3, manager4)));
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(manager4), any(LocalDate.class)))
                .thenReturn(Optional.of(createReportingManager(manager4, topManager)));
        when(reportingManagerRepository.findActiveByTenantIdAndEmployeeId(
                eq(TEST_TENANT_ID), eq(topManager), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        assertDoesNotThrow(() ->
                reportingManagerService.validateNoCycle(TEST_TENANT_ID, employeeId, manager1)
        );
    }

    @Test
    void testGetManagerHistory() {
        when(employeeRepository.findByIdAndTenantId(EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testEmployee));

        List<ReportingManager> history = Arrays.asList(
                createReportingManagerWithDates(1L, EMPLOYEE_ID, 300L, 
                        LocalDate.now(), null, RecordStatus.ACTIVE),
                createReportingManagerWithDates(2L, EMPLOYEE_ID, MANAGER_ID, 
                        LocalDate.now().minusMonths(6), LocalDate.now(), RecordStatus.INACTIVE),
                createReportingManagerWithDates(3L, EMPLOYEE_ID, 400L, 
                        LocalDate.now().minusYears(1), LocalDate.now().minusMonths(6), RecordStatus.INACTIVE)
        );

        when(reportingManagerRepository.findByTenantIdAndEmployeeIdOrderByEffectiveFromDesc(
                TEST_TENANT_ID, EMPLOYEE_ID))
                .thenReturn(history);

        when(employeeRepository.findById(300L))
                .thenReturn(Optional.of(createEmployee(300L, "Manager", "Three")));
        when(employeeRepository.findById(MANAGER_ID))
                .thenReturn(Optional.of(testManager));
        when(employeeRepository.findById(400L))
                .thenReturn(Optional.of(createEmployee(400L, "Manager", "Four")));

        List<ReportingManagerResponse> responses = reportingManagerService.getManagerHistory(
                TEST_TENANT_ID, EMPLOYEE_ID);

        assertNotNull(responses);
        assertEquals(3, responses.size());
        assertEquals(RecordStatus.ACTIVE, responses.get(0).getStatus());
        assertEquals(RecordStatus.INACTIVE, responses.get(1).getStatus());
        assertEquals(RecordStatus.INACTIVE, responses.get(2).getStatus());
    }

    private Employee createEmployee(Long id, String firstName, String lastName) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setTenantId(TEST_TENANT_ID);
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(firstName.toLowerCase() + "@company.com");
        employee.setStatus(EmployeeStatus.ACTIVE);
        employee.setDesignation(testDesignation);
        employee.setDepartment(testDepartment);
        employee.setRole(testRole);
        employee.setEmployeeIdGenerated("EMP-TEST-" + String.format("%05d", id));
        return employee;
    }

    private ReportingManager createReportingManager(Long employeeId, Long managerId) {
        ReportingManager rm = new ReportingManager();
        rm.setTenantId(TEST_TENANT_ID);
        rm.setEmployeeId(employeeId);
        rm.setManagerId(managerId);
        rm.setStatus(RecordStatus.ACTIVE);
        return rm;
    }

    private ReportingManager createReportingManagerWithDates(
            Long id, Long employeeId, Long managerId, 
            LocalDate effectiveFrom, LocalDate effectiveTo, RecordStatus status) {
        ReportingManager rm = new ReportingManager();
        rm.setId(id);
        rm.setTenantId(TEST_TENANT_ID);
        rm.setEmployeeId(employeeId);
        rm.setManagerId(managerId);
        rm.setEffectiveFrom(effectiveFrom);
        rm.setEffectiveTo(effectiveTo);
        rm.setStatus(status);
        return rm;
    }
}
