# Complete Step-by-Step Testing Guide
## From Tenant Sign Up → SuperAdmin Approval → Login

---

## 🎯 Prerequisites

1. ✅ Application is running on http://localhost:8080
2. ⚠️ Need to create SuperAdmin user first (see Step 0)

---

## Step 0: Create SuperAdmin User (ONE TIME SETUP)

### Open MySQL and run this:

```sql
USE insanebiz_platform;

INSERT INTO users (tenant_id, employee_id, username, password_hash, user_type, status, created_at, updated_at)
VALUES (NULL, NULL, 'superadmin@platform.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SUPER_ADMIN', 'ACTIVE', NOW(), NOW());
```

**SuperAdmin Credentials:**
- Username: `superadmin@platform.com`
- Password: `Admin123!`

---

## Step 1: Tenant Sign Up (Public - No Auth Required)

### API Call:
```
POST http://localhost:8080/api/v1/auth/signup
Content-Type: application/json
```

### Request Body:
```json
{
  "companyName": "Acme Corporation",
  "contactPerson": "John Doe",
  "email": "john.doe@acme.com",
  "phone": "+1234567890",
  "industry": "Technology",
  "country": "United States",
  "state": "California",
  "city": "San Francisco",
  "message": "We need HRMS for 50 employees",
  "source": "Website"
}
```

### cURL Command:
```bash
curl -X POST http://localhost:8080/api/v1/auth/signup ^
  -H "Content-Type: application/json" ^
  -d "{\"companyName\":\"Acme Corporation\",\"contactPerson\":\"John Doe\",\"email\":\"john.doe@acme.com\",\"phone\":\"+1234567890\",\"industry\":\"Technology\",\"country\":\"United States\",\"state\":\"California\",\"city\":\"San Francisco\",\"message\":\"We need HRMS for 50 employees\",\"source\":\"Website\"}"
```

### Expected Response:
```json
{
  "enquiryId": 1,
  "message": "Thank you for your interest! Our team will contact you shortly.",
  "status": "New"
}
```

✅ **What happened:** Enquiry saved in database, waiting for SuperAdmin approval

---

## Step 2: SuperAdmin Login

### API Call:
```
POST http://localhost:8080/api/v1/auth/login
Content-Type: application/json
```

### Request Body:
```json
{
  "username": "superadmin@platform.com",
  "password": "Admin123!"
}
```

### cURL Command:
```bash
curl -X POST http://localhost:8080/api/v1/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"superadmin@platform.com\",\"password\":\"Admin123!\"}"
```

