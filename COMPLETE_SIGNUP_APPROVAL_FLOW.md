# Complete Sign Up & Approval Flow - Step by Step

## Overview
This guide shows the complete flow from user signup to SuperAdmin approval and first login.

---

## 🎯 The Complete Flow

```
Step 1: User Signs Up (Public - No Auth)
   ↓
Step 2: SuperAdmin Logs In
   ↓
Step 3: SuperAdmin Views Enquiries
   ↓
Step 4: SuperAdmin Provisions Tenant (Creates Credentials)
   ↓
Step 5: Master Admin Logs In (First Time)
   ↓
Step 6: Master Admin Changes Password
   ↓
Step 7: Master Admin Logs In (With New Password)
```

---

## Step 1: User Signs Up (Tenant Enquiry)

**Who:** Any prospective client (public, no authentication)

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/signup`

**Headers:**
```
Content-Type: application/json
```

**Body:**
```json
{
  "companyName": "Tech Solutions Inc",
  "contactPerson": "Sarah Johnson",
  "email": "sarah.johnson@techsolutions.com",
  "phone": "+1-555-0123",
  "industry": "Technology",
  "country": "United States",
  "state": "California",
  "city": "San Francisco",
  "message": "We need HRMS and CRM modules for 75 employees",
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

**What Happened:**
- ✅ Enquiry saved in database
- ✅ Status set to "New"
- ✅ Waiting for SuperAdmin review
- ❌ NO user account created yet
- ❌ NO credentials generated yet

---

## Step 2: SuperAdmin Logs In

**Who:** SuperAdmin (platform administrator)

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/login`

**Headers:**
```
Content-Type: application/json
```

**Body:**
```json
{
  "username": "admin@test.com",
  "password": "Admin123!"
}
```

**Expected Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxIiwiaWF0IjoxNzAwMzEyMDAwLCJleHAiOjE3MDAzOTg0MDB9...",
  "userType": "SUPER_ADMIN",
  "tenantId": null,
  "employeeId": null,
  "expiresIn": 86400
}
```

**⚠️ IMPORTANT:** Copy the token! You'll need it for all subsequent requests.

**Save it as:** `SUPER_ADMIN_TOKEN`

---

## Step 3: SuperAdmin Views Enquiries

**Who:** SuperAdmin

**Method:** GET  
**URL:** `http://localhost:8080/api/v1/enquiries`

**Headers:**
```
Authorization: Bearer <SUPER_ADMIN_TOKEN>
```

**Expected Response (200 OK):**
```json
[
  {
    "id": 1,
    "companyName": "Tech Solutions Inc",
    "contactPerson": "Sarah Johnson",
    "email": "sarah.johnson@techsolutions.com",
    "phone": "+1-555-0123",
    "industry": "Technology",
    "country": "United States",
    "state": "California",
    "city": "San Francisco",
    "message": "We need HRMS and CRM modules for 75 employees",
    "source": "Website",
    "status": "New",
    "createdAt": "2025-11-19T08:30:00",
    "updatedAt": "2025-11-19T08:30:00"
  }
]
```

**What You See:**
- All pending enquiries
- Contact information
- Requirements/message
- Current status

---

## Step 4: SuperAdmin Provisions Tenant (CREATES CREDENTIALS)

**Who:** SuperAdmin

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/tenants/provision`

**Headers:**
```
Authorization: Bearer <SUPER_ADMIN_TOKEN>
Content-Type: application/json
```

**Body:**
```json
{
  "tenantCode": "TECHSOL",
  "name": "Tech Solutions Inc",
  "industry": "Technology",
  "subscriptionExpiry": "2026-11-19",
  "maxHeadcount": 100,
  "moduleDefaults": ["HRMS", "CRM"],
  "autoAuthorizerForManager": true,
  "multiOfficeEnabled": true,
  "employeeIdCompanyEnabled": false,
  "masterAdminFirstName": "Sarah",
  "masterAdminLastName": "Johnson",
  "masterAdminEmail": "sarah.johnson@techsolutions.com",
  "masterAdminPhone": "+1-555-0123"
}
```

**Field Descriptions:**

| Field | Required | Description |
|-------|----------|-------------|
| tenantCode | Yes | Unique code for tenant (e.g., TECHSOL) |
| name | Yes | Company name |
| industry | No | Industry type |
| subscriptionExpiry | Yes | Subscription end date (YYYY-MM-DD) |
| maxHeadcount | Yes | Maximum employees allowed |
| moduleDefaults | No | Default modules: HRMS, CRM, LEADS, PROJECTS, ASSETS, EXPENSES |
| autoAuthorizerForManager | No | Auto-assign approval authority to managers |
| multiOfficeEnabled | No | Enable multiple offices/branches |
| employeeIdCompanyEnabled | No | Allow custom employee IDs |
| masterAdminFirstName | Yes | Master admin first name |
| masterAdminLastName | Yes | Master admin last name |
| masterAdminEmail | Yes | Master admin email (becomes username) |
| masterAdminPhone | Yes | Master admin phone |

**Expected Response (201 Created):**
```json
{
  "id": 1,
  "tenantCode": "TECHSOL",
  "name": "Tech Solutions Inc",
  "industry": "Technology",
  "subscriptionStart": "2025-11-19",
  "subscriptionExpiry": "2026-11-19",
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
  "createdAt": "2025-11-19T09:00:00",
  "updatedAt": "2025-11-19T09:00:00"
}
```

### ⚠️ CRITICAL: Check Application Console Logs!

**Immediately after this request, check your application console for:**

```
2025-11-19 09:00:00 - Temporary password for master admin: Kx9mP2nQ7wR!
```

**Copy this password!** You'll need it in Step 5.

**What Happened Behind the Scenes:**
1. ✅ Tenant account created
2. ✅ Tenant sequence initialized
3. ✅ Head office created (if multi-office enabled)
4. ✅ Default department created ("Administration")
5. ✅ Default role created/retrieved ("Master Admin")
6. ✅ Default designation created ("Master Administrator")
7. ✅ Master Admin employee created
   - Employee ID: `EMP-TECHSOL-00000`
   - User Type: `MASTER_ADMIN`
8. ✅ User account created
   - Username: `sarah.johnson@techsolutions.com`
   - Password: **Auto-generated** (see console logs)
9. ✅ Audit log entry created

---

## Step 5: Master Admin Logs In (First Time)

**Who:** Master Admin (newly created user)

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/login`

**Headers:**
```
Content-Type: application/json
```

**Body:**
```json
{
  "username": "sarah.johnson@techsolutions.com",
  "password": "Kx9mP2nQ7wR!"
}
```
*(Use the password from console logs in Step 4)*

**Expected Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIyIiwidGVuYW50SWQiOjEsImVtcGxveWVlSWQiOjEsInVzZXJUeXBlIjoiTUFTVEVSX0FETUlOIiwiaWF0IjoxNzAwMzEyMDAwLCJleHAiOjE3MDAzOTg0MDB9...",
  "userType": "MASTER_ADMIN",
  "tenantId": 1,
  "employeeId": 1,
  "expiresIn": 86400
}
```

**⚠️ IMPORTANT:** Copy this token! Save it as `MASTER_ADMIN_TOKEN`

**What Happened:**
- ✅ Master Admin successfully logged in
- ✅ Received JWT token
- ✅ Token contains tenant and employee information
- ⚠️ Must change password immediately

---

## Step 6: Master Admin Changes Password

**Who:** Master Admin

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/change-password`

