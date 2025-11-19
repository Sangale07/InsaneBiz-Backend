package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.response.EffectivePermissionsResponse;
import com.insanebiz.platform.entity.*;
import com.insanebiz.platform.exception.EmployeeNotFoundException;
import com.insanebiz.platform.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PermissionService.
 * Tests permission resolution with designation permissions, user overrides, and caching.
 */
@ExtendWith(MockitoExtension.class)
class PermissionServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DesignationModulePermissionRepository designationModulePermissionRepository;

    @Mock
    private UserModulePermissionRepository userModulePermissionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PermissionServiceImpl permissionService;

    private static final Integer TEST_TENANT_ID = 1;
    private static final Long TEST_EMPLOYEE_ID = 100L;
    private static final Integer TEST_DESIGNATION_ID = 10;
    private static final Integer TEST_USER_ID = 50;

    private Employee testEmployee;
    private Designation testDesignation;
    private Department testDepartment;
    private Role testRole;
    private User testUser;

    @BeforeEach
    void setUp() {
        // Create test entities
        testDepartment = new Department();
        testDepartment.setId(5);
        testDepartment.setName("Engineering");

        testRole = new Role();
        testRole.setId(3);
        testRole.setName("Senior Engineer");

        testDesignation = new Designation();
        testDesignation.setId(TEST_DESIGNATION_ID);
        testDesignation.setName("Senior Software Engineer");
        testDesignation.setDepartment(testDepartment);
        testDesignation.setRole(testRole);

        testEmployee = new Employee();
        testEmployee.setId(TEST_EMPLOYEE_ID);
        testEmployee.setTenantId(TEST_TENANT_ID);
        testEmployee.setDesignation(testDesignation);
        testEmployee.setDepartment(testDepartment);
        testEmployee.setRole(testRole);

        testUser = new User();
        testUser.setId(TEST_USER_ID);
        testUser.setTenantId(TEST_TENANT_ID);
        testUser.setEmployeeId(TEST_EMPLOYEE_ID);
    }

    @Test
    void testResolvePermissions_WithDesignationPermissionsOnly() {
        // Test permission resolution with only designation permissions (no user overrides)

        when(employeeRepository.findByIdAndTenantId(TEST_EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testEmployee));

        // Create designation permissions
        List<DesignationModulePermission> designationPermissions = Arrays.asList(
                createDesignationPermission("HRMS", true, true, true, false, true, false),
                createDesignationPermission("CRM", true, false, false, false, true, false)
        );

        when(designationModulePermissionRepository.findByTenantIdAndDesignationId(
                TEST_TENANT_ID, TEST_DESIGNATION_ID))
                .thenReturn(designationPermissions);

        when(userRepository.findByTenantIdAndEmployeeId(TEST_TENANT_ID, TEST_EMPLOYEE_ID))
                .thenReturn(Optional.of(testUser));

        when(userModulePermissionRepository.findByTenantIdAndUserId(TEST_TENANT_ID, TEST_USER_ID))
                .thenReturn(Collections.emptyList());

        // Execute
        EffectivePermissionsResponse response = permissionService.resolvePermissions(
                TEST_TENANT_ID, TEST_EMPLOYEE_ID);

        // Verify
        assertNotNull(response);
        assertEquals(TEST_EMPLOYEE_ID, response.getEmployeeId());
        assertEquals(TEST_TENANT_ID, response.getTenantId());
        assertEquals(2, response.getPermissions().size());

        // Verify HRMS permissions
        EffectivePermissionsResponse.ModulePermissions hrmsPerms = 
                response.getPermissions().get("HRMS");
        assertNotNull(hrmsPerms);
        assertTrue(hrmsPerms.getCanView());
        assertTrue(hrmsPerms.getCanCreate());
        assertTrue(hrmsPerms.getCanEdit());
        assertFalse(hrmsPerms.getCanApply());
        assertTrue(hrmsPerms.getCanPrint());
        assertFalse(hrmsPerms.getCanApprove());

        // Verify CRM permissions
        EffectivePermissionsResponse.ModulePermissions crmPerms = 
                response.getPermissions().get("CRM");
        assertNotNull(crmPerms);
        assertTrue(crmPerms.getCanView());
        assertFalse(crmPerms.getCanCreate());
        assertFalse(crmPerms.getCanEdit());
        assertFalse(crmPerms.getCanApply());
        assertTrue(crmPerms.getCanPrint());
        assertFalse(crmPerms.getCanApprove());
    }

    @Test
    void testResolvePermissions_WithUserOverrides() {
        // Test that user-level permissions override designation permissions

        when(employeeRepository.findByIdAndTenantId(TEST_EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testEmployee));

        // Create designation permissions
        List<DesignationModulePermission> designationPermissions = Arrays.asList(
                createDesignationPermission("HRMS", true, false, false, false, true, false),
                createDesignationPermission("CRM", true, false, false, false, true, false)
        );

        when(designationModulePermissionRepository.findByTenantIdAndDesignationId(
                TEST_TENANT_ID, TEST_DESIGNATION_ID))
                .thenReturn(designationPermissions);

        when(userRepository.findByTenantIdAndEmployeeId(TEST_TENANT_ID, TEST_EMPLOYEE_ID))
                .thenReturn(Optional.of(testUser));

        // Create user overrides - HRMS gets elevated permissions
        List<UserModulePermission> userPermissions = Arrays.asList(
                createUserPermission("HRMS", true, true, true, true, true, true)
        );

        when(userModulePermissionRepository.findByTenantIdAndUserId(TEST_TENANT_ID, TEST_USER_ID))
                .thenReturn(userPermissions);

        // Execute
        EffectivePermissionsResponse response = permissionService.resolvePermissions(
                TEST_TENANT_ID, TEST_EMPLOYEE_ID);

        // Verify
        assertNotNull(response);
        assertEquals(2, response.getPermissions().size());

        // Verify HRMS permissions are overridden
        EffectivePermissionsResponse.ModulePermissions hrmsPerms = 
                response.getPermissions().get("HRMS");
        assertNotNull(hrmsPerms);
        assertTrue(hrmsPerms.getCanView());
        assertTrue(hrmsPerms.getCanCreate());
        assertTrue(hrmsPerms.getCanEdit());
        assertTrue(hrmsPerms.getCanApply());
        assertTrue(hrmsPerms.getCanPrint());
        assertTrue(hrmsPerms.getCanApprove());

        // Verify CRM permissions remain from designation
        EffectivePermissionsResponse.ModulePermissions crmPerms = 
                response.getPermissions().get("CRM");
        assertNotNull(crmPerms);
        assertTrue(crmPerms.getCanView());
        assertFalse(crmPerms.getCanCreate());
        assertFalse(crmPerms.getCanEdit());
    }

    @Test
    void testResolvePermissions_UserOverrideAddsNewModule() {
        // Test that user overrides can add permissions for modules not in designation

        when(employeeRepository.findByIdAndTenantId(TEST_EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testEmployee));

        // Create designation permissions - only HRMS
        List<DesignationModulePermission> designationPermissions = Arrays.asList(
                createDesignationPermission("HRMS", true, false, false, false, true, false)
        );

        when(designationModulePermissionRepository.findByTenantIdAndDesignationId(
                TEST_TENANT_ID, TEST_DESIGNATION_ID))
                .thenReturn(designationPermissions);

        when(userRepository.findByTenantIdAndEmployeeId(TEST_TENANT_ID, TEST_EMPLOYEE_ID))
                .thenReturn(Optional.of(testUser));

        // User override adds Projects module
        List<UserModulePermission> userPermissions = Arrays.asList(
                createUserPermission("Projects", true, true, true, false, true, false)
        );

        when(userModulePermissionRepository.findByTenantIdAndUserId(TEST_TENANT_ID, TEST_USER_ID))
                .thenReturn(userPermissions);

        // Execute
        EffectivePermissionsResponse response = permissionService.resolvePermissions(
                TEST_TENANT_ID, TEST_EMPLOYEE_ID);

        // Verify
        assertNotNull(response);
        assertEquals(2, response.getPermissions().size());
        assertTrue(response.getPermissions().containsKey("HRMS"));
        assertTrue(response.getPermissions().containsKey("Projects"));

        // Verify Projects permissions
        EffectivePermissionsResponse.ModulePermissions projectsPerms = 
                response.getPermissions().get("Projects");
        assertNotNull(projectsPerms);
        assertTrue(projectsPerms.getCanView());
        assertTrue(projectsPerms.getCanCreate());
        assertTrue(projectsPerms.getCanEdit());
    }

    @Test
    void testResolvePermissions_ThrowsException_WhenEmployeeNotFound() {
        // Test that exception is thrown when employee doesn't exist

        when(employeeRepository.findByIdAndTenantId(TEST_EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.empty());

        EmployeeNotFoundException exception = assertThrows(
                EmployeeNotFoundException.class,
                () -> permissionService.resolvePermissions(TEST_TENANT_ID, TEST_EMPLOYEE_ID)
        );

        assertNotNull(exception);
        verify(designationModulePermissionRepository, never())
                .findByTenantIdAndDesignationId(anyInt(), anyInt());
    }

    @Test
    void testResolvePermissions_NoUserOverrides_WhenUserNotFound() {
        // Test that permission resolution works when user doesn't exist

        when(employeeRepository.findByIdAndTenantId(TEST_EMPLOYEE_ID, TEST_TENANT_ID))
                .thenReturn(Optional.of(testEmployee));

        List<DesignationModulePermission> designationPermissions = Arrays.asList(
                createDesignationPermission("HRMS", true, false, false, false, true, false)
        );

        when(designationModulePermissionRepository.findByTenantIdAndDesignationId(
                TEST_TENANT_ID, TEST_DESIGNATION_ID))
                .thenReturn(designationPermissions);

        when(userRepository.findByTenantIdAndEmployeeId(TEST_TENANT_ID, TEST_EMPLOYEE_ID))
                .thenReturn(Optional.empty());

        // Execute
        EffectivePermissionsResponse response = permissionService.resolvePermissions(
                TEST_TENANT_ID, TEST_EMPLOYEE_ID);

        // Verify - should only have designation permissions
        assertNotNull(response);
        assertEquals(1, response.getPermissions().size());
        assertTrue(response.getPermissions().containsKey("HRMS"));

        verify(userModulePermissionRepository, never())
                .findByTenantIdAndUserId(anyInt(), anyInt());
    }

    @Test
    void testInvalidatePermissionCache() {
        // Test cache invalidation for all employees with a designation

        List<Employee> employeesWithDesignation = Arrays.asList(
                createEmployee(100L, TEST_DESIGNATION_ID),
                createEmployee(101L, TEST_DESIGNATION_ID),
                createEmployee(102L, TEST_DESIGNATION_ID)
        );

        when(employeeRepository.findByTenantIdAndDesignation_Id(TEST_TENANT_ID, TEST_DESIGNATION_ID))
                .thenReturn(employeesWithDesignation);

        // Execute
        permissionService.invalidatePermissionCache(TEST_TENANT_ID, TEST_DESIGNATION_ID);

        // Verify that repository was called to find employees
        verify(employeeRepository).findByTenantIdAndDesignation_Id(TEST_TENANT_ID, TEST_DESIGNATION_ID);
    }

    // Helper methods

    private DesignationModulePermission createDesignationPermission(
            String moduleName, Boolean canView, Boolean canCreate, Boolean canEdit,
            Boolean canApply, Boolean canPrint, Boolean canApprove) {
        
        DesignationModulePermission permission = new DesignationModulePermission();
        permission.setTenantId(TEST_TENANT_ID);
        permission.setDesignationId(TEST_DESIGNATION_ID);
        permission.setModuleName(moduleName);
        permission.setCanView(canView);
        permission.setCanCreate(canCreate);
        permission.setCanEdit(canEdit);
        permission.setCanApply(canApply);
        permission.setCanPrint(canPrint);
        permission.setCanApprove(canApprove);
        return permission;
    }

    private UserModulePermission createUserPermission(
            String moduleName, Boolean canView, Boolean canCreate, Boolean canEdit,
            Boolean canApply, Boolean canPrint, Boolean canApprove) {
        
        UserModulePermission permission = new UserModulePermission();
        permission.setTenantId(TEST_TENANT_ID);
        permission.setUserId(TEST_USER_ID);
        permission.setModuleName(moduleName);
        permission.setCanView(canView);
        permission.setCanCreate(canCreate);
        permission.setCanEdit(canEdit);
        permission.setCanApply(canApply);
        permission.setCanPrint(canPrint);
        permission.setCanApprove(canApprove);
        return permission;
    }

    private Employee createEmployee(Long employeeId, Integer designationId) {
        Employee employee = new Employee();
        employee.setId(employeeId);
        employee.setTenantId(TEST_TENANT_ID);
        
        Designation designation = new Designation();
        designation.setId(designationId);
        employee.setDesignation(designation);
        
        return employee;
    }
}
