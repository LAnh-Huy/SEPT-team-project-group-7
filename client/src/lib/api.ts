/**
 * =============================================================================
 * API CONFIGURATION - FRONTEND TO BACKEND CONNECTION
 * =============================================================================
 * 
 * This file is the PRIMARY CONNECTION POINT between the Frontend and Backend.
 * 
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │                      CONNECTION ARCHITECTURE                            │
 * ├─────────────────────────────────────────────────────────────────────────┤
 * │                                                                         │
 * │   FRONTEND (this file)          BACKEND                  DATABASE       │
 * │   ──────────────────          ─────────                ──────────       │
 * │   React App                   Spring Boot              MySQL            │
 * │   localhost:3000              localhost:8080           localhost:3306   │
 * │                                                                         │
 * │   ┌─────────────┐   HTTP      ┌─────────────┐   JDBC   ┌───────────┐   │
 * │   │  api.ts     │ ─────────►  │ Controllers │ ───────► │ Tables    │   │
 * │   │  (fetch)    │   JSON      │ (REST API)  │   SQL    │           │   │
 * │   └─────────────┘             └─────────────┘          └───────────┘   │
 * │         │                           │                        │          │
 * │         │                           │                        │          │
 * │         ▼                           ▼                        ▼          │
 * │   LoginPage.tsx              TempAuthController        users table      │
 * │   calls api.auth.login()     receives POST request     stores user      │
 * │                                                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 * 
 * HOW IT WORKS:
 * 1. Frontend components import this file: import { api } from '@/lib/api'
 * 2. Components call API methods: await api.auth.login(email, password)
 * 3. This file makes HTTP requests to: http://localhost:8080/api/...
 * 4. Backend receives request (TempAuthController.java)
 * 5. Backend queries database (UserRepository.java)
 * 6. Backend returns JSON response
 * 7. This file parses response and returns to component
 * 
 * RELATED FILES:
 * - Backend CORS config: src/main/java/com/rentmate/temp/TempCorsConfig.java
 * - Backend Auth API: src/main/java/com/rentmate/temp/TempAuthController.java
 * - Backend Health API: src/main/java/com/rentmate/temp/HealthController.java
 * - Database config: src/main/resources/application.properties
 * 
 * @author RentMate Team
 */

// =============================================================================
// CONFIGURATION
// =============================================================================

/**
 * Backend API base URL.
 * In development, this points to the Spring Boot server on port 8080.
 * 
 * TODO: For production, use environment variable:
 * const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';
 */
export const API_BASE_URL = 'http://localhost:8080';

/**
 * API endpoints configuration.
 * Central location for all endpoint paths.
 */
export const ENDPOINTS = {
  // Health check endpoints
  health: {
    check: '/api/health',
    full: '/api/health/full',
  },
  // Authentication endpoints
  auth: {
    login: '/api/auth/login',
    register: '/api/auth/register',
    logout: '/api/auth/logout',
  },
  // User endpoints (for future use)
  users: {
    profile: '/api/users/profile',
    update: '/api/users/update',
  },
  // Property endpoints (for future use)
  properties: {
    list: '/api/properties',
    search: '/api/properties/search',
  },
  // Tenant endpoints (for future use)
  tenant: {
    dashboard: '/api/tenant/dashboard',
    maintenance: '/api/tenant/maintenance',
  },
  // Landlord endpoints (for future use)
  landlord: {
    dashboard: '/api/landlord/dashboard',
    properties: '/api/landlord/properties',
  },
  // Property Manager endpoints (for future use)
  propertyManager: {
    dashboard: '/api/property-manager/dashboard',
  },
} as const;

// =============================================================================
// TYPES
// =============================================================================

/**
 * User object returned from the API.
 */
export interface ApiUser {
  id: string;
  email: string;
  name: string;
  firstName?: string;
  lastName?: string;
  role: 'tenant' | 'landlord' | 'property-manager' | 'admin';
}

/**
 * Standard API response structure.
 */
export interface ApiResponse<T = unknown> {
  success: boolean;
  message?: string;
  data?: T;
  user?: ApiUser;
  error?: string;
}

/**
 * Login request payload.
 */
export interface LoginRequest {
  email: string;
  password: string;
  role?: string;
}

/**
 * Registration request payload.
 */
export interface RegisterRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phoneNumber?: string;
  role: string;
}

/**
 * Health check response.
 */
export interface HealthResponse {
  status: string;
  service: string;
  timestamp: string;
  port?: number;
  database?: {
    status: string;
    database?: string;
    version?: string;
    url?: string;
    error?: string;
  };
  endpoints?: {
    frontend: string;
    backend: string;
    database: string;
  };
}