**Headers:**
```
Authorization: Bearer <MASTER_ADMIN_TOKEN>
Content-Type: application/json
```

**Body:**
```json
{
  "oldPassword": "Kx9mP2nQ7wR!",
  "newPassword": "MySecurePassword123!"
}
```

**Password Requirements:**
- Minimum 8 characters
- Must be different from old password
- Recommended: Mix of uppercase, lowercase, numbers, special characters

**Expected Response (200 OK):**
```
(Empty body - success)
```

**What Happened:**
- ✅ Password changed successfully
- ✅ Old temporary password no longer works
- ✅ New password is now active

---

## Step 7: Master Admin Logs In (With New Password)

**Who:** Master Admin

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/login`

**Headers:**
```
Content-Type: application/json
```

**Body:**
```json
{
  "username": "sarah.johnson@techsolutions.com",
  "password": "MySecurePassword123!"
}
```

**Expected Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIyIiwidGVuYW50SWQiOjEsImVtcGxveWVlSWQiOjEsInVzZXJUeXBlIjoiTUFTVEVSX0FETUlOIiwiaWF0IjoxNzAwMzEyMDAwLCJleHAiOjE3MDAzOTg0MDB9...",
  "userType": "MASTER_ADMIN",
  "tenantId": 1,
  "employeeId": 1,
  "expiresIn": 86400
}
```

**🎉 SUCCESS!** Master Admin can now:
- Access their tenant dashboard
- Manage employees
- Configure departments and roles
- Set up permissions
- Use all HRMS/CRM features

---

## 📋 Complete Postman Collection

