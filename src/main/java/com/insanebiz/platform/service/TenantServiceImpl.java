package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.ProvisionTenantRequest;
import com.insanebiz.platform.dto.request.TenantConfigRequest;
import com.insanebiz.platform.dto.response.OfficeResponse;
import com.insanebiz.platform.dto.response.TenantResponse;
import com.insanebiz.platform.entity.*;
import com.insanebiz.platform.exception.BusinessException;
import com.insanebiz.platform.exception.InvalidTenantCodeException;
import com.insanebiz.platform.exception.TenantAccessDeniedException;
import com.insanebiz.platform.exception.TenantNotFoundException;
import com.insanebiz.platform.repository.*;
import com.insanebiz.platform.security.TenantContext;
import com.insanebiz.platform.util.AuditLogger;
import com.insanebiz.platform.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Implementation of TenantService.
 * Manages tenant provisioning, configuration, and lifecycle.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TenantServiceImpl implements TenantService {

    private final TenantRepository tenantRepository;
    private final TenantSequenceRepository tenantSequenceRepository;
    private final OfficeRepository officeRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final RoleRepository roleRepository;
    private final DesignationRepository designationRepository;
    private final PasswordUtil passwordUtil;
    private final AuditLogger auditLogger;

    // Valid module names for validation
    private static final List<String> VALID_MODULES = Arrays.asList(
            "HRMS", "CRM", "LEADS", "PROJECTS", "ASSETS", "EXPENSES"
    );

    @Override
    @Transactional
    public TenantResponse provisionTenant(ProvisionTenantRequest request) {
        log.info("Provisioning new tenant with code: {}", request.getTenantCode());

        // Validate unique tenant code
        tenantRepository.findByTenantCode(request.getTenantCode())
                .ifPresent(existing -> {
                    throw new InvalidTenantCodeException(
                            "Tenant code " + request.getTenantCode() + " already exists"
                    );
                });

        // Create Tenant entity
        Tenant tenant = new Tenant();
        tenant.setTenantCode(request.getTenantCode());
        tenant.setName(request.getName());
        tenant.setIndustry(request.getIndustry());
        tenant.setSubscriptionStart(LocalDate.now());
        tenant.setSubscriptionExpiry(request.getSubscriptionExpiry());
        tenant.setMaxHeadcount(request.getMaxHeadcount());
        tenant.setModuleDefaults(request.getModuleDefaults());
        tenant.setAutoAuthorizerForManager(
                request.getAutoAuthorizerForManager() != null ? 
                request.getAutoAuthorizerForManager() : true
        );
        tenant.setMultiOfficeEnabled(
                request.getMultiOfficeEnabled() != null ? 
                request.getMultiOfficeEnabled() : true
        );
        tenant.setEmployeeIdCompanyEnabled(
                request.getEmployeeIdCompanyEnabled() != null ? 
                request.getEmployeeIdCompanyEnabled() : false
        );
        tenant.setTenantStatus(TenantStatus.ACTIVE);

        Tenant savedTenant = tenantRepository.save(tenant);
        log.info("Tenant created with ID: {}", savedTenant.getId());

        // Initialize TenantSequence
        TenantSequence tenantSequence = new TenantSequence();
        tenantSequence.setTenantId(savedTenant.getId());
        tenantSequence.setLastEmployeeSeq(0);
        tenantSequenceRepository.save(tenantSequence);
        log.info("Tenant sequence initialized for tenant: {}", savedTenant.getId());

        // Create Head Office if multi-office enabled
        Office headOffice = null;
        if (savedTenant.getMultiOfficeEnabled()) {
            headOffice = new Office();
            headOffice.setTenantId(savedTenant.getId());
            headOffice.setOfficeCode("HQ");
            headOffice.setOfficeName("Head Office");
            headOffice.setStatus(RecordStatus.ACTIVE);
            headOffice = officeRepository.save(headOffice);
            log.info("Head office created for tenant: {}", savedTenant.getId());
        }

        // Create default department for Master Admin
        Department defaultDepartment = createDefaultDepartment(savedTenant.getId());
        
        // Create or get default role for Master Admin
        Role defaultRole = getOrCreateDefaultRole();
        
        // Create default designation for Master Admin
        Designation defaultDesignation = createDefaultDesignation(
                savedTenant.getId(), defaultDepartment, defaultRole
        );

        // Create Master Admin Employee
        Employee masterAdmin = new Employee();
        masterAdmin.setTenantId(savedTenant.getId());
        masterAdmin.setEmployeeIdGenerated("EMP-" + request.getTenantCode() + "-00000");
        masterAdmin.setFirstName(request.getMasterAdminFirstName());
        masterAdmin.setLastName(request.getMasterAdminLastName());
        masterAdmin.setEmail(request.getMasterAdminEmail());
        masterAdmin.setPhoneNumber(request.getMasterAdminPhone());
        masterAdmin.setJoiningDate(LocalDate.now());
        masterAdmin.setDepartment(defaultDepartment);
        masterAdmin.setDesignation(defaultDesignation);
        masterAdmin.setRole(defaultRole);
        masterAdmin.setOffice(headOffice);
        masterAdmin.setEmploymentType(EmploymentType.FULL_TIME);
        masterAdmin.setUserType(UserType.MASTER_ADMIN);
        masterAdmin.setIsMasterAdmin(true);
        masterAdmin.setStatus(EmployeeStatus.ACTIVE);

        Employee savedMasterAdmin = employeeRepository.save(masterAdmin);
        log.info("Master admin employee created with ID: {}", savedMasterAdmin.getId());

        // Generate temporary password
        String temporaryPassword = passwordUtil.generateTemporaryPassword();
        String hashedPassword = passwordUtil.hashPassword(temporaryPassword);

        // Create User for Master Admin
        User masterAdminUser = new User();
        masterAdminUser.setTenantId(savedTenant.getId());
        masterAdminUser.setEmployeeId(savedMasterAdmin.getId());
        masterAdminUser.setUsername(request.getMasterAdminEmail());
        masterAdminUser.setPasswordHash(hashedPassword);
        masterAdminUser.setUserType(UserType.MASTER_ADMIN);
        masterAdminUser.setStatus(UserStatus.ACTIVE);

        userRepository.save(masterAdminUser);
        log.info("Master admin user created for employee: {}", savedMasterAdmin.getId());

        // Log audit entry for tenant creation
        auditLogger.logCreate(
                savedTenant.getId(),
                "Tenant",
                savedTenant.getId().toString(),
                savedTenant,
                null,  // No user context during provisioning
                "Tenant provisioned with master admin"
        );

        // TODO: Send email with temporary password to master admin
        log.info("Temporary password for master admin: {}", temporaryPassword);
        log.info("Tenant provisioning completed for: {}", savedTenant.getTenantCode());

        return mapToResponse(savedTenant, headOffice);
    }

    @Override
    @Transactional(readOnly = true)
    public TenantResponse getTenant(Integer tenantId) {
        log.debug("Retrieving tenant with ID: {}", tenantId);

        // Check tenant isolation
        validateTenantAccess(tenantId);

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new TenantNotFoundException(
                        "Tenant not found with ID: " + tenantId
                ));

        // Get head office if multi-office enabled
        Office headOffice = null;
        if (tenant.getMultiOfficeEnabled()) {
            headOffice = officeRepository.findByTenantIdAndOfficeCode(tenantId, "HQ")
                    .orElse(null);
        }

        return mapToResponse(tenant, headOffice);
    }

    @Override
    @Transactional
    public TenantResponse updateTenantConfig(Integer tenantId, TenantConfigRequest request) {
        log.info("Updating configuration for tenant: {}", tenantId);

        // Check tenant isolation
        validateTenantAccess(tenantId);

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new TenantNotFoundException(
                        "Tenant not found with ID: " + tenantId
                ));

        // Store old values for audit
        Tenant oldTenant = new Tenant();
        oldTenant.setModuleDefaults(tenant.getModuleDefaults());
        oldTenant.setAutoAuthorizerForManager(tenant.getAutoAuthorizerForManager());
        oldTenant.setMultiOfficeEnabled(tenant.getMultiOfficeEnabled());
        oldTenant.setEmployeeIdCompanyEnabled(tenant.getEmployeeIdCompanyEnabled());

        // Validate and update module defaults
        if (request.getModuleDefaults() != null) {
            validateModuleNames(request.getModuleDefaults());
            tenant.setModuleDefaults(request.getModuleDefaults());
        }

        // Update configuration flags
        if (request.getAutoAuthorizerForManager() != null) {
            tenant.setAutoAuthorizerForManager(request.getAutoAuthorizerForManager());
        }
        if (request.getMultiOfficeEnabled() != null) {
            tenant.setMultiOfficeEnabled(request.getMultiOfficeEnabled());
        }
        if (request.getEmployeeIdCompanyEnabled() != null) {
            tenant.setEmployeeIdCompanyEnabled(request.getEmployeeIdCompanyEnabled());
        }

        Tenant updatedTenant = tenantRepository.save(tenant);

        // Log audit entry
        auditLogger.logUpdate(
                tenantId,
                "Tenant",
                tenantId.toString(),
                oldTenant,
                updatedTenant,
                getCurrentUserId(),
                "Tenant configuration updated"
        );

        log.info("Tenant configuration updated for: {}", tenantId);

        // Get head office if multi-office enabled
        Office headOffice = null;
        if (updatedTenant.getMultiOfficeEnabled()) {
            headOffice = officeRepository.findByTenantIdAndOfficeCode(tenantId, "HQ")
                    .orElse(null);
        }

        return mapToResponse(updatedTenant, headOffice);
    }

    /**
     * Creates a default department for the tenant.
     */
    private Department createDefaultDepartment(Integer tenantId) {
        Department department = new Department();
        department.setTenantId(tenantId);
        department.setName("Administration");
        department.setCode("ADMIN");
        department.setModuleAccess(VALID_MODULES);
        department.setStatus(RecordStatus.ACTIVE);
        return departmentRepository.save(department);
    }

    /**
     * Gets or creates a default role for Master Admin.
     */
    private Role getOrCreateDefaultRole() {
        return roleRepository.findByStatus(RecordStatus.ACTIVE).stream()
                .filter(role -> "Master Admin".equals(role.getName()))
                .findFirst()
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName("Master Admin");
                    role.setHierarchyLevel(10);
                    role.setCanApproveLeave(true);
                    role.setCanApproveAsset(true);
                    role.setCanApproveReimbursement(true);
                    role.setCanApproveTravel(true);
                    role.setStatus(RecordStatus.ACTIVE);
                    return roleRepository.save(role);
                });
    }

    /**
     * Creates a default designation for the tenant.
     */
    private Designation createDefaultDesignation(Integer tenantId, Department department, Role role) {
        Designation designation = new Designation();
        designation.setTenantId(tenantId);
        designation.setDepartment(department);
        designation.setRole(role);
        designation.setName("Master Administrator");
        designation.setStatus(RecordStatus.ACTIVE);
        return designationRepository.save(designation);
    }

    /**
     * Validates that all module names are valid.
     */
    private void validateModuleNames(List<String> moduleNames) {
        if (moduleNames == null || moduleNames.isEmpty()) {
            return;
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

    @Override
    @Transactional(readOnly = true)
    public List<TenantResponse> getAllTenants() {
        log.debug("Retrieving all tenants");

        List<Tenant> tenants = tenantRepository.findAll();
        
        return tenants.stream()
                .map(tenant -> {
                    Office headOffice = null;
                    if (tenant.getMultiOfficeEnabled()) {
                        headOffice = officeRepository.findByTenantIdAndOfficeCode(
                                tenant.getId(), "HQ"
                        ).orElse(null);
                    }
                    return mapToResponse(tenant, headOffice);
                })
                .toList();
    }

    /**
     * Maps Tenant entity to TenantResponse DTO.
     */
    private TenantResponse mapToResponse(Tenant tenant, Office headOffice) {
        TenantResponse response = new TenantResponse();
        response.setId(tenant.getId());
        response.setTenantCode(tenant.getTenantCode());
        response.setName(tenant.getName());
        response.setIndustry(tenant.getIndustry());
        response.setSubscriptionStart(tenant.getSubscriptionStart());
        response.setSubscriptionExpiry(tenant.getSubscriptionExpiry());
        response.setMaxHeadcount(tenant.getMaxHeadcount());
        response.setModuleDefaults(tenant.getModuleDefaults());
        response.setAutoAuthorizerForManager(tenant.getAutoAuthorizerForManager());
        response.setMultiOfficeEnabled(tenant.getMultiOfficeEnabled());
        response.setEmployeeIdCompanyEnabled(tenant.getEmployeeIdCompanyEnabled());
        response.setTenantStatus(tenant.getTenantStatus());
        response.setCreatedAt(tenant.getCreatedAt());
        response.setUpdatedAt(tenant.getUpdatedAt());

        if (headOffice != null) {
            OfficeResponse officeResponse = new OfficeResponse();
            officeResponse.setOfficeId(headOffice.getOfficeId());
            officeResponse.setTenantId(headOffice.getTenantId());
            officeResponse.setOfficeCode(headOffice.getOfficeCode());
            officeResponse.setOfficeName(headOffice.getOfficeName());
            officeResponse.setAddress(headOffice.getAddress());
            officeResponse.setCity(headOffice.getCity());
            officeResponse.setState(headOffice.getState());
            officeResponse.setCountry(headOffice.getCountry());
            officeResponse.setStatus(headOffice.getStatus());
            response.setHeadOffice(officeResponse);
        }

        return response;
    }
}
