# Implementation Plan - Insane Biz Platform Core Foundation

## Overview
This implementation plan breaks down the core foundation development into incremental, actionable tasks. Each task builds upon previous ones, ensuring a solid foundation before adding complexity. The plan focuses exclusively on coding activities that can be executed by a development agent.

---

## Phase 1: Project Setup and Database Foundation

- [x] 1. Initialize Spring Boot project structure





  - Create Maven project with Spring Boot 3.2+, Java 21, Spring Data JPA, Spring Security, MySQL driver
  - Configure application.yml with database connection, JPA settings, and logging
  - Set up package structure: config, controller, service, repository, entity, dto, security, exception, util
  - Add dependencies: SpringDoc OpenAPI, Lombok, Flyway, BCrypt, JWT library (jjwt)
  - _Requirements: 2.1, 2.2, 2.3_

- [x] 2. Create database schema with Flyway migrations





- [x] 2.1 Create initial migration for core tables


  - Write V1__create_core_tables.sql with tenant_enquiries, tenants, tenant_sequences, users tables
  - Add indexes on tenant_id, tenant_code (unique), username
  - Set up proper foreign key constraints and default values
  - _Requirements: 1.1, 1.2, 1.3, 2.1, 2.2, 2.3, 3.1, 3.2_

- [x] 2.2 Create migration for organizational structure tables


  - Write V2__create_org_tables.sql with offices, departments, roles, designations tables
  - Add designation_module_permissions table with unique constraint on (tenant_id, designation_id, module_name)
  - Create indexes for tenant-scoped queries
  - _Requirements: 4.1, 4.2, 5.1, 5.2, 6.1, 6.2, 10.1, 10.2_

- [x] 2.3 Create migration for employee and relationship tables


  - Write V3__create_employee_tables.sql with employees, reporting_managers, authorizers tables
  - Add user_module_permissions and audit_log tables
  - Create composite unique indexes on (tenant_id, employee_id_generated), (tenant_id, email), (tenant_id, phone_number)
  - _Requirements: 7.1, 7.2, 7.3, 8.1, 8.2, 9.1, 9.2, 12.1, 12.2_

---

## Phase 2: Core Entities and Enums

- [x] 3. Create enum classes and base entities



- [x] 3.1 Define enum types


  - Create TenantStatus, UserType, UserStatus, EmployeeStatus, EmploymentType enums
  - Create RecordStatus, ApprovalType enums for reporting managers and authorizers
  - _Requirements: 2.5, 3.6, 7.4, 9.4_

- [x] 3.2 Create base audit entity


  - Implement BaseAuditEntity with createdAt, updatedAt, createdBy fields
  - Configure JPA auditing with @EntityListeners(AuditingEntityListener.class)
  - _Requirements: 12.1, 12.2_

---

## Phase 3: Entity Layer Implementation

- [x] 4. Implement tenant and authentication entities





- [x] 4.1 Create Tenant entity


  - Map all fields: id, tenantCode, name, industry, subscription dates, configuration flags
  - Add JSON type for moduleDefaults using Hibernate JSON type
  - Extend BaseAuditEntity for audit fields
  - _Requirements: 2.1, 2.2, 2.3, 15.1, 15.2_

- [x] 4.2 Create TenantEnquiry entity


  - Map all fields: companyName, contactPerson, email, phone, industry, status
  - Add validation annotations for email format and required fields
  - _Requirements: 1.1, 1.2, 1.3_

- [x] 4.3 Create User entity


  - Map fields: id, tenantId (nullable), employeeId, username, passwordHash, userType, lastLogin, status
  - Add unique constraint on username
  - _Requirements: 3.1, 3.2, 3.3, 3.4_

- [x] 4.4 Create TenantSequence entity


  - Map fields: tenantId (PK), lastEmployeeSeq, updatedAt
  - Configure for optimistic locking with @Version
  - _Requirements: 7.2, 7.3_

- [x] 5. Implement organizational structure entities





- [x] 5.1 Create Office entity


  - Map fields: officeId, tenantId, officeCode, officeName, address, city, state, country, status
  - Add unique constraint on (tenant_id, office_code)
  - _Requirements: 10.1, 10.2, 10.3_

- [x] 5.2 Create Department entity


  - Map fields: id, tenantId, name, code, moduleAccess (JSON), status
  - Add unique constraint on (tenant_id, code)
  - _Requirements: 4.1, 4.2, 4.3_

