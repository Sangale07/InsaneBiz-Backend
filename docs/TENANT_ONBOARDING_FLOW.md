# Tenant Onboarding Flow - Complete Guide

## Overview
This document explains the complete flow from tenant enquiry (signup) to credential generation and first login.

---

## The Complete Flow

```
Step 1: Prospective Client Submits Enquiry (Public)
   ↓
Step 2: SuperAdmin Reviews Enquiries
   ↓
Step 3: SuperAdmin Provisions Tenant (Creates Credentials)
   ↓
Step 4: Master Admin Receives Credentials & Logs In
   ↓
Step 5: Master Admin Changes Password (First Login)
```

---

## Step 1: Tenant Enquiry (Sign Up)

**Who:** Prospective client (public, no authentication required)

**Endpoint:** `POST /api/v1/auth/signup`

**Purpose:** Submit interest in using the platform

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/signup ^
  -H "Content-Type: application/json" ^
  -d "{\"companyName\": \"Acme Corporation\", \"contactPerson\": \"John Doe\", \"email\": \"john.doe@acme.com\", \"phone\": \"+1234567890\", \"industry\": \"Technology\", \"country\": \"United States\", \"state\": \"California\", \"city\": \"San Francisco\", \"message\": \"Interested in HRMS module for 50 employees\", \"source\": \"Website\"}"
```

**Response:**
```json
{
  "enquiryId": 1,
  "message": "Thank you for your interest! Our team will contact you shortly.",
  "status": "New"
}
```

**What Happens:**
- Enquiry is saved in `tenant_enquiries` table with status "New"
- Sales/admin team is notified (future: email notification)
- No user account or credentials are created yet

---

## Step 2: SuperAdmin Reviews Enquiries

**Who:** SuperAdmin (platform administrator)

**Endpoint:** `GET /api/v1/enquiries?status=New`

**Purpose:** View all pending enquiries

**cURL Example:**
```bash
curl -X GET "http://localhost:8080/api/v1/enquiries?status=New" ^
  -H "Authorization: Bearer <SUPER_ADMIN_TOKEN>"
```

**Response:**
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
    "message": "Interested in HRMS module for 50 employees",
    "source": "Website",
    "status": "New",
    "createdAt": "2025-11-18T10:30:00",
    "updatedAt": "2025-11-18T10:30:00"
  }
]
```

**Optional: Update Enquiry Status**

SuperAdmin can update status during review process:

```bash
curl -X PATCH http://localhost:8080/api/v1/enquiries/1/status ^
  -H "Authorization: Bearer <SUPER_ADMIN_TOKEN>" ^
  -H "Content-Type: application/json" ^
  -d "{\"status\": \"Contacted\"}"
```

**Possible Status Values:**
- `New` - Just submitted
- `Contacted` - Sales team reached out
- `Demo Scheduled` - Demo arranged
- `Converted` - Approved and provisioned
- `Closed` - Rejected or not interested

---

## Step 3: SuperAdmin Provisions Tenant (CREATES CREDENTIALS)

**Who:** SuperAdmin

**Endpoint:** `POST /api/v1/tenants/provision`

**Purpose:** Create tenant account with Master Admin user and generate credentials

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/v1/tenants/provision ^
  -H "Authorization: Bearer <SUPER_ADMIN_TOKEN>" ^
  -H "Content-Type: application/json" ^
  -d "{\"tenantCode\": \"ACME\", \"name\": \"Acme Corporation\", \"industry\": \"Technology\", \"subscriptionExpiry\": \"2026-11-18\", \"maxHeadcount\": 100, \"moduleDefaults\": [\"HRMS\", \"CRM\"], \"autoAuthorizerForManager\": true, \"multiOfficeEnabled\": true, \"employeeIdCompanyEnabled\": false, \"masterAdminFirstName\": \"John\", \"masterAdminLastName\": \"Doe\", \"masterAdminEmail\": \"john.doe@acme.com\", \"masterAdminPhone\": \"+1234567890\"}"