### Request 1: Sign Up
```
POST http://localhost:8080/api/v1/auth/signup
Content-Type: application/json

{
  "companyName": "Tech Solutions Inc",
  "contactPerson": "Sarah Johnson",
  "email": "sarah.johnson@techsolutions.com",
  "phone": "+1-555-0123",
  "industry": "Technology",
  "country": "United States",
  "state": "California",
  "city": "San Francisco",
  "message": "We need HRMS and CRM modules for 75 employees",
  "source": "Website"
}
```

### Request 2: SuperAdmin Login
```
POST http://localhost:8080/api/v1/auth/login
Content-Type: application/json

{
  "username": "admin@test.com",
  "password": "Admin123!"
}
```

### Request 3: View Enquiries
```
GET http://localhost:8080/api/v1/enquiries
Authorization: Bearer {{superAdminToken}}
```

### Request 4: Provision Tenant
```
POST http://localhost:8080/api/v1/tenants/provision
Authorization: Bearer {{superAdminToken}}
Content-Type: application/json

{
  "tenantCode": "TECHSOL",
  "name": "Tech Solutions Inc",
  "industry": "Technology",
  "subscriptionExpiry": "2026-11-19",
  "maxHeadcount": 100,
  "moduleDefaults": ["HRMS", "CRM"],
  "autoAuthorizerForManager": true,
  "multiOfficeEnabled": true,
  "employeeIdCompanyEnabled": false,
  "masterAdminFirstName": "Sarah",
  "masterAdminLastName": "Johnson",
  "masterAdminEmail": "sarah.johnson@techsolutions.com",
  "masterAdminPhone": "+1-555-0123"
}
```

### Request 5: Master Admin Login (First Time)
```
POST http://localhost:8080/api/v1/auth/login
Content-Type: application/json

{
  "username": "sarah.johnson@techsolutions.com",
  "password": "PASTE_TEMP_PASSWORD_FROM_CONSOLE"
}
```

### Request 6: Change Password
```
POST http://localhost:8080/api/v1/auth/change-password
Authorization: Bearer {{masterAdminToken}}
Content-Type: application/json

{
  "oldPassword": "PASTE_TEMP_PASSWORD_FROM_CONSOLE",
  "newPassword": "MySecurePassword123!"
}
```

### Request 7: Master Admin Login (New Password)
```
POST http://localhost:8080/api/v1/auth/login
Content-Type: application/json

{
  "username": "sarah.johnson@techsolutions.com",
  "password": "MySecurePassword123!"
}
```

---

## 🎯 Quick Reference

### SuperAdmin Credentials
- **Username:** `admin@test.com`
- **Password:** `Admin123!`

### Master Admin Credentials (After Provisioning)
- **Username:** Email from provisioning request
- **Password:** Check console logs → Change to secure password

### API Endpoints Summary

| Endpoint | Method | Auth | Purpose |
|----------|--------|------|---------|
| `/api/v1/auth/signup` | POST | None | Submit enquiry |
| `/api/v1/auth/login` | POST | None | Login |
| `/api/v1/enquiries` | GET | SuperAdmin | List enquiries |
| `/api/v1/tenants/provision` | POST | SuperAdmin | Provision tenant + create credentials |
| `/api/v1/auth/change-password` | POST | Required | Change password |

### Token Information
- **Type:** JWT (JSON Web Token)
- **Expiration:** 24 hours
- **Format:** `Bearer <token>`
- **Contains:** userId, tenantId, userType, iat, exp

---

## 🐛 Troubleshooting

### Problem: Can't find temporary password
**Solution:** Check application console output where you ran `mvn spring-boot:run`

### Problem: "Tenant code already exists"
**Solution:** Use a different tenant code (e.g., TECHSOL2, TECHSOL3)

### Problem: "Invalid credentials" on master admin login
**Solution:** Make sure you're using the exact password from console logs (case-sensitive)

### Problem: 401 Unauthorized
**Solution:** 
- Check token format: `Bearer <token>` (note the space)
- Token may have expired (24 hours)
- Re-login to get a new token

### Problem: Can't change password
**Solution:** Verify old password is correct and new password is different

---

## ✅ Testing Checklist

- [ ] Step 1: Tenant enquiry submitted successfully
- [ ] Step 2: SuperAdmin logged in, token received
- [ ] Step 3: Enquiries list retrieved
- [ ] Step 4: Tenant provisioned, temporary password copied from console
- [ ] Step 5: Master Admin logged in with temp password
- [ ] Step 6: Password changed successfully
- [ ] Step 7: Master Admin logged in with new password

---

## 🚀 What's Next?

After completing this flow, the Master Admin can:

