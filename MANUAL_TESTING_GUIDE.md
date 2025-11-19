# Manual Testing Guide - Complete Walkthrough

## Prerequisites

1. ✅ Application is running on http://localhost:8080
2. ⚠️ Need to create SuperAdmin user first

---

## Setup: Create SuperAdmin User

### Option 1: Using MySQL Workbench or Command Line

Connect to your MySQL database and run:

```sql
USE insanebiz_platform;

INSERT INTO users (tenant_id, employee_id, username, password_hash, user_type, status, created_at, updated_at)
VALUES (NULL, NULL, 'superadmin@platform.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SUPER_ADMIN', 'ACTIVE', NOW(), NOW());
```

**Credentials:**
- Username: `superadmin@platform.com`
- Password: `Admin123!`

### Option 2: Using Swagger UI

1. Open http://localhost:8080/swagger-ui.html
2. You can test APIs directly from the browser

---

## Manual Testing Steps

### Test 1: Sign Up (Tenant Enquiry)

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/signup`  
**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "companyName": "Test Company",
  "contactPerson": "Jane Smith",
  "email": "jane@testco.com",
  "phone": "+1234567890",
  "industry": "Technology",
  "country": "United States",
  "state": "California",
  "city": "San Francisco",
  "message": "Testing the signup flow",
  "source": "Website"
}
```

**Expected Response (201 Created):**
```json
{
  "enquiryId": 1,
  "message": "Thank you for your interest! Our team will contact you shortly.",
  "status": "New"
}
```

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/signup -H "Content-Type: application/json" -d "{\"companyName\": \"Test Company\", \"contactPerson\": \"Jane Smith\", \"email\": \"jane@testco.com\", \"phone\": \"+1234567890\", \"industry\": \"Technology\", \"country\": \"United States\", \"state\": \"California\", \"city\": \"San Francisco\", \"message\": \"Testing the signup flow\", \"source\": \"Website\"}"
```

---

### Test 2: SuperAdmin Login

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/login`  
**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "username": "superadmin@platform.com",
  "password": "Admin123!"
}
```

**Expected Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userType": "SUPER_ADMIN",
  "tenantId": null,
  "employeeId": null,
  "expiresIn": 86400
}
```

**⚠️ IMPORTANT: Copy the token from the response!**

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d "{\"username\": \"superadmin@platform.com\", \"password\": \"Admin123!\"}"
```

---

### Test 3: View Enquiries (SuperAdmin)

**Method:** GET  
**URL:** `http://localhost:8080/api/v1/enquiries`  
**Headers:**
```
Authorization: Bearer <YOUR_TOKEN_HERE>
```

**Expected Response (200 OK):**
```json
[
  {
    "id": 1,
    "companyName": "Test Company",
    "contactPerson": "Jane Smith",
    "email": "jane@testco.com",
    "phone": "+1234567890",
    "industry": "Technology",
    "country": "United States",
    "state": "California",
    "city": "San Francisco",
    "message": "Testing the signup flow",
    "source": "Website",
    "status": "New",
    "createdAt": "2025-11-18T...",
    "updatedAt": "2025-11-18T..."
  }
]
```

**cURL Command:**
```bash
curl -X GET http://localhost:8080/api/v1/enquiries -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

---

### Test 4: Provision Tenant (Creates Credentials)

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/tenants/provision`  
**Headers:**
```
Authorization: Bearer <YOUR_TOKEN_HERE>
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "tenantCode": "TESTCO",
  "name": "Test Company",
  "industry": "Technology",
  "subscriptionExpiry": "2026-12-31",
  "maxHeadcount": 50,
  "moduleDefaults": ["HRMS", "CRM"],
  "autoAuthorizerForManager": true,
  "multiOfficeEnabled": true,
  "employeeIdCompanyEnabled": false,
  "masterAdminFirstName": "Jane",
  "masterAdminLastName": "Smith",
  "masterAdminEmail": "jane@testco.com",
  "masterAdminPhone": "+1234567890"
}
```

**Expected Response (201 Created):**
```json
{
  "id": 1,
  "tenantCode": "TESTCO",
  "name": "Test Company",
  "industry": "Technology",
  "subscriptionStart": "2025-11-18",
  "subscriptionExpiry": "2026-12-31",
  "maxHeadcount": 50,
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
  "createdAt": "2025-11-18T...",
  "updatedAt": "2025-11-18T..."
}
```

**⚠️ IMPORTANT: Check the application console logs for the temporary password!**

