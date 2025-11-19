# Authentication API - Frontend Integration Guide

## 🚀 Quick Start

**Base URL:** `http://localhost:8080/api/v1`

**Authentication:** JWT Bearer Token (24-hour expiration)

---

## 📋 Available APIs

### 1. Sign Up (Tenant Enquiry)
### 2. Login
### 3. Change Password

---

## 1️⃣ Sign Up API

**Endpoint:** `POST /auth/signup`

**Authentication:** None (Public)

**Description:** Submit a tenant enquiry. After approval by SuperAdmin, the tenant account will be created.

### Request

```http
POST /api/v1/auth/signup
Content-Type: application/json
```

```json
{
  "companyName": "Tech Solutions Inc",
  "contactPerson": "John Doe",
  "email": "john.doe@techsolutions.com",
  "phone": "+1-555-0123",
  "industry": "Technology",
  "country": "United States",
  "state": "California",
  "city": "San Francisco",
  "message": "We need HRMS for 50 employees",
  "source": "Website"
}
```

### Request Fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| companyName | string | ✅ Yes | Company name (2-200 chars) |
| contactPerson | string | ✅ Yes | Contact person name (2-150 chars) |
| email | string | ✅ Yes | Valid email address |
| phone | string | ✅ Yes | Phone number (international format) |
| industry | string | ❌ No | Industry type |
| country | string | ❌ No | Country |
| state | string | ❌ No | State/Province |
| city | string | ❌ No | City |
| message | string | ❌ No | Additional message |
| source | string | ❌ No | Lead source (Website, Referral, etc.) |

### Success Response (201 Created)

```json
{
  "enquiryId": 1,
  "message": "Thank you for your interest! Our team will contact you shortly.",
  "status": "New"
}
```

### Error Responses

**400 Bad Request - Duplicate Email:**
```json
{
  "errorCode": "ENQUIRY_EXISTS",
  "message": "An enquiry already exists for this email. Our team will contact you soon.",
  "timestamp": "2025-11-19T10:30:00Z",
  "path": "/api/v1/auth/signup"
}
```

**400 Bad Request - Validation Error:**
```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Invalid request data",
  "errors": [
    {
      "field": "email",
      "message": "Email must be valid"
    }
  ],
  "timestamp": "2025-11-19T10:30:00Z",
  "path": "/api/v1/auth/signup"
}
```

---

## 2️⃣ Login API

**Endpoint:** `POST /auth/login`

**Authentication:** None (Public)

**Description:** Authenticate user and receive JWT token

### Request

```http
POST /api/v1/auth/login
Content-Type: application/json
```

```json
{
  "username": "john.doe@techsolutions.com",
  "password": "MySecurePassword123!"
}
```

### Request Fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| username | string | ✅ Yes | User's email address |
| password | string | ✅ Yes | User's password (min 8 chars) |

### Success Response (200 OK)

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMSIsInRlbmFudElkIjoxLCJlbXBsb3llZUlkIjoxLCJ1c2VyVHlwZSI6Ik1BU1RFUl9BRE1JTiIsImlhdCI6MTcwMDMxMjAwMCwiZXhwIjoxNzAwMzk4NDAwfQ...",
  "userType": "MASTER_ADMIN",
  "tenantId": 1,
  "employeeId": 1,
  "expiresIn": 86400
}
```

### Response Fields

| Field | Type | Description |
|-------|------|-------------|
| token | string | JWT token (use in Authorization header) |
| userType | string | SUPER_ADMIN, MASTER_ADMIN, or EMPLOYEE |
| tenantId | integer | Tenant ID (null for SUPER_ADMIN) |
| employeeId | integer | Employee ID |
| expiresIn | integer | Token expiration in seconds (86400 = 24 hours) |

### Error Responses

**401 Unauthorized - Invalid Credentials:**
```json
{
  "errorCode": "INVALID_CREDENTIALS",
  "message": "Invalid username or password",
  "timestamp": "2025-11-19T10:30:00Z",
  "path": "/api/v1/auth/login"
}
```

**401 Unauthorized - Inactive Account:**
```json
{
  "errorCode": "ACCOUNT_INACTIVE",
  "message": "User account is not active. Please contact administrator.",
  "timestamp": "2025-11-19T10:30:00Z",
  "path": "/api/v1/auth/login"
}
```

---

## 3️⃣ Change Password API

**Endpoint:** `POST /auth/change-password`

**Authentication:** Required (JWT Token)

**Description:** Change user password (requires old password verification)

### Request

```http
POST /api/v1/auth/change-password
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

```json
{
  "oldPassword": "OldPassword123!",
  "newPassword": "NewSecurePassword456!"
}
```

### Request Fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| oldPassword | string | ✅ Yes | Current password |
| newPassword | string | ✅ Yes | New password (min 8 chars, must be different) |

