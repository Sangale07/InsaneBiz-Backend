-- V3__create_employee_tables.sql
-- Employee and relationship tables: employees, reporting_managers, authorizers, user_module_permissions, audit_log

-- =====================================================
-- Table: employees
-- Purpose: Store core employee records with organizational assignments
-- =====================================================
CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id INT NOT NULL,
    employee_id_company VARCHAR(50),
    employee_id_generated VARCHAR(50) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    phone_number VARCHAR(20) NOT NULL,
    email VARCHAR(150) NOT NULL,
    joining_date DATE NOT NULL,
    department_id INT NOT NULL,
    designation_id INT NOT NULL,
    role_id INT NOT NULL,
    office_id INT,
    reporting_manager_mapping_id BIGINT,
    employment_type VARCHAR(50) NOT NULL DEFAULT 'FULL_TIME',
    user_type VARCHAR(50) NOT NULL DEFAULT 'EMPLOYEE',
    is_master_admin BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_by INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_tenant_employee_id_generated (tenant_id, employee_id_generated),
    UNIQUE KEY uk_tenant_email (tenant_id, email),
    UNIQUE KEY uk_tenant_phone (tenant_id, phone_number),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_tenant_office (tenant_id, office_id),
    INDEX idx_tenant_department (tenant_id, department_id),
    INDEX idx_tenant_status (tenant_id, status),
    INDEX idx_email (email),
    CONSTRAINT fk_employees_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_employees_department FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE RESTRICT,
    CONSTRAINT fk_employees_designation FOREIGN KEY (designation_id) REFERENCES designations(id) ON DELETE RESTRICT,
    CONSTRAINT fk_employees_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE RESTRICT,
    CONSTRAINT fk_employees_office FOREIGN KEY (office_id) REFERENCES offices(office_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: reporting_managers
-- Purpose: Store reporting manager relationships with historical tracking
-- =====================================================
CREATE TABLE reporting_managers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id INT NOT NULL,
    employee_id BIGINT NOT NULL,
    manager_id BIGINT NOT NULL,
    employee_designation_id INT,
    manager_designation_id INT,
    department_id INT,
    hierarchy_level INT NOT NULL DEFAULT 1,
    is_default_manager BOOLEAN NOT NULL DEFAULT FALSE,
    effective_from DATE NOT NULL,
    effective_to DATE,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_by INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_tenant_employee_effective_from (tenant_id, employee_id, effective_from),
    INDEX idx_tenant_employee (tenant_id, employee_id),
    INDEX idx_tenant_manager (tenant_id, manager_id),
    INDEX idx_tenant_employee_status (tenant_id, employee_id, status),
    INDEX idx_effective_dates (effective_from, effective_to),
    CONSTRAINT fk_reporting_managers_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_reporting_managers_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT fk_reporting_managers_manager FOREIGN KEY (manager_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT fk_reporting_managers_department FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: authorizers
-- Purpose: Store explicit approval authorities for specific request types
-- =====================================================
CREATE TABLE authorizers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id INT NOT NULL,
    employee_id BIGINT NOT NULL,
    designation_id INT,
    department_id INT,
    approval_type VARCHAR(50) NOT NULL,
    effective_from DATE NOT NULL,
    effective_to DATE,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_by INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_tenant_employee_approval_type (tenant_id, employee_id, approval_type),
    INDEX idx_tenant_employee (tenant_id, employee_id),
    INDEX idx_tenant_approval_type (tenant_id, approval_type),
    INDEX idx_tenant_employee_status (tenant_id, employee_id, status),
    INDEX idx_effective_dates (effective_from, effective_to),
    CONSTRAINT fk_authorizers_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_authorizers_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT fk_authorizers_designation FOREIGN KEY (designation_id) REFERENCES designations(id) ON DELETE SET NULL,
    CONSTRAINT fk_authorizers_department FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: user_module_permissions
-- Purpose: Store user-level permission overrides
-- =====================================================
CREATE TABLE user_module_permissions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tenant_id INT NOT NULL,
    user_id INT NOT NULL,
    module_name VARCHAR(100) NOT NULL,
    can_view BOOLEAN NOT NULL DEFAULT FALSE,
    can_create BOOLEAN NOT NULL DEFAULT FALSE,
    can_edit BOOLEAN NOT NULL DEFAULT FALSE,
    can_apply BOOLEAN NOT NULL DEFAULT FALSE,
    can_print BOOLEAN NOT NULL DEFAULT FALSE,
    can_approve BOOLEAN NOT NULL DEFAULT FALSE,
    assigned_by INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_tenant_user_module (tenant_id, user_id, module_name),
    INDEX idx_tenant_user (tenant_id, user_id),
    INDEX idx_tenant_module (tenant_id, module_name),
    CONSTRAINT fk_user_module_perms_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_module_perms_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: audit_log
-- Purpose: Store centralized audit trail for all critical operations
-- =====================================================
CREATE TABLE audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id INT,
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(100) NOT NULL,
    action VARCHAR(50) NOT NULL,
    performed_by INT,
    ip_address VARCHAR(50),
    old_value JSON,
    new_value JSON,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tenant_entity_type (tenant_id, entity_type),
    INDEX idx_tenant_created_at (tenant_id, created_at),
    INDEX idx_entity_type_id (entity_type, entity_id),
    INDEX idx_performed_by (performed_by),
    CONSTRAINT fk_audit_log_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Add foreign key constraint for employees.reporting_manager_mapping_id
-- (Must be added after reporting_managers table is created)
-- =====================================================
ALTER TABLE employees
ADD CONSTRAINT fk_employees_reporting_manager
FOREIGN KEY (reporting_manager_mapping_id) REFERENCES reporting_managers(id) ON DELETE SET NULL;

-- =====================================================
-- Add foreign key constraint for users.employee_id
-- (Must be added after employees table is created)
-- =====================================================
ALTER TABLE users
ADD CONSTRAINT fk_users_employee
FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE;
