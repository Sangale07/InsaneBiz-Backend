# Authentication API Documentation for Frontend Team

## Overview
This document provides complete authentication API details for the Insane Biz Platform. The platform uses JWT (JSON Web Token) based authentication with a 24-hour token expiration.

---

## Base URL
```
Development: http://localhost:8080/api/v1
Production: https://api.insanebiz.com/api/v1
```

---

## Authentication Flow

```
1. User enters email/username and password
2. Frontend sends POST request to /auth/login
3. Backend validates credentials
4. Backend returns JWT token + user details
5. Frontend stores token (localStorage/sessionStorage)
6. Frontend includes token in all subsequent API requests
7. Token expires after 24 hours
8. User must login again after expiration
```

---

## API Endpoints

### 1. Sign Up / Tenant Enquiry (Stage 1)

**Endpoint:** `POST /auth/signup`

**Description:** Submits a tenant enquiry for review. This is the first stage of onboarding where prospective clients express interest. The enquiry will be reviewed by the sales/admin team and converted to an active tenant account.

**Authentication Required:** No (Public endpoint)

**Request Headers:**
```http
Content-Type: application/json
```

**Request Body:**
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
  "message": "Interested in HRMS and CRM modules for 50 employees",
  "source": "Website"
}
```

**Request Body Fields:**

| Field | Type | Required | Description | Validation |
|-------|------|----------|-------------|------------|
| companyName | string | Yes | Company/Organization name | 2-200 characters |
| contactPerson | string | Yes | Name of person submitting enquiry | 2-150 characters |
| email | string | Yes | Contact email address | Valid email format, max 150 characters |
| phone | string | Yes | Contact phone number | Valid international format |
| industry | string | No | Company industry | Max 100 characters |
| country | string | No | Country where company operates | Max 100 characters |
| state | string | No | State/Province | Max 100 characters |
| city | string | No | City | Max 100 characters |
| message | string | No | Additional details or requirements | Max 1000 characters |
| source | string | No | Lead source (Website, Referral, Sales Call, Ad Campaign) | Max 50 characters |

**Success Response (201 CREATED):**
```json
{
  "enquiryId": 42,
  "message": "Thank you for your interest! Our team will contact you shortly.",
  "status": "New"
}
```

**Response Fields:**

| Field | Type | Description |
|-------|------|-------------|
| enquiryId | integer | Unique enquiry ID for tracking |
| message | string | Confirmation message |
| status | string | Enquiry status (New, Contacted, Demo Scheduled, Converted, Closed) |

**Note:** After submitting an enquiry:
1. Your enquiry will be reviewed by our sales team
2. You will be contacted within 24-48 hours
3. After verification, a SuperAdmin will provision your tenant account
4. You will receive login credentials via email once your account is activated

**Error Responses:**

**400 Bad Request - Enquiry Already Exists:**
```json
{
  "errorCode": "ENQUIRY_EXISTS",
  "message": "An enquiry already exists for this email. Our team will contact you soon.",
  "timestamp": "2025-11-17T15:30:00Z",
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
    },
    {
      "field": "password",
      "message": "Password must be between 8 and 100 characters"
    }
  ],
  "timestamp": "2025-11-17T15:30:00Z",
  "path": "/api/v1/auth/signup"
}
```

**Example cURL Request:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "companyName": "Acme Corporation",
    "contactPerson": "John Doe",
    "email": "john.doe@acme.com",
    "phone": "+1234567890",
    "industry": "Technology",
    "country": "United States",
    "state": "California",
    "city": "San Francisco",
    "message": "Interested in HRMS and CRM modules",
    "source": "Website"
  }'
```

**Example JavaScript (Fetch API):**
```javascript
async function submitEnquiry(enquiryData) {
  try {
    const response = await fetch('http://localhost:8080/api/v1/auth/signup', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(enquiryData)
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message);
    }

    const data = await response.json();
    return data;
  } catch (error) {
    console.error('Enquiry submission failed:', error);
    throw error;
  }
}

// Usage
const enquiryData = {
  companyName: 'Acme Corporation',
  contactPerson: 'John Doe',
  email: 'john.doe@acme.com',
  phone: '+1234567890',
  industry: 'Technology',
  country: 'United States',
  state: 'California',
  city: 'San Francisco',
  message: 'Interested in HRMS and CRM modules',
  source: 'Website'
};

submitEnquiry(enquiryData)
  .then(data => {
    console.log('Enquiry submitted:', data);
    // Show success message
    alert(data.message);
    // Redirect to thank you page
    window.location.href = '/thank-you';
  })
  .catch(error => {
    // Show error message to user
    alert('Enquiry submission failed: ' + error.message);
  });
```