### Expected Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInVzZXJUeXBlIjoiU1VQRVJfQURNSU4iLCJpYXQiOjE3MDAzMTIwMDAsImV4cCI6MTcwMDM5ODQwMH0.abc123xyz",
  "userType": "SUPER_ADMIN",
  "tenantId": null,
  "employeeId": null,
  "expiresIn": 86400
}
```

⚠️ **IMPORTANT:** Copy the token! You'll need it for the next steps.

**Example token:**
```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInVzZXJUeXBlIjoiU1VQRVJfQURNSU4iLCJpYXQiOjE3MDAzMTIwMDAsImV4cCI6MTcwMDM5ODQwMH0.abc123xyz
```

---

## Step 3: SuperAdmin Views Enquiries

### API Call:
```
GET http://localhost:8080/api/v1/enquiries
Authorization: Bearer YOUR_TOKEN_HERE
```

### cURL Command:
```bash
curl -X GET http://localhost:8080/api/v1/enquiries ^
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInVzZXJUeXBlIjoiU1VQRVJfQURNSU4iLCJpYXQiOjE3MDAzMTIwMDAsImV4cCI6MTcwMDM5ODQwMH0.abc123xyz"
```

*(Replace the token with your actual token from Step 2)*

### Expected Response:
```json
[
  {
    "id": 1,
    "companyName": "Acme Corporation",
    "contactPerson": "John Doe",
    "email": "john.doe@acme.com",
    "phone": "+1234567890",
    "industry": "Technology",
    "country": "United States",
    "state": "California",
    "city": "San Francisco",
    "message": "We need HRMS for 50 employees",
    "source": "Website",
    "status": "New",
    "createdAt": "2025-11-18T10:30:00",
    "updatedAt": "2025-11-18T10:30:00"
  }
]
```

✅ **What happened:** SuperAdmin can see all pending enquiries

---

## Step 4: SuperAdmin Approves & Provisions Tenant (CREATES CREDENTIALS)

### API Call:
```
POST http://localhost:8080/api/v1/tenants/provision
Authorization: Bearer YOUR_TOKEN_HERE
Content-Type: application/json
```

### Request Body:
```json
{
  "tenantCode": "ACME",
  "name": "Acme Corporation",
  "industry": "Technology",
  "subscriptionExpiry": "2026-12-31",
  "maxHeadcount": 100,
  "moduleDefaults": ["HRMS", "CRM"],
  "autoAuthorizerForManager": true,
  "multiOfficeEnabled": true,
  "employeeIdCompanyEnabled": false,
  "masterAdminFirstName": "John",
  "masterAdminLastName": "Doe",
  "masterAdminEmail": "john.doe@acme.com",
  "masterAdminPhone": "+1234567890"
}
```

### cURL Command:
```bash
curl -X POST http://localhost:8080/api/v1/tenants/provision ^
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInVzZXJUeXBlIjoiU1VQRVJfQURNSU4iLCJpYXQiOjE3MDAzMTIwMDAsImV4cCI6MTcwMDM5ODQwMH0.abc123xyz" ^
  -H "Content-Type: application/json" ^
  -d "{\"tenantCode\":\"ACME\",\"name\":\"Acme Corporation\",\"industry\":\"Technology\",\"subscriptionExpiry\":\"2026-12-31\",\"maxHeadcount\":100,\"moduleDefaults\":[\"HRMS\",\"CRM\"],\"autoAuthorizerForManager\":true,\"multiOfficeEnabled\":true,\"employeeIdCompanyEnabled\":false,\"masterAdminFirstName\":\"John\",\"masterAdminLastName\":\"Doe\",\"masterAdminEmail\":\"john.doe@acme.com\",\"masterAdminPhone\":\"+1234567890\"}"
```

*(Replace the token with your actual token from Step 2)*

### Expected Response:
```json
{
  "id": 1,
  "tenantCode": "ACME",
  "name": "Acme Corporation",
  "industry": "Technology",
  "subscriptionStart": "2025-11-18",
  "subscriptionExpiry": "2026-12-31",
  "maxHeadcount": 100,
  "moduleDefaults": ["HRMS", "CRM"],
  "autoAuthorizerForManager": true,
  "multiOfficeEnabled": true,
  "employeeIdCompanyEnabled": false,
  "tenantStatus": "ACTIVE",
  "headOffice": {
    "officeId": 1,
    "tenantId": 1,
    "officeCode": "HQ",
    "officeName": "Head Office",
    "status": "ACTIVE"
  },
  "createdAt": "2025-11-18T11:00:00",
  "updatedAt": "2025-11-18T11:00:00"
}
```

### ⚠️ CRITICAL: Check Application Console Logs!

After running this command, **immediately check your application console output** for:

```
2025-11-18 11:00:00 - Temporary password for master admin: Kx9mP2nQ7wR!
```

**Copy this password!** You'll need it in the next step.

✅ **What happened:** 
- Tenant account created
- Master Admin employee created
- User account created with temporary password
- Password printed in console logs

---

## Step 5: Master Admin Login (First Time)

### API Call:
```
POST http://localhost:8080/api/v1/auth/login
Content-Type: application/json
```

### Request Body:
```json
{
  "username": "john.doe@acme.com",
  "password": "Kx9mP2nQ7wR!"
}
```

*(Use the password from console logs in Step 4)*

### cURL Command:
```bash
curl -X POST http://localhost:8080/api/v1/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"john.doe@acme.com\",\"password\":\"Kx9mP2nQ7wR!\"}"
```

### Expected Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjIsInRlbmFudElkIjoxLCJlbXBsb3llZUlkIjoxLCJ1c2VyVHlwZSI6Ik1BU1RFUl9BRE1JTiIsImlhdCI6MTcwMDMxMjAwMCwiZXhwIjoxNzAwMzk4NDAwfQ.xyz789abc",
  "userType": "MASTER_ADMIN",
  "tenantId": 1,
  "employeeId": 1,
  "expiresIn": 86400
}
```

⚠️ **IMPORTANT:** Copy this new token! You'll need it for changing password.

✅ **What happened:** Master Admin successfully logged in with temporary password

---

## Step 6: Master Admin Changes Password

