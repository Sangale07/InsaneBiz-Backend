# Authentication API - Quick Reference

## Base URL
```
http://localhost:8080/api/v1
```

## Available Endpoints

### 1. Sign Up (Tenant Enquiry)
```
POST /auth/signup
```
**No authentication required**

### 2. Login
```
POST /auth/login
```
**No authentication required**

### 3. Change Password
```
POST /auth/change-password
```
**Requires JWT token**

---

## Quick Examples

### Sign Up
```json
POST /api/v1/auth/signup
{
  "companyName": "Tech Solutions Inc",
  "contactPerson": "John Doe",
  "email": "john@techsolutions.com",
  "phone": "+1-555-0123",
  "industry": "Technology",
  "country": "United States",
  "message": "We need HRMS for 50 employees"
}
```

### Login
```json
POST /api/v1/auth/login
{
  "username": "john@techsolutions.com",
  "password": "MyPassword123!"
}

Response:
{
  "token": "eyJhbGci...",
  "userType": "MASTER_ADMIN",
  "tenantId": 1,
  "employeeId": 1,
  "expiresIn": 86400
}
```

### Change Password
```json
POST /api/v1/auth/change-password
Authorization: Bearer <token>

{
  "oldPassword": "MyPassword123!",
  "newPassword": "NewPassword456!"
}
```

---

## Token Usage

Include in all authenticated requests:
```
Authorization: Bearer <your-jwt-token>
```

Token expires after **24 hours**.

---

## Documentation Files

1. **README_FRONTEND_TEAM.md** - Complete integration guide with examples
2. **COMPLETE_SIGNUP_APPROVAL_FLOW.md** - Full flow from signup to login
3. **docs/AUTHENTICATION_API.md** - Detailed API documentation

---

## Status

✅ **Sign Up API** - Working  
✅ **Login API** - Working  
✅ **Change Password API** - Working  

---

## Next Steps for Frontend Team

1. Read `README_FRONTEND_TEAM.md` for complete integration guide
2. Implement signup form
3. Implement login form
4. Store JWT token after login
5. Add Authorization header to authenticated requests
6. Handle token expiration (401 responses)

---

**Ready for frontend integration!** 🚀
