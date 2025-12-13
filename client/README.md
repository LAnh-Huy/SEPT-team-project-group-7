# RentMate Frontend

React-based frontend for the RentMate rental property management system.

## Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    FRONTEND CONNECTION TO BACKEND                           │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│   FRONTEND (This folder)              BACKEND                   DATABASE    │
│   http://localhost:3000               http://localhost:8080     :3306       │
│                                                                              │
│   ┌──────────────────┐   HTTP/JSON    ┌──────────────────┐                  │
│   │ src/lib/api.ts   │ ─────────────► │ TempAuthController│                 │
│   │ (API Client)     │                │ HealthController  │                 │
│   └────────┬─────────┘                └──────────────────┘                  │
│            │                                                                 │
│            │ imports                                                         │
│            ▼                                                                 │
│   ┌──────────────────┐                                                      │
│   │ LoginPage.tsx    │   Calls: api.auth.login(email, password)             │
│   │ App.tsx          │   Calls: api.health.check()                          │
│   └──────────────────┘                                                      │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

## Key Connection Files

| File | Purpose |
|------|---------|
| `src/lib/api.ts` | **Main API client** - Makes HTTP requests to backend on port 8080 |
| `src/components/LoginPage.tsx` | Login UI - Uses api.ts to authenticate users |
| `vite.config.ts` | Dev server config - Runs frontend on port 3000 |

## How Frontend Connects to Backend

1. **API Configuration** (`src/lib/api.ts`):
   ```typescript
   const API_BASE_URL = 'http://localhost:8080';  // Backend URL
   ```

2. **Making API Calls**:
   ```typescript
   import { api } from '@/lib/api';
   
   // Login
   const result = await api.auth.login(email, password, role);
   
   // Health check
   const health = await api.health.full();
   ```

3. **Backend Must Allow CORS**:
   - Backend file: `src/main/java/com/rentmate/temp/TempCorsConfig.java`
   - Allows requests from `http://localhost:3000`

## Running the Frontend

```powershell
# Install dependencies
npm install

# Start development server (port 3000)
npm run dev
```

## Prerequisites

- Node.js 18+ installed
- Backend running on port 8080
- MySQL database running on port 3306

## Project Structure

```
client/
├── src/
│   ├── lib/
│   │   └── api.ts              # ← API client (connects to backend)
│   ├── components/
│   │   ├── LoginPage.tsx       # ← Login page (uses api.ts)
│   │   ├── TenantDashboard.tsx
│   │   ├── LandlordDashboard.tsx
│   │   └── ui/                 # Reusable UI components
│   ├── App.tsx                 # Main app component
│   └── main.tsx                # Entry point
├── vite.config.ts              # Dev server config (port 3000)
└── package.json
```