```

**Request Body Fields:**

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| tenantCode | string | Yes | Unique tenant code (e.g., "ACME") |
| name | string | Yes | Company name |
| industry | string | No | Industry type |
| subscriptionExpiry | date | Yes | Subscription end date (YYYY-MM-DD) |
| maxHeadcount | integer | Yes | Maximum number of employees |
| moduleDefaults | array | No | Default modules: HRMS, CRM, LEADS, PROJECTS, ASSETS, EXPENSES |
| autoAuthorizerForManager | boolean | No | Auto-assign approval authority to managers (default: true) |
| multiOfficeEnabled | boolean | No | Enable multi-office support (default: true) |
| employeeIdCompanyEnabled | boolean | No | Allow custom employee IDs (default: false) |
| masterAdminFirstName | string | Yes | Master admin first name |
| masterAdminLastName | string | Yes | Master admin last name |
| masterAdminEmail | string | Yes | Master admin email (will be username) |
| masterAdminPhone | string | Yes | Master admin phone |

**Response:**
```json
{
  "id": 1,
  "tenantCode": "ACME",
  "name": "Acme Corporation",
  "industry": "Technology",
  "subscriptionStart": "2025-11-18",
  "subscriptionExpiry": "2026-11-18",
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

**What Happens Behind the Scenes:**

1. **Tenant Created** - New tenant record in `tenants` table
2. **Sequence Initialized** - Employee ID sequence starts at 0
3. **Head Office Created** - Default "HQ" office (if multi-office enabled)
4. **Default Department Created** - "Administration" department
5. **Default Role Created/Retrieved** - "Master Admin" role with all permissions
6. **Default Designation Created** - "Master Administrator" designation
7. **Master Admin Employee Created** - Employee record with:
   - Employee ID: `EMP-ACME-00000`
   - User Type: `MASTER_ADMIN`
   - Status: `ACTIVE`
8. **User Account Created** - Login credentials:
   - Username: `john.doe@acme.com` (master admin email)
   - Password: **Auto-generated temporary password**
   - Status: `ACTIVE`
9. **Audit Log Created** - Tenant provisioning logged

**IMPORTANT: Temporary Password**

The system automatically generates a secure temporary password. In the current implementation, this password is logged in the server console:

```
Temporary password for master admin: Abc123XyZ!
```

**Future Enhancement:** The password should be:
- Sent via email to the master admin
- Displayed in the API response (one-time only)
- Stored securely until first login

**For Testing:** Check the server logs to get the temporary password:

```bash
# Check the application output for the temporary password
# Look for: "Temporary password for master admin: ..."
```

---

## Step 4: Master Admin First Login

**Who:** Master Admin (newly created user)

**Endpoint:** `POST /api/v1/auth/login`

**Purpose:** Login with temporary credentials

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"john.doe@acme.com\", \"password\": \"Abc123XyZ!\"}"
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

**What to Do:**
- Store the JWT token
- Use it for all subsequent API calls
- Immediately change the password

---

## Step 5: Change Password (Mandatory First Step)

**Who:** Master Admin (after first login)

**Endpoint:** `POST /api/v1/auth/change-password`

**Purpose:** Change temporary password to secure password

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/change-password ^
  -H "Authorization: Bearer <JWT_TOKEN_FROM_LOGIN>" ^
  -H "Content-Type: application/json" ^
  -d "{\"oldPassword\": \"Abc123XyZ!\", \"newPassword\": \"MySecurePassword123!\"}"
```

**Response:**
```
200 OK (empty body)
```

**Password Requirements:**
- Minimum 8 characters
- Must be different from old password
- Should contain mix of uppercase, lowercase, numbers, and special characters

---

## Complete Testing Workflow

### Prerequisites
1. Application is running on http://localhost:8080
2. You have SuperAdmin credentials (or create one via database)

### Test Steps

**1. Submit Tenant Enquiry (Public)**
```bash
curl -X POST http://localhost:8080/api/v1/auth/signup ^
  -H "Content-Type: application/json" ^
  -d "{\"companyName\": \"Test Company\", \"contactPerson\": \"Jane Smith\", \"email\": \"jane@testco.com\", \"phone\": \"+1234567890\", \"industry\": \"Technology\", \"country\": \"USA\", \"state\": \"CA\", \"city\": \"SF\", \"message\": \"Testing\", \"source\": \"Website\"}"
```

**2. Login as SuperAdmin**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"superadmin@platform.com\", \"password\": \"admin123\"}"
```
Save the token from response.

**3. View Enquiries**
```bash
curl -X GET http://localhost:8080/api/v1/enquiries ^
  -H "Authorization: Bearer <SUPER_ADMIN_TOKEN>"
```

**4. Provision Tenant**
```bash
curl -X POST http://localhost:8080/api/v1/tenants/provision ^
  -H "Authorization: Bearer <SUPER_ADMIN_TOKEN>" ^
  -H "Content-Type: application/json" ^
  -d "{\"tenantCode\": \"TESTCO\", \"name\": \"Test Company\", \"industry\": \"Technology\", \"subscriptionExpiry\": \"2026-12-31\", \"maxHeadcount\": 50, \"moduleDefaults\": [\"HRMS\"], \"masterAdminFirstName\": \"Jane\", \"masterAdminLastName\": \"Smith\", \"masterAdminEmail\": \"jane@testco.com\", \"masterAdminPhone\": \"+1234567890\"}"
```

**5. Check Server Logs for Temporary Password**
Look in the application console output for:
```
Temporary password for master admin: [password here]
```

**6. Login as Master Admin**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"jane@testco.com\", \"password\": \"[temp_password]\"}"
```
Save the token.

**7. Change Password**
```bash
curl -X POST http://localhost:8080/api/v1/auth/change-password ^
  -H "Authorization: Bearer <MASTER_ADMIN_TOKEN>" ^
  -H "Content-Type: application/json" ^
  -d "{\"oldPassword\": \"[temp_password]\", \"newPassword\": \"NewSecure123!\"}"
```

**8. Login with New Password**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"jane@testco.com\", \"password\": \"NewSecure123!\"}"
```

---

## Database Tables Involved

### tenant_enquiries
- Stores initial signup requests
- Status tracking for sales workflow

### tenants
- Main tenant/company records
- Configuration and subscription details

### tenant_sequences
- Employee ID generation counter per tenant

### offices
- Office/branch locations
- Head office created automatically

### departments
- Organizational units
- Default "Administration" department created

### roles
- Global role definitions
- "Master Admin" role with full permissions

### designations
- Job titles (department + role combination)
- Default "Master Administrator" designation

### employees
- Employee records
- Master admin employee created with tenant

### users
- Authentication credentials
- Master admin user with temporary password

### audit_log
- All provisioning actions logged

---

## Security Notes

1. **Temporary Password:**
   - Auto-generated, secure random password
   - Should be changed immediately after first login
   - Currently logged to console (should be emailed in production)

2. **SuperAdmin Access:**
   - Only SuperAdmin can provision tenants
   - Only SuperAdmin can view enquiries
   - Requires authentication token

3. **Tenant Isolation:**
   - Each tenant's data is isolated by tenant_id
   - Master Admin can only access their own tenant
   - SuperAdmin can access all tenants

4. **Password Security:**
   - Passwords are hashed using BCrypt
   - Minimum 8 characters required
   - Old password validation on change

---

## Future Enhancements

1. **Email Notifications:**
   - Send temporary password via email
   - Send welcome email with login instructions
   - Notify on enquiry status changes

2. **Password Policy:**
   - Enforce complexity requirements
   - Password expiration
   - Password history

3. **Self-Service Provisioning:**
   - Automated approval workflow
   - Payment integration
   - Instant provisioning for approved plans

4. **Multi-Factor Authentication:**
   - SMS/Email OTP
   - Authenticator app support

---

## Troubleshooting

**Problem:** Can't find temporary password
- **Solution:** Check application console logs for "Temporary password for master admin"

**Problem:** Login fails with temporary password
- **Solution:** Ensure you're using the exact password from logs (case-sensitive)

**Problem:** "Tenant code already exists" error
- **Solution:** Use a unique tenant code for each tenant

**Problem:** "Access denied" when provisioning
- **Solution:** Ensure you're logged in as SuperAdmin

**Problem:** Can't change password
- **Solution:** Verify old password is correct and new password is different

---

## API Summary

| Endpoint | Method | Auth | Purpose |
|----------|--------|------|---------|
| `/api/v1/auth/signup` | POST | None | Submit enquiry |
| `/api/v1/auth/login` | POST | None | Login |
| `/api/v1/auth/change-password` | POST | Required | Change password |
| `/api/v1/enquiries` | GET | SuperAdmin | List enquiries |
| `/api/v1/enquiries/{id}/status` | PATCH | SuperAdmin | Update enquiry status |
| `/api/v1/tenants/provision` | POST | SuperAdmin | Provision tenant + credentials |
| `/api/v1/tenants` | GET | SuperAdmin | List all tenants |
| `/api/v1/tenants/{id}` | GET | Required | Get tenant details |
| `/api/v1/tenants/{id}/config` | PUT | MasterAdmin | Update tenant config |

---

**Last Updated:** November 18, 2025
