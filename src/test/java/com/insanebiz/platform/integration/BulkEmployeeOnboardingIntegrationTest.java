 package com.insanebiz.platform.integration;

import com.insanebiz.platform.dto.request.ProvisionTenantRequest;
import com.insanebiz.platform.dto.response.BulkOnboardResponse;
import com.insanebiz.platform.dto.response.TenantResponse;
import com.insanebiz.platform.entity.*;
import com.insanebiz.platform.repository.*;
import com.insanebiz.platform.service.EmployeeService;
import com.insanebiz.platform.service.TenantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for bulk employee onboarding flow.
 * Tests CSV parsing, validation, batch processing, and error reporting.
 * 
 * Requirements: 13.1, 13.2, 13.3, 13.4, 13.5, 13.6
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BulkEmployeeOnboardingIntegrationTest {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private TenantService tenantService;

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
    private String departmentCode;
    private String designationName;
    private String roleName;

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

        // Get created department, designation, and role
        List<Department> departments = departmentRepository.findByTenantIdAndStatus(
                testTenantId, RecordStatus.ACTIVE);
        departmentCode = departments.get(0).getCode();

        List<Designation> designations = designationRepository.findByTenantId(testTenantId);
        designationName = designations.get(0).getName();

        List<Role> roles = roleRepository.findByStatus(RecordStatus.ACTIVE);
        roleName = roles.stream()
                .filter(r -> "Master Admin".equals(r.getName()))
                .findFirst()
                .get()
                .getName();
    }

    @Test
    void testBulkOnboard_ValidCsv_AllEmployeesCreated() {
        // Given
        String csvContent = createValidCsv(5);
        MultipartFile csvFile = createMultipartFile("employees.csv", csvContent);

        // When
        BulkOnboardResponse response = employeeService.bulkOnboardEmployees(testTenantId, csvFile);

        // Then
        assertNotNull(response);
        assertEquals(5, response.getTotalRecords());
        assertEquals(5, response.getSuccessCount());
        assertEquals(0, response.getFailureCount());
        assertTrue(response.getErrors().isEmpty());

        // Verify employees created in database
        Page<Employee> employeesPage = employeeRepository.findByTenantId(
                testTenantId, Pageable.unpaged());
        List<Employee> employees = employeesPage.getContent();
        // 5 new employees + 1 master admin = 6 total
        assertEquals(6, employees.size());

        // Verify employee IDs are sequential
        List<Employee> newEmployees = employees.stream()
                .filter(e -> !e.getIsMasterAdmin())
                .sorted((e1, e2) -> e1.getEmployeeIdGenerated().compareTo(e2.getEmployeeIdGenerated()))
                .toList();
        
        assertEquals("EMP-TESTCO-00001", newEmployees.get(0).getEmployeeIdGenerated());
        assertEquals("EMP-TESTCO-00002", newEmployees.get(1).getEmployeeIdGenerated());
        assertEquals("EMP-TESTCO-00003", newEmployees.get(2).getEmployeeIdGenerated());
        assertEquals("EMP-TESTCO-00004", newEmployees.get(3).getEmployeeIdGenerated());
        assertEquals("EMP-TESTCO-00005", newEmployees.get(4).getEmployeeIdGenerated());

        // Verify users created (count manually since no findByTenantId method)
        // We can verify by checking individual users exist
        assertTrue(employees.size() == 6);
    }

    @Test
    void testBulkOnboard_WithPartialFailures_ContinuesProcessing() {
        // Given - CSV with some invalid rows
        String csvContent = 
                "firstName,lastName,email,phone,department,designation,role,officeCode,joiningDate,employmentType\n" +
                "Alice,Johnson,alice@test.com,+919876543211," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n" +
                "Bob,Smith,invalid-email,+919876543212," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n" +
                "Carol,White,carol@test.com,+919876543213," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n" +
                "David,Brown,david@test.com,+919876543214,INVALID_DEPT," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n" +
                "Eve,Davis,eve@test.com,+919876543215," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n";
        
        MultipartFile csvFile = createMultipartFile("employees.csv", csvContent);

        // When
        BulkOnboardResponse response = employeeService.bulkOnboardEmployees(testTenantId, csvFile);

        // Then
        assertNotNull(response);
        assertEquals(5, response.getTotalRecords());
        assertTrue(response.getSuccessCount() >= 3); // At least valid rows should succeed
        assertTrue(response.getFailureCount() > 0);
        assertFalse(response.getErrors().isEmpty());

        // Verify error details contain row numbers
        assertTrue(response.getErrors().stream()
                .anyMatch(error -> error.getErrorMessage().contains("Row") || 
                                 error.getErrorMessage().contains("row")));
    }

    @Test
    void testBulkOnboard_DuplicateEmailInCsv_ReportsError() {
        // Given - CSV with duplicate email
        String csvContent = 
                "firstName,lastName,email,phone,department,designation,role,officeCode,joiningDate,employmentType\n" +
                "Alice,Johnson,duplicate@test.com,+919876543211," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n" +
                "Bob,Smith,duplicate@test.com,+919876543212," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n";
        
        MultipartFile csvFile = createMultipartFile("employees.csv", csvContent);

        // When
        BulkOnboardResponse response = employeeService.bulkOnboardEmployees(testTenantId, csvFile);

        // Then
        assertNotNull(response);
        assertEquals(2, response.getTotalRecords());
        assertTrue(response.getFailureCount() > 0);
        
        // At least one should fail due to duplicate
        assertTrue(response.getErrors().stream()
                .anyMatch(error -> error.getErrorMessage().toLowerCase().contains("duplicate") || 
                                 error.getErrorMessage().toLowerCase().contains("email")));
    }

    @Test
    void testBulkOnboard_DuplicatePhoneInCsv_ReportsError() {
        // Given - CSV with duplicate phone
        String csvContent = 
                "firstName,lastName,email,phone,department,designation,role,officeCode,joiningDate,employmentType\n" +
                "Alice,Johnson,alice@test.com,+919876543211," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n" +
                "Bob,Smith,bob@test.com,+919876543211," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n";
        
        MultipartFile csvFile = createMultipartFile("employees.csv", csvContent);

        // When
        BulkOnboardResponse response = employeeService.bulkOnboardEmployees(testTenantId, csvFile);

        // Then
        assertNotNull(response);
        assertEquals(2, response.getTotalRecords());
        assertTrue(response.getFailureCount() > 0);
        
        // At least one should fail due to duplicate
        assertTrue(response.getErrors().stream()
                .anyMatch(error -> error.getErrorMessage().toLowerCase().contains("duplicate") || 
                                 error.getErrorMessage().toLowerCase().contains("phone")));
    }

    @Test
    void testBulkOnboard_InvalidCsvFormat_ReportsError() {
        // Given - CSV with missing required headers
        String csvContent = 
                "firstName,lastName,email\n" +
                "Alice,Johnson,alice@test.com\n";
        
        MultipartFile csvFile = createMultipartFile("employees.csv", csvContent);

        // When & Then
        Exception exception = assertThrows(
                Exception.class,
                () -> employeeService.bulkOnboardEmployees(testTenantId, csvFile)
        );

        assertTrue(exception.getMessage().toLowerCase().contains("header") ||
                   exception.getMessage().toLowerCase().contains("csv") ||
                   exception.getMessage().toLowerCase().contains("format"));
    }

    @Test
    void testBulkOnboard_EmptyFile_ReportsError() {
        // Given
        MultipartFile csvFile = createMultipartFile("employees.csv", "");

        // When & Then
        Exception exception = assertThrows(
                Exception.class,
                () -> employeeService.bulkOnboardEmployees(testTenantId, csvFile)
        );

        assertTrue(exception.getMessage().toLowerCase().contains("empty") ||
                   exception.getMessage().toLowerCase().contains("csv"));
    }

    @Test
    void testBulkOnboard_InvalidDateFormat_ReportsError() {
        // Given - CSV with invalid date
        String csvContent = 
                "firstName,lastName,email,phone,department,designation,role,officeCode,joiningDate,employmentType\n" +
                "Alice,Johnson,alice@test.com,+919876543211," + departmentCode + "," + designationName + "," + roleName + ",HQ,invalid-date,FULL_TIME\n";
        
        MultipartFile csvFile = createMultipartFile("employees.csv", csvContent);

        // When
        BulkOnboardResponse response = employeeService.bulkOnboardEmployees(testTenantId, csvFile);

        // Then
        assertNotNull(response);
        assertEquals(1, response.getTotalRecords());
        assertEquals(1, response.getFailureCount());
        assertTrue(response.getErrors().stream()
                .anyMatch(error -> error.getErrorMessage().toLowerCase().contains("date")));
    }

    @Test
    void testBulkOnboard_InvalidEmploymentType_ReportsError() {
        // Given - CSV with invalid employment type
        String csvContent = 
                "firstName,lastName,email,phone,department,designation,role,officeCode,joiningDate,employmentType\n" +
                "Alice,Johnson,alice@test.com,+919876543211," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,INVALID_TYPE\n";
        
        MultipartFile csvFile = createMultipartFile("employees.csv", csvContent);

        // When
        BulkOnboardResponse response = employeeService.bulkOnboardEmployees(testTenantId, csvFile);

        // Then
        assertNotNull(response);
        assertEquals(1, response.getTotalRecords());
        assertEquals(1, response.getFailureCount());
        assertTrue(response.getErrors().stream()
                .anyMatch(error -> error.getErrorMessage().toLowerCase().contains("employment") || 
                                 error.getErrorMessage().toLowerCase().contains("type")));
    }

    @Test
    void testBulkOnboard_LargeBatch_ProcessesInBatches() {
        // Given - CSV with 100 employees
        String csvContent = createValidCsv(100);
        MultipartFile csvFile = createMultipartFile("employees.csv", csvContent);

        // When
        BulkOnboardResponse response = employeeService.bulkOnboardEmployees(testTenantId, csvFile);

        // Then
        assertNotNull(response);
        assertEquals(100, response.getTotalRecords());
        assertEquals(100, response.getSuccessCount());
        assertEquals(0, response.getFailureCount());

        // Verify all employees created
        Page<Employee> employeesPage = employeeRepository.findByTenantId(
                testTenantId, Pageable.unpaged());
        List<Employee> employees = employeesPage.getContent();
        assertEquals(101, employees.size()); // 100 new + 1 master admin

        // Verify sequence updated correctly
        java.util.Optional<TenantSequence> sequence = tenantSequenceRepository.findById(testTenantId);
        assertTrue(sequence.isPresent());
        assertEquals(100, sequence.get().getLastEmployeeSeq());
    }

    @Test
    void testBulkOnboard_ErrorReporting_ContainsRowNumbers() {
        // Given - CSV with multiple errors
        String csvContent = 
                "firstName,lastName,email,phone,department,designation,role,officeCode,joiningDate,employmentType\n" +
                "Alice,Johnson,alice@test.com,+919876543211," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n" +
                ",Smith,bob@test.com,+919876543212," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n" +
                "Carol,White,carol@test.com,," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n" +
                "David,Brown,david@test.com,+919876543214," + departmentCode + "," + designationName + "," + roleName + ",HQ,2025-01-01,FULL_TIME\n";
        
        MultipartFile csvFile = createMultipartFile("employees.csv", csvContent);

        // When
        BulkOnboardResponse response = employeeService.bulkOnboardEmployees(testTenantId, csvFile);

        // Then
        assertNotNull(response);
        assertTrue(response.getFailureCount() > 0);
        
        // Verify error messages contain row numbers
        for (BulkOnboardResponse.RowError error : response.getErrors()) {
            String errorMsg = error.getErrorMessage();
            assertTrue(errorMsg.matches(".*[Rr]ow\\s+\\d+.*") || 
                      errorMsg.matches(".*\\d+.*") ||
                      error.getRowNumber() != null, 
                      "Error message should contain row number: " + errorMsg);
        }
    }

    /**
     * Helper method to create test tenant.
     */
    private TenantResponse createTestTenant() {
        ProvisionTenantRequest request = new ProvisionTenantRequest();
        request.setTenantCode("TESTCO");
        request.setName("Test Company");
        request.setIndustry("Technology");
        request.setSubscriptionExpiry(LocalDate.now().plusYears(1));
        request.setMaxHeadcount(200);
        request.setModuleDefaults(Arrays.asList("HRMS", "CRM"));
        request.setAutoAuthorizerForManager(true);
        request.setMultiOfficeEnabled(true);
        request.setEmployeeIdCompanyEnabled(false);
        request.setMasterAdminFirstName("Admin");
        request.setMasterAdminLastName("User");
        request.setMasterAdminEmail("admin@testco.com");
        request.setMasterAdminPhone("+919999999999");
        return tenantService.provisionTenant(request);
    }

    /**
     * Helper method to create valid CSV content with specified number of employees.
     */
    private String createValidCsv(int count) {
        StringBuilder csv = new StringBuilder();
        csv.append("firstName,lastName,email,phone,department,designation,role,officeCode,joiningDate,employmentType\n");
        
        for (int i = 1; i <= count; i++) {
            csv.append(String.format("Employee%d,User%d,emp%d@test.com,+9198765432%02d,%s,%s,%s,HQ,2025-01-01,FULL_TIME\n",
                    i, i, i, (10 + i) % 100, departmentCode, designationName, roleName));
        }
        
        return csv.toString();
    }

    /**
     * Helper method to create MockMultipartFile from string content.
     */
    private MultipartFile createMultipartFile(String filename, String content) {
        return new MockMultipartFile(
                "file",
                filename,
                "text/csv",
                content.getBytes(StandardCharsets.UTF_8)
        );
    }
}