### API Call:
```
POST http://localhost:8080/api/v1/auth/change-password
Authorization: Bearer YOUR_MASTER_ADMIN_TOKEN
Content-Type: application/json
```

### Request Body:
```json
{
  "oldPassword": "Kx9mP2nQ7wR!",
  "newPassword": "MySecurePassword123!"
}
```

### cURL Command:
```bash
curl -X POST http://localhost:8080/api/v1/auth/change-password ^
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjIsInRlbmFudElkIjoxLCJlbXBsb3llZUlkIjoxLCJ1c2VyVHlwZSI6Ik1BU1RFUl9BRE1JTiIsImlhdCI6MTcwMDMxMjAwMCwiZXhwIjoxNzAwMzk4NDAwfQ.xyz789abc" ^
  -H "Content-Type: application/json" ^
  -d "{\"oldPassword\":\"Kx9mP2nQ7wR!\",\"newPassword\":\"MySecurePassword123!\"}"
```

*(Replace the token with your Master Admin token from Step 5)*

### Expected Response:
```
200 OK
(Empty body - success)
```

✅ **What happened:** Password changed successfully

---

## Step 7: Master Admin Login with New Password

### API Call:
```
POST http://localhost:8080/api/v1/auth/login
Content-Type: application/json
```

### Request Body:
```json
{
  "username": "john.doe@acme.com",
  "password": "MySecurePassword123!"
}
```

### cURL Command:
```bash
curl -X POST http://localhost:8080/api/v1/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"john.doe@acme.com\",\"password\":\"MySecurePassword123!\"}"
```

### Expected Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjIsInRlbmFudElkIjoxLCJlbXBsb3llZUlkIjoxLCJ1c2VyVHlwZSI6Ik1BU1RFUl9BRE1JTiIsImlhdCI6MTcwMDMxMjAwMCwiZXhwIjoxNzAwMzk4NDAwfQ.newtoken123",
  "userType": "MASTER_ADMIN",
  "tenantId": 1,
  "employeeId": 1,
  "expiresIn": 86400
}
```

✅ **SUCCESS!** Master Admin can now login with their secure password

---

## 📋 Summary of Complete Flow

```
Step 0: Create SuperAdmin (ONE TIME)
   ↓
Step 1: Tenant Sign Up → Enquiry Created
   ↓
Step 2: SuperAdmin Login → Get Token
   ↓
Step 3: SuperAdmin Views Enquiries → See Pending Requests
   ↓
Step 4: SuperAdmin Provisions Tenant → Credentials Auto-Generated
   ↓
Step 5: Master Admin Login (Temp Password) → First Login
   ↓
Step 6: Master Admin Changes Password → Set Secure Password
   ↓
Step 7: Master Admin Login (New Password) → Ready to Use!
```

---

## 🎯 Quick Reference

### SuperAdmin Credentials
- Username: `superadmin@platform.com`
- Password: `Admin123!`

### Master Admin Credentials (After Provisioning)
- Username: `john.doe@acme.com` (email from provisioning)
- Password: Check console logs → Then change to secure password

### API Endpoints
- Sign Up: `POST /api/v1/auth/signup`
- Login: `POST /api/v1/auth/login`
- View Enquiries: `GET /api/v1/enquiries`
- Provision Tenant: `POST /api/v1/tenants/provision`
- Change Password: `POST /api/v1/auth/change-password`

### Important URLs
- API Base: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

---

## 🐛 Troubleshooting

### Problem: "401 Unauthorized"
**Solution:** Make sure you're using `Bearer <token>` format with a space

### Problem: Can't find temporary password
**Solution:** Check the application console output where you ran `mvn spring-boot:run`

### Problem: "Tenant code already exists"
**Solution:** Use a different tenant code (e.g., ACME2, ACME3)

### Problem: "Invalid credentials"
**Solution:** Double-check username and password (case-sensitive)

---

## ✅ Testing Checklist

- [ ] Step 0: SuperAdmin user created in database
- [ ] Step 1: Tenant enquiry submitted successfully
- [ ] Step 2: SuperAdmin logged in, token received
- [ ] Step 3: Enquiries list retrieved
- [ ] Step 4: Tenant provisioned, temporary password copied
- [ ] Step 5: Master Admin logged in with temp password
- [ ] Step 6: Password changed successfully
- [ ] Step 7: Master Admin logged in with new password

---

**🎉 Congratulations! You've completed the full authentication flow!**