**Example React Component:**
```javascript
import React, { useState } from 'react';
import axios from 'axios';

function SignUpPage() {
  const [formData, setFormData] = useState({
    companyName: '',
    firstName: '',
    lastName: '',
    email: '',
    phoneNumber: '',
    password: '',
    industry: ''
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleSignUp = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await axios.post('http://localhost:8080/api/v1/auth/signup', formData);

      // Store authentication data
      localStorage.setItem('authToken', response.data.token);
      localStorage.setItem('userType', response.data.userType);
      localStorage.setItem('tenantId', response.data.tenantId);
      localStorage.setItem('employeeId', response.data.employeeId);
      localStorage.setItem('tenantCode', response.data.tenantCode);

      // Redirect to dashboard
      window.location.href = '/dashboard';
    } catch (err) {
      if (err.response) {
        setError(err.response.data.message);
      } else {
        setError('Network error. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="signup-container">
      <h2>Create Your Account</h2>
      <form onSubmit={handleSignUp}>
        <div>
          <label>Company Name:</label>
          <input
            type="text"
            name="companyName"
            value={formData.companyName}
            onChange={handleChange}
            required
            minLength={2}
            maxLength={200}
          />
        </div>
        <div>
          <label>First Name:</label>
          <input
            type="text"
            name="firstName"
            value={formData.firstName}
            onChange={handleChange}
            required
            minLength={2}
            maxLength={100}
          />
        </div>
        <div>
          <label>Last Name:</label>
          <input
            type="text"
            name="lastName"
            value={formData.lastName}
            onChange={handleChange}
            required
            minLength={2}
            maxLength={100}
          />
        </div>
        <div>
          <label>Email:</label>
          <input
            type="email"
            name="email"
            value={formData.email}
            onChange={handleChange}
            required
            maxLength={150}
          />
        </div>
        <div>
          <label>Phone Number:</label>
          <input
            type="tel"
            name="phoneNumber"
            value={formData.phoneNumber}
            onChange={handleChange}
            required
            placeholder="+1234567890"
          />
        </div>
        <div>
          <label>Password:</label>
          <input
            type="password"
            name="password"
            value={formData.password}
            onChange={handleChange}
            required
            minLength={8}
            maxLength={100}
          />
        </div>
        <div>
          <label>Industry (Optional):</label>
          <input
            type="text"
            name="industry"
            value={formData.industry}
            onChange={handleChange}
            maxLength={100}
          />
        </div>
        {error && <div className="error">{error}</div>}
        <button type="submit" disabled={loading}>
          {loading ? 'Creating Account...' : 'Sign Up'}
        </button>
      </form>
    </div>
  );
}

export default SignUpPage;
```

---

### 2. Login (Sign In)

**Endpoint:** `POST /auth/login`

**Description:** Authenticates a user and returns a JWT token

**Authentication Required:** No (Public endpoint)

**Request Headers:**
```http
Content-Type: application/json
```

**Request Body:**
```json
{
  "username": "john.doe@company.com",
  "password": "SecurePassword123!"
}
```

**Request Body Fields:**

| Field | Type | Required | Description | Validation |
|-------|------|----------|-------------|------------|
| username | string | Yes | User's email address or username | Must be valid email format |
| password | string | Yes | User's password | Minimum 8 characters |

