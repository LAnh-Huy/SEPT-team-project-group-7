# RentMate Temp Integration Files

## Overview

This folder contains temporary configuration files that enable the frontend, backend, and database to work together during development. These files provide minimal functionality for:

1. **CORS Configuration** - Allows frontend (port 3000) to call backend (port 8080)
2. **Security Configuration** - Basic security setup with public endpoints
3. **Health Check** - Verify connectivity between all components
4. **Authentication** - Basic login/register endpoints

## Architecture

```
┌─────────────────────┐    HTTP    ┌─────────────────────┐    JDBC    ┌─────────────────────┐
│                     │  ────────► │                     │  ────────► │                     │
│   React Frontend    │            │  Spring Boot API    │            │   MySQL Database    │
│   localhost:3000    │  ◄──────── │   localhost:8080    │  ◄──────── │   localhost:3306    │
│                     │    JSON    │                     │    SQL     │                     │
└─────────────────────┘            └─────────────────────┘            └─────────────────────┘
```

## Files in This Folder

### 1. `TempCorsConfig.java`
Enables Cross-Origin Resource Sharing (CORS) so the React app can make API calls to the Spring Boot server.

**Key Features:**
- Allows requests from `http://localhost:3000`
- Supports GET, POST, PUT, DELETE, PATCH methods
- Enables credentials (cookies/tokens)

### 2. `TempSecurityConfig.java`
Minimal Spring Security configuration for development.

**Key Features:**
- BCrypt password encoder
- Public access to `/api/health/**` and `/api/auth/**`
- All other endpoints currently open (for development)
- Stateless sessions (for JWT compatibility)

### 3. `HealthController.java`
Endpoints for testing connectivity.

**Endpoints:**
- `GET /api/health` - Basic health check
- `GET /api/health/full` - Detailed status including database

**Example:**
```bash
curl http://localhost:8080/api/health/full
```

### 4. `TempAuthController.java`
Basic authentication endpoints.

**Endpoints:**
- `POST /api/auth/login` - Login with email/password
- `POST /api/auth/register` - Create new account

**Example Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password123"}'
```

## Frontend Integration

The frontend uses `client/src/lib/api.ts` to communicate with the backend.

**Usage Example:**
```typescript
import { api } from '@/lib/api';

// Check health
const health = await api.health.full();
console.log(health.database.status); // "CONNECTED"

// Login
const result = await api.auth.login('user@example.com', 'password', 'tenant');
if (result.success) {
  console.log(result.user);
}
```

## Running the Stack

### 1. Start MySQL Database
Ensure MySQL is running on port 3306 with database `rentmate_db`.

```powershell
# Check MySQL status
mysql -u root -p -e "SELECT 1"

# Create database if needed
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS rentmate_db"
```

### 2. Start Backend (Port 8080)
```powershell
cd d:\GitHub\team-project-group-7
.\mvnw spring-boot:run
```

### 3. Start Frontend (Port 3000)
```powershell
cd d:\GitHub\team-project-group-7\client
npm install
npm run dev
```

### 4. Verify Connectivity
```powershell
# Test backend
curl http://localhost:8080/api/health

# Test database connection
curl http://localhost:8080/api/health/full
```

## Database Configuration

Connection settings are in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/rentmate_db
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

**Important:** Update the password to match your MySQL root password.

## Migrating to Production

When ready for production:

1. **Enable JWT Authentication:**
   - Uncomment code in `config/JwtUtils.java`
   - Uncomment code in `config/SecurityConfig.java`
   - Add JWT filter to security chain

2. **Secure Endpoints:**
   - Change `.anyRequest().permitAll()` to `.anyRequest().authenticated()`
   - Add role-based restrictions

3. **Update CORS:**
   - Replace `localhost` origins with actual domain
   - Review allowed methods

4. **Remove Temp Files:**
   - Once proper configuration is in place, this folder can be deleted
   - Update package imports to use production configurations

## Troubleshooting

### Backend won't start
- Check if port 8080 is already in use
- Verify MySQL is running
- Check database credentials in `application.properties`

### CORS errors in browser
- Ensure backend is running
- Check browser console for specific CORS error
- Verify frontend URL matches allowed origins

### Database connection failed
- Test MySQL connection: `mysql -u root -p`
- Verify database exists: `SHOW DATABASES;`
- Check firewall isn't blocking port 3306

### Login fails
- Check if user exists in database
- Verify password is BCrypt hashed
- Check backend logs for errors

## Notes for Team

- These are **temporary** files for development integration
- More complete functionality will be added to proper packages
- Don't add business logic here - this is for infrastructure only
- When integrating new features, create proper controllers in the main packages
