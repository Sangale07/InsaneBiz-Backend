package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.AssignManagerRequest;
import com.insanebiz.platform.dto.request.OnboardEmployeeRequest;
import com.insanebiz.platform.dto.response.*;
import com.insanebiz.platform.entity.*;
import com.insanebiz.platform.exception.BusinessException;
import com.insanebiz.platform.exception.DuplicateEmployeeException;
import com.insanebiz.platform.exception.EmployeeNotFoundException;
import com.insanebiz.platform.exception.ResourceNotFoundException;
import com.insanebiz.platform.repository.*;
import com.insanebiz.platform.security.TenantContext;
import com.insanebiz.platform.util.AuditLogger;
import com.insanebiz.platform.util.CsvParser;
import com.insanebiz.platform.util.EmployeeIdGenerator;
import com.insanebiz.platform.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of EmployeeService for employee management operations.
 * Handles employee onboarding with all validations, ID generation, and audit logging.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final DesignationRepository designationRepository;
    private final RoleRepository roleRepository;
    private final OfficeRepository officeRepository;
    private final TenantRepository tenantRepository;
    private final EmployeeIdGenerator employeeIdGenerator;
    private final PasswordUtil passwordUtil;
    private final AuditLogger auditLogger;
    private final ReportingManagerService reportingManagerService;
    private final CsvParser csvParser;

    @Override
    @Transactional
    public EmployeeResponse onboardEmployee(Integer tenantId, OnboardEmployeeRequest request) {
        log.info("Starting employee onboarding for tenant: {}, email: {}", tenantId, request.getEmail());

        // Validate email uniqueness within tenant
        if (employeeRepository.findByTenantIdAndEmail(tenantId, request.getEmail()).isPresent()) {
            throw new DuplicateEmployeeException(
                    "Employee with email " + request.getEmail() + " already exists in tenant");
        }

        // Validate phone uniqueness within tenant
        if (employeeRepository.findByTenantIdAndPhoneNumber(tenantId, request.getPhoneNumber()).isPresent()) {
            throw new DuplicateEmployeeException(
                    "Employee with phone number " + request.getPhoneNumber() + " already exists in tenant");
        }

        // Fetch and validate tenant
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with ID: " + tenantId));

        // Validate department exists and is active
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with ID: " + request.getDepartmentId()));
        
        if (!department.getTenantId().equals(tenantId)) {
            throw new BusinessException("INVALID_DEPARTMENT", "Department does not belong to the specified tenant");
        }
        
        if (department.getStatus() != RecordStatus.ACTIVE) {
            throw new BusinessException("INACTIVE_DEPARTMENT", "Department is not active");
        }

        // Validate designation exists and is active
        Designation designation = designationRepository.findById(request.getDesignationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Designation not found with ID: " + request.getDesignationId()));
        
        if (!designation.getTenantId().equals(tenantId)) {
            throw new BusinessException("INVALID_DESIGNATION", "Designation does not belong to the specified tenant");
        }
        
        if (designation.getStatus() != RecordStatus.ACTIVE) {
            throw new BusinessException("INACTIVE_DESIGNATION", "Designation is not active");
        }

        // Validate role exists and is active
        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Role not found with ID: " + request.getRoleId()));
        
        if (role.getStatus() != RecordStatus.ACTIVE) {
            throw new BusinessException("INACTIVE_ROLE", "Role is not active");
        }

        // Validate office if multi-office is enabled
        Office office = null;
        if (tenant.getMultiOfficeEnabled()) {
            if (request.getOfficeCode() == null || request.getOfficeCode().trim().isEmpty()) {
                throw new BusinessException("OFFICE_REQUIRED", "Office code is required when multi-office is enabled");
            }
            
            office = officeRepository.findByTenantIdAndOfficeCode(tenantId, request.getOfficeCode())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Office not found with code: " + request.getOfficeCode()));
            
            if (office.getStatus() != RecordStatus.ACTIVE) {
                throw new BusinessException("INACTIVE_OFFICE", "Office is not active");
            }
        }

        // Generate employee ID
        String employeeIdGenerated = employeeIdGenerator.generateEmployeeId(tenantId, tenant.getTenantCode());
        log.info("Generated employee ID: {} for tenant: {}", employeeIdGenerated, tenantId);

        // Create Employee entity
        Employee employee = new Employee();
        employee.setTenantId(tenantId);
        employee.setEmployeeIdGenerated(employeeIdGenerated);
        employee.setEmployeeIdCompany(request.getEmployeeIdCompany());
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setPhoneNumber(request.getPhoneNumber());
        employee.setJoiningDate(request.getJoiningDate());
        employee.setDepartment(department);
        employee.setDesignation(designation);
        employee.setRole(role);
        employee.setOffice(office);
        employee.setEmploymentType(request.getEmploymentType());
        employee.setUserType(UserType.EMPLOYEE);
        employee.setIsMasterAdmin(false);
        employee.setStatus(EmployeeStatus.ACTIVE);
        employee.setCreatedBy(TenantContext.getTenantId()); // Using tenant context for created by

        // Save employee
        employee = employeeRepository.save(employee);
        log.info("Employee created with ID: {} for tenant: {}", employee.getId(), tenantId);

        // Generate temporary password
        String temporaryPassword = passwordUtil.generateTemporaryPassword();
        String passwordHash = passwordUtil.hashPassword(temporaryPassword);

        // Create User entity
        User user = new User();
        user.setTenantId(tenantId);
        user.setEmployeeId(employee.getId());
        user.setUsername(request.getEmail());
        user.setPasswordHash(passwordHash);
        user.setUserType(UserType.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        user = userRepository.save(user);
        log.info("User created with ID: {} for employee: {}", user.getId(), employee.getId());

        // TODO: Send welcome email with temporary password
        log.info("Temporary password for {}: {}", request.getEmail(), temporaryPassword);

        // Assign reporting manager if provided
        if (request.getReportingManagerId() != null) {
            try {
                AssignManagerRequest managerRequest = new AssignManagerRequest();
                managerRequest.setEmployeeId(employee.getId());
                managerRequest.setManagerId(request.getReportingManagerId());
                
                ReportingManagerResponse managerResponse = reportingManagerService.assignManager(
                        tenantId, managerRequest);
                
                // Update employee with reporting manager mapping ID
                employee.setReportingManagerMappingId(managerResponse.getId());
                employeeRepository.save(employee);
                
                log.info("Reporting manager assigned: {} for employee: {}", 
                        request.getReportingManagerId(), employee.getId());
            } catch (Exception e) {
                log.error("Failed to assign reporting manager: {}", e.getMessage(), e);
                // Continue with onboarding even if manager assignment fails
            }
        }

        // Log audit entry
        Map<String, Object> auditData = new HashMap<>();
        auditData.put("employeeId", employee.getId());
        auditData.put("employeeIdGenerated", employeeIdGenerated);
        auditData.put("email", request.getEmail());
        auditData.put("departmentId", request.getDepartmentId());
        auditData.put("designationId", request.getDesignationId());
        
        auditLogger.logCreate(
                tenantId,
                "Employee",
                String.valueOf(employee.getId()),
                auditData,
                TenantContext.getTenantId(),
                "Employee onboarded successfully"
        );

        log.info("Employee onboarding completed successfully for: {}", employeeIdGenerated);
        
        // Return response with nested data
        return buildEmployeeResponse(employee);
    }

    @Override
    @Transactional
    public BulkOnboardResponse bulkOnboardEmployees(Integer tenantId, MultipartFile csvFile) {
        log.info("Starting bulk employee onboarding for tenant: {}, file: {}", 
                tenantId, csvFile.getOriginalFilename());

        BulkOnboardResponse response = new BulkOnboardResponse();
        
        try {
            // Parse CSV file
            List<CsvParser.EmployeeData> employeeDataList = csvParser.parseEmployeeCsv(csvFile);
            response.setTotalRecords(employeeDataList.size());
            
            log.info("Parsed {} rows from CSV", employeeDataList.size());

            // Validate all rows
            BulkValidationResult validationResult = validateBulkEmployees(tenantId, employeeDataList);
            
            log.info("Validation completed: {} valid, {} invalid", 
                    validationResult.getValidRows(), validationResult.getInvalidRows());

            // If there are validation errors, return them without processing
            if (validationResult.hasErrors()) {
                response.setSuccessCount(0);
                response.setFailureCount(validationResult.getInvalidRows());
                
                // Convert validation errors to row errors
                for (BulkValidationResult.ValidationError error : validationResult.getErrors()) {
                    response.addError(new BulkOnboardResponse.RowError(
                            error.getRowNumber(),
                            error.getEmail(),
                            error.getField() + ": " + error.getErrorMessage()
                    ));
                }
                
                log.warn("Bulk onboarding aborted due to validation errors");
                return response;
            }

            // Process valid rows in batches
            int successCount = 0;
            int failureCount = 0;
            List<CsvParser.EmployeeData> validEmployees = employeeDataList.stream()
                    .filter(data -> !data.hasParseError())
                    .collect(Collectors.toList());

            // Process in batches of 50
            int batchSize = 50;
            for (int i = 0; i < validEmployees.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, validEmployees.size());
                List<CsvParser.EmployeeData> batch = validEmployees.subList(i, endIndex);
                
                log.info("Processing batch {}-{} of {}", i + 1, endIndex, validEmployees.size());
                
                for (CsvParser.EmployeeData employeeData : batch) {
                    try {
                        // Create onboard request from employee data
                        OnboardEmployeeRequest request = new OnboardEmployeeRequest();
                        request.setFirstName(employeeData.getFirstName());
                        request.setLastName(employeeData.getLastName());
                        request.setEmail(employeeData.getEmail());
                        request.setPhoneNumber(employeeData.getPhoneNumber());
                        request.setJoiningDate(employeeData.getJoiningDate());
                        request.setDepartmentId(employeeData.getDepartmentId());
                        request.setDesignationId(employeeData.getDesignationId());
                        request.setRoleId(employeeData.getRoleId());
                        request.setOfficeCode(employeeData.getOfficeCode());
                        request.setEmploymentType(employeeData.getEmploymentType());
                        
                        // Onboard employee
                        onboardEmployee(tenantId, request);
                        successCount++;
                        
                        log.debug("Successfully onboarded employee from row {}: {}", 
                                employeeData.getRowNumber(), employeeData.getEmail());
                        
                    } catch (Exception e) {
                        failureCount++;
                        String errorMessage = e.getMessage();
                        if (errorMessage == null || errorMessage.isEmpty()) {
                            errorMessage = "Unknown error: " + e.getClass().getSimpleName();
                        }
                        
                        response.addError(new BulkOnboardResponse.RowError(
                                employeeData.getRowNumber(),
                                employeeData.getEmail(),
                                errorMessage
                        ));
                        
                        log.error("Failed to onboard employee from row {}: {}", 
                                employeeData.getRowNumber(), e.getMessage());
                    }
                }
            }

            response.setSuccessCount(successCount);
            response.setFailureCount(failureCount);
            
            log.info("Bulk onboarding completed: {} successful, {} failed", successCount, failureCount);
            
            return response;
            
        } catch (CsvParser.CsvParseException e) {
            log.error("CSV parsing failed: {}", e.getMessage(), e);
            response.setTotalRecords(0);
            response.setSuccessCount(0);
            response.setFailureCount(0);
            response.addError(new BulkOnboardResponse.RowError(0, "N/A", "CSV parsing error: " + e.getMessage()));
            return response;
        }
    }

    /**
     * Validates all employee data from CSV.
     * Checks for duplicates within tenant and within CSV batch.
     * Validates that department, designation, and role references exist.
     */
    private BulkValidationResult validateBulkEmployees(Integer tenantId, 
                                                       List<CsvParser.EmployeeData> employeeDataList) {
        log.debug("Starting bulk validation for {} employees", employeeDataList.size());
        
        BulkValidationResult result = new BulkValidationResult();
        result.setTotalRows(employeeDataList.size());
        
        // Fetch tenant to check multi-office setting
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with ID: " + tenantId));

        // Track emails and phones within CSV to detect duplicates
        Map<String, Integer> emailToRow = new HashMap<>();
        Map<String, Integer> phoneToRow = new HashMap<>();
        
        // Fetch all departments, designations, and roles for this tenant
        Map<String, Department> departmentsByCode = departmentRepository
                .findByTenantIdAndStatus(tenantId, RecordStatus.ACTIVE)
                .stream()
                .collect(Collectors.toMap(Department::getCode, d -> d));
        
        Map<String, Designation> designationsByName = designationRepository
                .findByTenantId(tenantId)
                .stream()
                .filter(d -> d.getStatus() == RecordStatus.ACTIVE)
                .collect(Collectors.toMap(Designation::getName, d -> d));
        
        Map<String, Role> rolesByName = roleRepository
                .findByStatus(RecordStatus.ACTIVE)
                .stream()
                .collect(Collectors.toMap(Role::getName, r -> r));
        
        Map<String, Office> officesByCode = new HashMap<>();
        if (tenant.getMultiOfficeEnabled()) {
            officesByCode = officeRepository
                    .findByTenantIdAndStatus(tenantId, RecordStatus.ACTIVE)
                    .stream()
                    .collect(Collectors.toMap(Office::getOfficeCode, o -> o));
        }
        
        int validCount = 0;
        int invalidCount = 0;
        
        for (CsvParser.EmployeeData employeeData : employeeDataList) {
            boolean hasError = false;
            
            // Skip if there was a parse error
            if (employeeData.hasParseError()) {
                result.addError(new BulkValidationResult.ValidationError(
                        employeeData.getRowNumber(),
                        employeeData.getEmail(),
                        "parse",
                        employeeData.getParseError()
                ));
                invalidCount++;
                continue;
            }
            
            // Validate email uniqueness within tenant
            if (employeeRepository.findByTenantIdAndEmail(tenantId, employeeData.getEmail()).isPresent()) {
                result.addError(new BulkValidationResult.ValidationError(
                        employeeData.getRowNumber(),
                        employeeData.getEmail(),
                        "email",
                        "Email already exists in tenant"
                ));
                hasError = true;
            }
            
            // Validate email uniqueness within CSV
            if (emailToRow.containsKey(employeeData.getEmail())) {
                result.addError(new BulkValidationResult.ValidationError(
                        employeeData.getRowNumber(),
                        employeeData.getEmail(),
                        "email",
                        "Duplicate email in CSV (also in row " + emailToRow.get(employeeData.getEmail()) + ")"
                ));
                hasError = true;
            } else {
                emailToRow.put(employeeData.getEmail(), employeeData.getRowNumber());
            }
            
            // Validate phone uniqueness within tenant
            if (employeeRepository.findByTenantIdAndPhoneNumber(tenantId, employeeData.getPhoneNumber()).isPresent()) {
                result.addError(new BulkValidationResult.ValidationError(
                        employeeData.getRowNumber(),
                        employeeData.getEmail(),
                        "phone",
                        "Phone number already exists in tenant"
                ));
                hasError = true;
            }
            
            // Validate phone uniqueness within CSV
            if (phoneToRow.containsKey(employeeData.getPhoneNumber())) {
                result.addError(new BulkValidationResult.ValidationError(
                        employeeData.getRowNumber(),
                        employeeData.getEmail(),
                        "phone",
                        "Duplicate phone number in CSV (also in row " + phoneToRow.get(employeeData.getPhoneNumber()) + ")"
                ));
                hasError = true;
            } else {
                phoneToRow.put(employeeData.getPhoneNumber(), employeeData.getRowNumber());
            }
            
            // Validate department exists
            Department department = departmentsByCode.get(employeeData.getDepartmentCode());
            if (department == null) {
                result.addError(new BulkValidationResult.ValidationError(
                        employeeData.getRowNumber(),
                        employeeData.getEmail(),
                        "department",
                        "Department with code '" + employeeData.getDepartmentCode() + "' not found or inactive"
                ));
                hasError = true;
            } else {
                employeeData.setDepartmentId(department.getId());
            }
            
            // Validate designation exists
            Designation designation = designationsByName.get(employeeData.getDesignationName());
            if (designation == null) {
                result.addError(new BulkValidationResult.ValidationError(
                        employeeData.getRowNumber(),
                        employeeData.getEmail(),
                        "designation",
                        "Designation '" + employeeData.getDesignationName() + "' not found or inactive"
                ));
                hasError = true;
            } else {
                employeeData.setDesignationId(designation.getId());
            }
            
            // Validate role exists
            Role role = rolesByName.get(employeeData.getRoleName());
            if (role == null) {
                result.addError(new BulkValidationResult.ValidationError(
                        employeeData.getRowNumber(),
                        employeeData.getEmail(),
                        "role",
                        "Role '" + employeeData.getRoleName() + "' not found or inactive"
                ));
                hasError = true;
            } else {
                employeeData.setRoleId(role.getId());
            }
            
            // Validate office if multi-office is enabled
            if (tenant.getMultiOfficeEnabled()) {
                if (employeeData.getOfficeCode() == null || employeeData.getOfficeCode().trim().isEmpty()) {
                    result.addError(new BulkValidationResult.ValidationError(
                            employeeData.getRowNumber(),
                            employeeData.getEmail(),
                            "officeCode",
                            "Office code is required when multi-office is enabled"
                    ));
                    hasError = true;
                } else {
                    Office office = officesByCode.get(employeeData.getOfficeCode());
                    if (office == null) {
                        result.addError(new BulkValidationResult.ValidationError(
                                employeeData.getRowNumber(),
                                employeeData.getEmail(),
                                "officeCode",
                                "Office with code '" + employeeData.getOfficeCode() + "' not found or inactive"
                        ));
                        hasError = true;
                    }
                }
            }
            
            if (hasError) {
                invalidCount++;
            } else {
                validCount++;
            }
        }
        
        result.setValidRows(validCount);
        result.setInvalidRows(invalidCount);
        
        log.debug("Validation completed: {} valid, {} invalid", validCount, invalidCount);
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployee(Integer tenantId, Long employeeId) {
        log.debug("Fetching employee: {} for tenant: {}", employeeId, tenantId);
        
        Employee employee = employeeRepository.findByIdAndTenantId(employeeId, tenantId)
                .orElseThrow(() -> new EmployeeNotFoundException(tenantId, employeeId));
        
        return buildEmployeeResponse(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getEmployees(Integer tenantId, Integer officeId, 
                                               Integer departmentId, EmployeeStatus status, 
                                               Pageable pageable) {
        log.debug("Fetching employees for tenant: {} with filters - office: {}, department: {}, status: {}", 
                tenantId, officeId, departmentId, status);
        
        Page<Employee> employees = employeeRepository.findByTenantIdWithFilters(
                tenantId, officeId, departmentId, status, pageable);
        
        return employees.map(this::buildEmployeeResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesByOffice(Integer tenantId, Integer officeId) {
        log.debug("Fetching employees for tenant: {} and office: {}", tenantId, officeId);
        
        List<Employee> employees = employeeRepository.findByTenantIdAndOffice_OfficeId(tenantId, officeId);
        
        return employees.stream()
                .map(this::buildEmployeeResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeResponse updateEmployee(Integer tenantId, Long employeeId, OnboardEmployeeRequest request) {
        log.info("Updating employee: {} for tenant: {}", employeeId, tenantId);
        
        // Fetch existing employee
        Employee employee = employeeRepository.findByIdAndTenantId(employeeId, tenantId)
                .orElseThrow(() -> new EmployeeNotFoundException(tenantId, employeeId));
        
        // Store old values for audit
        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("firstName", employee.getFirstName());
        oldValues.put("lastName", employee.getLastName());
        oldValues.put("email", employee.getEmail());
        oldValues.put("phoneNumber", employee.getPhoneNumber());
        oldValues.put("departmentId", employee.getDepartment().getId());
        oldValues.put("designationId", employee.getDesignation().getId());
        oldValues.put("roleId", employee.getRole().getId());
        
        // Validate email uniqueness if changed
        if (!employee.getEmail().equals(request.getEmail())) {
            if (employeeRepository.findByTenantIdAndEmail(tenantId, request.getEmail()).isPresent()) {
                throw new DuplicateEmployeeException(
                        "Employee with email " + request.getEmail() + " already exists in tenant");
            }
        }
        
        // Validate phone uniqueness if changed
        if (!employee.getPhoneNumber().equals(request.getPhoneNumber())) {
            if (employeeRepository.findByTenantIdAndPhoneNumber(tenantId, request.getPhoneNumber()).isPresent()) {
                throw new DuplicateEmployeeException(
                        "Employee with phone number " + request.getPhoneNumber() + " already exists in tenant");
            }
        }
        
        // Validate and fetch department if changed
        if (!employee.getDepartment().getId().equals(request.getDepartmentId())) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Department not found with ID: " + request.getDepartmentId()));
            
            if (!department.getTenantId().equals(tenantId)) {
                throw new BusinessException("INVALID_DEPARTMENT", "Department does not belong to the specified tenant");
            }
            
            if (department.getStatus() != RecordStatus.ACTIVE) {
                throw new BusinessException("INACTIVE_DEPARTMENT", "Department is not active");
            }
            
            employee.setDepartment(department);
        }
        
        // Validate and fetch designation if changed
        if (!employee.getDesignation().getId().equals(request.getDesignationId())) {
            Designation designation = designationRepository.findById(request.getDesignationId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Designation not found with ID: " + request.getDesignationId()));
            
            if (!designation.getTenantId().equals(tenantId)) {
                throw new BusinessException("INVALID_DESIGNATION", "Designation does not belong to the specified tenant");
            }
            
            if (designation.getStatus() != RecordStatus.ACTIVE) {
                throw new BusinessException("INACTIVE_DESIGNATION", "Designation is not active");
            }
            
            employee.setDesignation(designation);
        }
        
        // Validate and fetch role if changed
        if (!employee.getRole().getId().equals(request.getRoleId())) {
            Role role = roleRepository.findById(request.getRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Role not found with ID: " + request.getRoleId()));
            
            if (role.getStatus() != RecordStatus.ACTIVE) {
                throw new BusinessException("INACTIVE_ROLE", "Role is not active");
            }
            
            employee.setRole(role);
        }
        
        // Update basic fields (prevent changes to tenantId, employeeIdGenerated, isMasterAdmin)
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setPhoneNumber(request.getPhoneNumber());
        employee.setJoiningDate(request.getJoiningDate());
        employee.setEmploymentType(request.getEmploymentType());
        employee.setEmployeeIdCompany(request.getEmployeeIdCompany());
        
        // Save updated employee
        employee = employeeRepository.save(employee);
        
        // Store new values for audit
        Map<String, Object> newValues = new HashMap<>();
        newValues.put("firstName", employee.getFirstName());
        newValues.put("lastName", employee.getLastName());
        newValues.put("email", employee.getEmail());
        newValues.put("phoneNumber", employee.getPhoneNumber());
        newValues.put("departmentId", employee.getDepartment().getId());
        newValues.put("designationId", employee.getDesignation().getId());
        newValues.put("roleId", employee.getRole().getId());
        
        // Log audit entry
        auditLogger.logUpdate(
                tenantId,
                "Employee",
                String.valueOf(employee.getId()),
                oldValues,
                newValues,
                TenantContext.getTenantId(),
                "Employee updated"
        );
        
        log.info("Employee updated successfully: {}", employeeId);
        
        return buildEmployeeResponse(employee);
    }

    /**
     * Builds an EmployeeResponse with all nested data.
     */
    private EmployeeResponse buildEmployeeResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setTenantId(employee.getTenantId());
        response.setEmployeeIdGenerated(employee.getEmployeeIdGenerated());
        response.setEmployeeIdCompany(employee.getEmployeeIdCompany());
        response.setFirstName(employee.getFirstName());
        response.setLastName(employee.getLastName());
        response.setEmail(employee.getEmail());
        response.setPhoneNumber(employee.getPhoneNumber());
        response.setJoiningDate(employee.getJoiningDate());
        response.setEmploymentType(employee.getEmploymentType());
        response.setUserType(employee.getUserType());
        response.setIsMasterAdmin(employee.getIsMasterAdmin());
        response.setStatus(employee.getStatus());
        response.setCreatedAt(employee.getCreatedAt());
        response.setUpdatedAt(employee.getUpdatedAt());
        
        // Build department response
        if (employee.getDepartment() != null) {
            DepartmentResponse deptResponse = new DepartmentResponse();
            deptResponse.setId(employee.getDepartment().getId());
            deptResponse.setName(employee.getDepartment().getName());
            deptResponse.setCode(employee.getDepartment().getCode());
            response.setDepartment(deptResponse);
        }
        
        // Build designation response
        if (employee.getDesignation() != null) {
            DesignationResponse desigResponse = new DesignationResponse();
            desigResponse.setId(employee.getDesignation().getId());
            desigResponse.setName(employee.getDesignation().getName());
            response.setDesignation(desigResponse);
        }
        
        // Build role response
        if (employee.getRole() != null) {
            RoleResponse roleResponse = new RoleResponse();
            roleResponse.setId(employee.getRole().getId());
            roleResponse.setName(employee.getRole().getName());
            roleResponse.setHierarchyLevel(employee.getRole().getHierarchyLevel());
            response.setRole(roleResponse);
        }
        
        // Build office response
        if (employee.getOffice() != null) {
            OfficeResponse officeResponse = new OfficeResponse();
            officeResponse.setOfficeId(employee.getOffice().getOfficeId());
            officeResponse.setOfficeCode(employee.getOffice().getOfficeCode());
            officeResponse.setOfficeName(employee.getOffice().getOfficeName());
            response.setOffice(officeResponse);
        }
        
        // Build reporting manager summary if exists
        if (employee.getReportingManagerMappingId() != null) {
            // TODO: Fetch reporting manager details
            // For now, we'll leave it null as ReportingManagerService is not fully implemented
        }
        
        return response;
    }
}
