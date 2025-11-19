# Add Employee API - Complete Guide

## Overview
This API allows Master Admin to add new employees to their company/tenant.

---

## API Details

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/tenants/{tenantId}/employees`  
**Authentication:** Required (Master Admin or SuperAdmin)

---

## Prerequisites

Before adding an employee, you need:
1. ✅ Master Admin logged in (with valid token)
2. ✅ Tenant ID (from login response)
3. ✅ Department created (departmentId)
4. ✅ Role created (roleId)
5. ✅ Designation created (designationId)

---

## Request

### Headers
```
Authorization: Bearer <MASTER_ADMIN_TOKEN>
Content-Type: application/json
```

### URL Parameters
- `{tenantId}` - Your tenant ID (e.g., 1)

### Request Body

```json
{
  "firstName": "Michael",
  "lastName": "Brown",
  "email": "michael.brown@techsolutions.com",
  "phoneNumber": "+1-555-0456",
  "joiningDate": "2025-11-20",
  "departmentId": 1,
  "designationId": 1,
  "roleId": 1,
  "officeCode": "HQ",
  "employmentType": "FULL_TIME",
  "reportingManagerId": 1,
  "employeeIdCompany": null
}
```

### Field Descriptions

| Field | Type | Required | Description | Example |
|-------|------|----------|-------------|---------|
| firstName | string | ✅ Yes | Employee first name | "Michael" |
| lastName | string | ❌ No | Employee last name | "Brown" |
| email | string | ✅ Yes | Employee email (becomes username) | "michael.brown@techsolutions.com" |
| phoneNumber | string | ✅ Yes | Phone number (international format) | "+1-555-0456" |
| joiningDate | date | ✅ Yes | Date of joining (YYYY-MM-DD) | "2025-11-20" |
| departmentId | integer | ✅ Yes | Department ID | 1 |
| designationId | integer | ✅ Yes | Designation ID | 1 |
| roleId | integer | ✅ Yes | Role ID | 1 |
| officeCode | string | ❌ No | Office code (if multi-office enabled) | "HQ" |
| employmentType | enum | ✅ Yes | FULL_TIME, PART_TIME, CONTRACT, INTERN, CONSULTANT | "FULL_TIME" |
| reportingManagerId | integer | ❌ No | Manager's employee ID | 1 |
| employeeIdCompany | string | ❌ No | Custom employee ID (if enabled) | "EMP-001" |

---

## Response

### Success Response (201 Created)

```json
{
  "id": 2,
  "tenantId": 1,
  "employeeIdGenerated": "EMP-TECHSOL-00001",
  "employeeIdCompany": null,
  "firstName": "Michael",
  "lastName": "Brown",
  "email": "michael.brown@techsolutions.com",
  "phoneNumber": "+1-555-0456",
  "joiningDate": "2025-11-20",
  "department": {
    "id": 1,
    "name": "Administration",
    "code": "ADMIN"
  },
  "designation": {
    "id": 1,
    "name": "Master Administrator"
  },
  "role": {
    "id": 1,
    "name": "Master Admin",
    "hierarchyLevel": 10
  },
  "office": {
    "officeId": 1,
    "officeCode": "HQ",
    "officeName": "Head Office"
  },
  "reportingManager": {
    "id": 1,
    "firstName": "Sarah",
    "lastName": "Johnson"
  },
  "employmentType": "FULL_TIME",
  "userType": "EMPLOYEE",
  "isMasterAdmin": false,
  "status": "ACTIVE",
  "createdAt": "2025-11-20T10:00:00",
  "updatedAt": "2025-11-20T10:00:00"
}
```

### ⚠️ IMPORTANT: Check Console Logs for Password!

After creating an employee, check your application console for:

```
2025-11-20 10:00:00 - Temporary password for employee: Kx9mP2nQ7wR!
```

**This is the password the employee will use to login!**

---

## Complete Example

### Step 1: Master Admin Logs In

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "sarah.johnson@techsolutions.com",
    "password": "MySecurePassword123!"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userType": "MASTER_ADMIN",
  "tenantId": 1,
  "employeeId": 1
}
```

**Copy the token!**

---

### Step 2: Master Admin Adds Employee

```bash
curl -X POST http://localhost:8080/api/v1/tenants/1/employees \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Michael",
    "lastName": "Brown",
    "email": "michael.brown@techsolutions.com",
    "phoneNumber": "+1-555-0456",
    "joiningDate": "2025-11-20",
    "departmentId": 1,
    "designationId": 1,
    "roleId": 1,
    "officeCode": "HQ",
    "employmentType": "FULL_TIME",
    "reportingManagerId": 1
  }'
```

---

### Step 3: Check Console for Password