### Success Response (200 OK)

```
(Empty body - success)
```

### Error Responses

**401 Unauthorized - Invalid Old Password:**
```json
{
  "errorCode": "INVALID_CREDENTIALS",
  "message": "Old password is incorrect",
  "timestamp": "2025-11-19T10:30:00Z",
  "path": "/api/v1/auth/change-password"
}
```

**401 Unauthorized - Missing Token:**
```json
{
  "errorCode": "UNAUTHORIZED",
  "message": "Authentication token is missing or invalid",
  "timestamp": "2025-11-19T10:30:00Z",
  "path": "/api/v1/auth/change-password"
}
```

---

## 🔐 Authentication Flow

### For New Users (Sign Up Flow)

```
1. User fills signup form
   ↓
2. Frontend calls POST /auth/signup
   ↓
3. Backend creates enquiry
   ↓
4. User receives confirmation message
   ↓
5. SuperAdmin reviews and approves
   ↓
6. User receives credentials via email
   ↓
7. User logs in with credentials
```

### For Existing Users (Login Flow)

```
1. User enters email and password
   ↓
2. Frontend calls POST /auth/login
   ↓
3. Backend validates credentials
   ↓
4. Backend returns JWT token
   ↓
5. Frontend stores token (localStorage/sessionStorage)
   ↓
6. Frontend includes token in all subsequent requests
```

---

## 🔑 Using JWT Token

### Store Token

```javascript
// After successful login
const response = await fetch('/api/v1/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ username, password })
});

const data = await response.json();

// Store token
localStorage.setItem('authToken', data.token);
localStorage.setItem('userType', data.userType);
localStorage.setItem('tenantId', data.tenantId);
localStorage.setItem('employeeId', data.employeeId);
```

### Use Token in Requests

```javascript
const token = localStorage.getItem('authToken');

fetch('/api/v1/some-protected-endpoint', {
  method: 'GET',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
});
```

### Handle Token Expiration

```javascript
// Token expires after 24 hours
// Check for 401 responses and redirect to login

fetch('/api/v1/some-endpoint', {
  headers: { 'Authorization': `Bearer ${token}` }
})
.then(response => {
  if (response.status === 401) {
    // Token expired or invalid
    localStorage.clear();
    window.location.href = '/login';
  }
  return response.json();
});
```

---

## 📱 Frontend Implementation Examples

### React Example

```javascript
import React, { useState } from 'react';
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api/v1';

// Login Component
function LoginPage() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  const handleLogin = async (e) => {
    e.preventDefault();
    setError('');

    try {
      const response = await axios.post(`${API_BASE_URL}/auth/login`, {
        username,
        password
      });

      // Store token and user info
      localStorage.setItem('authToken', response.data.token);
      localStorage.setItem('userType', response.data.userType);
      localStorage.setItem('tenantId', response.data.tenantId);

      // Redirect to dashboard
      window.location.href = '/dashboard';
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed');
    }
  };

  return (
    <form onSubmit={handleLogin}>
      <input
        type="email"
        value={username}
        onChange={(e) => setUsername(e.target.value)}
        placeholder="Email"
        required
      />
      <input
        type="password"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        placeholder="Password"
        required
      />
      {error && <div className="error">{error}</div>}
      <button type="submit">Login</button>
    </form>
  );
}

// Signup Component
function SignupPage() {
  const [formData, setFormData] = useState({
    companyName: '',
    contactPerson: '',
    email: '',
    phone: '',
    industry: '',
    country: '',
    state: '',
    city: '',
    message: '',
    source: 'Website'
  });
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    try {
      const response = await axios.post(`${API_BASE_URL}/auth/signup`, formData);
      setSuccess(true);
      alert(response.data.message);
    } catch (err) {
      setError(err.response?.data?.message || 'Signup failed');
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <input
        type="text"
        value={formData.companyName}
        onChange={(e) => setFormData({...formData, companyName: e.target.value})}
        placeholder="Company Name"
        required
      />
      <input
        type="text"
        value={formData.contactPerson}
        onChange={(e) => setFormData({...formData, contactPerson: e.target.value})}
        placeholder="Contact Person"
        required
      />
      <input
        type="email"
        value={formData.email}
        onChange={(e) => setFormData({...formData, email: e.target.value})}
        placeholder="Email"
        required
      />
      <input
        type="tel"
        value={formData.phone}
        onChange={(e) => setFormData({...formData, phone: e.target.value})}
        placeholder="Phone"
        required
      />
      {error && <div className="error">{error}</div>}
      {success && <div className="success">Enquiry submitted successfully!</div>}
      <button type="submit">Submit Enquiry</button>
    </form>
  );
}

// Axios Interceptor for Token
axios.interceptors.request.use(
  config => {
    const token = localStorage.getItem('authToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  error => Promise.reject(error)
);

// Handle 401 responses globally
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      localStorage.clear();
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);
```

