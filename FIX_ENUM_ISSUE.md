# Fix Enum Case Sensitivity Issue

## Problem
The application is failing with error:
```
No enum constant com.insanebiz.platform.entity.RecordStatus.active
```

## Root Cause
- **Database has:** `'active'` (lowercase)
- **Java enum expects:** `'ACTIVE'` (uppercase)
- MySQL ENUM columns are case-insensitive, but Java enums are case-sensitive

## Solution

You MUST run this SQL to fix the data:

```sql
USE insanebiz_platform;

-- Fix all tables with enum columns
UPDATE departments SET status = 'ACTIVE' WHERE LOWER(status) = 'active';
UPDATE departments SET status = 'INACTIVE' WHERE LOWER(status) = 'inactive';

UPDATE designations SET status = 'ACTIVE' WHERE LOWER(status) = 'active';
UPDATE designations SET status = 'INACTIVE' WHERE LOWER(status) = 'inactive';

UPDATE roles SET status = 'ACTIVE' WHERE LOWER(status) = 'active';
UPDATE roles SET status = 'INACTIVE' WHERE LOWER(status) = 'inactive';

UPDATE offices SET status = 'ACTIVE' WHERE LOWER(status) = 'active';
UPDATE offices SET status = 'INACTIVE' WHERE LOWER(status) = 'inactive';

UPDATE employees SET status = 'ACTIVE' WHERE LOWER(status) = 'active';
UPDATE employees SET employment_type = 'FULL_TIME' WHERE LOWER(employment_type) = 'full_time';
UPDATE employees SET user_type = 'MASTER_ADMIN' WHERE LOWER(user_type) = 'master_admin';

UPDATE users SET status = 'ACTIVE' WHERE LOWER(status) = 'active';
UPDATE users SET user_type = 'MASTER_ADMIN' WHERE LOWER(user_type) = 'master_admin';
UPDATE users SET user_type = 'SUPER_ADMIN' WHERE LOWER(user_type) = 'super_admin';

UPDATE tenants SET tenant_status = 'ACTIVE' WHERE LOWER(tenant_status) = 'active';

-- Verify the fix
SELECT 'departments' as tbl, status, COUNT(*) FROM departments GROUP BY status
UNION ALL
SELECT 'roles' as tbl, status, COUNT(*) FROM roles GROUP BY status
UNION ALL
SELECT 'designations' as tbl, status, COUNT(*) FROM designations GROUP BY status;
```

## Verification

After running the SQL, you should see:
- departments: `ACTIVE` (not `active`)
- roles: `ACTIVE`
- designations: `ACTIVE`

## Then Restart Application

After fixing the data, restart the application and try Add Employee API again.

---

## Why This Happened

When you provisioned the tenant, the system created:
1. Department with status = 'active' (lowercase)
2. Role with status = 'ACTIVE' (uppercase)
3. Designation with status = 'ACTIVE' (uppercase)

The inconsistency in the Department table is causing the error.

---

## If SQL Update Doesn't Work

If the UPDATE statement doesn't change the value, it means MySQL is treating the ENUM as case-insensitive. In that case, we need to:

1. **Check the actual column definition:**
```sql
SHOW CREATE TABLE departments;
```

2. **If the ENUM definition has lowercase values, we need to alter the column:**
```sql
ALTER TABLE departments 
MODIFY COLUMN status ENUM('ACTIVE', 'INACTIVE', 'EXPIRED', 'PENDING') NOT NULL DEFAULT 'ACTIVE';
```

This will force the column to only accept uppercase values.

---

## Complete Fix Script

Run this complete script:

```sql
USE insanebiz_platform;

-- Step 1: Update all data to uppercase
UPDATE departments SET status = UPPER(status);
UPDATE designations SET status = UPPER(status);
UPDATE roles SET status = UPPER(status);
UPDATE offices SET status = UPPER(status);
UPDATE employees SET status = UPPER(status);
UPDATE employees SET employment_type = UPPER(employment_type);
UPDATE employees SET user_type = UPPER(user_type);
UPDATE users SET status = UPPER(status);
UPDATE users SET user_type = UPPER(user_type);
UPDATE tenants SET tenant_status = UPPER(tenant_status);
UPDATE reporting_managers SET status = UPPER(status);
UPDATE authorizers SET status = UPPER(status);
UPDATE authorizers SET approval_type = UPPER(approval_type);

-- Step 2: Verify
SELECT 'departments' as tbl, status FROM departments LIMIT 1;
SELECT 'roles' as tbl, status FROM roles LIMIT 1;
SELECT 'designations' as tbl, status FROM designations LIMIT 1;
```

---

## After Fix

1. ✅ Run the SQL above
2. ✅ Verify all status values are UPPERCASE
3. ✅ Restart the application
4. ✅ Try Add Employee API

The error should be resolved!
