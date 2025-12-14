# RentMate Backend (Spring Boot)

## Connection Architecture

```
┌────────────────────────────────────────────────────────────────────────────────┐
│                            RENTMATE SYSTEM ARCHITECTURE                        │
├────────────────────────────────────────────────────────────────────────────────┤
│                                                                                │
│   FRONTEND (Port 3000)              BACKEND (Port 8080)            DATABASE   │
│   ════════════════════              ═══════════════════            ════════   │
│                                                                                │
│   ┌──────────────────┐              ┌──────────────────┐    ┌──────────────┐  │
│   │   React + Vite   │   HTTP/JSON  │   Spring Boot    │    │    MySQL     │  │
│   │                  │ ──────────►  │                  │    │              │  │
│   │   Components:    │              │   Controllers:   │    │  Port: 3306  │  │
│   │   - LoginPage    │              │   - Health       │    │              │  │
│   │   - Dashboard    │ ◄──────────  │   - Auth         │    │  Database:   │  │
│   │   - etc...       │              │   - User         │    │  rentmate_db │  │
│   │                  │              │   - Property     │    │              │  │
│   │   API Client:    │              │                  │    │  Tables:     │  │
│   │   - api.ts       │              │   Services:      │    │  - users     │  │
│   │                  │              │   - UserService  │    │  - properties│  │
│   └──────────────────┘              │   - etc...       │    │  - tenants   │  │
│                                     │                  │    │  - etc...    │  │
│                                     │   Config:        │    │              │  │
│                                     │   - CorsConfig   │    │              │  │
│                                     │   - Security     │    │              │  │
│                                     │                  │    │              │  │
│                                     └────────┬─────────┘    └──────┬───────┘  │
│                                              │                     │          │
│                                              │      JDBC/JPA       │          │
│                                              └─────────────────────┘          │
│                                                                                │
└────────────────────────────────────────────────────────────────────────────────┘
```

## Folder Structure

```
com/rentmate/
├── RentMateApplication.java   # Main application entry point
├── temp/                      # Temporary integration files (see temp/README.md)
│   ├── TempCorsConfig.java    # CORS configuration for frontend
│   ├── TempSecurityConfig.java# Security configuration
│   ├── HealthController.java  # Health check endpoints
│   └── TempAuthController.java# Authentication endpoints
├── auth/                      # Authentication & Authorization
├── config/                    # Application configuration
├── controllers/               # REST API controllers
├── models/                    # JPA Entity models
├── mapper/                    # MapStruct mappers (Entity ↔ DTO)
├── services/                  # Business logic
├── user/                      # User-related components
├── property/                  # Property-related components
├── tenant/                    # Tenant-related components
├── landlord/                  # Landlord-related components
├── propertymanager/           # Property manager components
├── maintenancerequest/        # Maintenance request components
├── rent/                      # Rent/payment components
└── websocket/                 # WebSocket for real-time messaging
```

## How Components Connect

### 1. Frontend → Backend (HTTP/JSON)

The frontend (React) makes HTTP requests to the backend (Spring Boot):

```
Frontend (api.ts)                    Backend (Controller)
─────────────────                    ────────────────────
api.login(email, password)    →      POST /api/auth/login
api.register(userData)        →      POST /api/auth/register
api.checkHealth()             →      GET  /api/health
api.getProperties()           →      GET  /api/properties
```

**CORS Configuration:**
- `TempCorsConfig.java` allows requests from `http://localhost:3000`
- Without CORS, browser blocks cross-origin requests

### 2. Backend → Database (JDBC/JPA)

The backend connects to MySQL using Spring Data JPA:

```
Controller              Service                Repository              Database
──────────             ───────                ──────────              ────────
AuthController    →    UserService      →    UserRepository     →    users table
                       - findByEmail()       - JPA Query             SELECT * FROM users
                       - create()            - save()                INSERT INTO users
```

**Connection Configuration (`application.properties`):**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/rentmate_db
spring.datasource.username=root
spring.datasource.password=Sept2025!
```

### 3. Request Flow Example (Login)

```
┌────────────┐   1. Click Login   ┌────────────┐
│  Browser   │ ─────────────────► │ LoginPage  │
│            │                    │ Component  │
└────────────┘                    └─────┬──────┘
                                        │
                                        │ 2. api.login(email, password)
                                        ▼
                                  ┌────────────┐
                                  │  api.ts    │
                                  │            │
                                  └─────┬──────┘
                                        │
                                        │ 3. POST http://localhost:8080/api/auth/login
                                        ▼
                                  ┌────────────┐
                                  │ TempAuth   │
                                  │ Controller │
                                  └─────┬──────┘
                                        │
                                        │ 4. userRepository.findByEmail(email)
                                        ▼
                                  ┌────────────┐
                                  │   User     │
                                  │ Repository │
                                  └─────┬──────┘
                                        │
                                        │ 5. SELECT * FROM users WHERE email = ?
                                        ▼
                                  ┌────────────┐
                                  │   MySQL    │
                                  │  Database  │
                                  └────────────┘
```

## Running the Backend

### Prerequisites
- Java 22 or compatible version
- MySQL 8.0+ running on port 3306
- Database `rentmate_db` created

### Commands

```bash
# Set Java 22 (if not default)
# Windows PowerShell:
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"

# Run the backend
.\mvnw spring-boot:run

# The backend will start on http://localhost:8080
```

### Verify Connection

```bash
# Check if backend is running
curl http://localhost:8080/api/health

# Check full health (includes database status)
curl http://localhost:8080/api/health/full
```

## Key Files for Connection

| File | Purpose |
|------|---------|
| `application.properties` | Database connection settings |
| `temp/TempCorsConfig.java` | Allows frontend to call backend |
| `temp/TempSecurityConfig.java` | Security and public endpoints |
| `temp/HealthController.java` | Health check for testing |
| `temp/TempAuthController.java` | Login/Register API |

## Integration Points

### For Frontend Developers
- Backend URL: `http://localhost:8080`
- Auth endpoints: `/api/auth/login`, `/api/auth/register`
- Health check: `/api/health`
- All responses are JSON

### For Backend Developers
- Frontend runs on: `http://localhost:3000`
- CORS must allow this origin
- Return proper HTTP status codes
- All request/response bodies are JSON
