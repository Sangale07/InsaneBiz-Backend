-- Create SuperAdmin User
-- Run this SQL in your MySQL database

USE insanebiz_platform;

-- Delete existing superadmin if any
DELETE FROM users WHERE username = 'superadmin@platform.com';

-- Option 1: Password = Admin123! (BCrypt strength 12)
INSERT INTO users (tenant_id, employee_id, username, password_hash, user_type, status, created_at, updated_at)
VALUES (NULL, NULL, 'superadmin@platform.com', '$2a$12$LQv3c1yqBwlVHdaQfnXPiOeRv268/1ja/R/ZO/K/PZBZuAuU7x3Iu', 'SUPER_ADMIN', 'ACTIVE', NOW(), NOW());

-- Verify it was created
SELECT id, username, user_type, status, created_at FROM users WHERE username = 'superadmin@platform.com';

-- Login credentials:
-- Username: superadmin@platform.com
-- Password: Admin123!