- [x] 5.3 Create Role entity


  - Map fields: id, name, hierarchyLevel, approval flags (leave, asset, reimbursement, travel), status
  - Add unique constraint on name (global roles)
  - _Requirements: 5.1, 5.2, 5.3_

- [x] 5.4 Create Designation entity


  - Map fields: id, tenantId, departmentId, roleId, name, status
  - Add ManyToOne relationships to Department and Role
  - _Requirements: 6.1, 6.2_

- [x] 5.5 Create DesignationModulePermission entity


  - Map fields: id, tenantId, designationId, moduleName, permission flags (canView, canCreate, canEdit, canApply, canPrint, canApprove)
  - Add unique constraint on (tenant_id, designation_id, module_name)
  - _Requirements: 6.2, 6.3, 14.1_

- [x] 6. Implement employee and relationship entities



- [x] 6.1 Create Employee entity


  - Map all basic fields: id, tenantId, employeeIdCompany, employeeIdGenerated, firstName, lastName, email, phoneNumber
  - Add employment fields: joiningDate, employmentType, userType, isMasterAdmin, status
  - Add ManyToOne relationships to Department, Designation, Role, Office
  - Add reportingManagerMappingId field for current manager reference
  - Add composite unique constraints on (tenant_id, employee_id_generated), (tenant_id, email), (tenant_id, phone_number)
  - _Requirements: 7.1, 7.2, 7.4, 7.5, 7.6_

- [x] 6.2 Create ReportingManager entity


  - Map fields: id, tenantId, employeeId, managerId, designationIds, departmentId, hierarchyLevel
  - Add effective dates: effectiveFrom, effectiveTo, status
  - Add unique constraint on (tenant_id, employee_id, effective_from)
  - _Requirements: 8.1, 8.2, 8.3, 8.5_

- [x] 6.3 Create Authorizer entity


  - Map fields: id, tenantId, employeeId, designationId, departmentId, approvalType, effectiveFrom, effectiveTo, status
  - Add unique constraint on (tenant_id, employee_id, approval_type)
  - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5_

- [x] 6.4 Create UserModulePermission entity


  - Map fields: id, tenantId, userId, moduleName, permission flags, assignedBy
  - Add unique constraint on (tenant_id, user_id, module_name)
  - _Requirements: 14.2_

- [x] 6.5 Create AuditLog entity


  - Map fields: id, tenantId, entityType, entityId, action, performedBy, ipAddress, oldValue (JSON), newValue (JSON), notes
  - Add index on (tenant_id, entity_type, created_at)
  - _Requirements: 12.1, 12.2, 12.3, 12.4_

---

## Phase 4: Repository Layer

- [x] 7. Create JPA repositories for all entities



- [x] 7.1 Create tenant and authentication repositories


  - Implement TenantRepository with findByTenantCode, findByTenantStatus methods
  - Implement TenantEnquiryRepository with findByContactEmail, findByStatus methods
  - Implement UserRepository with findByUsername, findByTenantIdAndEmployeeId methods
  - Implement TenantSequenceRepository with custom method for atomic increment with locking
  - _Requirements: 1.2, 2.1, 3.1, 7.2, 11.1_

- [x] 7.2 Create organizational structure repositories


  - Implement OfficeRepository with findByTenantIdAndStatus, findByTenantIdAndOfficeCode methods
  - Implement DepartmentRepository with findByTenantIdAndStatus, findByTenantIdAndCode methods
  - Implement RoleRepository with findByStatus, findByHierarchyLevelGreaterThan methods
  - Implement DesignationRepository with findByTenantIdAndDepartmentId methods
  - Implement DesignationModulePermissionRepository with findByTenantIdAndDesignationId methods
  - _Requirements: 4.1, 5.1, 6.1, 10.1, 11.1_

- [x] 7.3 Create employee and relationship repositories


  - Implement EmployeeRepository with findByTenantIdAndEmail, findByTenantIdAndEmployeeIdGenerated, findByTenantIdAndOfficeId methods
  - Implement ReportingManagerRepository with findActiveByTenantIdAndEmployeeId, findByTenantIdAndEmployeeIdOrderByEffectiveFromDesc methods
  - Implement AuthorizerRepository with findActiveByTenantIdAndEmployeeIdAndApprovalType, findActiveByTenantIdAndApprovalType methods
  - Implement UserModulePermissionRepository with findByTenantIdAndUserId methods
  - Implement AuditLogRepository with findByTenantIdAndEntityTypeAndCreatedAtBetween methods
  - Add @Query annotations for complex queries with tenant isolation
  - _Requirements: 7.1, 8.1, 9.1, 11.1, 11.2, 12.5_

