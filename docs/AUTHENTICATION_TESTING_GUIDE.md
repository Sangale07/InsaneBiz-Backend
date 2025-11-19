# Authentication API - Manual Testing Guide

## 🎯 Purpose
This guide will help you manually test the authentication API to ensure everything is working correctly before sharing with the frontend team.

---

## 📋 Prerequisites

### 1. Check Application is Running
```bash
# Start the application if not already running
mvn spring-boot:run
```

**Expected Output:**
```
Started InsaneBizPlatformApplication in X.XXX seconds
```

**Application should be accessible at:** `http://localhost:8080`

### 2. Check Database is Running
```bash
# Check MySQL is running (Windows)
sc query MySQL80

# Or check if you can connect
mysql -u root -p
```

### 3. Verify Database Has Data
```sql
-- Connect to MySQL
mysql -u root -p

-- Use your database
USE insane_biz_platform;

-- Check if tenants exist
SELECT * FROM tenants;

-- Check if users exist
SELECT id, tenant_id, username, user_type, status FROM users;
```

**If no data exists, you need to create a test tenant first!**

---

## 🚀 Step-by-Step Testing

### STEP 1: Create Test Tenant (If Needed)

**Option A: Using Postman/cURL**

```bash
curl -X POST http://localhost:8080/api/v1/admin/tenants \
  -H "Content-Type: application/json" \
  -d '{
    "tenantCode": "TESTCO",
    "name": "Test Company",
    "industry": "Technology",
    "subscriptionExpiry": "2026-12-31",
    "maxHeadcount": 100,
    "moduleDefaults": ["HRMS", "CRM"],
    "autoAuthorizerForManager": true,
    "multiOfficeEnabled": true,
    "employeeIdCompanyEnabled": false,
    "masterAdminFirstName": "Admin",
    "masterAdminLastName": "User",
    "masterAdminEmail": "admin@testco.com",
    "masterAdminPhone": "+919999999999"
  }'
```

**Expected Response:**
```json
{
  "id": 1,
  "tenantCode": "TESTCO",
  "name": "Test Company",
  ...
}
```

**IMPORTANT:** Note down the temporary password from the server logs!

**Check Server Logs for:**
```
Temporary password for master admin: XXXXXXXXXXXX
```

---

### STEP 2: Test Login API - Success Case

#### Using cURL:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin@testco.com",
    "password": "YOUR_TEMPORARY_PASSWORD_HERE"
  }'
```

#### Using Postman:

1. **Open Postman**
2. **Create New Request**
   - Method: `POST`
   - URL: `http://localhost:8080/api/v1/auth/login`

3. **Set Headers**
   - Click "Headers" tab
   - Add: `Content-Type: application/json`

4. **Set Body**
   - Click "Body" tab
   - Select "raw"
   - Select "JSON" from dropdown
   - Paste:
   ```json
   {
     "username": "admin@testco.com",
     "password": "YOUR_TEMPORARY_PASSWORD_HERE"
   }
   ```

5. **Click "Send"**

#### ✅ Expected Success Response (Status: 200 OK):

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInRlbmFudElkIjoxLCJ1c2VyVHlwZSI6Ik1BU1RFUl9BRE1JTiIsImlhdCI6MTYzMjE0NTYwMCwiZXhwIjoxNjMyMjMyMDAwfQ.signature_here",
  "userType": "MASTER_ADMIN",
  "tenantId": 1,
  "employeeId": 1,
  "expiresIn": 86400
}
```

#### ✅ Verification Checklist:
- [ ] Status code is 200
- [ ] Response contains `token` field
- [ ] Token is a long string (JWT format)
- [ ] `userType` is "MASTER_ADMIN"
- [ ] `tenantId` is a number
- [ ] `employeeId` is a number
- [ ] `expiresIn` is 86400 (24 hours)

**📝 IMPORTANT: Copy the token value - you'll need it for the next tests!**

---

### STEP 3: Test Login API - Invalid Password

#### Using cURL:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin@testco.com",
    "password": "WrongPassword123"
  }'
```

#### ❌ Expected Error Response (Status: 401 Unauthorized):

```json
{
  "errorCode": "INVALID_CREDENTIALS",
  "message": "Invalid email or password",
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/auth/login"
}
```

#### ✅ Verification Checklist:
- [ ] Status code is 401
- [ ] Error message is clear
- [ ] Contains errorCode field

---

### STEP 4: Test Login API - Invalid Email

