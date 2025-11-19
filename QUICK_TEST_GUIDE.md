# Quick Test Guide - Sign Up & Login

## Summary

After tenant signup, credentials are **automatically generated** when a SuperAdmin provisions the tenant. Here's the complete flow:

---

## The Flow

```
1. User submits enquiry (signup) → No credentials yet
2. SuperAdmin provisions tenant → Credentials AUTO-GENERATED
3. Master Admin logs in with temporary password
4. Master Admin changes password
```

---

## Step-by-Step Commands

### 1. Sign Up (Tenant Enquiry)

```bash
curl -X POST http://localhost:8080/api/v1/auth/signup ^
  -H "Content-Type: application/json" ^
  -d "{\"companyName\": \"Test Company\", \"contactPerson\": \"Jane Smith\", \"email\": \"jane@testco.com\", \"phone\": \"+1234567890\", \"industry\": \"Technology\", \"country\": \"USA\", \"state\": \"CA\", \"city\": \"SF\", \"message\": \"Testing signup\", \"source\": \"Website\"}"
```

**Response:**
```json
{
  "enquiryId": 1,
  "message": "Thank you for your interest! Our team will contact you shortly.",
  "status": "New"
}
```

---

### 2. SuperAdmin Provisions Tenant (CREATES CREDENTIALS)

**Note:** You need SuperAdmin credentials first. For testing, you'll need to create a SuperAdmin user in the database.

```bash
curl -X POST http://localhost:8080/api/v1/tenants/provision ^
  -H "Authorization: Bearer <SUPER_ADMIN_TOKEN>" ^
  -H "Content-Type: application/json" ^
  -d "{\"tenantCode\": \"TESTCO\", \"name\": \"Test Company\", \"industry\": \"Technology\", \"subscriptionExpiry\": \"2026-12-31\", \"maxHeadcount\": 50, \"moduleDefaults\": [\"HRMS\"], \"masterAdminFirstName\": \"Jane\", \"masterAdminLastName\": \"Smith\", \"masterAdminEmail\": \"jane@testco.com\", \"masterAdminPhone\": \"+1234567890\"}"
```

**What happens:**
- Tenant account created
- Master Admin employee created
- User account created with **auto-generated temporary password**
- Password is printed in server console logs

**Check server logs for:**
```
Temporary password for master admin: Abc123XyZ!
```

---

### 3. Login with Temporary Password

```bash
curl -X POST http://localhost:8080/api/v1/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"jane@testco.com\", \"password\": \"Abc123XyZ!\"}"
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userType": "MASTER_ADMIN",
  "tenantId": 1,
  "employeeId": 1,
  "expiresIn": 86400
}
```

---

### 4. Change Password

```bash
curl -X POST http://localhost:8080/api/v1/auth/change-password ^
  -H "Authorization: Bearer <TOKEN_FROM_LOGIN>" ^
  -H "Content-Type: application/json" ^
  -d "{\"oldPassword\": \"Abc123XyZ!\", \"newPassword\": \"MyNewPassword123!\"}"
```

---

### 5. Login with New Password

```bash
curl -X POST http://localhost:8080/api/v1/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"jane@testco.com\", \"password\": \"MyNewPassword123!\"}"
```

---

## Key Points

1. **Signup does NOT create credentials** - it only creates an enquiry
2. **Credentials are created during tenant provisioning** by SuperAdmin
3. **Temporary password is auto-generated** and logged to console
4. **Master Admin must change password** after first login
5. **Username is the email address** provided during provisioning

---

## For Testing Without SuperAdmin

If you don't have a SuperAdmin account yet, you can create one directly in the database:

```sql
-- Insert a test SuperAdmin user
INSERT INTO users (username, password_hash, user_type, status, created_at, updated_at)
VALUES ('superadmin@platform.com', '$2a$10$...', 'SUPER_ADMIN', 'ACTIVE', NOW(), NOW());
```

Or use the Swagger UI at: http://localhost:8080/swagger-ui.html

---

## Complete Documentation

See `docs/TENANT_ONBOARDING_FLOW.md` for detailed documentation.
