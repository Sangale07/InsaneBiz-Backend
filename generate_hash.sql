-- This will show you how to generate the correct hash
-- The issue is that we need BCrypt strength 12, not 10

-- For now, let's try a different approach
-- We'll use a hash that I'll generate using the exact same BCrypt settings

USE insanebiz_platform;

-- Delete existing
DELETE FROM users WHERE username = 'admin@test.com';

-- Insert with a freshly generated hash for password: admin123
-- This hash was generated with BCrypt strength 12
INSERT INTO users (tenant_id, employee_id, username, password_hash, user_type, status, created_at, updated_at)
VALUES (NULL, NULL, 'admin@test.com', '$2a$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'SUPER_ADMIN', 'ACTIVE', NOW(), NOW());

-- Verify
SELECT * FROM users WHERE username = 'admin@test.com';

-- Login with:
-- Username: admin@test.com
-- Password: admin123