#### Using cURL:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "nonexistent@testco.com",
    "password": "AnyPassword123"
  }'
```

#### ❌ Expected Error Response (Status: 401 Unauthorized):

```json
{
  "errorCode": "INVALID_CREDENTIALS",
  "message": "Invalid email or password",
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/auth/login"
}
```

---

### STEP 5: Test Login API - Missing Fields

#### Using cURL:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin@testco.com"
  }'
```

#### ❌ Expected Error Response (Status: 400 Bad Request):

```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Invalid request data",
  "errors": [
    {
      "field": "password",
      "message": "Password must not be blank"
    }
  ],
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/auth/login"
}
```

---

### STEP 6: Test Change Password API - Success Case

**IMPORTANT: Use the token from STEP 2!**

#### Using cURL:

```bash
curl -X POST http://localhost:8080/api/v1/auth/change-password \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_FROM_STEP_2" \
  -d '{
    "oldPassword": "YOUR_TEMPORARY_PASSWORD",
    "newPassword": "NewSecurePass123!"
  }'
```

#### Using Postman:

1. **Create New Request**
   - Method: `POST`
   - URL: `http://localhost:8080/api/v1/auth/change-password`

2. **Set Headers**
   - `Content-Type: application/json`
   - `Authorization: Bearer YOUR_TOKEN_FROM_STEP_2`

3. **Set Body**
   ```json
   {
     "oldPassword": "YOUR_TEMPORARY_PASSWORD",
     "newPassword": "NewSecurePass123!"
   }
   ```

4. **Click "Send"**

#### ✅ Expected Success Response (Status: 200 OK):

```json
{
  "message": "Password changed successfully"
}
```

#### ✅ Verification Checklist:
- [ ] Status code is 200
- [ ] Success message received

---

### STEP 7: Test Login with New Password

Now test login with the new password to confirm it was changed:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin@testco.com",
    "password": "NewSecurePass123!"
  }'
```

#### ✅ Expected Result:
- Should return 200 OK with new token
- Old password should no longer work

---

### STEP 8: Test Change Password - Wrong Old Password

```bash
curl -X POST http://localhost:8080/api/v1/auth/change-password \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "oldPassword": "WrongOldPassword",
    "newPassword": "AnotherNewPass123!"
  }'
```

#### ❌ Expected Error Response (Status: 401 Unauthorized):

```json
{
  "errorCode": "INVALID_OLD_PASSWORD",
  "message": "Current password is incorrect",
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/auth/change-password"
}
```

---

### STEP 9: Test Change Password - Missing Token

```bash
curl -X POST http://localhost:8080/api/v1/auth/change-password \
  -H "Content-Type: application/json" \
  -d '{
    "oldPassword": "NewSecurePass123!",
    "newPassword": "AnotherPass456!"
  }'
```

#### ❌ Expected Error Response (Status: 401 Unauthorized):

```json
{
  "errorCode": "UNAUTHORIZED",
  "message": "Authentication token is missing or invalid",
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/auth/change-password"
}
```

---

### STEP 10: Test Change Password - Invalid Token

```bash
curl -X POST http://localhost:8080/api/v1/auth/change-password \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer invalid.token.here" \
  -d '{
    "oldPassword": "NewSecurePass123!",
    "newPassword": "AnotherPass456!"
  }'
```

#### ❌ Expected Error Response (Status: 401 Unauthorized):

```json
{
  "errorCode": "UNAUTHORIZED",
  "message": "Authentication token is missing or invalid",
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/auth/change-password"
}
```

---

## 📊 Testing Checklist Summary

### Login API Tests:
- [ ] ✅ Login with valid credentials returns 200 with token
- [ ] ❌ Login with invalid password returns 401
- [ ] ❌ Login with invalid email returns 401
- [ ] ❌ Login with missing fields returns 400
- [ ] ✅ Token format is valid JWT
- [ ] ✅ Response includes userType, tenantId, employeeId

### Change Password API Tests:
- [ ] ✅ Change password with valid token and correct old password returns 200
- [ ] ✅ Can login with new password after change
- [ ] ❌ Cannot login with old password after change
- [ ] ❌ Change password with wrong old password returns 401
- [ ] ❌ Change password without token returns 401
- [ ] ❌ Change password with invalid token returns 401

---

## 🔍 Additional Verification

### Check Database After Password Change:

```sql
-- Connect to MySQL
mysql -u root -p

USE insane_biz_platform;

