-- Verify Required Data for Add Employee API
-- Run this SQL to check if all required data exists

USE insanebiz_platform;

SELECT '========================================' as '';
SELECT 'VERIFICATION REPORT' as '';
SELECT '========================================' as '';

-- Check Tenants
SELECT '' as '';
SELECT '1. TENANTS:' as '';
SELECT id, tenant_code, name, tenant_status FROM tenants;

-- Check Departments
SELECT '' as '';
SELECT '2. DEPARTMENTS:' as '';
SELECT id, tenant_id, name, code, status FROM departments;

-- Check Roles
SELECT '' as '';
SELECT '3. ROLES:' as '';
SELECT id, name, hierarchy_level, status FROM roles;

-- Check Designations
SELECT '' as '';
SELECT '4. DESIGNATIONS:' as '';
SELECT id, tenant_id, department_id, role_id, name, status FROM designations;

-- Check Offices
SELECT '' as '';
SELECT '5. OFFICES:' as '';
SELECT office_id, tenant_id, office_code, office_name, status FROM offices;

-- Check Employees (Master Admin)
SELECT '' as '';
SELECT '6. EMPLOYEES:' as '';
SELECT id, tenant_id, first_name, last_name, email, status, user_type FROM employees;

-- Check Users
SELECT '' as '';
SELECT '7. USERS:' as '';
SELECT id, tenant_id, employee_id, username, user_type, status FROM users;

-- Summary Check
SELECT '' as '';
SELECT '========================================' as '';
SELECT 'SUMMARY CHECK:' as '';
SELECT '========================================' as '';

SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN '✓ PASS'
        ELSE '✗ FAIL - No tenants found'
    END as 'Tenant Check',
    COUNT(*) as count
FROM tenants WHERE id = 1;

SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN '✓ PASS'
        ELSE '✗ FAIL - No department with ID 1'
    END as 'Department Check',
    COUNT(*) as count
FROM departments WHERE id = 1;

SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN '✓ PASS'
        ELSE '✗ FAIL - No role with ID 1'
    END as 'Role Check',
    COUNT(*) as count
FROM roles WHERE id = 1;

SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN '✓ PASS'
        ELSE '✗ FAIL - No designation with ID 1'
    END as 'Designation Check',
    COUNT(*) as count
FROM designations WHERE id = 1;

SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN '✓ PASS'
        ELSE '✗ FAIL - No office with code HQ'
    END as 'Office Check',
    COUNT(*) as count
FROM offices WHERE office_code = 'HQ';

-- Check for enum case issues
SELECT '' as '';
SELECT '========================================' as '';
SELECT 'ENUM CASE CHECK:' as '';
SELECT '========================================' as '';

SELECT 
    'departments' as table_name,
    status,
    CASE 
        WHEN status = UPPER(status) THEN '✓ OK (uppercase)'
        ELSE '✗ PROBLEM (lowercase)'
    END as status_check
FROM departments;

SELECT 
    'roles' as table_name,
    status,
    CASE 
        WHEN status = UPPER(status) THEN '✓ OK (uppercase)'
        ELSE '✗ PROBLEM (lowercase)'
    END as status_check
FROM roles;

SELECT 
    'designations' as table_name,
    status,
    CASE 
        WHEN status = UPPER(status) THEN '✓ OK (uppercase)'
        ELSE '✗ PROBLEM (lowercase)'
    END as status_check
FROM designations;

SELECT '' as '';
SELECT '========================================' as '';
SELECT 'END OF VERIFICATION REPORT' as '';
SELECT '========================================' as '';
