# Design Document - Insane Biz Platform Core Foundation

## Overview

The Insane Biz Platform core foundation is built using Spring Boot 3.x with Java 21+, MySQL 8.0+, and follows a layered architecture pattern. The system implements multi-tenancy at the database level using a shared database with tenant_id discrimination. The design emphasizes transaction safety for ID generation, comprehensive audit logging, and flexible permission resolution through designation templates.

## Architecture

### Technology Stack

- **Backend Framework**: Spring Boot 3.2+
- **Java Version**: Java 21 (compatible with Java 25)
- **Database**: MySQL 8.0+
- **ORM**: Spring Data JPA with Hibernate
- **Security**: Spring Security 6.x with JWT
- **Validation**: Jakarta Bean Validation
- **API Documentation**: SpringDoc OpenAPI 3
- **Build Tool**: Maven
- **Password Hashing**: BCrypt

### Layered Architecture

```
┌─────────────────────────────────────┐
│         Controller Layer            │
│  (REST APIs, Request Validation)    │
└─────────────────────────────────────┘
                 ↓
┌─────────────────────────────────────┐
│          Service Layer              │
│  (Business Logic, Transactions)     │
└─────────────────────────────────────┘
                 ↓
┌─────────────────────────────────────┐
│        Repository Layer             │
│  (Data Access, JPA Repositories)    │
└─────────────────────────────────────┘
                 ↓
┌─────────────────────────────────────┐
│          MySQL Database             │
│  (Persistent Storage)               │
└─────────────────────────────────────┘
```

### Package Structure

```
com.insanebiz.platform
├── config                  # Configuration classes
│   ├── SecurityConfig
│   ├── JwtConfig
│   └── AuditConfig
├── controller              # REST controllers
│   ├── auth
│   ├── tenant
│   ├── employee
│   └── admin
├── service                 # Business logic
│   ├── auth
│   ├── tenant
│   ├── employee
│   └── permission
├── repository              # Data access
│   ├── TenantRepository
│   ├── UserRepository
│   ├── EmployeeRepository
│   └── ...
├── entity                  # JPA entities
│   ├── Tenant
│   ├── User
│   ├── Employee
│   └── ...
├── dto                     # Data transfer objects
│   ├── request
│   └── response
├── security                # Security components
│   ├── JwtTokenProvider
│   ├── TenantContext
│   └── UserDetailsServiceImpl
├── exception               # Custom exceptions
│   ├── TenantNotFoundException
│   ├── DuplicateEmployeeException
│   └── GlobalExceptionHandler
└── util                    # Utility classes
    ├── EmployeeIdGenerator
    └── AuditLogger
```

## Components and Interfaces

### 1. Authentication & Security

#### JWT Token Provider

```java
public class JwtTokenProvider {
    String generateToken(Long userId, Integer tenantId, UserType userType);
    Claims validateToken(String token);
    Long getUserIdFromToken(String token);
    Integer getTenantIdFromToken(String token);
}
```

**Design Decision**: JWT tokens contain user ID, tenant ID, and user type as claims. Tokens expire after 24 hours. Refresh tokens are not implemented in Phase 1 but can be added later.

#### Tenant Context

```java
@Component
public class TenantContext {
    private static final ThreadLocal<Integer> currentTenant = new ThreadLocal<>();
    
    public static void setTenantId(Integer tenantId);
    public static Integer getTenantId();
    public static void clear();
}
```

**Design Decision**: Thread-local storage ensures tenant context is available throughout the request lifecycle without passing tenant ID to every method.

#### Security Filter Chain

- JWT authentication filter extracts token from Authorization header
- Validates token and sets SecurityContext with user details
- Populates TenantContext with tenant ID from token
- Enforces tenant isolation at controller level

### 2. Tenant Management

#### Tenant Service