// =============================================================================
// HTTP CLIENT
// =============================================================================

/**
 * Base fetch function with error handling and common configuration.
 * 
 * @param endpoint - API endpoint path (e.g., '/api/auth/login')
 * @param options - Fetch options
 * @returns Parsed JSON response
 * @throws Error if request fails
 */
async function fetchApi<T>(
  endpoint: string,
  options: RequestInit = {}
): Promise<T> {
  const url = `${API_BASE_URL}${endpoint}`;
  
  // Default headers
  const headers: HeadersInit = {
    'Content-Type': 'application/json',
    ...options.headers,
  };

  // Add auth token if available (for future JWT implementation)
  const token = localStorage.getItem('authToken');
  if (token) {
    (headers as Record<string, string>)['Authorization'] = `Bearer ${token}`;
  }

  try {
    const response = await fetch(url, {
      ...options,
      headers,
      // Include credentials for cookie-based auth
      credentials: 'include',
    });

    // Parse JSON response
    const data = await response.json();

    // Handle non-OK responses
    if (!response.ok) {
      throw new Error(data.message || `HTTP error! status: ${response.status}`);
    }

    return data as T;
  } catch (error) {
    // Handle network errors
    if (error instanceof TypeError && error.message === 'Failed to fetch') {
      throw new Error(
        'Unable to connect to server. Please ensure the backend is running on port 8080.'
      );
    }
    throw error;
  }
}

// =============================================================================
// API METHODS
// =============================================================================

/**
 * API object with all available methods organized by domain.
 */
export const api = {
  /**
   * Health check methods - verify backend connectivity.
   */
  health: {
    /**
     * Basic health check.
     * @returns Health status
     */
    check: async (): Promise<HealthResponse> => {
      return fetchApi<HealthResponse>(ENDPOINTS.health.check);
    },

    /**
     * Full health check including database status.
     * @returns Detailed health information
     */
    full: async (): Promise<HealthResponse> => {
      return fetchApi<HealthResponse>(ENDPOINTS.health.full);
    },
  },

  /**
   * Authentication methods.
   */
  auth: {
    /**
     * Login with email and password.
     * 
     * @param email - User's email address
     * @param password - User's password
     * @param role - User's role (optional, for frontend compatibility)
     * @returns Login response with user data
     */
    login: async (
      email: string,
      password: string,
      role?: string
    ): Promise<ApiResponse<ApiUser>> => {
      const response = await fetchApi<ApiResponse<ApiUser>>(
        ENDPOINTS.auth.login,
        {
          method: 'POST',
          body: JSON.stringify({ email, password, role }),
        }
      );

      // Store token if provided (for future JWT implementation)
      // if (response.token) {
      //   localStorage.setItem('authToken', response.token);
      // }

      return response;
    },

    /**
     * Register a new user account.
     * 
     * @param data - Registration data
     * @returns Registration response
     */
    register: async (data: RegisterRequest): Promise<ApiResponse<ApiUser>> => {
      return fetchApi<ApiResponse<ApiUser>>(ENDPOINTS.auth.register, {
        method: 'POST',
        body: JSON.stringify(data),
      });
    },

    /**
     * Logout the current user.
     * Clears local storage and calls logout endpoint.
     */
    logout: async (): Promise<void> => {
      localStorage.removeItem('authToken');
      try {
        await fetchApi(ENDPOINTS.auth.logout, { method: 'POST' });
      } catch {
        // Ignore logout errors - user is logged out locally anyway
      }
    },
  },

  /**
   * User profile methods (placeholder for future implementation).
   */
  users: {
    /**
     * Get current user's profile.
     */
    getProfile: async (): Promise<ApiResponse<ApiUser>> => {
      return fetchApi<ApiResponse<ApiUser>>(ENDPOINTS.users.profile);
    },
  },
};

// =============================================================================
// UTILITY FUNCTIONS
// =============================================================================

/**
 * Check if the backend is reachable.
 * Useful for showing connection status in the UI.
 * 
 * @returns true if backend is reachable, false otherwise
 */
export async function isBackendAvailable(): Promise<boolean> {
  try {
    await api.health.check();
    return true;
  } catch {
    return false;
  }
}

/**
 * Get full backend status including database.
 * 
 * @returns Object with backend and database status
 */
export async function getSystemStatus(): Promise<{
  backend: boolean;
  database: boolean;
  details?: HealthResponse;
}> {
  try {
    const health = await api.health.full();
    return {
      backend: health.status === 'OK',
      database: health.database?.status === 'CONNECTED',
      details: health,
    };
  } catch {
    return {
      backend: false,
      database: false,
    };
  }
}

// Default export
export default api;
