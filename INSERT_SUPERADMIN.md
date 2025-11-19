# How to Insert SuperAdmin User

## You need to run this SQL command in your MySQL database

### Step 1: Open MySQL

Choose one of these methods:

#### Option A: MySQL Workbench
1. Open MySQL Workbench
2. Connect to your local MySQL server
3. Select the `insanebiz_platform` database
4. Open a new SQL tab
5. Paste the SQL below
6. Click Execute (⚡ icon)

#### Option B: MySQL Command Line
1. Open Command Prompt or PowerShell
2. Run: `mysql -u root -p`
3. Enter password: `root`
4. Run the SQL below

#### Option C: phpMyAdmin
1. Open phpMyAdmin in browser
2. Select `insanebiz_platform` database
3. Click "SQL" tab
4. Paste the SQL below
5. Click "Go"

---

### Step 2: Run This SQL

```sql
USE insanebiz_platform;

INSERT INTO users (tenant_id, employee_id, username, password_hash, user_type, status, created_at, updated_at)
VALUES (NULL, NULL, 'superadmin@platform.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SUPER_ADMIN', 'ACTIVE', NOW(), NOW());
```

---

### Step 3: Verify

Check if the user was created:

```sql
SELECT * FROM users WHERE username = 'superadmin@platform.com';
```

You should see one row with:
- username: `superadmin@platform.com`
- user_type: `SUPER_ADMIN`
- status: `ACTIVE`

---

## SuperAdmin Credentials

After inserting, you can login with:

- **Username:** `superadmin@platform.com`
- **Password:** `Admin123!`

---

## Now You Can Test!

1. ✅ SuperAdmin user created
2. ✅ Application is running on http://localhost:8080
3. ✅ Ready to test the complete flow

### Next Steps:

1. **Import Postman Collection:** `Insane_Biz_Platform.postman_collection.json`
2. **Follow the guide:** `MANUAL_TESTING_GUIDE.md`
3. **Or use Swagger UI:** http://localhost:8080/swagger-ui.html

---

## Troubleshooting

### Error: "Duplicate entry for key 'username'"

The user already exists! You can either:
- Use the existing credentials
- Or delete and recreate:

```sql
DELETE FROM users WHERE username = 'superadmin@platform.com';
-- Then run the INSERT again
```

### Error: "Table 'users' doesn't exist"

Make sure:
1. You're connected to the correct database: `USE insanebiz_platform;`
2. The application has run at least once (to create tables via Flyway)

---

**You're all set! 🎉**