```java
public interface TenantService {
    TenantEnquiryResponse createEnquiry(TenantEnquiryRequest request);
    TenantResponse provisionTenant(ProvisionTenantRequest request);
    TenantResponse getTenant(Integer tenantId);
    TenantResponse updateTenantConfig(Integer tenantId, TenantConfigRequest request);
}
```

**Key Operations**:
- **Create Enquiry**: Validates email/phone, checks duplicates, creates enquiry with status "New"
- **Provision Tenant**: Creates tenant, initializes sequence, creates head office (if multi-office), creates Master Admin employee and user
- **Transaction Boundary**: Entire provisioning is wrapped in @Transactional to ensure atomicity

### 3. Employee ID Generation

#### Employee ID Generator

```java
@Component
public class EmployeeIdGenerator {
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public String generateEmployeeId(Integer tenantId, String tenantCode);
}
```

**Design Decision**: 
- Uses database-level locking with `SELECT ... FOR UPDATE` on tenant_sequences table
- Transaction isolation level SERIALIZABLE prevents concurrent ID generation conflicts
- Format: `EMP-{TENANT_CODE}-{SEQUENCE}` where sequence is zero-padded to 5 digits
- Example: `EMP-NYKAA-00001`, `EMP-NYKAA-00002`

**Algorithm**:
1. Begin transaction with SERIALIZABLE isolation
2. SELECT last_employee_seq FROM tenant_sequences WHERE tenant_id = ? FOR UPDATE
3. Increment sequence by 1
4. UPDATE tenant_sequences SET last_employee_seq = ? WHERE tenant_id = ?
5. Format and return employee ID
6. Commit transaction

### 4. Employee Onboarding

#### Employee Service

```java
public interface EmployeeService {
    EmployeeResponse onboardEmployee(Integer tenantId, OnboardEmployeeRequest request);
    BulkOnboardResponse bulkOnboardEmployees(Integer tenantId, MultipartFile csvFile);
    EmployeeResponse getEmployee(Integer tenantId, Long employeeId);
    List<EmployeeResponse> getEmployeesByOffice(Integer tenantId, Integer officeId);
}
```

**Onboarding Flow**:
1. Validate email/phone uniqueness within tenant
2. Validate department, designation, role exist and are active
3. Generate employee ID using EmployeeIdGenerator
4. Create Employee entity
5. Create User entity with BCrypt hashed password
6. If reporting manager selected, create ReportingManager record
7. If auto_authorizer_for_manager enabled, create Authorizer record
8. Send welcome email with temporary password
9. Log audit entry

**Transaction Management**: Entire onboarding wrapped in @Transactional to ensure consistency

### 5. Reporting Manager & Authorizer Management

#### Reporting Manager Service

```java
public interface ReportingManagerService {
    ReportingManagerResponse assignManager(Integer tenantId, AssignManagerRequest request);
    List<ReportingManagerResponse> getManagerHistory(Integer tenantId, Long employeeId);
    void validateNoCycle(Integer tenantId, Long employeeId, Long managerId);
}
```

**Cycle Detection Algorithm**:
```
function detectCycle(employeeId, proposedManagerId):
    visited = new Set()
    current = proposedManagerId
    
    while current is not null:
        if current == employeeId:
            throw CircularReportingException
        if current in visited:
            break  // cycle exists but doesn't involve employee
        visited.add(current)
        current = getManagerOf(current)
```

#### Authorizer Service

```java
public interface AuthorizerService {
    AuthorizerResponse createAuthorizer(Integer tenantId, CreateAuthorizerRequest request);
    List<AuthorizerResponse> getActiveAuthorizers(Integer tenantId, ApprovalType approvalType);
    void deactivateAuthorizer(Integer tenantId, Long authorizerId);
}
```

### 6. Permission Resolution

#### Permission Service

```java
public interface PermissionService {
    EffectivePermissionsResponse resolvePermissions(Integer tenantId, Long employeeId);
    void invalidatePermissionCache(Integer tenantId, Integer designationId);
}
```