-- Check user's password hash has changed
SELECT id, username, password_hash, updated_at 
FROM users 
WHERE username = 'admin@testco.com';
```

**Verify:**
- `password_hash` should start with `$2a$` (BCrypt format)
- `updated_at` should be recent timestamp

---

## 🐛 Troubleshooting

### Problem: Application won't start

**Solution:**
```bash
# Check if port 8080 is already in use
netstat -ano | findstr :8080

# Kill the process if needed
taskkill /PID <process_id> /F

# Restart application
mvn spring-boot:run
```

### Problem: Database connection error

**Solution:**
```bash
# Check MySQL is running
sc query MySQL80

# Start MySQL if stopped
net start MySQL80

# Verify connection details in application.yml
```

### Problem: "Tenant sequence not found" error

**Solution:**
```sql
-- Check if tenant_sequences table has entry
SELECT * FROM tenant_sequences;

-- If missing, insert manually
INSERT INTO tenant_sequences (tenant_id, last_employee_seq, updated_at)
VALUES (1, 0, NOW());
```

### Problem: Login returns 401 but credentials are correct

**Possible causes:**
1. User status is INACTIVE
   ```sql
   SELECT id, username, status FROM users WHERE username = 'admin@testco.com';
   -- Update if needed
   UPDATE users SET status = 'ACTIVE' WHERE username = 'admin@testco.com';
   ```

2. Password hash is incorrect
   - Re-provision the tenant to get a new temporary password

### Problem: Token is not working in subsequent requests

**Check:**
1. Token is being sent in correct format: `Authorization: Bearer <token>`
2. Token hasn't expired (24 hours)
3. No extra spaces in the Authorization header

---

## 📝 Test Results Template

Use this template to document your test results:

```
=== AUTHENTICATION API TEST RESULTS ===
Date: _______________
Tester: _______________
Environment: http://localhost:8080

STEP 1: Create Test Tenant
Status: [ ] Pass [ ] Fail
Notes: _______________________________

STEP 2: Login - Success Case
Status: [ ] Pass [ ] Fail
Token Received: [ ] Yes [ ] No
Notes: _______________________________

STEP 3: Login - Invalid Password
Status: [ ] Pass [ ] Fail
Correct Error: [ ] Yes [ ] No
Notes: _______________________________

STEP 4: Login - Invalid Email
Status: [ ] Pass [ ] Fail
Correct Error: [ ] Yes [ ] No
Notes: _______________________________

STEP 5: Login - Missing Fields
Status: [ ] Pass [ ] Fail
Validation Error: [ ] Yes [ ] No
Notes: _______________________________

STEP 6: Change Password - Success
Status: [ ] Pass [ ] Fail
Notes: _______________________________

STEP 7: Login with New Password
Status: [ ] Pass [ ] Fail
Notes: _______________________________

STEP 8: Change Password - Wrong Old Password
Status: [ ] Pass [ ] Fail
Correct Error: [ ] Yes [ ] No
Notes: _______________________________

STEP 9: Change Password - Missing Token
Status: [ ] Pass [ ] Fail
Correct Error: [ ] Yes [ ] No
Notes: _______________________________

STEP 10: Change Password - Invalid Token
Status: [ ] Pass [ ] Fail
Correct Error: [ ] Yes [ ] No
Notes: _______________________________

OVERALL RESULT: [ ] All Tests Passed [ ] Some Tests Failed

=== END OF TEST RESULTS ===
```

---

## ✅ Ready for Frontend Team?

Before sharing with frontend team, ensure:

- [ ] All 10 test steps pass successfully
- [ ] Error messages are clear and helpful
- [ ] Token format is correct (JWT)
- [ ] Password change works correctly
- [ ] Database is properly updated
- [ ] Application logs show no errors
- [ ] Response times are acceptable (< 1 second)

---

## 📤 Next Steps

Once all tests pass:

1. ✅ Share `AUTHENTICATION_API.md` with frontend team
2. ✅ Provide test credentials (username/password)
3. ✅ Share base URL (development/staging)
4. ✅ Set up a demo/testing environment
5. ✅ Schedule a walkthrough session with frontend team

---

## 🆘 Need Help?

If any tests fail or you encounter issues:

1. Check application logs: `logs/application.log`
2. Check database connectivity
3. Verify Flyway migrations ran successfully
4. Review error messages carefully
5. Contact backend team lead

---

**Document Version:** 1.0
**Last Updated:** November 9, 2025