**Success Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInRlbmFudElkIjoxLCJ1c2VyVHlwZSI6Ik1BU1RFUl9BRE1JTiIsImlhdCI6MTYzMjE0NTYwMCwiZXhwIjoxNjMyMjMyMDAwfQ.signature",
  "userType": "MASTER_ADMIN",
  "tenantId": 1,
  "employeeId": 123,
  "expiresIn": 86400
}
```

**Response Fields:**

| Field | Type | Description |
|-------|------|-------------|
| token | string | JWT token to be used for authenticated requests |
| userType | string | User role: `SUPER_ADMIN`, `MASTER_ADMIN`, or `EMPLOYEE` |
| tenantId | integer | Company/Tenant ID (null for SUPER_ADMIN) |
| employeeId | integer | Employee ID associated with the user |
| expiresIn | integer | Token expiration time in seconds (86400 = 24 hours) |

**Error Responses:**

**401 Unauthorized - Invalid Credentials:**
```json
{
  "errorCode": "INVALID_CREDENTIALS",
  "message": "Invalid email or password",
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/auth/login"
}
```

**401 Unauthorized - Inactive User:**
```json
{
  "errorCode": "USER_INACTIVE",
  "message": "User account is inactive. Please contact your administrator.",
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/auth/login"
}
```

**400 Bad Request - Validation Error:**
```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Invalid request data",
  "errors": [
    {
      "field": "username",
      "message": "Username must be a valid email address"
    },
    {
      "field": "password",
      "message": "Password must not be blank"
    }
  ],
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/auth/login"
}
```

**Example cURL Request:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe@company.com",
    "password": "SecurePassword123!"
  }'
```

**Example JavaScript (Fetch API):**
```javascript
async function login(username, password) {
  try {
    const response = await fetch('http://localhost:8080/api/v1/auth/login', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        username: username,
        password: password
      })
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message);
    }

    const data = await response.json();
    
    // Store token in localStorage
    localStorage.setItem('authToken', data.token);
    localStorage.setItem('userType', data.userType);
    localStorage.setItem('tenantId', data.tenantId);
    localStorage.setItem('employeeId', data.employeeId);
    
    return data;
  } catch (error) {
    console.error('Login failed:', error);
    throw error;
  }
}

// Usage
login('john.doe@company.com', 'SecurePassword123!')
  .then(data => {
    console.log('Login successful:', data);
    // Redirect to dashboard
    window.location.href = '/dashboard';
  })
  .catch(error => {
    // Show error message to user
    alert('Login failed: ' + error.message);
  });
```

**Example Axios:**
```javascript
import axios from 'axios';

async function login(username, password) {
  try {
    const response = await axios.post('http://localhost:8080/api/v1/auth/login', {
      username: username,
      password: password
    });

    // Store token
    localStorage.setItem('authToken', response.data.token);
    localStorage.setItem('userType', response.data.userType);
    localStorage.setItem('tenantId', response.data.tenantId);
    localStorage.setItem('employeeId', response.data.employeeId);

    return response.data;
  } catch (error) {
    if (error.response) {
      // Server responded with error
      throw new Error(error.response.data.message);
    } else {
      // Network error
      throw new Error('Network error. Please try again.');
    }
  }
}
```

---

### 3. Change Password

**Endpoint:** `POST /auth/change-password`

**Description:** Allows authenticated users to change their password

**Authentication Required:** Yes (JWT token required)

**Request Headers:**
```http
Content-Type: application/json
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Request Body:**
```json
{
  "oldPassword": "OldPassword123!",
  "newPassword": "NewSecurePassword456!"
}
```

**Request Body Fields:**

| Field | Type | Required | Description | Validation |
|-------|------|----------|-------------|------------|
| oldPassword | string | Yes | Current password | Must match existing password |
| newPassword | string | Yes | New password | Minimum 8 characters, must be different from old password |

**Success Response (200 OK):**
```json
{
  "message": "Password changed successfully"
}
```

**Error Responses:**

**401 Unauthorized - Invalid Old Password:**
```json
{
  "errorCode": "INVALID_OLD_PASSWORD",
  "message": "Current password is incorrect",
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/auth/change-password"
}
```

**401 Unauthorized - Missing/Invalid Token:**
```json
{
  "errorCode": "UNAUTHORIZED",
  "message": "Authentication token is missing or invalid",
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/auth/change-password"
}
```

**400 Bad Request - Same Password:**
```json
{
  "errorCode": "INVALID_PASSWORD",
  "message": "New password must be different from old password",
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/auth/change-password"
}
```

**Example cURL Request:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/change-password \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -d '{
    "oldPassword": "OldPassword123!",
    "newPassword": "NewSecurePassword456!"
  }'
```