**Permission Resolution Algorithm**:
1. Retrieve designation_module_permissions for employee's designation
2. Retrieve user_module_permissions for employee (overrides)
3. Merge permissions: user overrides take precedence over designation defaults
4. Return map of module → permissions (can_view, can_create, can_edit, can_apply, can_approve)

**Caching Strategy**:
- Cache key: `permissions:{tenantId}:{employeeId}`
- TTL: 5 minutes
- Invalidation: When designation permissions updated, invalidate all employees with that designation
- Implementation: Spring Cache with Caffeine (in-memory) or Redis (distributed)

### 7. Audit Logging

#### Audit Service

```java
public interface AuditService {
    void logCreate(Integer tenantId, String entityType, Long entityId, Object newValue);
    void logUpdate(Integer tenantId, String entityType, Long entityId, Object oldValue, Object newValue);
    void logDelete(Integer tenantId, String entityType, Long entityId, Object oldValue);
    List<AuditLogResponse> getAuditLogs(Integer tenantId, AuditLogFilter filter);
}
```

**Implementation**:
- Async logging using @Async to avoid blocking main transaction
- Captures IP address from HttpServletRequest
- Stores old/new values as JSON using Jackson ObjectMapper
- Indexed by tenant_id, entity_type, created_at for fast queries

## Data Models

### Entity Relationship Diagram

```mermaid
erDiagram
    TENANT ||--o{ EMPLOYEE : has
    TENANT ||--o{ DEPARTMENT : has
    TENANT ||--o{ DESIGNATION : has
    TENANT ||--o{ OFFICE : has
    TENANT ||--|| TENANT_SEQUENCE : has
    
    EMPLOYEE ||--o| USER : has
    EMPLOYEE }o--|| DEPARTMENT : belongs_to
    EMPLOYEE }o--|| DESIGNATION : has
    EMPLOYEE }o--|| ROLE : has
    EMPLOYEE }o--o| OFFICE : assigned_to
    EMPLOYEE ||--o{ REPORTING_MANAGER : manages
    EMPLOYEE ||--o{ AUTHORIZER : authorizes
    
    DEPARTMENT }o--|| TENANT : belongs_to
    DESIGNATION }o--|| DEPARTMENT : combines
    DESIGNATION }o--|| ROLE : combines
    DESIGNATION ||--o{ DESIGNATION_MODULE_PERMISSION : has
    
    USER ||--o{ USER_MODULE_PERMISSION : has
```

### Core Entities

#### Tenant Entity

```java
@Entity
@Table(name = "tenants")
public class Tenant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(unique = true, nullable = false, length = 50)
    private String tenantCode;
    
    @Column(nullable = false)
    private String name;
    
    private String industry;
    
    @Column(name = "subscription_start")
    private LocalDate subscriptionStart;
    
    @Column(name = "subscription_expiry")
    private LocalDate subscriptionExpiry;
    
    @Column(name = "max_headcount")
    private Integer maxHeadcount;
    
    @Type(JsonType.class)
    @Column(columnDefinition = "json")
    private List<String> moduleDefaults;
    
    @Column(name = "auto_authorizer_for_manager")
    private Boolean autoAuthorizerForManager = true;
    
    @Column(name = "multi_office_enabled")
    private Boolean multiOfficeEnabled = true;
    
    @Column(name = "employee_id_company_enabled")
    private Boolean employeeIdCompanyEnabled = false;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "tenant_status")
    private TenantStatus tenantStatus = TenantStatus.ACTIVE;
    
    @Column(name = "created_by")
    private Integer createdBy;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

#### Employee Entity

```java
@Entity
@Table(name = "employees", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"tenant_id", "employee_id_generated"}),
           @UniqueConstraint(columnNames = {"tenant_id", "email"}),
           @UniqueConstraint(columnNames = {"tenant_id", "phone_number"})
       })
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;
    
    @Column(name = "employee_id_company", length = 50)
    private String employeeIdCompany;
    
    @Column(name = "employee_id_generated", nullable = false, length = 50)
    private String employeeIdGenerated;
    
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;
    
    @Column(name = "last_name", length = 100)
    private String lastName;
    
    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;
    
    @Column(nullable = false, length = 150)
    private String email;
    
    @Column(name = "joining_date", nullable = false)
    private LocalDate joiningDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "designation_id", nullable = false)
    private Designation designation;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "office_id")
    private Office office;
    
    @Column(name = "reporting_manager_mapping_id")
    private Long reportingManagerMappingId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type")
    private EmploymentType employmentType = EmploymentType.FULL_TIME;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "user_type")
    private UserType userType = UserType.EMPLOYEE;
    
    @Column(name = "is_master_admin")
    private Boolean isMasterAdmin = false;
    
    @Enumerated(EnumType.STRING)
    private EmployeeStatus status = EmployeeStatus.ACTIVE;
    
    @Column(name = "created_by")
    private Integer createdBy;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

