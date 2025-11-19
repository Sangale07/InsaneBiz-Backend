package com.insanebiz.platform.integration;

import com.insanebiz.platform.dto.request.ProvisionTenantRequest;
import com.insanebiz.platform.dto.response.TenantResponse;
import com.insanebiz.platform.entity.*;
import com.insanebiz.platform.exception.InvalidTenantCodeException;
import com.insanebiz.platform.repository.*;
import com.insanebiz.platform.service.TenantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for tenant provisioning flow.
 * Tests complete tenant creation with master admin, head office, and sequence initialization.
 * 
 * Requirements: 2.1, 2.2, 2.3, 2.4, 2.5
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TenantProvisioningIntegrationTest {

    @Autowired
    private TenantService tenantService;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private TenantSequenceRepository tenantSequenceRepository;

    @Autowired
    private OfficeRepository officeRepository;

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

    @BeforeEach
    void setUp() {
        // Clean up database before each test
        userRepository.deleteAll();
        employeeRepository.deleteAll();
        designationRepository.deleteAll();
        departmentRepository.deleteAll();
        officeRepository.deleteAll();
        tenantSequenceRepository.deleteAll();
        tenantRepository.deleteAll();
        // Note: Roles are global, so we don't delete them
    }

    @Test
    void testProvisionTenant_CompleteFlow_WithMultiOfficeEnabled() {
        // Given
        ProvisionTenantRequest request = createProvisionRequest(
                "NYKAA", "Nykaa Fashion", "E-Commerce", true
        );

        // When
        TenantResponse response = tenantService.provisionTenant(request);

        // Then
        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("NYKAA", response.getTenantCode());
        assertEquals("Nykaa Fashion", response.getName());
        assertEquals("E-Commerce", response.getIndustry());
        assertEquals(TenantStatus.ACTIVE, response.getTenantStatus());
        assertTrue(response.getMultiOfficeEnabled());
        assertTrue(response.getAutoAuthorizerForManager());
        assertFalse(response.getEmployeeIdCompanyEnabled());
        assertEquals(Arrays.asList("HRMS", "CRM"), response.getModuleDefaults());

        // Verify tenant exists in database
        Optional<Tenant> savedTenant = tenantRepository.findById(response.getId());
        assertTrue(savedTenant.isPresent());
        assertEquals("NYKAA", savedTenant.get().getTenantCode());

        // Verify tenant sequence initialized
        Optional<TenantSequence> sequence = tenantSequenceRepository.findById(response.getId());
        assertTrue(sequence.isPresent());
        assertEquals(0, sequence.get().getLastEmployeeSeq());

        // Verify head office created
        assertNotNull(response.getHeadOffice());
        assertEquals("HQ", response.getHeadOffice().getOfficeCode());
        assertEquals("Head Office", response.getHeadOffice().getOfficeName());
        
        Optional<Office> headOffice = officeRepository.findByTenantIdAndOfficeCode(
                response.getId(), "HQ"
        );
        assertTrue(headOffice.isPresent());
        assertEquals(RecordStatus.ACTIVE, headOffice.get().getStatus());

        // Verify default department created
        List<Department> departments = departmentRepository.findByTenantIdAndStatus(
                response.getId(), RecordStatus.ACTIVE);
        assertEquals(1, departments.size());
        assertEquals("Administration", departments.get(0).getName());
        assertEquals("ADMIN", departments.get(0).getCode());
        assertEquals(RecordStatus.ACTIVE, departments.get(0).getStatus());

        // Verify default role created or exists
        List<Role> roles = roleRepository.findByStatus(RecordStatus.ACTIVE);
        assertTrue(roles.stream().anyMatch(r -> "Master Admin".equals(r.getName())));

        // Verify default designation created
        List<Designation> designations = designationRepository.findByTenantId(response.getId());
        assertEquals(1, designations.size());
        assertEquals("Master Administrator", designations.get(0).getName());
        assertEquals(RecordStatus.ACTIVE, designations.get(0).getStatus());

        // Verify master admin employee created
        Page<Employee> employeesPage = employeeRepository.findByTenantId(
                response.getId(), Pageable.unpaged());
        List<Employee> employees = employeesPage.getContent();
        assertEquals(1, employees.size());
        
        Employee masterAdmin = employees.get(0);
        assertEquals("EMP-NYKAA-00000", masterAdmin.getEmployeeIdGenerated());
        assertEquals("John", masterAdmin.getFirstName());
        assertEquals("Doe", masterAdmin.getLastName());
        assertEquals("john.doe@nykaa.com", masterAdmin.getEmail());
        assertEquals("+919876543210", masterAdmin.getPhoneNumber());
        assertEquals(UserType.MASTER_ADMIN, masterAdmin.getUserType());
        assertTrue(masterAdmin.getIsMasterAdmin());
        assertEquals(EmployeeStatus.ACTIVE, masterAdmin.getStatus());
        assertEquals(EmploymentType.FULL_TIME, masterAdmin.getEmploymentType());
        assertNotNull(masterAdmin.getOffice());
        assertEquals("HQ", masterAdmin.getOffice().getOfficeCode());

        // Verify master admin user created
        Optional<User> masterAdminUser = userRepository.findByUsername("john.doe@nykaa.com");
        assertTrue(masterAdminUser.isPresent());
        assertEquals(response.getId(), masterAdminUser.get().getTenantId());
        assertEquals(masterAdmin.getId(), masterAdminUser.get().getEmployeeId());
        assertEquals(UserType.MASTER_ADMIN, masterAdminUser.get().getUserType());
        assertEquals(UserStatus.ACTIVE, masterAdminUser.get().getStatus());
        assertNotNull(masterAdminUser.get().getPasswordHash());
        assertTrue(masterAdminUser.get().getPasswordHash().startsWith("$2a$")); // BCrypt hash
    }

    @Test
    void testProvisionTenant_WithoutMultiOffice_NoHeadOfficeCreated() {
        // Given
        ProvisionTenantRequest request = createProvisionRequest(
                "FLIPKART", "Flipkart", "E-Commerce", false
        );

        // When
        TenantResponse response = tenantService.provisionTenant(request);

        // Then
        assertNotNull(response);
        assertFalse(response.getMultiOfficeEnabled());
        assertNull(response.getHeadOffice());

        // Verify no office created
        List<Office> offices = officeRepository.findByTenantIdAndStatus(
                response.getId(), RecordStatus.ACTIVE);
        assertTrue(offices.isEmpty());

        // Verify master admin employee has no office assigned
        Page<Employee> employeesPage = employeeRepository.findByTenantId(
                response.getId(), Pageable.unpaged());
        List<Employee> employees = employeesPage.getContent();
        assertEquals(1, employees.size());
        assertNull(employees.get(0).getOffice());
    }

    @Test
    void testProvisionTenant_DuplicateTenantCode_ThrowsException() {
        // Given
        ProvisionTenantRequest request1 = createProvisionRequest(
                "AMAZON", "Amazon India", "E-Commerce", true
        );
        tenantService.provisionTenant(request1);

        // When & Then
        ProvisionTenantRequest request2 = createProvisionRequest(
                "AMAZON", "Amazon Global", "E-Commerce", true
        );
        
        InvalidTenantCodeException exception = assertThrows(
                InvalidTenantCodeException.class,
                () -> tenantService.provisionTenant(request2)
        );

        assertTrue(exception.getMessage().contains("AMAZON"));
        assertTrue(exception.getMessage().contains("already exists"));
    }

    @Test
    void testProvisionTenant_SequenceInitialization_StartsAtZero() {
        // Given
        ProvisionTenantRequest request = createProvisionRequest(
                "MYNTRA", "Myntra", "Fashion", true
        );

        // When
        TenantResponse response = tenantService.provisionTenant(request);

        // Then
        Optional<TenantSequence> sequence = tenantSequenceRepository.findById(response.getId());
        assertTrue(sequence.isPresent());
        assertEquals(0, sequence.get().getLastEmployeeSeq());
        assertEquals(response.getId(), sequence.get().getTenantId());
        assertNotNull(sequence.get().getUpdatedAt());
    }

    @Test
    void testProvisionTenant_MasterAdminEmployeeId_FormattedCorrectly() {
        // Given
        ProvisionTenantRequest request = createProvisionRequest(
                "SWIGGY", "Swiggy", "Food Delivery", true
        );

        // When
        TenantResponse response = tenantService.provisionTenant(request);

        // Then
        Page<Employee> employeesPage = employeeRepository.findByTenantId(
                response.getId(), Pageable.unpaged());
        List<Employee> employees = employeesPage.getContent();
        assertEquals(1, employees.size());
        
        Employee masterAdmin = employees.get(0);
        assertEquals("EMP-SWIGGY-00000", masterAdmin.getEmployeeIdGenerated());
    }

    @Test
    void testProvisionTenant_ConfigurationFlags_SetCorrectly() {
        // Given
        ProvisionTenantRequest request = new ProvisionTenantRequest();
        request.setTenantCode("ZOMATO");
        request.setName("Zomato");
        request.setIndustry("Food Delivery");
        request.setSubscriptionExpiry(LocalDate.now().plusYears(1));
        request.setMaxHeadcount(500);
        request.setModuleDefaults(Arrays.asList("HRMS", "EXPENSES"));
        request.setAutoAuthorizerForManager(false);
        request.setMultiOfficeEnabled(true);
        request.setEmployeeIdCompanyEnabled(true);
        request.setMasterAdminFirstName("Jane");
        request.setMasterAdminLastName("Smith");
        request.setMasterAdminEmail("jane.smith@zomato.com");
        request.setMasterAdminPhone("+919876543211");

        // When
        TenantResponse response = tenantService.provisionTenant(request);

        // Then
        assertFalse(response.getAutoAuthorizerForManager());
        assertTrue(response.getMultiOfficeEnabled());
        assertTrue(response.getEmployeeIdCompanyEnabled());
        assertEquals(Arrays.asList("HRMS", "EXPENSES"), response.getModuleDefaults());
        assertEquals(500, response.getMaxHeadcount());
    }

    @Test
    void testProvisionTenant_MultipleTenants_IndependentSequences() {
        // Given
        ProvisionTenantRequest request1 = createProvisionRequest(
                "TENANT1", "Tenant One", "Industry1", true
        );
        ProvisionTenantRequest request2 = createProvisionRequest(
                "TENANT2", "Tenant Two", "Industry2", true
        );

        // When
        TenantResponse response1 = tenantService.provisionTenant(request1);
        TenantResponse response2 = tenantService.provisionTenant(request2);

        // Then
        assertNotEquals(response1.getId(), response2.getId());

        // Verify independent sequences
        Optional<TenantSequence> sequence1 = tenantSequenceRepository.findById(response1.getId());
        Optional<TenantSequence> sequence2 = tenantSequenceRepository.findById(response2.getId());
        
        assertTrue(sequence1.isPresent());
        assertTrue(sequence2.isPresent());
        assertEquals(0, sequence1.get().getLastEmployeeSeq());
        assertEquals(0, sequence2.get().getLastEmployeeSeq());

        // Verify independent employees
        Page<Employee> employees1Page = employeeRepository.findByTenantId(
                response1.getId(), Pageable.unpaged());
        Page<Employee> employees2Page = employeeRepository.findByTenantId(
                response2.getId(), Pageable.unpaged());
        List<Employee> employees1 = employees1Page.getContent();
        List<Employee> employees2 = employees2Page.getContent();
        
        assertEquals(1, employees1.size());
        assertEquals(1, employees2.size());
        assertEquals("EMP-TENANT1-00000", employees1.get(0).getEmployeeIdGenerated());
        assertEquals("EMP-TENANT2-00000", employees2.get(0).getEmployeeIdGenerated());
    }

    /**
     * Helper method to create a provision request.
     */
    private ProvisionTenantRequest createProvisionRequest(
            String tenantCode, String name, String industry, boolean multiOffice) {
        ProvisionTenantRequest request = new ProvisionTenantRequest();
        request.setTenantCode(tenantCode);
        request.setName(name);
        request.setIndustry(industry);
        request.setSubscriptionExpiry(LocalDate.now().plusYears(1));
        request.setMaxHeadcount(100);
        request.setModuleDefaults(Arrays.asList("HRMS", "CRM"));
        request.setAutoAuthorizerForManager(true);
        request.setMultiOfficeEnabled(multiOffice);
        request.setEmployeeIdCompanyEnabled(false);
        request.setMasterAdminFirstName("John");
        request.setMasterAdminLastName("Doe");
        request.setMasterAdminEmail("john.doe@" + tenantCode.toLowerCase() + ".com");
        request.setMasterAdminPhone("+919876543210");
        return request;
    }
}
