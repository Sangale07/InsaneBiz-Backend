# Requirements Document - Insane Biz Platform Core Foundation

## Introduction

The Insane Biz Platform is a unified, multi-tenant business platform designed for MSME/SME segments. This core foundation phase establishes the fundamental architecture including tenant management, authentication, employee onboarding, organizational structure (departments, roles, designations), and the approval framework (reporting managers and authorizers). The system will support tenant isolation, multi-office architecture, three-tier employee identification, and a flexible permission model based on designation templates.

## Glossary

- **System**: The Insane Biz Platform backend application
- **Tenant**: A company or organization that subscribes to the platform
- **SuperAdmin**: Platform-level administrator with global access across all tenants
- **MasterAdmin**: Tenant-level owner with full access within their tenant
- **Admin**: Tenant-level departmental administrator with scoped access
- **Employee**: Standard user within a tenant subject to designation and role permissions
- **Office**: A physical branch or location within a tenant organization
- **Department**: A functional unit within a tenant that defines module access
- **Role**: A hierarchical position that defines approval capabilities
- **Designation**: A combination of department and role that defines actionable permissions
- **Reporting Manager**: An employee assigned as the supervisor of another employee
- **Authorizer**: An employee explicitly granted approval authority for specific request types
- **Employee ID Generated**: System-generated sequential employee identifier per tenant (format: EMP-{TENANT_CODE}-{SEQUENCE})
- **Employee ID Company**: Optional client-provided employee identifier
- **Tenant Code**: Unique short code assigned to each tenant for ID generation
- **Module**: A functional area of the platform (HRMS, CRM, Leads, Projects, Assets, Expenses)

## Requirements

### Requirement 1: Tenant Enquiry and Registration

**User Story:** As a prospective client, I want to submit an enquiry through the platform website, so that the sales team can contact me and provision my company account.

#### Acceptance Criteria

1. WHEN a prospective client submits the enquiry form with company name, contact person name, email, and phone, THE System SHALL validate the email format and phone number format
2. WHEN a prospective client submits the enquiry form, THE System SHALL check for duplicate email addresses in the tenant enquiries table
3. WHEN the enquiry form validation passes, THE System SHALL create a tenant enquiry record with status set to "New"
4. WHEN a tenant enquiry is created, THE System SHALL record the timestamp, source, industry, and optional fields (country, state, city, message)
5. THE System SHALL provide an API endpoint to retrieve all tenant enquiries filtered by status

### Requirement 2: Tenant Provisioning and Onboarding

**User Story:** As a SuperAdmin, I want to provision a new tenant from a verified enquiry, so that the company can start using the platform with their Master Admin account.

#### Acceptance Criteria

1. WHEN a SuperAdmin provisions a tenant with name, tenant code, and industry, THE System SHALL validate that the tenant code is unique across all tenants
2. WHEN a tenant is provisioned, THE System SHALL create a tenant record with subscription start date set to current date and status set to "Active"
3. WHEN a tenant is provisioned with multi-office enabled, THE System SHALL automatically create a Head Office record with office code "HQ"
4. WHEN a tenant is provisioned, THE System SHALL initialize a tenant sequence record with last employee sequence set to zero
5. WHEN a tenant is provisioned, THE System SHALL create a Master Admin employee record and corresponding user record with user type set to "MasterAdmin"
6. THE System SHALL generate a temporary password for the Master Admin user and hash it using BCrypt algorithm

### Requirement 3: User Authentication and Session Management

**User Story:** As a user, I want to log in with my email and password, so that I can access the platform securely.

#### Acceptance Criteria

1. WHEN a user submits login credentials with email and password, THE System SHALL validate that the email exists in the users table
2. WHEN a user submits valid credentials, THE System SHALL verify the password hash using BCrypt comparison
3. WHEN authentication succeeds, THE System SHALL generate a JWT token with user ID, tenant ID, and user type as claims
4. WHEN authentication succeeds, THE System SHALL update the last login timestamp for the user
5. WHEN authentication fails due to invalid credentials, THE System SHALL return an error message without revealing whether email or password was incorrect
6. THE System SHALL reject login attempts for users with status set to "Inactive"

### Requirement 4: Department Management

**User Story:** As a MasterAdmin, I want to create departments with module access definitions, so that I can organize my company structure and control which modules each department can access.

#### Acceptance Criteria

