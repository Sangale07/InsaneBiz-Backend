-- V9__fix_enum_case_sensitivity.sql
-- Fix enum values to match Java enum constants (uppercase)

-- Update existing data to uppercase before changing column type
UPDATE departments SET status = 'ACTIVE' WHERE status = 'active';
UPDATE departments SET status = 'INACTIVE' WHERE status = 'inactive';
UPDATE departments SET status = 'EXPIRED' WHERE status = 'expired';
UPDATE departments SET status = 'PENDING' WHERE status = 'pending';

UPDATE designations SET status = 'ACTIVE' WHERE status = 'active';
UPDATE designations SET status = 'INACTIVE' WHERE status = 'inactive';
UPDATE designations SET status = 'EXPIRED' WHERE status = 'expired';
UPDATE designations SET status = 'PENDING' WHERE status = 'pending';

UPDATE roles SET status = 'ACTIVE' WHERE status = 'active';
UPDATE roles SET status = 'INACTIVE' WHERE status = 'inactive';
UPDATE roles SET status = 'EXPIRED' WHERE status = 'expired';
UPDATE roles SET status = 'PENDING' WHERE status = 'pending';

UPDATE offices SET status = 'ACTIVE' WHERE status = 'active';
UPDATE offices SET status = 'INACTIVE' WHERE status = 'inactive';
UPDATE offices SET status = 'EXPIRED' WHERE status = 'expired';
UPDATE offices SET status = 'PENDING' WHERE status = 'pending';

UPDATE reporting_managers SET status = 'ACTIVE' WHERE status = 'active';
UPDATE reporting_managers SET status = 'INACTIVE' WHERE status = 'inactive';
UPDATE reporting_managers SET status = 'EXPIRED' WHERE status = 'expired';
UPDATE reporting_managers SET status = 'PENDING' WHERE status = 'pending';

UPDATE employees SET status = 'ACTIVE' WHERE status = 'active';
UPDATE employees SET status = 'INACTIVE' WHERE status = 'inactive';
UPDATE employees SET status = 'ON_LEAVE' WHERE status = 'on_leave';
UPDATE employees SET status = 'TERMINATED' WHERE status = 'terminated';
UPDATE employees SET status = 'RESIGNED' WHERE status = 'resigned';

UPDATE employees SET employment_type = 'FULL_TIME' WHERE employment_type = 'full_time';
UPDATE employees SET employment_type = 'PART_TIME' WHERE employment_type = 'part_time';
UPDATE employees SET employment_type = 'CONTRACT' WHERE employment_type = 'contract';
UPDATE employees SET employment_type = 'INTERN' WHERE employment_type = 'intern';
UPDATE employees SET employment_type = 'CONSULTANT' WHERE employment_type = 'consultant';

UPDATE employees SET user_type = 'SUPER_ADMIN' WHERE user_type = 'super_admin';
UPDATE employees SET user_type = 'MASTER_ADMIN' WHERE user_type = 'master_admin';
UPDATE employees SET user_type = 'EMPLOYEE' WHERE user_type = 'employee';

UPDATE users SET user_type = 'SUPER_ADMIN' WHERE user_type = 'super_admin';
UPDATE users SET user_type = 'MASTER_ADMIN' WHERE user_type = 'master_admin';
UPDATE users SET user_type = 'EMPLOYEE' WHERE user_type = 'employee';

UPDATE users SET status = 'ACTIVE' WHERE status = 'active';
UPDATE users SET status = 'INACTIVE' WHERE status = 'inactive';
UPDATE users SET status = 'LOCKED' WHERE status = 'locked';
UPDATE users SET status = 'PENDING_ACTIVATION' WHERE status = 'pending_activation';

UPDATE tenants SET tenant_status = 'ACTIVE' WHERE tenant_status = 'active';
UPDATE tenants SET tenant_status = 'INACTIVE' WHERE tenant_status = 'inactive';
UPDATE tenants SET tenant_status = 'SUSPENDED' WHERE tenant_status = 'suspended';
UPDATE tenants SET tenant_status = 'TRIAL' WHERE tenant_status = 'trial';
UPDATE tenants SET tenant_status = 'EXPIRED' WHERE tenant_status = 'expired';

UPDATE authorizers SET approval_type = 'LEAVE' WHERE approval_type = 'leave';
UPDATE authorizers SET approval_type = 'ASSET' WHERE approval_type = 'asset';
UPDATE authorizers SET approval_type = 'REIMBURSEMENT' WHERE approval_type = 'reimbursement';
UPDATE authorizers SET approval_type = 'TRAVEL' WHERE approval_type = 'travel';
UPDATE authorizers SET approval_type = 'EXPENSE' WHERE approval_type = 'expense';
UPDATE authorizers SET approval_type = 'PURCHASE_ORDER' WHERE approval_type = 'purchase_order';
UPDATE authorizers SET approval_type = 'TIMESHEET' WHERE approval_type = 'timesheet';
UPDATE authorizers SET approval_type = 'ALL' WHERE approval_type = 'all';

UPDATE authorizers SET status = 'ACTIVE' WHERE status = 'active';
UPDATE authorizers SET status = 'INACTIVE' WHERE status = 'inactive';
UPDATE authorizers SET status = 'EXPIRED' WHERE status = 'expired';
UPDATE authorizers SET status = 'PENDING' WHERE status = 'pending';
