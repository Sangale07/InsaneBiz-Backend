-- Test Data for Manual Testing
-- Creates a SuperAdmin user for testing the complete flow

-- Insert SuperAdmin user
-- Username: superadmin@platform.com
-- Password: Admin123!
-- Password hash generated using BCrypt with strength 10
INSERT INTO users (tenant_id, employee_id, username, password_hash, user_type, status, created_at, updated_at)
VALUES (NULL, NULL, 'superadmin@platform.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SUPER_ADMIN', 'ACTIVE', NOW(), NOW());

-- Note: The password for superadmin@platform.com is: Admin123!