1. WHEN a MasterAdmin creates a department with name and code, THE System SHALL validate that the department code is unique within the tenant
2. WHEN a department is created, THE System SHALL store the module access list as JSON array containing module names
3. WHEN a MasterAdmin updates a department, THE System SHALL record the change in the audit log with old and new values
4. THE System SHALL scope all department queries by tenant ID to ensure tenant isolation
5. THE System SHALL allow departments to have status "Active" or "Inactive" with default set to "Active"

### Requirement 5: Role Management

**User Story:** As a SuperAdmin, I want to define global roles with hierarchy levels and approval flags, so that roles can be consistently used across all tenants.

#### Acceptance Criteria

1. WHEN a SuperAdmin creates a role with name and hierarchy level, THE System SHALL validate that the role name is unique globally
2. WHEN a role is created, THE System SHALL store approval flags for leave, asset, reimbursement, and travel with default values set to FALSE
3. WHEN a role hierarchy level is set, THE System SHALL accept integer values where one represents the lowest level and higher numbers represent more senior positions
4. THE System SHALL allow roles to have status "Active" or "Inactive" with default set to "Active"
5. THE System SHALL record role creation and updates in the audit log

### Requirement 6: Designation Management and Permission Templates

**User Story:** As a MasterAdmin, I want to create designations by combining departments and roles, so that I can define job titles with automatic permission templates.

#### Acceptance Criteria

1. WHEN a MasterAdmin creates a designation with department ID, role ID, and name, THE System SHALL validate that both department and role exist and are active
2. WHEN a designation is created, THE System SHALL automatically seed designation module permissions by copying the department module access list
3. WHEN designation module permissions are seeded, THE System SHALL set default permission flags (can view, can create, can edit, can apply, can approve) based on role approval flags
4. THE System SHALL enforce a unique constraint on tenant ID, designation ID, and module name combination in designation module permissions table
5. WHEN a MasterAdmin updates designation permissions, THE System SHALL record the change in the audit log

### Requirement 7: Employee Onboarding with Generated ID

**User Story:** As an Admin, I want to onboard a new employee with basic details, so that the system automatically generates a unique employee ID and creates their login credentials.

#### Acceptance Criteria

1. WHEN an Admin submits employee onboarding with first name, email, phone, department, designation, and role, THE System SHALL validate that email and phone are unique within the tenant
2. WHEN an employee is onboarded, THE System SHALL atomically increment the tenant sequence counter and generate an employee ID in format "EMP-{TENANT_CODE}-{PADDED_SEQUENCE}"
3. WHEN an employee ID is generated, THE System SHALL pad the sequence number to five digits with leading zeros
4. WHEN an employee is onboarded, THE System SHALL create both an employee record and a user record with username set to email
5. WHEN an employee is onboarded with a reporting manager selected, THE System SHALL create a reporting manager record with status "Active" and effective from date set to current date
6. THE System SHALL generate a temporary password for the new employee and send it via email
7. IF multi-office is enabled for the tenant, THE System SHALL require office code during employee onboarding

### Requirement 8: Reporting Manager Assignment and History

**User Story:** As an Admin, I want to assign or change an employee's reporting manager, so that the approval chain is properly established and historical changes are tracked.

#### Acceptance Criteria

1. WHEN an Admin assigns a reporting manager to an employee, THE System SHALL validate that the manager is an active employee within the same tenant
2. WHEN a new reporting manager is assigned, THE System SHALL set the previous active reporting manager record status to "Inactive" and set the effective to date to current date
3. WHEN a new reporting manager record is created, THE System SHALL set effective from date to current date and status to "Active"
4. THE System SHALL prevent circular reporting relationships by validating that the manager is not in the employee's reporting chain
5. THE System SHALL update the employee record with the new reporting manager mapping ID for fast lookup
6. THE System SHALL record reporting manager changes in the audit log with employee ID, old manager ID, and new manager ID

### Requirement 9: Authorizer Management

**User Story:** As an Admin, I want to explicitly grant approval authority to specific employees, so that they can approve requests even if they are not direct reporting managers.

#### Acceptance Criteria

1. WHEN an Admin creates an authorizer entry with employee ID and approval type, THE System SHALL validate that the employee exists and is active within the tenant
2. WHEN an authorizer entry is created, THE System SHALL enforce a unique constraint on tenant ID, employee ID, and approval type combination
3. WHEN an authorizer entry is created with effective from and effective to dates, THE System SHALL validate that effective from date is not after effective to date
4. THE System SHALL support approval types: "Leave", "Asset", "Reimbursement", "Travel", and "All"
5. WHEN an authorizer entry is created with approval type "All", THE System SHALL grant approval authority for all request types
6. THE System SHALL allow only active authorizer entries where current date is between effective from and effective to dates