**Example JavaScript (Fetch API):**
```javascript
async function changePassword(oldPassword, newPassword) {
  const token = localStorage.getItem('authToken');
  
  try {
    const response = await fetch('http://localhost:8080/api/v1/auth/change-password', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        oldPassword: oldPassword,
        newPassword: newPassword
      })
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message);
    }

    const data = await response.json();
    return data;
  } catch (error) {
    console.error('Password change failed:', error);
    throw error;
  }
}

// Usage
changePassword('OldPassword123!', 'NewSecurePassword456!')
  .then(data => {
    alert('Password changed successfully!');
  })
  .catch(error => {
    alert('Failed to change password: ' + error.message);
  });
```

---

## Using JWT Token in Subsequent Requests

After successful login, include the JWT token in the `Authorization` header for all authenticated API requests:

**Header Format:**
```http
Authorization: Bearer <token>
```

**Example:**
```javascript
const token = localStorage.getItem('authToken');

fetch('http://localhost:8080/api/v1/tenants/1/employees', {
  method: 'GET',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
})
.then(response => response.json())
.then(data => console.log(data));
```

---

## Token Expiration Handling

**Token Lifetime:** 24 hours (86400 seconds)

**Handling Expired Tokens:**

When a token expires, the API will return:

```json
{
  "errorCode": "TOKEN_EXPIRED",
  "message": "Authentication token has expired",
  "timestamp": "2025-11-09T15:30:00Z",
  "path": "/api/v1/..."
}
```

**Frontend Implementation:**

```javascript
// Axios interceptor for handling token expiration
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      const errorCode = error.response.data.errorCode;
      
      if (errorCode === 'TOKEN_EXPIRED' || errorCode === 'UNAUTHORIZED') {
        // Clear stored data
        localStorage.removeItem('authToken');
        localStorage.removeItem('userType');
        localStorage.removeItem('tenantId');
        localStorage.removeItem('employeeId');
        
        // Redirect to login
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);
```

---

## User Types and Roles

The platform has three user types:

| User Type | Description | Access Level |
|-----------|-------------|--------------|
| `SUPER_ADMIN` | Platform administrator | Access to all tenants and admin functions |
| `MASTER_ADMIN` | Company administrator | Full access within their tenant |
| `EMPLOYEE` | Regular employee | Limited access based on permissions |

**Frontend Role-Based Rendering:**

```javascript
const userType = localStorage.getItem('userType');

// Show/hide features based on user type
if (userType === 'SUPER_ADMIN') {
  // Show admin panel, all tenants, etc.
} else if (userType === 'MASTER_ADMIN') {
  // Show company admin features
} else if (userType === 'EMPLOYEE') {
  // Show employee features only
}
```

---

## Security Best Practices for Frontend

### 1. Token Storage
```javascript
// ✅ RECOMMENDED: Use localStorage or sessionStorage
localStorage.setItem('authToken', token);

// ❌ AVOID: Storing in cookies without httpOnly flag
// ❌ AVOID: Storing in plain JavaScript variables (lost on refresh)
```

### 2. Token Transmission
```javascript
// ✅ ALWAYS use HTTPS in production
// ✅ ALWAYS send token in Authorization header
headers: {
  'Authorization': `Bearer ${token}`
}

// ❌ NEVER send token in URL query parameters
// ❌ NEVER send token in request body
```

### 3. Logout Implementation
```javascript
function logout() {
  // Clear all stored authentication data
  localStorage.removeItem('authToken');
  localStorage.removeItem('userType');
  localStorage.removeItem('tenantId');
  localStorage.removeItem('employeeId');
  
  // Redirect to login page
  window.location.href = '/login';
}
```

### 4. Protected Routes
```javascript
// React Router example
import { Navigate } from 'react-router-dom';

function ProtectedRoute({ children }) {
  const token = localStorage.getItem('authToken');
  
  if (!token) {
    return <Navigate to="/login" />;
  }
  
  return children;
}
```

### 5. Auto-Logout on Token Expiration
```javascript
// Set timeout to auto-logout before token expires
function setAutoLogout() {
  const expiresIn = 86400 * 1000; // 24 hours in milliseconds
  
  setTimeout(() => {
    alert('Your session has expired. Please login again.');
    logout();
  }, expiresIn - 60000); // Logout 1 minute before expiration
}

// Call after successful login
login(username, password).then(() => {
  setAutoLogout();
});
```