---

## Phase 5: DTOs and Validation

- [x] 8. Create request and response DTOs





- [x] 8.1 Create authentication DTOs


  - Implement LoginRequest with email/username and password fields
  - Implement LoginResponse with token, userType, tenantId, employeeId fields
  - Implement ChangePasswordRequest with oldPassword and newPassword fields
  - Add Jakarta validation annotations (@NotBlank, @Email, @Size)
  - _Requirements: 3.1, 3.2, 3.3_

- [x] 8.2 Create tenant management DTOs


  - Implement TenantEnquiryRequest with all enquiry fields and validation
  - Implement ProvisionTenantRequest with tenant details, master admin info
  - Implement TenantResponse with all tenant fields and nested office/config data
  - Implement TenantConfigRequest for updating tenant settings
  - _Requirements: 1.1, 2.1, 2.2, 2.5, 15.3, 15.4_

- [x] 8.3 Create organizational structure DTOs


  - Implement OfficeRequest and OfficeResponse
  - Implement DepartmentRequest and DepartmentResponse with moduleAccess list
  - Implement RoleRequest and RoleResponse with hierarchy and approval flags
  - Implement DesignationRequest and DesignationResponse with nested department/role
  - Implement DesignationPermissionRequest and DesignationPermissionResponse
  - _Requirements: 4.1, 4.2, 5.1, 6.1, 6.2, 10.1_

- [x] 8.4 Create employee management DTOs


  - Implement OnboardEmployeeRequest with all required fields and validation
  - Implement EmployeeResponse with nested department, designation, role, office, reporting manager
  - Implement BulkOnboardRequest for CSV upload metadata
  - Implement BulkOnboardResponse with success/failure summary and error details per row
  - _Requirements: 7.1, 7.4, 7.5, 13.1, 13.2, 13.5_

- [x] 8.5 Create relationship management DTOs


  - Implement AssignManagerRequest with employeeId and managerId
  - Implement ReportingManagerResponse with employee and manager details, effective dates
  - Implement CreateAuthorizerRequest with employeeId, approvalType, effective dates
  - Implement AuthorizerResponse with employee details and approval scope
  - _Requirements: 8.1, 8.2, 9.1, 9.2_

- [x] 8.6 Create permission and audit DTOs


  - Implement EffectivePermissionsResponse with map of module to permission flags
  - Implement AuditLogFilter with tenantId, entityType, dateRange, performedBy filters
  - Implement AuditLogResponse with all audit fields
  - _Requirements: 12.5, 14.1, 14.2, 14.3_

---

## Phase 6: Security and Utilities

- [x] 9. Implement security infrastructure





- [x] 9.1 Create JWT token provider


  - Implement JwtTokenProvider with generateToken method (userId, tenantId, userType as claims)
  - Implement validateToken method with signature verification and expiration check
  - Implement getUserIdFromToken, getTenantIdFromToken, getUserTypeFromToken methods
  - Configure token expiration to 24 hours
  - _Requirements: 3.3, 3.4_

- [x] 9.2 Create tenant context holder


  - Implement TenantContext with ThreadLocal storage for current tenant ID
  - Add setTenantId, getTenantId, clear methods
  - Ensure thread safety and proper cleanup
  - _Requirements: 11.1, 11.2_

- [x] 9.3 Create custom UserDetails implementation


  - Implement CustomUserDetails with User entity fields
  - Override getAuthorities to return user type as granted authority
  - Implement UserDetailsService to load user by username
  - _Requirements: 3.1, 3.2, 3.6_

- [x] 9.4 Create JWT authentication filter


  - Implement JwtAuthenticationFilter extending OncePerRequestFilter
  - Extract JWT from Authorization header (Bearer token)
  - Validate token and populate SecurityContext with authentication
  - Set TenantContext with tenant ID from token
  - Handle token validation exceptions gracefully
  - _Requirements: 3.3, 11.2, 11.3_