### Requirement 10: Multi-Office Management

**User Story:** As a MasterAdmin, I want to create and manage multiple office locations, so that employees can be assigned to specific branches.

#### Acceptance Criteria

1. WHEN multi-office is enabled for a tenant, THE System SHALL allow MasterAdmin to create office records with office code, office name, and address
2. WHEN an office is created, THE System SHALL enforce a unique constraint on tenant ID and office code combination
3. WHEN a tenant is provisioned with multi-office enabled, THE System SHALL automatically create a Head Office with office code "HQ" and status "Active"
4. THE System SHALL allow offices to have status "Active" or "Inactive" with default set to "Active"
5. WHEN an employee is onboarded in a multi-office tenant, THE System SHALL require a valid office code assignment

### Requirement 11: Tenant Isolation and Data Security

**User Story:** As a platform operator, I want to ensure complete data isolation between tenants, so that no tenant can access another tenant's data.

#### Acceptance Criteria

1. THE System SHALL include tenant ID in all database queries for tenant-scoped tables
2. THE System SHALL validate that the authenticated user's tenant ID matches the requested resource tenant ID before returning data
3. THE System SHALL reject API requests where the tenant ID in the path does not match the authenticated user's tenant ID
4. THE System SHALL exclude SuperAdmin users from tenant ID validation checks
5. THE System SHALL create database indexes on tenant ID combined with frequently queried columns for performance

### Requirement 12: Audit Logging

**User Story:** As a compliance officer, I want all critical operations to be logged with details, so that I can audit system changes and user actions.

#### Acceptance Criteria

1. WHEN a user creates, updates, or deletes a tenant-scoped entity, THE System SHALL create an audit log record with entity type, entity ID, and action
2. WHEN an audit log record is created, THE System SHALL capture the user ID who performed the action and the IP address of the request
3. WHEN an entity is updated, THE System SHALL store both old value and new value as JSON in the audit log
4. THE System SHALL record audit logs for employee onboarding, reporting manager changes, authorizer assignments, and designation permission updates
5. THE System SHALL allow audit logs to be queried by tenant ID, entity type, date range, and performed by user ID

### Requirement 13: Bulk Employee Onboarding

**User Story:** As an Admin, I want to upload a CSV file with multiple employee records, so that I can onboard many employees efficiently.

#### Acceptance Criteria

1. WHEN an Admin uploads a CSV file, THE System SHALL validate the file format and required columns (first name, last name, email, phone, department, designation, role)
2. WHEN the CSV is validated, THE System SHALL check each row for duplicate emails and phones within the tenant
3. WHEN validation passes, THE System SHALL display a preview of employees to be created with any warnings or errors per row
4. WHEN the Admin confirms the bulk upload, THE System SHALL create employee records in batches and generate unique employee IDs for each
5. WHEN bulk upload completes, THE System SHALL return a summary report with total records processed, successful creations, and failed rows with error messages
6. IF any row fails during bulk upload, THE System SHALL continue processing remaining rows and report all failures at the end

### Requirement 14: Permission Resolution

**User Story:** As a developer, I want the system to resolve effective permissions for an employee, so that the UI can show or hide features based on their designation and any user-level overrides.

#### Acceptance Criteria

1. WHEN an employee's effective permissions are requested, THE System SHALL retrieve designation module permissions for the employee's designation
2. WHEN user-level permission overrides exist, THE System SHALL merge them with designation permissions where user overrides take precedence
3. THE System SHALL return permissions as a list of modules with boolean flags for can view, can create, can edit, can apply, and can approve
4. THE System SHALL cache resolved permissions with a time-to-live of five minutes to improve performance
5. WHEN designation permissions are updated, THE System SHALL invalidate the permission cache for all employees with that designation

### Requirement 15: Tenant Configuration Management

**User Story:** As a MasterAdmin, I want to configure tenant-level settings like auto-authorizer for managers and module defaults, so that the system behaves according to my company policies.

#### Acceptance Criteria

1. WHEN a tenant is provisioned, THE System SHALL set auto authorizer for manager flag to TRUE by default
2. WHEN auto authorizer for manager is enabled, THE System SHALL automatically create authorizer entries when a reporting manager is assigned
3. WHEN a MasterAdmin updates tenant configuration, THE System SHALL validate that module defaults contain valid module names
4. THE System SHALL allow MasterAdmin to enable or disable multi-office mode for the tenant
5. THE System SHALL record tenant configuration changes in the audit log
