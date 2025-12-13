# RentMate System Architecture

## Overview

[This push is just for testing automate build ]RentMate is a full-stack rental property management system with three main components:

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           RentMate Architecture                              │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  ┌──────────────────┐   HTTP/REST   ┌──────────────────┐   JDBC    ┌──────────────────┐
│  │                  │   (JSON)      │                  │   (SQL)   │                  │
│  │   FRONTEND       │ ───────────►  │   BACKEND        │ ───────►  │   DATABASE       │
│  │   React/Vite     │               │   Spring Boot    │           │   MySQL          │
│  │   Port: 3000     │  ◄───────────  │   Port: 8080     │  ◄───────  │   Port: 3306     │
│  │                  │               │                  │           │                  │
│  └──────────────────┘               └──────────────────┘           └──────────────────┘
│         │                                   │                              │
│         │                                   │                              │
│         ▼                                   ▼                              ▼
│  ┌──────────────────┐               ┌──────────────────┐           ┌──────────────────┐
│  │ Key Files:       │               │ Key Files:       │           │ Key Files:       │
│  │ • api.ts         │               │ • TempCorsConfig │           │ • schema.sql     │
│  │ • LoginPage.tsx  │               │ • TempAuthCtrl   │           │ • rentmate_db    │
│  │ • App.tsx        │               │ • HealthCtrl     │           │                  │
│  │ • vite.config.ts │               │ • application    │           │                  │
│  │                  │               │   .properties    │           │                  │
│  └──────────────────┘               └──────────────────┘           └──────────────────┘
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Component Details

### 1. Frontend (React + Vite)
- **Location:** `client/`
- **Port:** 3000
- **Technology:** React 18, TypeScript, Vite, Tailwind CSS

#### Key Connection Files:
| File | Purpose |
|------|---------|
| `src/lib/api.ts` | API client that makes HTTP requests to backend |
| `src/components/LoginPage.tsx` | UI that calls auth API endpoints |
| `vite.config.ts` | Dev server configuration (port 3000) |

#### How Frontend Connects to Backend:
```typescript
// In client/src/lib/api.ts
const API_BASE_URL = 'http://localhost:8080';  // Backend URL

// Example API call
fetch(`${API_BASE_URL}/api/auth/login`, {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ email, password })
});
```

---

### 2. Backend (Spring Boot)
- **Location:** `src/main/java/com/rentmate/`
- **Port:** 8080
- **Technology:** Java 17+, Spring Boot 3.2, Spring Security, JPA/Hibernate

#### Key Connection Files:
| File | Purpose |
|------|---------|
| `temp/TempCorsConfig.java` | Allows frontend (port 3000) to call backend |
| `temp/TempAuthController.java` | Handles login/register API endpoints |
| `temp/HealthController.java` | Health check endpoints for testing connectivity |
| `resources/application.properties` | Database connection configuration |

#### How Backend Allows Frontend Requests (CORS):
```java
// In TempCorsConfig.java
registry.addMapping("/**")
    .allowedOrigins("http://localhost:3000")  // Frontend URL
    .allowedMethods("GET", "POST", "PUT", "DELETE")
    .allowCredentials(true);
```

#### How Backend Connects to Database:
```properties
# In application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/rentmate_db
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

---

### 3. Database (MySQL)
- **Location:** Local MySQL Server
- **Port:** 3306
- **Database Name:** `rentmate_db`

#### Key Files:
| File | Purpose |
|------|---------|
| `src/main/java/com/rentmate/models/schema.sql` | Database schema creation script |

#### Tables:
- `users` - User accounts (tenants, landlords, property managers)
- `properties` - Rental property listings
- `lease_agreements` - Lease contracts
- `payments` - Rent payment records
- `maintenance_requests` - Maintenance tickets
- `messages` - User-to-user messaging

---

## Data Flow Examples

### Login Flow
```
1. User enters email/password in LoginPage.tsx
                    │
                    ▼
2. Frontend calls: POST http://localhost:8080/api/auth/login
   Body: { email, password, role }
                    │
                    ▼
3. TempAuthController.login() receives request
                    │
                    ▼
4. UserRepository.findByEmail() queries MySQL database
   SQL: SELECT * FROM users WHERE email = ?
                    │
                    ▼
5. Backend verifies password with BCrypt
                    │
                    ▼
6. Backend returns JSON: { success: true, user: {...} }
                    │
                    ▼
7. Frontend stores user data and shows dashboard
```

### Health Check Flow
```
1. Frontend calls: GET http://localhost:8080/api/health/full
                    │
                    ▼
2. HealthController.fullHealthCheck() executes
                    │
                    ▼
3. Controller tests database connection:
   dataSource.getConnection() → MySQL
                    │
                    ▼
4. Returns JSON with status:
   {
     "status": "OK",
     "database": { "status": "CONNECTED" }
   }
```

---

## Port Summary

| Service | Port | URL |
|---------|------|-----|
| Frontend | 3000 | http://localhost:3000 |
| Backend | 8080 | http://localhost:8080 |
| Database | 3306 | jdbc:mysql://localhost:3306/rentmate_db |

---

## Quick Start

### 1. Start MySQL
```powershell
# Ensure MySQL service is running
net start MySQL80
```

### 2. Start Backend
```powershell
cd D:\GitHub\team-project-group-7
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
.\mvnw spring-boot:run
```

### 3. Start Frontend
```powershell
cd D:\GitHub\team-project-group-7\client
npm install
npm run dev
```

### 4. Test Connectivity
```powershell
# Test backend health
curl http://localhost:8080/api/health/full

# Open frontend in browser
start http://localhost:3000
```

---

## File Structure

```
team-project-group-7/
├── client/                          # FRONTEND (React)
│   ├── src/
│   │   ├── lib/
│   │   │   └── api.ts              # ← API client (connects to backend)
│   │   ├── components/
│   │   │   └── LoginPage.tsx       # ← Login UI (uses api.ts)
│   │   └── App.tsx                 # ← Main app component
│   ├── vite.config.ts              # ← Dev server config (port 3000)
│   └── package.json
│
├── src/main/                        # BACKEND (Spring Boot)
│   ├── java/com/rentmate/
│   │   ├── temp/                   # ← Integration files
│   │   │   ├── TempCorsConfig.java     # Allows frontend requests
│   │   │   ├── TempAuthController.java # Login/Register endpoints
│   │   │   └── HealthController.java   # Health check endpoints
│   │   ├── user/
│   │   │   ├── User.java           # ← User entity (maps to DB table)
│   │   │   └── UserRepository.java # ← Database queries
│   │   └── RentMateApplication.java
│   └── resources/
│       └── application.properties  # ← Database connection config
│
└── DATABASE_SETUP.md               # Database setup instructions
```
