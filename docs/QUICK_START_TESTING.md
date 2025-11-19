# 🚀 Quick Start - Authentication API Testing

## For Busy People Who Want to Test Fast!

---

## ⚡ 5-Minute Quick Test

### Step 1: Start Your Application (30 seconds)

```bash
# Navigate to project directory
cd C:\Users\Admin\Downloads\Insane

# Start the application
mvn spring-boot:run
```

**Wait for:** `Started InsaneBizPlatformApplication`

---

### Step 2: Import Postman Collection (1 minute)

1. Open Postman
2. Click **Import** button (top left)
3. Click **Upload Files**
4. Select: `docs/Insane_Biz_Authentication_API.postman_collection.json`
5. Click **Import**

**You should see:** "Insane Biz Platform - Authentication API" collection with 8 requests

---

### Step 3: Set Your Password (30 seconds)

1. In Postman, click on the collection name
2. Go to **Variables** tab
3. Find `password` variable
4. Change `YOUR_PASSWORD_HERE` to your actual password
5. Click **Save**

**If you don't have a user yet, see "Create Test User" section below**

---

### Step 4: Run All Tests (2 minutes)

1. Right-click on collection name
2. Click **Run collection**
3. Click **Run Insane Biz Platform - Authentication API**
4. Watch tests run automatically!

**Expected Result:**
- ✅ 1. Login - Success Case (PASS)
- ✅ 2. Login - Invalid Password (PASS)
- ✅ 3. Login - Invalid Email (PASS)
- ✅ 4. Login - Missing Password (PASS)
- ✅ 5. Change Password - Success (PASS)
- ✅ 6. Change Password - Wrong Old Password (PASS)
- ✅ 7. Change Password - Missing Token (PASS)
- ✅ 8. Change Password - Invalid Token (PASS)

**All 8 tests should PASS!**

---

### Step 5: Share with Frontend Team (1 minute)

If all tests pass, share these files:

1. ✅ `docs/AUTHENTICATION_API.md` - Complete API documentation
2. ✅ `docs/Insane_Biz_Authentication_API.postman_collection.json` - Postman collection
3. ✅ Test credentials (username/password)
4. ✅ Base URL: `http://localhost:8080/api/v1`

---

## 🆘 Don't Have a Test User?

### Option A: Create via API (Fastest)

```bash
curl -X POST http://localhost:8080/api/v1/admin/tenants \
  -H "Content-Type: application/json" \
  -d "{\"tenantCode\":\"TESTCO\",\"name\":\"Test Company\",\"industry\":\"Technology\",\"subscriptionExpiry\":\"2026-12-31\",\"maxHeadcount\":100,\"moduleDefaults\":[\"HRMS\",\"CRM\"],\"autoAuthorizerForManager\":true,\"multiOfficeEnabled\":true,\"employeeIdCompanyEnabled\":false,\"masterAdminFirstName\":\"Admin\",\"masterAdminLastName\":\"User\",\"masterAdminEmail\":\"admin@testco.com\",\"masterAdminPhone\":\"+919999999999\"}"
```

**Check server logs for temporary password!**

Look for: `Temporary password for master admin: XXXXXXXXXXXX`

**Your credentials:**
- Username: `admin@testco.com`
- Password: `<from logs>`

---

### Option B: Check Database

```sql
-- Connect to MySQL
mysql -u root -p

-- Use database
USE insane_biz_platform;

-- Find existing users
SELECT id, username, user_type, status FROM users WHERE status = 'ACTIVE';
```

**Use any active user's email as username**

---

## 📱 Manual Test (Without Postman)

### Test 1: Login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin@testco.com","password":"YOUR_PASSWORD"}'
```

**Expected:** JSON with `token`, `userType`, `tenantId`, `employeeId`

**Copy the token value!**

---

### Test 2: Change Password

```bash
curl -X POST http://localhost:8080/api/v1/auth/change-password \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{"oldPassword":"YOUR_OLD_PASSWORD","newPassword":"NewPass123!"}'
```

**Expected:** `{"message":"Password changed successfully"}`

---

## ✅ Success Criteria

Before sharing with frontend team, verify:

- [ ] Application starts without errors
- [ ] Login with valid credentials returns token
- [ ] Login with invalid credentials returns 401 error
- [ ] Change password works with valid token
- [ ] Change password fails without token
- [ ] All Postman tests pass (8/8)

---

## 🎯 What Frontend Team Needs

### 1. API Documentation
**File:** `docs/AUTHENTICATION_API.md`

Contains:
- Complete endpoint details
- Request/response examples
- Error codes
- JavaScript code examples
- Security best practices

### 2. Postman Collection
**File:** `docs/Insane_Biz_Authentication_API.postman_collection.json`

Contains:
- All test cases
- Automatic token management
- Pre-configured requests

### 3. Test Credentials

Provide:
```
Base URL: http://localhost:8080/api/v1
Username: admin@testco.com
Password: <your password>
```

### 4. Base URL

**Development:** `http://localhost:8080/api/v1`
**Staging:** `https://staging-api.insanebiz.com/api/v1` (if available)
**Production:** `https://api.insanebiz.com/api/v1` (when ready)

---

## 🐛 Quick Troubleshooting

### Problem: "Connection refused"
**Solution:** Application not running. Run `mvn spring-boot:run`

### Problem: "401 Unauthorized" on valid credentials
**Solution:** Check user status in database:
```sql
SELECT username, status FROM users WHERE username = 'admin@testco.com';
-- Should be 'ACTIVE'
```

### Problem: "Tenant sequence not found"
**Solution:** Run tenant provisioning API or insert manually:
```sql
INSERT INTO tenant_sequences (tenant_id, last_employee_seq, updated_at)
VALUES (1, 0, NOW());
```

### Problem: Can't find temporary password
**Solution:** Check application logs:
```bash
# Look for this line in console output:
Temporary password for master admin: XXXXXXXXXXXX
```

---

## 📞 Need More Help?

**Detailed Testing Guide:** `docs/AUTHENTICATION_TESTING_GUIDE.md`
- Step-by-step manual testing
- All test scenarios
- Troubleshooting section
- Test results template

**API Documentation:** `docs/AUTHENTICATION_API.md`
- Complete API reference
- Code examples
- Security guidelines
- FAQ section

---

## 🎉 You're Done!

If all tests pass, you're ready to:
1. ✅ Share documentation with frontend team
2. ✅ Provide test credentials
3. ✅ Schedule a walkthrough session
4. ✅ Start frontend integration

**Congratulations! Your authentication API is working perfectly! 🚀**

---

**Last Updated:** November 9, 2025