Look in your application console:
```
Temporary password for employee: Kx9mP2nQ7wR!
```

---

### Step 4: Give Credentials to Employee

Master Admin sends to Michael:
```
Hi Michael,

Your account has been created!

Username: michael.brown@techsolutions.com
Password: Kx9mP2nQ7wR!

Please login at: http://localhost:8080
Change your password after first login.
```

---

### Step 5: Employee Logs In

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "michael.brown@techsolutions.com",
    "password": "Kx9mP2nQ7wR!"
  }'
```

---

## Postman Example

### Request Setup

**Method:** POST  
**URL:** `http://localhost:8080/api/v1/tenants/1/employees`

**Headers Tab:**
```
Authorization: Bearer <YOUR_MASTER_ADMIN_TOKEN>
Content-Type: application/json
```

**Body Tab (raw, JSON):**
```json
{
  "firstName": "Michael",
  "lastName": "Brown",
  "email": "michael.brown@techsolutions.com",
  "phoneNumber": "+1-555-0456",
  "joiningDate": "2025-11-20",
  "departmentId": 1,
  "designationId": 1,
  "roleId": 1,
  "officeCode": "HQ",
  "employmentType": "FULL_TIME",
  "reportingManagerId": 1
}
```

---

## Error Responses

### 400 Bad Request - Validation Error
```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Invalid request data",
  "errors": [
    {
      "field": "email",
      "message": "Email is required"
    }
  ]
}
```

### 400 Bad Request - Duplicate Email
```json
{
  "errorCode": "DUPLICATE_EMAIL",
  "message": "Employee with email michael.brown@techsolutions.com already exists"
}
```

### 401 Unauthorized
```json
{
  "errorCode": "UNAUTHORIZED",
  "message": "Authentication token is missing or invalid"
}
```

### 403 Forbidden - Wrong Tenant
```json
{
  "errorCode": "TENANT_ACCESS_DENIED",
  "message": "Access denied: User cannot access resources of tenant 2"
}
```

### 404 Not Found - Invalid Department/Role/Designation
```json
{
  "errorCode": "RESOURCE_NOT_FOUND",
  "message": "Department not found with ID: 99"
}
```

---

## Employment Types

Valid values for `employmentType`:
- `FULL_TIME` - Full-time employee
- `PART_TIME` - Part-time employee
- `CONTRACT` - Contract worker
- `INTERN` - Intern
- `CONSULTANT` - Consultant

---

## Notes

1. **Email must be unique** within the tenant
2. **Phone number must be unique** within the tenant
3. **Department, Role, Designation must exist** before adding employee
4. **Reporting Manager** must be an existing employee in the same tenant
5. **Office Code** is optional (defaults to HQ if multi-office enabled)
6. **Employee ID** is auto-generated (format: EMP-{TENANTCODE}-{SEQUENCE})
7. **User account** is automatically created with temporary password
8. **Temporary password** is printed in console logs

---

## What Happens Behind the Scenes

When you add an employee:

1. ✅ System validates all fields
2. ✅ System checks for duplicate email/phone
3. ✅ System generates employee ID (e.g., EMP-TECHSOL-00001)
4. ✅ System creates Employee record
5. ✅ System generates temporary password
6. ✅ System creates User account
7. ✅ System hashes the password
8. ✅ System prints password in console logs
9. ✅ System creates audit log entry
10. ✅ System returns employee details

---

## Quick Reference

### Minimum Required Fields
```json
{
  "firstName": "Michael",
  "email": "michael@company.com",
  "phoneNumber": "+1234567890",
  "joiningDate": "2025-11-20",
  "departmentId": 1,
  "designationId": 1,
  "roleId": 1,
  "employmentType": "FULL_TIME"
}
```

### Full Example with All Fields
```json
{
  "firstName": "Michael",
  "lastName": "Brown",
  "email": "michael.brown@techsolutions.com",
  "phoneNumber": "+1-555-0456",
  "joiningDate": "2025-11-20",
  "departmentId": 1,
  "designationId": 1,
  "roleId": 1,
  "officeCode": "HQ",
  "employmentType": "FULL_TIME",
  "reportingManagerId": 1,
  "employeeIdCompany": "EMP-001"
}
```

---

## Troubleshooting

### Problem: 403 Forbidden
**Solution:** Make sure you're using the correct tenant ID in the URL that matches your token

### Problem: 404 Department/Role/Designation not found
**Solution:** Create the department, role, and designation first before adding employees

### Problem: Can't find temporary password
**Solution:** Check the application console output where you ran `mvn spring-boot:run`

### Problem: Duplicate email error
**Solution:** Each email can only be used once per tenant. Use a different email.

---

**🎉 You're ready to add employees to your system!**
