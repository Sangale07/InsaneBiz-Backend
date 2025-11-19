# Insane Biz Platform

A comprehensive multi-tenant business platform designed for MSME/SME segments. This core foundation provides tenant management, employee onboarding, organizational structure management, and a flexible permission system.

## Features

- 🏢 **Multi-Tenant Architecture** - Complete data isolation between tenants
- 👥 **Employee Management** - Onboarding, bulk upload, and lifecycle management
- 🏗️ **Organizational Structure** - Departments, Roles, Designations, and Offices
- 🔐 **Security** - JWT-based authentication with role-based access control
- 📊 **Reporting Hierarchy** - Manager assignments with circular reference detection
- ✅ **Approval Framework** - Flexible authorizer system for various approval types
- 🔍 **Audit Logging** - Comprehensive tracking of all system changes
- 📝 **Permission System** - Designation-based templates with user-level overrides

## Technology Stack

- **Java**: 21
- **Spring Boot**: 3.2.1
- **Database**: MySQL 8.0+
- **Build Tool**: Maven 3.8+
- **Security**: Spring Security 6.x with JWT (jjwt 0.12.3)
- **ORM**: Spring Data JPA with Hibernate
- **Migration**: Flyway
- **Caching**: Caffeine
- **API Documentation**: SpringDoc OpenAPI 2.3.0

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java 21 or higher** - [Download JDK 21](https://adoptium.net/)
- **Maven 3.8+** - [Download Maven](https://maven.apache.org/download.cgi)
- **MySQL 8.0+** - [Download MySQL](https://dev.mysql.com/downloads/mysql/)

### Verify Installation

```bash
java -version    # Should show Java 21 or higher
mvn -version     # Should show Maven 3.8 or higher
mysql --version  # Should show MySQL 8.0 or higher
```

## Database Setup

### 1. Install MySQL

Install MySQL 8.0 or higher on your system.

### 2. Create Database and User

Connect to MySQL as root:

```bash
mysql -u root -p
```

Execute the following SQL commands:

```sql
-- Create database (optional - application will create it automatically)
CREATE DATABASE insanebiz_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create dedicated user (recommended for production)
CREATE USER 'insanebiz_user'@'localhost' IDENTIFIED BY 'your_secure_password';
GRANT ALL PRIVILEGES ON insanebiz_platform.* TO 'insanebiz_user'@'localhost';
FLUSH PRIVILEGES;

-- Verify
SHOW DATABASES;
```

### 3. Development Database (Optional)

For development, you can create a separate database:

```sql
CREATE DATABASE insanebiz_platform_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON insanebiz_platform_dev.* TO 'insanebiz_user'@'localhost';
```

## Environment Variables

### Required Environment Variables

Set the following environment variables before running the application:

#### Linux/Mac:
```bash
export DB_USERNAME=insanebiz_user
export DB_PASSWORD=your_secure_password
export JWT_SECRET=your-jwt-secret-key-minimum-256-bits-required-for-hs256-algorithm
export CORS_ORIGINS=http://localhost:3000,http://localhost:4200
```

#### Windows (Command Prompt):
```cmd
set DB_USERNAME=insanebiz_user
set DB_PASSWORD=your_secure_password
set JWT_SECRET=your-jwt-secret-key-minimum-256-bits-required-for-hs256-algorithm
set CORS_ORIGINS=http://localhost:3000,http://localhost:4200
```

#### Windows (PowerShell):
```powershell
$env:DB_USERNAME="insanebiz_user"
$env:DB_PASSWORD="your_secure_password"
$env:JWT_SECRET="your-jwt-secret-key-minimum-256-bits-required-for-hs256-algorithm"
$env:CORS_ORIGINS="http://localhost:3000,http://localhost:4200"
```

### Optional Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_URL` | Database JDBC URL | `jdbc:mysql://localhost:3306/insanebiz_platform` |
| `SERVER_PORT` | Application server port | `8080` |
| `JWT_EXPIRATION` | JWT token expiration (ms) | `86400000` (24 hours) |
| `LOG_FILE` | Log file path (production) | `/var/log/insanebiz-platform/application.log` |

### Production Environment Variables

For production deployment, ensure these are set:

```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_URL=jdbc:mysql://your-db-host:3306/insanebiz_platform
export DB_USERNAME=your_db_user
export DB_PASSWORD=your_secure_password
export JWT_SECRET=your-production-jwt-secret-minimum-256-bits
export CORS_ORIGINS=https://your-frontend-domain.com
export SWAGGER_ENABLED=false
export API_DOCS_ENABLED=false
```

## Build and Run

### 1. Clone the Repository

```bash
git clone <repository-url>
cd insane-biz-platform
```

### 2. Build the Project

```bash
mvn clean install
```

This will:
- Compile the source code
- Run all tests
- Package the application as a JAR file

### 3. Run the Application

#### Development Mode

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Or using the JAR:

```bash
java -jar -Dspring.profiles.active=dev target/platform-1.0.0-SNAPSHOT.jar
```

#### Production Mode

```bash
java -jar -Dspring.profiles.active=prod target/platform-1.0.0-SNAPSHOT.jar
```

### 4. Verify Application is Running

The application will start on `http://localhost:8080`

Check health endpoint:
```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{"status":"UP"}
```

## API Documentation

### Swagger UI

Once the application is running in development mode, access the interactive API documentation:

```
http://localhost:8080/swagger-ui.html
```

### OpenAPI Specification

Access the raw OpenAPI JSON specification:

```
http://localhost:8080/v3/api-docs
```

### Authentication in Swagger

1. Click the **"Authorize"** button in Swagger UI
2. Enter: `Bearer <your-jwt-token>`
3. Click **"Authorize"**
4. All subsequent API calls will include the token

### Getting a JWT Token

Use the login endpoint to obtain a token:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin@example.com",
    "password": "your_password"
  }'
```

## Project Structure

```
insane-biz-platform/
├── src/
│   ├── main/
│   │   ├── java/com/insanebiz/platform/
│   │   │   ├── config/              # Configuration classes
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── OpenApiConfig.java
│   │   │   │   ├── CacheConfig.java
│   │   │   │   └── JpaAuditingConfig.java
│   │   │   ├── controller/          # REST API controllers
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── AdminController.java
│   │   │   │   ├── EmployeeController.java
│   │   │   │   └── ...
│   │   │   ├── service/             # Business logic layer
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── TenantService.java
│   │   │   │   ├── EmployeeService.java
│   │   │   │   └── ...
│   │   │   ├── repository/          # Data access layer (JPA)
│   │   │   │   ├── TenantRepository.java
│   │   │   │   ├── EmployeeRepository.java
│   │   │   │   └── ...
│   │   │   ├── entity/              # JPA entities
│   │   │   │   ├── Tenant.java
│   │   │   │   ├── Employee.java
│   │   │   │   ├── User.java
│   │   │   │   └── ...
│   │   │   ├── dto/                 # Data transfer objects
│   │   │   │   ├── request/         # Request DTOs
│   │   │   │   └── response/        # Response DTOs
│   │   │   ├── security/            # Security components
│   │   │   │   ├── JwtTokenProvider.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   ├── TenantContext.java
│   │   │   │   └── CustomUserDetailsService.java
│   │   │   ├── exception/           # Custom exceptions
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── BusinessException.java
│   │   │   │   └── ...
│   │   │   └── util/                # Utility classes
│   │   │       ├── EmployeeIdGenerator.java
│   │   │       ├── PasswordUtil.java
│   │   │       ├── AuditLogger.java
│   │   │       └── CsvParser.java
│   │   └── resources/
│   │       ├── application.yml           # Base configuration
│   │       ├── application-dev.yml       # Development profile
│   │       ├── application-prod.yml      # Production profile
│   │       └── db/migration/             # Flyway migrations
│   │           ├── V1__create_core_tables.sql
│   │           ├── V2__create_org_tables.sql
│   │           └── V3__create_employee_tables.sql
│   └── test/
│       └── java/com/insanebiz/platform/  # Test classes
├── pom.xml                               # Maven configuration
└── README.md                             # This file
```

## Development

### Running Tests

Run all tests:
```bash
mvn test
```

Run specific test class:
```bash
mvn test -Dtest=EmployeeServiceTest
```

Run tests with coverage:
```bash
mvn clean test jacoco:report
```

### Database Migrations

Flyway migrations are located in `src/main/resources/db/migration/`

**Migration Naming Convention**: `V{version}__{description}.sql`

Examples:
- `V1__create_core_tables.sql`
- `V2__create_org_tables.sql`
- `V3__create_employee_tables.sql`

**Creating a New Migration**:

1. Create a new SQL file in `src/main/resources/db/migration/`
2. Follow the naming convention (increment version number)
3. Write your DDL statements
4. Restart the application - Flyway will automatically apply the migration

**Flyway Commands**:

```bash
# Check migration status
mvn flyway:info

# Validate migrations
mvn flyway:validate

# Repair migration history (if needed)
mvn flyway:repair
```

### Active Profiles

The application supports multiple profiles:

- **default**: Base configuration
- **dev**: Development mode (SQL logging enabled, relaxed security)
- **prod**: Production mode (optimized for performance and security)

Activate a profile:
```bash
# Using Maven
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Using JAR
java -jar -Dspring.profiles.active=prod target/platform-1.0.0-SNAPSHOT.jar
```

### Hot Reload (Development)

For faster development, use Spring Boot DevTools (already included):

1. Make code changes
2. Save the file
3. Application will automatically restart

### Logging

**Log Levels**:
- Development: DEBUG for application code, TRACE for SQL bindings
- Production: INFO for application code, WARN for frameworks

**View Logs**:
```bash
# Console output (development)
tail -f logs/spring.log

# Production log file
tail -f /var/log/insanebiz-platform/application.log
```

## API Endpoints Overview

### Public Endpoints (No Authentication Required)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/public/enquiries` | Submit tenant enquiry |
| POST | `/api/v1/auth/login` | User login |

### SuperAdmin Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/admin/tenants` | Provision new tenant |
| GET | `/api/v1/admin/tenants` | List all tenants |
| POST | `/api/v1/admin/roles` | Create global role |

### Tenant-Scoped Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/tenants/{tid}/employees` | List employees |
| POST | `/api/v1/tenants/{tid}/employees` | Onboard employee |
| POST | `/api/v1/tenants/{tid}/employees/bulk` | Bulk onboard (CSV) |
| GET | `/api/v1/tenants/{tid}/departments` | List departments |
| POST | `/api/v1/tenants/{tid}/departments` | Create department |
| GET | `/api/v1/tenants/{tid}/offices` | List offices |
| POST | `/api/v1/tenants/{tid}/reporting-managers` | Assign manager |

For complete API documentation, see Swagger UI at `/swagger-ui.html`

## Troubleshooting

### Database Connection Issues

**Problem**: `Communications link failure`

**Solution**:
1. Verify MySQL is running: `sudo systemctl status mysql`
2. Check database credentials in environment variables
3. Ensure database exists: `SHOW DATABASES;`
4. Check firewall settings

### Flyway Migration Errors

**Problem**: `Validate failed: Migrations have failed validation`

**Solution**:
```bash
# Repair migration history
mvn flyway:repair

# Or clean and restart (WARNING: deletes all data)
mvn flyway:clean flyway:migrate
```

### JWT Token Issues

**Problem**: `Token expired` or `Invalid token`

**Solution**:
1. Ensure JWT_SECRET is set and matches across restarts
2. Token expires after 24 hours - login again
3. Check system clock is synchronized

### Port Already in Use

**Problem**: `Port 8080 is already in use`

**Solution**:
```bash
# Find process using port 8080
lsof -i :8080  # Mac/Linux
netstat -ano | findstr :8080  # Windows

# Kill the process or change port
export SERVER_PORT=8081
```

## Production Deployment

### Building for Production

```bash
# Build with production profile
mvn clean package -Pprod -DskipTests

# The JAR will be in target/platform-1.0.0-SNAPSHOT.jar
```

### Running in Production

```bash
# Set production environment variables
export SPRING_PROFILES_ACTIVE=prod
export DB_URL=jdbc:mysql://prod-db-host:3306/insanebiz_platform
export DB_USERNAME=prod_user
export DB_PASSWORD=secure_password
export JWT_SECRET=production-secret-key-256-bits-minimum

# Run the application
java -jar target/platform-1.0.0-SNAPSHOT.jar
```

### Production Checklist

- [ ] Set strong JWT_SECRET (minimum 256 bits)
- [ ] Use dedicated database user with limited privileges
- [ ] Enable SSL/TLS for database connections
- [ ] Disable Swagger UI (`SWAGGER_ENABLED=false`)
- [ ] Configure proper CORS origins
- [ ] Set up log rotation
- [ ] Configure monitoring and alerting
- [ ] Enable HTTPS for the application
- [ ] Set up database backups
- [ ] Configure firewall rules

## Contributing

This is a proprietary project. For contribution guidelines, please contact the development team.

## Support

For support and questions:
- Email: support@insanebiz.com
- Documentation: https://docs.insanebiz.com
- Issue Tracker: [Internal]

## License

Proprietary - All rights reserved © 2025 Insane Biz Platform
#   I n s a n e B i z - B a c k e n d  
 