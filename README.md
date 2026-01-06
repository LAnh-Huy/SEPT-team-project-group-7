[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/s51jjSfT)
# RMIT COSC2101/COSC2732 SEPT Team Project

# RentMate - Smart Rental Property Management System

## System Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           RentMate System                                    │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  ┌──────────────────┐   HTTP/REST   ┌──────────────────┐   JDBC    ┌──────────────────┐
│  │   FRONTEND       │ ───────────►  │   BACKEND        │ ───────►  │   DATABASE       │
│  │   React/Vite     │               │   Spring Boot    │           │   MySQL          │
│  │   Port: 3000     │  ◄───────────  │   Port: 8080     │  ◄───────  │   Port: 3306     │
│  └──────────────────┘               └──────────────────┘           └──────────────────┘
│                                                                              │
│  Key Files:                         Key Files:                    Key Files: │
│  • client/src/lib/api.ts           • temp/TempCorsConfig.java    • schema.sql│
│  • client/src/components/          • temp/TempAuthController.java            │
│    LoginPage.tsx                   • application.properties                  │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## Quick Start

### 1. Start MySQL Database (Port 3306)
```powershell
net start MySQL80
Run SOURCE src/main/resources/db/schema.sql;
```

### 2. Start Backend (Port 8080)
```powershell
cd D:\GitHub\team-project-group-7
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
.\mvnw spring-boot:run
```

### 3. Start Frontend (Port 3000)
```powershell
cd D:\GitHub\team-project-group-7\client
npm install
npm run dev
```

### 4. Open Application
- Frontend: http://localhost:3000
- Backend Health Check: http://localhost:8080/api/health/full

## Documentation

| Document | Description |
|----------|-------------|
| [ARCHITECTURE.md](ARCHITECTURE.md) | Complete system architecture and data flow |
| [DATABASE_SETUP.md](DATABASE_SETUP.md) | MySQL database setup instructions |
| [client/README.md](client/README.md) | Frontend documentation |
| [temp/README.md](src/main/java/com/rentmate/temp/README.md) | Integration files documentation |

---

## Team Project Group 7

## Members
* Dang Trung Hieu (s3911594)
* Nguyen Phan Nam (s3873792)
* Luong Anh Huy (s3979199)
* Pham Le Quang Minh (s4053410)
* Tran Kiem Phuc (s3927187)

## Records
* GitHub repository: https://github.com/RMIT-SEPT-2025/team-project-group-7
* GitHub Project Board: https://github.com/orgs/RMIT-SEPT-2025/projects/58

See [Instructions](INSTRUCTIONS.md)