1. **Add Employees** - Onboard team members
2. **Create Departments** - Set up organizational structure
3. **Define Roles** - Create job roles with permissions
4. **Assign Designations** - Combine departments and roles
5. **Set Permissions** - Configure module access
6. **Manage Offices** - Add branches (if multi-office enabled)
7. **Configure Approvers** - Set up approval workflows

---

## 👤 Regular Employee Login (After Being Added by Master Admin)

Once the Master Admin adds employees to the system, those employees can login using the same authentication endpoints.

### **Scenario:**
Master Admin has added an employee named "Michael Brown" with email `michael.brown@techsolutions.com`

### **Step 1: Employee Receives Credentials**

When Master Admin creates an employee, the system generates:
- **Username:** Employee's email (e.g., `michael.brown@techsolutions.com`)
- **Temporary Password:** Auto-generated (sent via email or provided by admin)

### **Step 2: Employee First Login**

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/login`

**Headers:**
```
Content-Type: application/json
```

**Body:**
```json
{
  "username": "michael.brown@techsolutions.com",
  "password": "TempPass789!"
}
```

**Expected Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMiIsInRlbmFudElkIjoxLCJlbXBsb3llZUlkIjoyLCJ1c2VyVHlwZSI6IkVNUExPWUVFIiwiaWF0IjoxNzAwMzEyMDAwLCJleHAiOjE3MDAzOTg0MDB9...",
  "userType": "EMPLOYEE",
  "tenantId": 1,
  "employeeId": 2,
  "expiresIn": 86400
}
```

**Notice the difference:**
- `userType`: **"EMPLOYEE"** (not MASTER_ADMIN)
- `employeeId`: 2 (different from Master Admin)

### **Step 3: Employee Changes Password**

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/change-password`

**Headers:**
```
Authorization: Bearer <EMPLOYEE_TOKEN>
Content-Type: application/json
```

**Body:**
```json
{
  "oldPassword": "TempPass789!",
  "newPassword": "MyEmployeePassword123!"
}
```

**Expected Response (200 OK):**
```
(Empty body - success)
```

### **Step 4: Employee Logs In with New Password**

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/auth/login`

**Headers:**
```
Content-Type: application/json
```

**Body:**
```json
{
  "username": "michael.brown@techsolutions.com",
  "password": "MyEmployeePassword123!"
}
```

**Expected Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userType": "EMPLOYEE",
  "tenantId": 1,
  "employeeId": 2,
  "expiresIn": 86400
}
```

### **What Can Regular Employee Do?**

After login, the employee can:
- ✅ View their own profile
- ✅ Access modules they have permission for (based on their designation)
- ✅ Submit requests (leave, expenses, travel, etc.)
- ✅ View their assigned tasks
- ✅ Update their personal information
- ❌ Cannot add/edit other employees
- ❌ Cannot change tenant settings
- ❌ Cannot manage departments or roles

---

## 📊 User Type Comparison

| Feature | SuperAdmin | Master Admin | Regular Employee |
|---------|------------|--------------|------------------|
| **Login Endpoint** | ✅ Same | ✅ Same | ✅ Same |
| **Change Password** | ✅ Same | ✅ Same | ✅ Same |
| **View All Tenants** | ✅ Yes | ❌ No | ❌ No |
| **Provision Tenants** | ✅ Yes | ❌ No | ❌ No |
| **Manage Employees** | ❌ No | ✅ Yes (own tenant) | ❌ No |
| **Configure Tenant** | ❌ No | ✅ Yes (own tenant) | ❌ No |
| **Submit Requests** | ❌ No | ✅ Yes | ✅ Yes |
| **View Own Profile** | ✅ Yes | ✅ Yes | ✅ Yes |
| **Access Modules** | ✅ All | ✅ All (own tenant) | ✅ Based on permissions |

---

## 🔐 Authentication Summary

### **All Users Use Same Endpoints:**

**Login:**
```
POST /api/v1/auth/login
Body: { "username": "email@example.com", "password": "password" }
```

**Change Password:**
```
POST /api/v1/auth/change-password
Authorization: Bearer <token>
Body: { "oldPassword": "old", "newPassword": "new" }
```

### **What's Different:**

The **JWT token** contains the user's role:
```json
{
  "userId": 12,
  "tenantId": 1,
  "employeeId": 2,
  "userType": "EMPLOYEE"  // or "SUPER_ADMIN" or "MASTER_ADMIN"
}
```

The system uses `userType` to:
- ✅ Allow or deny access to specific endpoints
- ✅ Filter data based on tenant
- ✅ Apply permission rules

---

**🎉 Congratulations! You now understand the complete authentication flow for all user types!**