### Vue.js Example

```javascript
// auth.service.js
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api/v1';

export default {
  async login(username, password) {
    const response = await axios.post(`${API_BASE_URL}/auth/login`, {
      username,
      password
    });
    
    localStorage.setItem('authToken', response.data.token);
    localStorage.setItem('userType', response.data.userType);
    
    return response.data;
  },

  async signup(enquiryData) {
    const response = await axios.post(`${API_BASE_URL}/auth/signup`, enquiryData);
    return response.data;
  },

  async changePassword(oldPassword, newPassword) {
    const token = localStorage.getItem('authToken');
    const response = await axios.post(
      `${API_BASE_URL}/auth/change-password`,
      { oldPassword, newPassword },
      { headers: { Authorization: `Bearer ${token}` } }
    );
    return response.data;
  },

  logout() {
    localStorage.clear();
  },

  getToken() {
    return localStorage.getItem('authToken');
  },

  isAuthenticated() {
    return !!this.getToken();
  }
};
```

### Angular Example

```typescript
// auth.service.ts
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';

interface LoginResponse {
  token: string;
  userType: string;
  tenantId: number;
  employeeId: number;
  expiresIn: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:8080/api/v1';

  constructor(private http: HttpClient) {}

  login(username: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.apiUrl}/auth/login`, {
      username,
      password
    }).pipe(
      tap(response => {
        localStorage.setItem('authToken', response.token);
        localStorage.setItem('userType', response.userType);
        localStorage.setItem('tenantId', response.tenantId.toString());
      })
    );
  }

  signup(enquiryData: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/auth/signup`, enquiryData);
  }

  changePassword(oldPassword: string, newPassword: string): Observable<any> {
    const token = localStorage.getItem('authToken');
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });

    return this.http.post(
      `${this.apiUrl}/auth/change-password`,
      { oldPassword, newPassword },
      { headers }
    );
  }

  logout(): void {
    localStorage.clear();
  }

  getToken(): string | null {
    return localStorage.getItem('authToken');
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }
}
```

---

## 🧪 Testing with cURL

### Sign Up
```bash
curl -X POST http://localhost:8080/api/v1/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "companyName": "Test Company",
    "contactPerson": "John Doe",
    "email": "john@test.com",
    "phone": "+1234567890",
    "industry": "Technology",
    "country": "USA",
    "state": "CA",
    "city": "SF",
    "message": "Testing",
    "source": "Website"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john@test.com",
    "password": "Password123!"
  }'
```

### Change Password
```bash
curl -X POST http://localhost:8080/api/v1/auth/change-password \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{
    "oldPassword": "Password123!",
    "newPassword": "NewPassword456!"
  }'
```

---

## 🔒 Security Best Practices

### 1. Token Storage
- ✅ Use `localStorage` or `sessionStorage`
- ❌ Never store in cookies without httpOnly flag
- ❌ Never expose token in URL parameters

### 2. HTTPS
- ✅ Always use HTTPS in production
- ❌ Never send tokens over HTTP

### 3. Token Expiration
- Token expires after 24 hours
- Implement auto-logout or refresh mechanism
- Clear token on logout

### 4. Error Handling
- Don't expose sensitive error details to users
- Log errors for debugging
- Show user-friendly messages

---

## 📊 User Types

| User Type | Description | Access Level |
|-----------|-------------|--------------|
| SUPER_ADMIN | Platform administrator | All tenants, all features |
| MASTER_ADMIN | Company administrator | Own tenant, all features |
| EMPLOYEE | Regular employee | Own tenant, limited features |

---

## ❓ Common Issues

### Issue: 401 Unauthorized
**Solution:** Check if token is included in Authorization header with "Bearer " prefix

### Issue: Token expired
**Solution:** Token expires after 24 hours. User must login again.

### Issue: CORS errors
**Solution:** Backend is configured to allow origins: `http://localhost:3000`, `http://localhost:4200`

### Issue: Invalid credentials
**Solution:** Verify username (email) and password are correct

---

## 📞 Support

For backend issues or questions:
- Check application logs
- Verify database connection
- Ensure application is running on port 8080

---

## 🚀 Quick Integration Checklist

- [ ] Implement signup form
- [ ] Implement login form
- [ ] Store JWT token after successful login
- [ ] Add Authorization header to all authenticated requests
- [ ] Handle 401 responses (token expiration)
- [ ] Implement logout functionality
- [ ] Add change password feature
- [ ] Test all error scenarios
- [ ] Implement loading states
- [ ] Add form validation

---

**API Version:** v1  
**Last Updated:** November 19, 2025  
**Base URL:** `http://localhost:8080/api/v1`