---

## Complete Login Flow Example (React)

```javascript
import React, { useState } from 'react';
import axios from 'axios';

function LoginPage() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleLogin = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await axios.post('http://localhost:8080/api/v1/auth/login', {
        username: username,
        password: password
      });

      // Store authentication data
      localStorage.setItem('authToken', response.data.token);
      localStorage.setItem('userType', response.data.userType);
      localStorage.setItem('tenantId', response.data.tenantId);
      localStorage.setItem('employeeId', response.data.employeeId);

      // Redirect based on user type
      if (response.data.userType === 'SUPER_ADMIN') {
        window.location.href = '/admin/dashboard';
      } else {
        window.location.href = '/dashboard';
      }
    } catch (err) {
      if (err.response) {
        setError(err.response.data.message);
      } else {
        setError('Network error. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      <h2>Login</h2>
      <form onSubmit={handleLogin}>
        <div>
          <label>Email:</label>
          <input
            type="email"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
          />
        </div>
        <div>
          <label>Password:</label>
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            minLength={8}
          />
        </div>
        {error && <div className="error">{error}</div>}
        <button type="submit" disabled={loading}>
          {loading ? 'Logging in...' : 'Login'}
        </button>
      </form>
    </div>
  );
}

export default LoginPage;
```

---

## Testing the API

### Using Postman

1. **Login Request:**
   - Method: POST
   - URL: `http://localhost:8080/api/v1/auth/login`
   - Headers: `Content-Type: application/json`
   - Body (raw JSON):
     ```json
     {
       "username": "admin@testco.com",
       "password": "password123"
     }
     ```

2. **Copy the token from response**

3. **Change Password Request:**
   - Method: POST
   - URL: `http://localhost:8080/api/v1/auth/change-password`
   - Headers: 
     - `Content-Type: application/json`
     - `Authorization: Bearer <paste-token-here>`
   - Body (raw JSON):
     ```json
     {
       "oldPassword": "password123",
       "newPassword": "newpassword456"
     }
     ```

---

## Common Error Codes

| Error Code | HTTP Status | Description | Frontend Action |
|------------|-------------|-------------|-----------------|
| `INVALID_CREDENTIALS` | 401 | Wrong email or password | Show error message, allow retry |
| `USER_INACTIVE` | 401 | User account is disabled | Show message to contact admin |
| `TOKEN_EXPIRED` | 401 | JWT token has expired | Redirect to login page |
| `UNAUTHORIZED` | 401 | Missing or invalid token | Redirect to login page |
| `VALIDATION_ERROR` | 400 | Invalid request data | Show field-specific errors |
| `INVALID_OLD_PASSWORD` | 401 | Wrong current password | Show error, allow retry |
| `EMAIL_EXISTS` | 400 | Email already registered | Show error, suggest login instead |

---

## FAQ for Frontend Developers

**Q: Where should I store the JWT token?**
A: Use `localStorage` for persistent login or `sessionStorage` for session-only login.

**Q: How do I know if the user is logged in?**
A: Check if `authToken` exists in localStorage: `localStorage.getItem('authToken')`

**Q: What happens when the token expires?**
A: The API returns 401 with `TOKEN_EXPIRED` error. Clear storage and redirect to login.

**Q: Can I refresh the token?**
A: Currently, no refresh token mechanism. User must login again after 24 hours.

**Q: How do I test with different user types?**
A: Use different user credentials provided by the backend team for each role.

**Q: What happens when I sign up?**
A: A new tenant (company) is created with you as the master admin. You get full access to manage your organization.

**Q: Can I sign up with an existing email?**
A: No, each email can only be registered once. If you already have an account, use the login endpoint instead.

**Q: Should I validate the token on the frontend?**
A: No, token validation is done by the backend. Just check if it exists.

**Q: What if the user changes password on another device?**
A: Current tokens remain valid until expiration. User must logout/login on all devices.

---

## Support

For questions or issues, contact:
- Backend Team Lead: [email]
- API Documentation: http://localhost:8080/swagger-ui.html
- Postman Collection: [link to collection]

---

**Last Updated:** November 17, 2025
**API Version:** v1
**Document Version:** 1.0