- [x] 9.5 Configure Spring Security


  - Create SecurityConfig with security filter chain
  - Configure public endpoints: /api/v1/public/**, /api/v1/auth/login
  - Configure authenticated endpoints with role-based access
  - Add JWT filter before UsernamePasswordAuthenticationFilter
  - Configure CORS and CSRF settings
  - Disable session management (stateless)
  - _Requirements: 3.1, 3.6, 11.3_

- [x] 10. Implement utility classes









- [x] 10.1 Create employee ID generator


  - Implement EmployeeIdGenerator with generateEmployeeId method
  - Use @Transactional with SERIALIZABLE isolation level
  - Implement SELECT FOR UPDATE on tenant_sequences table
  - Increment sequence atomically and format as EMP-{TENANT_CODE}-{PADDED_SEQ}
  - Pad sequence to 5 digits with leading zeros
  - _Requirements: 7.2, 7.3_

- [x] 10.2 Create password utility


  - Implement PasswordUtil with generateTemporaryPassword method (random 12-char string)
  - Implement hashPassword method using BCrypt with strength 12
  - Implement verifyPassword method for BCrypt comparison
  - _Requirements: 2.6, 3.2_

- [x] 10.3 Create audit logger utility


  - Implement AuditLogger with logCreate, logUpdate, logDelete methods
  - Capture IP address from HttpServletRequest
  - Serialize old/new values to JSON using ObjectMapper
  - Use @Async for non-blocking audit logging
  - _Requirements: 12.1, 12.2, 12.3_

---

## Phase 7: Exception Handling

- [x] 11. Create custom exceptions and global handler






- [x] 11.1 Define custom exception classes

  - Create BusinessException base class extending RuntimeException
  - Create DuplicateEmployeeException, InvalidTenantCodeException, CircularReportingException
  - Create ResourceNotFoundException with TenantNotFoundException, EmployeeNotFoundException subclasses
  - Create AuthenticationException with InvalidCredentialsException, TokenExpiredException
  - Create AuthorizationException with TenantAccessDeniedException
  - _Requirements: 3.5, 7.1, 8.4, 11.2, 11.3_


- [x] 11.2 Implement global exception handler

  - Create GlobalExceptionHandler with @RestControllerAdvice
  - Add @ExceptionHandler methods for each exception type
  - Return ErrorResponse DTO with errorCode, message, timestamp, path
  - Map exceptions to appropriate HTTP status codes (400, 401, 403, 404)
  - Log exceptions with appropriate severity levels
  - _Requirements: 3.5, 11.2_

---

## Phase 8: Service Layer - Core Services

- [x] 12. Implement authentication service




- [x] 12.1 Create AuthService implementation


  - Implement login method: validate credentials, verify password hash, generate JWT token
  - Update lastLogin timestamp on successful authentication
  - Throw InvalidCredentialsException for invalid email or password
  - Reject login for inactive users
  - Implement changePassword method with old password verification
  - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6_

- [x] 13. Implement tenant management service





- [x] 13.1 Create TenantEnquiryService implementation


  - Implement createEnquiry method: validate email format, check duplicates, create enquiry with status "New"
  - Implement getEnquiries method with status filter
  - Implement updateEnquiryStatus method for sales workflow
  - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5_

- [x] 13.2 Create TenantService implementation


  - Implement provisionTenant method with @Transactional
  - Validate unique tenant code
  - Create Tenant entity with defaults (status=ACTIVE, autoAuthorizerForManager=true)
  - Initialize TenantSequence with lastEmployeeSeq=0
  - If multiOfficeEnabled, create head office with code "HQ"
  - Create Master Admin employee with isMasterAdmin=true
  - Create User for Master Admin with userType=MASTER_ADMIN
  - Generate and hash temporary password
  - Log audit entry for tenant creation
  - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 10.3_

- [x] 13.3 Implement tenant configuration methods

  - Implement getTenant method with tenant isolation check
  - Implement updateTenantConfig method for module defaults and flags
  - Validate module names in moduleDefaults
  - Log audit entry for configuration changes
  - _Requirements: 2.1, 11.2, 15.3, 15.4, 15.5_

- [x] 14. Implement organizational structure services





- [x] 14.1 Create OfficeService implementation


  - Implement createOffice method: validate unique office code within tenant, create office
  - Implement getOffices method filtered by tenant and status
  - Implement updateOffice method with audit logging
  - Enforce tenant isolation on all queries
  - _Requirements: 10.1, 10.2, 10.4, 11.1_

- [x] 14.2 Create DepartmentService implementation


  - Implement createDepartment method: validate unique code within tenant, store moduleAccess as JSON
  - Implement getDepartments method filtered by tenant and status
  - Implement updateDepartment method with audit logging
  - Enforce tenant isolation on all queries
  - _Requirements: 4.1, 4.2, 4.3, 4.4, 11.1_

- [x] 14.3 Create RoleService implementation


  - Implement createRole method: validate unique name globally, set approval flags
  - Implement getRoles method filtered by status
  - Implement updateRole method with audit logging
  - SuperAdmin-only access enforcement
  - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5_

- [x] 14.4 Create DesignationService implementation


  - Implement createDesignation method: validate department and role exist and are active
  - Automatically seed DesignationModulePermissions by copying department moduleAccess
  - Set default permission flags based on role approval flags
  - Implement getDesignations method filtered by tenant
  - Implement updateDesignationPermissions method with cache invalidation
  - Log audit entries for permission changes
  - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 14.5_

---

## Phase 9: Service Layer - Employee Management

- [x] 15. Implement employee onboarding service





- [x] 15.1 Create EmployeeService core methods


  - Implement onboardEmployee method with @Transactional
  - Validate email and phone uniqueness within tenant
  - Validate department, designation, role exist and are active
  - If multiOfficeEnabled, validate office code is required and exists
  - Generate employee ID using EmployeeIdGenerator
  - Create Employee entity with all fields
  - Create User entity with hashed temporary password
  - If reporting manager selected, call ReportingManagerService to create mapping
  - Log audit entry for employee creation
  - Return EmployeeResponse with nested data
  - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 7.7, 11.1_

- [x] 15.2 Implement employee query methods


  - Implement getEmployee method with tenant isolation
  - Implement getEmployees method with pagination and filters (office, department, status)
  - Implement getEmployeesByOffice method
  - Throw EmployeeNotFoundException if not found
  - _Requirements: 7.1, 11.1, 11.2_

- [x] 15.3 Implement employee update method


  - Implement updateEmployee method for basic field updates
  - Prevent changes to tenantId, employeeIdGenerated, isMasterAdmin
  - Log audit entry with old and new values
  - _Requirements: 7.1, 12.3_

- [x] 16. Implement bulk employee onboarding




- [x] 16.1 Create CSV parser utility


  - Implement CsvParser to read MultipartFile and parse rows
  - Validate CSV headers match expected columns (firstName, lastName, email, phone, department, designation, role, officeCode)
  - Return list of parsed employee data with row numbers
  - Handle malformed CSV gracefully with error messages
  - _Requirements: 13.1, 13.2_

- [x] 16.2 Implement bulk validation logic


  - Implement validateBulkEmployees method to check all rows
  - Validate email and phone uniqueness within tenant and within CSV batch
  - Validate department, designation, role references exist
  - Collect all validation errors per row (don't fail fast)
  - Return validation summary with warnings and errors
  - _Requirements: 13.2, 13.3_

- [x] 16.3 Implement bulk onboarding method


  - Implement bulkOnboardEmployees method with @Transactional
  - Parse CSV using CsvParser
  - Run validation on all rows
  - Display preview to user (via response DTO)
  - On confirmation, process rows in batches of 50
  - Generate unique employee IDs for each
  - Continue processing on individual row failures
  - Return BulkOnboardResponse with success count, failure count, and error details per row
  - _Requirements: 13.1, 13.2, 13.3, 13.4, 13.5, 13.6_

---

## Phase 10: Service Layer - Relationships and Permissions

- [x] 17. Implement reporting manager service





- [x] 17.1 Create cycle detection logic


  - Implement validateNoCycle method to walk up manager chain
  - Use visited set to detect cycles
  - Throw CircularReportingException if employee is in proposed manager's chain
  - _Requirements: 8.4_

- [x] 17.2 Implement manager assignment method

  - Implement assignManager method with @Transactional
  - Validate manager is active employee in same tenant
  - Run cycle detection validation
  - Deactivate previous active ReportingManager record (set status=INACTIVE, effectiveTo=today)
  - Create new ReportingManager record with status=ACTIVE, effectiveFrom=today
  - Update Employee.reportingManagerMappingId to new mapping ID
  - If tenant.autoAuthorizerForManager=true, create Authorizer entry for manager
  - Log audit entry with old and new manager IDs
  - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5, 8.6, 15.2_

- [x] 17.3 Implement manager history query

  - Implement getManagerHistory method to retrieve all ReportingManager records for employee
  - Order by effectiveFrom descending
  - Include employee and manager details in response
  - _Requirements: 8.1, 8.6_

- [x] 18. Implement authorizer service





- [x] 18.1 Create authorizer management methods


  - Implement createAuthorizer method: validate employee exists and is active
  - Enforce unique constraint on (tenantId, employeeId, approvalType)
  - Validate effectiveFrom is not after effectiveTo
  - Support approval types: Leave, Asset, Reimbursement, Travel, All
  - Log audit entry for authorizer creation
  - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5_

- [x] 18.2 Implement authorizer query methods


  - Implement getActiveAuthorizers method filtered by tenant, approval type, and current date between effective dates
  - Implement deactivateAuthorizer method to set status=INACTIVE
  - _Requirements: 9.6_

- [x] 19. Implement permission resolution service





- [x] 19.1 Create permission resolver


  - Implement resolvePermissions method for employee
  - Retrieve DesignationModulePermissions for employee's designation
  - Retrieve UserModulePermissions for employee (overrides)
  - Merge permissions: user overrides take precedence
  - Return EffectivePermissionsResponse with module → permission flags map
  - _Requirements: 14.1, 14.2, 14.3_

- [x] 19.2 Implement permission caching


  - Configure Spring Cache with Caffeine cache manager
  - Add @Cacheable annotation to resolvePermissions with key "permissions:{tenantId}:{employeeId}"
  - Set TTL to 5 minutes
  - Implement invalidatePermissionCache method with @CacheEvict
  - Call invalidation when designation permissions are updated
  - _Requirements: 14.4, 14.5_

---

## Phase 11: Controller Layer

- [x] 20. Implement public and authentication controllers






- [x] 20.1 Create PublicController

  - Implement POST /api/v1/public/enquiries endpoint
  - Accept TenantEnquiryRequest, validate with @Valid
  - Call TenantEnquiryService.createEnquiry
  - Return 201 Created with TenantEnquiryResponse
  - _Requirements: 1.1, 1.2, 1.3_

- [x] 20.2 Create AuthController


  - Implement POST /api/v1/auth/login endpoint
  - Accept LoginRequest, validate credentials
  - Call AuthService.login
  - Return 200 OK with LoginResponse containing JWT token
  - Implement POST /api/v1/auth/change-password endpoint
  - Require authentication, accept ChangePasswordRequest
  - Call AuthService.changePassword
  - _Requirements: 3.1, 3.2, 3.3_

- [x] 21. Implement SuperAdmin controller





- [x] 21.1 Create AdminController


  - Implement POST /api/v1/admin/tenants endpoint with @PreAuthorize("hasRole('SUPER_ADMIN')")
  - Accept ProvisionTenantRequest, validate with @Valid
  - Call TenantService.provisionTenant
  - Return 201 Created with TenantResponse
  - Implement GET /api/v1/admin/tenants endpoint to list all tenants
  - Implement GET /api/v1/admin/tenants/{id} endpoint
  - Implement PATCH /api/v1/admin/tenants/{id} for config updates
  - _Requirements: 2.1, 2.2, 2.3, 15.3_

- [x] 21.2 Create RoleController for SuperAdmin


  - Implement POST /api/v1/admin/roles endpoint with @PreAuthorize("hasRole('SUPER_ADMIN')")
  - Accept RoleRequest, validate with @Valid
  - Call RoleService.createRole
  - Implement GET /api/v1/admin/roles endpoint to list all roles
  - _Requirements: 5.1, 5.2_

- [x] 22. Implement tenant-scoped controllers





- [x] 22.1 Create OfficeController


  - Implement GET /api/v1/tenants/{tid}/offices endpoint
  - Validate tid matches authenticated user's tenant (except SuperAdmin)
  - Call OfficeService.getOffices
  - Implement POST /api/v1/tenants/{tid}/offices endpoint
  - Accept OfficeRequest, call OfficeService.createOffice
  - Implement PATCH /api/v1/tenants/{tid}/offices/{id} endpoint
  - _Requirements: 10.1, 10.2, 11.2, 11.3_

- [x] 22.2 Create DepartmentController


  - Implement GET /api/v1/tenants/{tid}/departments endpoint
  - Validate tenant isolation
  - Call DepartmentService.getDepartments
  - Implement POST /api/v1/tenants/{tid}/departments endpoint
  - Accept DepartmentRequest, call DepartmentService.createDepartment
  - Implement PATCH /api/v1/tenants/{tid}/departments/{id} endpoint
  - _Requirements: 4.1, 4.2, 11.2, 11.3_

- [x] 22.3 Create DesignationController


  - Implement GET /api/v1/tenants/{tid}/designations endpoint
  - Implement POST /api/v1/tenants/{tid}/designations endpoint
  - Implement GET /api/v1/tenants/{tid}/designations/{id}/permissions endpoint
  - Implement PUT /api/v1/tenants/{tid}/designations/{id}/permissions endpoint
  - Accept DesignationPermissionRequest, call DesignationService.updateDesignationPermissions
  - _Requirements: 6.1, 6.2, 6.5, 11.2_

- [x] 22.4 Create EmployeeController


  - Implement GET /api/v1/tenants/{tid}/employees endpoint with pagination
  - Support query params: officeId, departmentId, status
  - Implement POST /api/v1/tenants/{tid}/employees endpoint
  - Accept OnboardEmployeeRequest, validate with @Valid
  - Call EmployeeService.onboardEmployee
  - Return 201 Created with EmployeeResponse
  - Implement POST /api/v1/tenants/{tid}/employees/bulk endpoint
  - Accept MultipartFile (CSV), call EmployeeService.bulkOnboardEmployees
  - Return BulkOnboardResponse
  - Implement GET /api/v1/tenants/{tid}/employees/{id} endpoint
  - Implement PATCH /api/v1/tenants/{tid}/employees/{id} endpoint
  - Implement GET /api/v1/tenants/{tid}/employees/{id}/permissions endpoint
  - Call PermissionService.resolvePermissions
  - _Requirements: 7.1, 7.4, 7.5, 11.2, 13.1, 13.4, 14.1_

- [x] 22.5 Create ReportingManagerController


  - Implement POST /api/v1/tenants/{tid}/reporting-managers endpoint
  - Accept AssignManagerRequest, call ReportingManagerService.assignManager
  - Implement GET /api/v1/tenants/{tid}/reporting-managers endpoint with employeeId filter
  - Implement GET /api/v1/tenants/{tid}/employees/{id}/manager-history endpoint
  - Call ReportingManagerService.getManagerHistory
  - _Requirements: 8.1, 8.2, 8.6, 11.2_

- [x] 22.6 Create AuthorizerController


  - Implement POST /api/v1/tenants/{tid}/authorizers endpoint
  - Accept CreateAuthorizerRequest, call AuthorizerService.createAuthorizer
  - Implement GET /api/v1/tenants/{tid}/authorizers endpoint with approvalType filter
  - Implement DELETE /api/v1/tenants/{tid}/authorizers/{id} endpoint
  - Call AuthorizerService.deactivateAuthorizer
  - _Requirements: 9.1, 9.2, 11.2_

- [x] 22.7 Create AuditLogController


  - Implement GET /api/v1/tenants/{tid}/audit-logs endpoint
  - Accept query params: entityType, startDate, endDate, performedBy
  - Call AuditService.getAuditLogs with filters
  - Return paginated AuditLogResponse list
  - _Requirements: 12.5_

---

## Phase 12: Configuration and Documentation

- [x] 23. Configure application properties and OpenAPI





- [x] 23.1 Configure application.yml


  - Set up datasource properties: URL, username, password, driver class
  - Configure JPA properties: hibernate.ddl-auto=validate, show-sql=false, dialect=MySQL8Dialect
  - Configure Flyway: enabled=true, locations=classpath:db/migration
  - Set up JWT properties: secret key, expiration time (24h)
  - Configure logging levels: INFO for application, DEBUG for SQL (dev only)
  - Set up server port and context path
  - _Requirements: 2.1, 3.3, 7.2_

- [x] 23.2 Create application-dev.yml and application-prod.yml


  - Dev profile: enable SQL logging, use local MySQL
  - Prod profile: disable SQL logging, use environment variables for secrets
  - _Requirements: 2.1_

- [x] 23.3 Configure SpringDoc OpenAPI


  - Add OpenAPI configuration with API title, version, description
  - Configure security scheme for JWT Bearer token
  - Add API info and contact details
  - Enable Swagger UI at /swagger-ui.html
  - _Requirements: All API endpoints_

- [x] 23.4 Create README.md with setup instructions


  - Document prerequisites: Java 21+, Maven, MySQL 8+
  - Provide database setup commands
  - List environment variables needed
  - Include build and run instructions
  - Add API documentation link
  - _Requirements: All_

---

## Phase 13: Testing and Validation

- [x] 24. Write unit tests for core services





- [x] 24.1 Test EmployeeIdGenerator


  - Test sequential ID generation for same tenant
  - Test concurrent ID generation with multiple threads
  - Verify no duplicate IDs are generated
  - _Requirements: 7.2, 7.3_

- [x] 24.2 Test PermissionService


  - Test permission resolution with designation permissions only
  - Test permission resolution with user overrides
  - Test cache hit and miss scenarios
  - Test cache invalidation on designation update
  - _Requirements: 14.1, 14.2, 14.3, 14.4, 14.5_

- [x] 24.3 Test ReportingManagerService


  - Test cycle detection with various chain depths
  - Test manager assignment with history preservation
  - Test auto-authorizer creation when enabled
  - _Requirements: 8.1, 8.2, 8.3, 8.4, 15.2_

- [x] 25. Write integration tests for key flows





- [x] 25.1 Test tenant provisioning flow


  - Test complete tenant creation with master admin
  - Verify head office creation when multi-office enabled
  - Verify tenant sequence initialization
  - Test duplicate tenant code rejection
  - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5_

- [x] 25.2 Test employee onboarding flow


  - Test single employee onboarding with all validations
  - Test employee ID generation and uniqueness
  - Test reporting manager assignment during onboarding
  - Test duplicate email/phone rejection
  - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6_

- [x] 25.3 Test bulk employee onboarding


  - Test CSV parsing and validation
  - Test batch processing with partial failures
  - Verify error reporting per row
  - _Requirements: 13.1, 13.2, 13.3, 13.4, 13.5, 13.6_

- [ ] 26. Write API tests with MockMvc
- [ ] 26.1 Test authentication endpoints
  - Test login with valid credentials returns JWT
  - Test login with invalid credentials returns 401
  - Test login with inactive user returns 401
  - Test change password with valid old password
  - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6_

- [ ] 26.2 Test tenant isolation
  - Test user from tenant A cannot access tenant B resources
  - Test SuperAdmin can access all tenant resources
  - Test 403 response when tenant mismatch
  - _Requirements: 11.1, 11.2, 11.3, 11.4_

- [ ] 26.3 Test employee endpoints
  - Test POST /employees with valid data returns 201
  - Test POST /employees with duplicate email returns 400
  - Test GET /employees returns paginated list
  - Test GET /employees/{id}/permissions returns effective permissions
  - _Requirements: 7.1, 7.4, 11.2, 14.1_

---

## Phase 14: Deployment Preparation

- [ ] 27. Create deployment artifacts
- [ ] 27.1 Configure Maven build
  - Set up maven-compiler-plugin for Java 21
  - Configure spring-boot-maven-plugin for executable JAR
  - Add build profiles for dev and prod
  - _Requirements: All_

- [ ] 27.2 Create Docker configuration
  - Write Dockerfile with multi-stage build (Maven + OpenJDK 21)
  - Create docker-compose.yml with MySQL and application services
  - Configure environment variables for database connection
  - Add health check endpoint configuration
  - _Requirements: All_

- [ ] 27.3 Create database initialization script
  - Write init.sql with database creation and user setup
  - Document manual migration steps if needed
  - Create seed data script for roles and initial SuperAdmin
  - _Requirements: 2.1, 5.1_

---

## Summary

This implementation plan provides a structured, incremental approach to building the Insane Biz Platform core foundation. Each task is designed to be actionable by a coding agent, with clear requirements references and implementation details. The plan follows a logical progression from infrastructure setup through entity modeling, business logic, API layer, and finally testing and deployment.

**Total Tasks**: 27 top-level tasks with 80+ sub-tasks
**Estimated Complexity**: High (enterprise-grade multi-tenant platform)
**Key Focus Areas**: Transaction safety, tenant isolation, security, audit logging, scalability

Once implementation begins, tasks should be executed sequentially within each phase, as later tasks depend on earlier ones. Testing tasks (marked with *) are optional but highly recommended for production readiness.
