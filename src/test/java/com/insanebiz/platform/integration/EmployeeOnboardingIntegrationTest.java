package com.insanebiz.platform.integration;

import com.insanebiz.platform.dto.request.OnboardEmployeeRequest;
import com.insanebiz.platform.dto.request.ProvisionTenantRequest;
import com.insanebiz.platform.dto.response.EmployeeResponse;
import com.insanebiz.platform.dto.response.TenantResponse;
import com.insanebiz.platform.entity.*;
import com.insanebiz.platform.exception.BusinessException;
import com.insanebiz.platform.repository.*;
import com.insanebiz.platform.service.EmployeeService;
import com.insanebiz.platform.service.ReportingManagerService;
import com.insanebiz.platform.service.TenantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for employee onboarding flow.
 * Tests single employee onboarding with validations, ID generation, and reporting manager assignment.
 * 
 * Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EmployeeOnboardingIntegrationTest {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private TenantService tenantService;

    @Autowired
    private ReportingManagerService reportingManagerService;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private TenantSequenceRepository tenantSequenceRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DesignationRepository designationRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private OfficeRepository officeRepository;

    @Autowired
    private ReportingManagerRepository reportingManagerRepository;

    private Integer testTenantId;
    private Integer testDepartmentId;
    private Integer testDesignationId;
    private Integer testRoleId;
    private Integer testOfficeId;

    @BeforeEach
    void setUp() {
        // Clean up database
        reportingManagerRepository.deleteAll();
        userRepository.deleteAll();
        employeeRepository.deleteAll();
        designationRepository.deleteAll();
        departmentRepository.deleteAll();
        officeRepository.deleteAll();
        tenantSequenceRepository.deleteAll();
        tenantRepository.deleteAll();

        // Create test tenant
        TenantResponse tenant = createTestTenant();
        testTenantId = tenant.getId();

        // Get created department, designation, role, and office
        List<Department> departments = departmentRepository.findByTenantIdAndStatus(
                testTenantId, RecordStatus.ACTIVE);
        testDepartmentId = departments.get(0).getId();

        List<Designation> designations = designationRepository.findByTenantId(testTenantId);
        testDesignationId = designations.get(0).getId();

        List<Role> roles = roleRepository.findByStatus(RecordStatus.ACTIVE);
        testRoleId = roles.stream()
                .filter(r -> "Master Admin".equals(r.getName()))
                .findFirst()
                .get()
                .getId();

        Optional<Office> office = officeRepository.findByTenantIdAndOfficeCode(testTenantId, "HQ");
        testOfficeId = office.get().getOfficeId();
    }

    @Test
    void testOnboardEmployee_SingleEmployee_AllValidations() {
        // Given
        OnboardEmployeeRequest request = createOnboardRequest(
                "Alice", "Johnson", "alice.johnson@test.com", "+919876543211"
        );

        // When
        EmployeeResponse response = employeeService.onboardEmployee(testTenantId, request);

        // Then
        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals(testTenantId, response.getTenantId());
        assertEquals("Alice", response.getFirstName());
        assertEquals("Johnson", response.getLastName());
        assertEquals("alice.johnson@test.com", response.getEmail());
        assertEquals("+919876543211", response.getPhoneNumber());
        assertEquals(EmployeeStatus.ACTIVE, response.getStatus());
        assertEquals(EmploymentType.FULL_TIME, response.getEmploymentType());
        assertEquals(UserType.EMPLOYEE, response.getUserType());
        assertFalse(response.getIsMasterAdmin());

        // Verify employee ID generated correctly
        assertNotNull(response.getEmployeeIdGenerated());
        assertTrue(response.getEmployeeIdGenerated().startsWith("EMP-TESTCO-"));
        assertEquals("EMP-TESTCO-00001", response.getEmployeeIdGenerated());

        // Verify department, designation, role, office
        assertNotNull(response.getDepartment());
        assertEquals(testDepartmentId, response.getDepartment().getId());
        
        assertNotNull(response.getDesignation());
        assertEquals(testDesignationId, response.getDesignation().getId());
        
        assertNotNull(response.getRole());
        assertEquals(testRoleId, response.getRole().getId());
        
        assertNotNull(response.getOffice());
        assertEquals(testOfficeId, response.getOffice().getOfficeId());

        // Verify user created
        Optional<User> user = userRepository.findByUsername("alice.johnson@test.com");
        assertTrue(user.isPresent());
        assertEquals(testTenantId, user.get().getTenantId());
        assertEquals(response.getId(), user.get().getEmployeeId());
        assertEquals(UserType.EMPLOYEE, user.get().getUserType());
        assertEquals(UserStatus.ACTIVE, user.get().getStatus());
        assertNotNull(user.get().getPasswordHash());
    }

    @Test
    void testOnboardEmployee_EmployeeIdGeneration_Sequential() {
        // Given
        OnboardEmployeeRequest request1 = createOnboardRequest(
                "Bob", "Smith", "bob.smith@test.com", "+919876543212"
        );
        OnboardEmployeeRequest request2 = createOnboardRequest(
                "Carol", "White", "carol.white@test.com", "+919876543213"
        );
        OnboardEmployeeRequest request3 = createOnboardRequest(
                "David", "Brown", "david.brown@test.com", "+919876543214"
        );

        // When
        EmployeeResponse response1 = employeeService.onboardEmployee(testTenantId, request1);
        EmployeeResponse response2 = employeeService.onboardEmployee(testTenantId, request2);
        EmployeeResponse response3 = employeeService.onboardEmployee(testTenantId, request3);

        // Then
        assertEquals("EMP-TESTCO-00001", response1.getEmployeeIdGenerated());
        assertEquals("EMP-TESTCO-00002", response2.getEmployeeIdGenerated());
        assertEquals("EMP-TESTCO-00003", response3.getEmployeeIdGenerated());

        // Verify sequence updated
        Optional<TenantSequence> sequence = tenantSequenceRepository.findById(testTenantId);
        assertTrue(sequence.isPresent());
        assertEquals(3, sequence.get().getLastEmployeeSeq());
    }

    @Test
    void testOnboardEmployee_WithReportingManager_CreatesMapping() {
        // Given - Create manager first
        OnboardEmployeeRequest managerRequest = createOnboardRequest(
                "Manager", "One", "manager.one@test.com", "+919876543215"
        );
        EmployeeResponse manager = employeeService.onboardEmployee(testTenantId, managerRequest);

        // Create employee with reporting manager
        OnboardEmployeeRequest employeeRequest = createOnboardRequest(
                "Employee", "Two", "employee.two@test.com", "+919876543216"
        );
        employeeRequest.setReportingManagerId(manager.getId());

        // When
        EmployeeResponse employee = employeeService.onboardEmployee(testTenantId, employeeRequest);

        // Then
        assertNotNull(employee.getReportingManager());
        assertEquals(manager.getId(), employee.getReportingManager().getId());
        assertEquals("Manager One", employee.getReportingManager().getName());

        // Verify reporting manager record created
        List<ReportingManager> reportingManagers = reportingManagerRepository
                .findByTenantIdAndEmployeeIdOrderByEffectiveFromDesc(testTenantId, employee.getId());
        
        assertEquals(1, reportingManagers.size());
        ReportingManager rm = reportingManagers.get(0);
        assertEquals(employee.getId(), rm.getEmployeeId());
        assertEquals(manager.getId(), rm.getManagerId());
        assertEquals(RecordStatus.ACTIVE, rm.getStatus());
        assertEquals(LocalDate.now(), rm.getEffectiveFrom());
        assertNull(rm.getEffectiveTo());

        // Verify employee has reporting manager mapping ID
        Optional<Employee> savedEmployee = employeeRepository.findById(employee.getId());
        assertTrue(savedEmployee.isPresent());
        assertEquals(rm.getId(), savedEmployee.get().getReportingManagerMappingId());
    }

    @Test
    void testOnboardEmployee_DuplicateEmail_ThrowsException() {
        // Given
        OnboardEmployeeRequest request1 = createOnboardRequest(
                "First", "Employee", "duplicate@test.com", "+919876543217"
        );
        employeeService.onboardEmployee(testTenantId, request1);

        // When & Then
        OnboardEmployeeRequest request2 = createOnboardRequest(
                "Second", "Employee", "duplicate@test.com", "+919876543218"
        );

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> employeeService.onboardEmployee(testTenantId, request2)
        );

        assertTrue(exception.getMessage().contains("email") || 
                   exception.getMessage().contains("duplicate@test.com"));
    }

    @Test
    void testOnboardEmployee_DuplicatePhone_ThrowsException() {
        // Given
        OnboardEmployeeRequest request1 = createOnboardRequest(
                "First", "Employee", "first@test.com", "+919876543219"
        );
        employeeService.onboardEmployee(testTenantId, request1);

        // When & Then
        OnboardEmployeeRequest request2 = createOnboardRequest(
                "Second", "Employee", "second@test.com", "+919876543219"
        );

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> employeeService.onboardEmployee(testTenantId, request2)
        );

        assertTrue(exception.getMessage().contains("phone") || 
                   exception.getMessage().contains("+919876543219"));
    }

    @Test
    void testOnboardEmployee_WithCompanyEmployeeId_StoresCorrectly() {
        // Given
        OnboardEmployeeRequest request = createOnboardRequest(
                "Eve", "Davis", "eve.davis@test.com", "+919876543220"
        );
        request.setEmployeeIdCompany("COMP-2025-001");

        // When
        EmployeeResponse response = employeeService.onboardEmployee(testTenantId, request);

        // Then
        assertEquals("COMP-2025-001", response.getEmployeeIdCompany());
        assertNotNull(response.getEmployeeIdGenerated());
        assertEquals("EMP-TESTCO-00001", response.getEmployeeIdGenerated());

        // Verify both IDs stored in database
        Optional<Employee> savedEmployee = employeeRepository.findById(response.getId());
        assertTrue(savedEmployee.isPresent());
        assertEquals("COMP-2025-001", savedEmployee.get().getEmployeeIdCompany());
        assertEquals("EMP-TESTCO-00001", savedEmployee.get().getEmployeeIdGenerated());
    }

    @Test
    void testOnboardEmployee_DifferentEmploymentTypes() {
        // Given
        OnboardEmployeeRequest fullTimeRequest = createOnboardRequest(
                "Full", "Time", "fulltime@test.com", "+919876543221"
        );
        fullTimeRequest.setEmploymentType(EmploymentType.FULL_TIME);

        OnboardEmployeeRequest contractRequest = createOnboardRequest(
                "Contract", "Worker", "contract@test.com", "+919876543222"
        );
        contractRequest.setEmploymentType(EmploymentType.CONTRACT);

        OnboardEmployeeRequest internRequest = createOnboardRequest(
                "Intern", "Student", "intern@test.com", "+919876543223"
        );
        internRequest.setEmploymentType(EmploymentType.INTERN);

        // When
        EmployeeResponse fullTime = employeeService.onboardEmployee(testTenantId, fullTimeRequest);
        EmployeeResponse contract = employeeService.onboardEmployee(testTenantId, contractRequest);
        EmployeeResponse intern = employeeService.onboardEmployee(testTenantId, internRequest);

        // Then
        assertEquals(EmploymentType.FULL_TIME, fullTime.getEmploymentType());
        assertEquals(EmploymentType.CONTRACT, contract.getEmploymentType());
        assertEquals(EmploymentType.INTERN, intern.getEmploymentType());
    }

    @Test
    void testOnboardEmployee_TenantIsolation_DifferentTenants() {
        // Given - Create second tenant
        TenantResponse tenant2 = createTestTenant("TENANT2", "Tenant Two");
        Integer tenant2Id = tenant2.getId();

        // Get department, designation, role for tenant2
        List<Department> departments2 = departmentRepository.findByTenantIdAndStatus(
                tenant2Id, RecordStatus.ACTIVE);
        Integer dept2Id = departments2.get(0).getId();
        
        List<Designation> designations2 = designationRepository.findByTenantId(tenant2Id);
        Integer desig2Id = designations2.get(0).getId();

        Optional<Office> office2 = officeRepository.findByTenantIdAndOfficeCode(tenant2Id, "HQ");
        Integer office2Id = office2.get().getOfficeId();

        // Create employees in both tenants with same email (should be allowed)
        OnboardEmployeeRequest request1 = createOnboardRequest(
                "Same", "Email", "same@test.com", "+919876543224"
        );
        
        OnboardEmployeeRequest request2 = new OnboardEmployeeRequest();
        request2.setFirstName("Same");
        request2.setLastName("Email");
        request2.setEmail("same@test.com");
        request2.setPhoneNumber("+919876543225");
        request2.setJoiningDate(LocalDate.now());
        request2.setDepartmentId(dept2Id);
        request2.setDesignationId(desig2Id);
        request2.setRoleId(testRoleId);
        request2.setOfficeCode("HQ");
        request2.setEmploymentType(EmploymentType.FULL_TIME);

        // When
        EmployeeResponse emp1 = employeeService.onboardEmployee(testTenantId, request1);
        EmployeeResponse emp2 = employeeService.onboardEmployee(tenant2Id, request2);

        // Then - Both should succeed with different employee IDs
        assertNotNull(emp1);
        assertNotNull(emp2);
        assertEquals("EMP-TESTCO-00001", emp1.getEmployeeIdGenerated());
        assertEquals("EMP-TENANT2-00001", emp2.getEmployeeIdGenerated());
        assertEquals(testTenantId, emp1.getTenantId());
        assertEquals(tenant2Id, emp2.getTenantId());
    }

    /**
     * Helper method to create test tenant.
     */
    private TenantResponse createTestTenant() {
        return createTestTenant("TESTCO", "Test Company");
    }

    /**
     * Helper method to create test tenant with custom code and name.
     */
    private TenantResponse createTestTenant(String code, String name) {
        ProvisionTenantRequest request = new ProvisionTenantRequest();
        request.setTenantCode(code);
        request.setName(name);
        request.setIndustry("Technology");
        request.setSubscriptionExpiry(LocalDate.now().plusYears(1));
        request.setMaxHeadcount(100);
        request.setModuleDefaults(Arrays.asList("HRMS", "CRM"));
        request.setAutoAuthorizerForManager(true);
        request.setMultiOfficeEnabled(true);
        request.setEmployeeIdCompanyEnabled(false);
        request.setMasterAdminFirstName("Admin");
        request.setMasterAdminLastName("User");
        request.setMasterAdminEmail("admin@" + code.toLowerCase() + ".com");
        request.setMasterAdminPhone("+919999999999");
        return tenantService.provisionTenant(request);
    }

    /**
     * Helper method to create onboard request.
     */
    private OnboardEmployeeRequest createOnboardRequest(
            String firstName, String lastName, String email, String phone) {
        OnboardEmployeeRequest request = new OnboardEmployeeRequest();
        request.setFirstName(firstName);
        request.setLastName(lastName);
        request.setEmail(email);
        request.setPhoneNumber(phone);
        request.setJoiningDate(LocalDate.now());
        request.setDepartmentId(testDepartmentId);
        request.setDesignationId(testDesignationId);
        request.setRoleId(testRoleId);
        request.setOfficeCode("HQ");
        request.setEmploymentType(EmploymentType.FULL_TIME);
        return request;
    }
}