#### User Entity

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "tenant_id")
    private Integer tenantId;  // Nullable for SuperAdmin
    
    @Column(name = "employee_id")
    private Long employeeId;
    
    @Column(nullable = false, length = 150)
    private String username;  // Email or mobile
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "user_type")
    private UserType userType = UserType.EMPLOYEE;
    
    @Column(name = "last_login")
    private LocalDateTime lastLogin;
    
    @Enumerated(EnumType.STRING)
    private UserStatus status = UserStatus.ACTIVE;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

#### ReportingManager Entity

```java
@Entity
@Table(name = "reporting_managers",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"tenant_id", "employee_id", "effective_from"})
       })
public class ReportingManager {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;
    
    @Column(name = "employee_id", nullable = false)
    private Long employeeId;
    
    @Column(name = "manager_id", nullable = false)
    private Long managerId;
    
    @Column(name = "employee_designation_id")
    private Integer employeeDesignationId;
    
    @Column(name = "manager_designation_id")
    private Integer managerDesignationId;
    
    @Column(name = "department_id")
    private Integer departmentId;
    
    @Column(name = "hierarchy_level")
    private Integer hierarchyLevel = 1;
    
    @Column(name = "is_default_manager")
    private Boolean isDefaultManager = false;
    
    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;
    
    @Column(name = "effective_to")
    private LocalDate effectiveTo;
    
    @Enumerated(EnumType.STRING)
    private RecordStatus status = RecordStatus.ACTIVE;
    
    @Column(name = "created_by")
    private Integer createdBy;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

### Database Schema (MySQL DDL)

Complete schema will be generated using Flyway migrations. Key tables:

1. **tenant_enquiries** - Pre-onboarding enquiries
2. **tenants** - Tenant master data
3. **tenant_sequences** - Employee ID sequence per tenant
4. **offices** - Multi-office support
5. **users** - Authentication and session
6. **departments** - Functional units with module access
7. **roles** - Global roles with hierarchy and approval flags
8. **designations** - Department + Role combinations
9. **designation_module_permissions** - Permission templates
10. **employees** - Core employee records
11. **reporting_managers** - Manager relationships with history
12. **authorizers** - Explicit approval authorities
13. **user_module_permissions** - User-level permission overrides
14. **audit_log** - Centralized audit trail

### Indexes Strategy

**Critical Indexes**:
- `idx_tenant_id` on all tenant-scoped tables
- `idx_tenant_employee_id` on employees (tenant_id, employee_id_generated)
- `idx_tenant_email` on employees (tenant_id, email)
- `idx_tenant_phone` on employees (tenant_id, phone_number)
- `idx_reporting_active` on reporting_managers (tenant_id, employee_id, status)
- `idx_authorizer_active` on authorizers (tenant_id, employee_id, approval_type, status)
- `idx_audit_tenant_entity` on audit_log (tenant_id, entity_type, created_at)

## API Design

### Base URL Structure

```
/api/v1/public/*          - Public endpoints (no auth)
/api/v1/auth/*            - Authentication endpoints
/api/v1/admin/*           - SuperAdmin endpoints
/api/v1/tenants/{tid}/*   - Tenant-scoped endpoints
```

### Key Endpoints

#### Public & Auth APIs

```
POST   /api/v1/public/enquiries              - Create tenant enquiry
POST   /api/v1/auth/login                    - User login
POST   /api/v1/auth/logout                   - User logout
POST   /api/v1/auth/change-password          - Change password
```

#### SuperAdmin APIs

```
POST   /api/v1/admin/tenants                 - Provision new tenant
GET    /api/v1/admin/tenants                 - List all tenants
GET    /api/v1/admin/tenants/{id}            - Get tenant details
PATCH  /api/v1/admin/tenants/{id}            - Update tenant config
POST   /api/v1/admin/roles                   - Create global role
GET    /api/v1/admin/roles                   - List all roles
```

#### Tenant-Scoped APIs

```
# Offices
GET    /api/v1/tenants/{tid}/offices         - List offices
POST   /api/v1/tenants/{tid}/offices         - Create office
PATCH  /api/v1/tenants/{tid}/offices/{id}    - Update office

# Departments
GET    /api/v1/tenants/{tid}/departments     - List departments
POST   /api/v1/tenants/{tid}/departments     - Create department
PATCH  /api/v1/tenants/{tid}/departments/{id} - Update department

# Designations
GET    /api/v1/tenants/{tid}/designations    - List designations
POST   /api/v1/tenants/{tid}/designations    - Create designation
GET    /api/v1/tenants/{tid}/designations/{id}/permissions - Get permissions
PUT    /api/v1/tenants/{tid}/designations/{id}/permissions - Update permissions

# Employees
GET    /api/v1/tenants/{tid}/employees       - List employees
POST   /api/v1/tenants/{tid}/employees       - Onboard employee
POST   /api/v1/tenants/{tid}/employees/bulk  - Bulk onboard (CSV)
GET    /api/v1/tenants/{tid}/employees/{id}  - Get employee details
PATCH  /api/v1/tenants/{tid}/employees/{id}  - Update employee
GET    /api/v1/tenants/{tid}/employees/{id}/permissions - Get effective permissions

# Reporting Managers
POST   /api/v1/tenants/{tid}/reporting-managers - Assign manager
GET    /api/v1/tenants/{tid}/reporting-managers - Get manager mappings
GET    /api/v1/tenants/{tid}/employees/{id}/manager-history - Get history

# Authorizers
POST   /api/v1/tenants/{tid}/authorizers     - Create authorizer
GET    /api/v1/tenants/{tid}/authorizers     - List authorizers
DELETE /api/v1/tenants/{tid}/authorizers/{id} - Deactivate authorizer

# Audit
GET    /api/v1/tenants/{tid}/audit-logs      - Query audit logs
```

### Request/Response Examples

#### Onboard Employee Request

```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@company.com",
  "phoneNumber": "+919876543210",
  "joiningDate": "2025-01-15",
  "departmentId": 5,
  "designationId": 12,
  "roleId": 3,
  "officeCode": "MUM",
  "employmentType": "FULL_TIME",
  "reportingManagerId": 42,
  "employeeIdCompany": "EMP-2025-001"
}
```

#### Onboard Employee Response

```json
{
  "id": 156,
  "tenantId": 10,
  "employeeIdGenerated": "EMP-NYKAA-00156",
  "employeeIdCompany": "EMP-2025-001",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@company.com",
  "phoneNumber": "+919876543210",
  "joiningDate": "2025-01-15",
  "department": {
    "id": 5,
    "name": "Engineering",
    "code": "ENG"
  },
  "designation": {
    "id": 12,
    "name": "Senior Software Engineer"
  },
  "role": {
    "id": 3,
    "name": "Senior Engineer",
    "hierarchyLevel": 3
  },
  "office": {
    "officeCode": "MUM",
    "officeName": "Mumbai Office"
  },
  "reportingManager": {
    "id": 42,
    "name": "Jane Smith",
    "employeeIdGenerated": "EMP-NYKAA-00042"
  },
  "status": "ACTIVE",
  "createdAt": "2025-01-10T10:30:00Z"
}
```

## Error Handling

### Exception Hierarchy

```
RuntimeException
├── BusinessException (400)
│   ├── DuplicateEmployeeException
│   ├── InvalidTenantCodeException
│   ├── CircularReportingException
│   └── PermissionDeniedException
├── ResourceNotFoundException (404)
│   ├── TenantNotFoundException
│   ├── EmployeeNotFoundException
│   └── DepartmentNotFoundException
├── AuthenticationException (401)
│   ├── InvalidCredentialsException
│   └── TokenExpiredException
└── AuthorizationException (403)
    └── TenantAccessDeniedException
```

### Global Exception Handler

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex) {
        return ResponseEntity.badRequest().body(
            new ErrorResponse(ex.getErrorCode(), ex.getMessage())
        );
    }
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFoundException(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            new ErrorResponse("RESOURCE_NOT_FOUND", ex.getMessage())
        );
    }
    
    // ... other handlers
}
```

### Error Response Format

```json
{
  "errorCode": "DUPLICATE_EMAIL",
  "message": "Employee with email john.doe@company.com already exists in tenant",
  "timestamp": "2025-01-10T10:30:00Z",
  "path": "/api/v1/tenants/10/employees"
}
```

## Testing Strategy

### Unit Tests

- Service layer business logic with mocked repositories
- Employee ID generation algorithm
- Permission resolution logic
- Cycle detection in reporting manager chain
- Password hashing and validation

### Integration Tests

- Repository layer with H2 in-memory database
- Full employee onboarding flow
- Tenant provisioning with office creation
- Reporting manager assignment with history
- Bulk employee upload with validation

### API Tests

- REST endpoint testing with MockMvc
- Authentication and authorization flows
- Tenant isolation validation
- Error response formats
- Request validation

### Performance Tests

- Concurrent employee ID generation (100 threads)
- Bulk employee onboarding (1000 records)
- Permission resolution with caching
- Audit log query performance

## Security Considerations

### Authentication

- JWT tokens with 24-hour expiration
- BCrypt password hashing with strength 12
- Secure password generation for new employees
- Account lockout after 5 failed login attempts (future enhancement)

### Authorization

- Role-based access control (SuperAdmin, MasterAdmin, Admin, Employee)
- Tenant isolation enforced at service layer
- API endpoint protection with @PreAuthorize annotations
- Method-level security for sensitive operations

### Data Protection

- Sensitive fields (password_hash) excluded from logs
- Audit logs capture who, what, when for compliance
- SQL injection prevention via parameterized queries (JPA)
- XSS prevention via input validation and output encoding

### Tenant Isolation

- All queries filtered by tenant_id from JWT token
- Database-level unique constraints include tenant_id
- SuperAdmin bypass for cross-tenant operations
- Request validation ensures tenant_id in path matches authenticated user

## Deployment Considerations

### Database Migration

- Flyway for version-controlled schema migrations
- Migration scripts in `src/main/resources/db/migration`
- Naming convention: `V{version}__{description}.sql`
- Rollback scripts for critical migrations

### Configuration

- Externalized configuration via application.yml
- Environment-specific profiles (dev, staging, prod)
- Secrets management via environment variables
- Database connection pooling with HikariCP

### Monitoring

- Actuator endpoints for health checks
- Metrics collection (request count, response time)
- Logging with SLF4J and Logback
- Structured logging with JSON format for production

## Future Enhancements (Out of Scope for Phase 1)

- Redis caching for distributed permission cache
- Elasticsearch for audit log search
- Email service integration for notifications
- File storage service for employee documents
- API rate limiting per tenant
- Multi-factor authentication
- SSO integration (OAuth2, SAML)
- Mobile app support with refresh tokens