Look for this line in the console:
```
Temporary password for master admin: Abc123XyZ!
```

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/v1/tenants/provision -H "Authorization: Bearer YOUR_TOKEN_HERE" -H "Content-Type: application/json" -d "{\"tenantCode\": \"TESTCO\", \"name\": \"Test Company\", \"industry\": \"Technology\", \"subscriptionExpiry\": \"2026-12-31\", \"maxHeadcount\": 50, \"moduleDefaults\": [\"HRMS\", \"CRM\"], \"autoAuthorizerForManager\": true, \"multiOfficeEnabled\": true, \"employeeIdCompanyEnabled\": false, \"masterAdminFirstName\": \"Jane\", \"masterAdminLastName\": \"Smith\", \"masterAdminEmail\": \"jane@testco.com\", \"masterAdminPhone\": \"+1234567890\"}"
```

---

### Test 5: Master Admin Login (First Time)

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/login`  
**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "username": "jane@testco.com",
  "password": "Abc123XyZ!"
}
```
*(Use the password from the console logs)*

**Expected Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userType": "MASTER_ADMIN",
  "tenantId": 1,
  "employeeId": 1,
  "expiresIn": 86400
}
```

**⚠️ IMPORTANT: Copy this new token!**

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d "{\"username\": \"jane@testco.com\", \"password\": \"Abc123XyZ!\"}"
```

---

### Test 6: Change Password

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/change-password`  
**Headers:**
```
Authorization: Bearer <MASTER_ADMIN_TOKEN>
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "oldPassword": "Abc123XyZ!",
  "newPassword": "MySecurePassword123!"
}
```

**Expected Response (200 OK):**
```
(Empty body - success)
```

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/change-password -H "Authorization: Bearer YOUR_MASTER_ADMIN_TOKEN" -H "Content-Type: application/json" -d "{\"oldPassword\": \"Abc123XyZ!\", \"newPassword\": \"MySecurePassword123!\"}"
```

---

### Test 7: Login with New Password

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/login`  
**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "username": "jane@testco.com",
  "password": "MySecurePassword123!"
}
```

**Expected Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userType": "MASTER_ADMIN",
  "tenantId": 1,
  "employeeId": 1,
  "expiresIn": 86400
}
```

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d "{\"username\": \"jane@testco.com\", \"password\": \"MySecurePassword123!\"}"
```

---

## Testing with Postman

### Import Collection

Create a new Postman collection with these requests:

1. **Sign Up** - POST to `/api/v1/auth/signup`
2. **SuperAdmin Login** - POST to `/api/v1/auth/login`
3. **View Enquiries** - GET to `/api/v1/enquiries`
4. **Provision Tenant** - POST to `/api/v1/tenants/provision`
5. **Master Admin Login** - POST to `/api/v1/auth/login`
6. **Change Password** - POST to `/api/v1/auth/change-password`
7. **Login with New Password** - POST to `/api/v1/auth/login`

### Postman Environment Variables

Create these variables:
- `baseUrl`: `http://localhost:8080`
- `superAdminToken`: (set after SuperAdmin login)
- `masterAdminToken`: (set after Master Admin login)
- `tempPassword`: (copy from console logs)

---

## Testing with Swagger UI

1. Open: http://localhost:8080/swagger-ui.html
2. Find the endpoint you want to test
3. Click "Try it out"
4. Fill in the request body
5. For authenticated endpoints:
   - Click the "Authorize" button at the top
   - Enter: `Bearer YOUR_TOKEN_HERE`
   - Click "Authorize"
6. Click "Execute"

---

## Troubleshooting

### Problem: Can't insert SuperAdmin user

**Solution:** Use MySQL Workbench or any MySQL client to run the SQL:
```sql
USE insanebiz_platform;
INSERT INTO users (tenant_id, employee_id, username, password_hash, user_type, status, created_at, updated_at)
VALUES (NULL, NULL, 'superadmin@platform.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SUPER_ADMIN', 'ACTIVE', NOW(), NOW());
```

### Problem: 401 Unauthorized

**Solution:** 
- Make sure you're using the correct token
- Token format: `Bearer <token>` (note the space)
- Token expires after 24 hours

### Problem: Can't find temporary password

**Solution:** 
- Check the application console output
- Look for: "Temporary password for master admin: ..."
- The password is printed when you provision a tenant

### Problem: "Tenant code already exists"

**Solution:** 
- Use a different tenant code (e.g., TESTCO2, TESTCO3)
- Or delete the existing tenant from database

### Problem: Application not running

**Solution:**
- Check if process is still running
- Restart with: `mvn spring-boot:run`

---

## Quick Reference

### SuperAdmin Credentials
- Username: `superadmin@platform.com`
- Password: `Admin123!`

### Test Master Admin (after provisioning)
- Username: `jane@testco.com`
- Password: (check console logs)

### API Base URL
- Local: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`

### Common Headers
```
Content-Type: application/json
Authorization: Bearer <token>
```

---

## Next Steps

After successful testing:
1. Test employee onboarding
2. Test department/role management
3. Test permission system
4. Test reporting manager assignment

---

**Happy Testing! 🚀**
