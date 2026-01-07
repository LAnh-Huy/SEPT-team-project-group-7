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
 * const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://3.104.89.222:8080';
 */
export const API_BASE_URL = 'http://127.0.0.1:8080';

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
  // Admin endpoints
  admin: {
    users: {
      list: '/api/user/admin/all',
      get: (userId: number) => `/api/user/admin/${userId}`,
      update: (userId: number) => `/api/user/admin/${userId}`,
      delete: (userId: number) => `/api/user/admin/${userId}`,
    },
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
  // Maintenance endpoints
  maintenance: {
    base: '/api/maintenance',
    tenant: '/api/maintenance/tenant',
    landlord: '/api/maintenance/landlord',
    all: '/api/maintenance/all',
    property: (propertyId: number) => `/api/maintenance/property/${propertyId}`,
    single: (requestId: number) => `/api/maintenance/${requestId}`,
    status: (requestId: number) => `/api/maintenance/${requestId}/status`,
    notes: (requestId: number) => `/api/maintenance/${requestId}/notes`,
    cancel: (requestId: number) => `/api/maintenance/${requestId}/cancel`,
    highPriority: '/api/maintenance/landlord/high-priority',
    pendingCount: '/api/maintenance/landlord/pending-count',
  },
  // Message endpoints
  messages: {
    send: '/api/messages',
    inbox: '/api/messages/inbox',
    sent: '/api/messages/sent',
    conversations: '/api/messages/conversations',
    conversation: '/api/messages/conversation',
    all: '/api/messages/all',
    unread: '/api/messages/unread',
    unreadCount: '/api/messages/unread/count',
    markAsRead: (messageId: number) => `/api/messages/${messageId}/read`,
    markConversationAsRead: '/api/messages/conversation/read',
    single: (messageId: number) => `/api/messages/${messageId}`,
    delete: (messageId: number) => `/api/messages/${messageId}`,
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
 * Message attachment DTO from backend.
 */
export interface MessageAttachmentDTO {
  attachmentId: number;
  messageId: number;
  fileName: string;
  filePath: string;
  fileType: string;
  fileSize: number;
  uploadedAt: string;
  isImage: boolean;
}

/**
 * Message DTO from backend.
 */
export interface MessageDTO {
  messageId: number;
  senderId: number;
  senderName: string;
  senderEmail: string;
  senderType: string;
  receiverId: number;
  receiverName: string;
  receiverEmail: string;
  receiverType: string;
  propertyId?: number;
  propertyAddress?: string;
  subject: string;
  messageBody: string;
  isRead: boolean;
  readAt?: string;
  sentAt: string;
  attachments?: MessageAttachmentDTO[];
}

/**
 * Conversation DTO for inbox view.
 */
export interface ConversationDTO {
  partnerId: number;
  partnerName: string;
  partnerEmail: string;
  partnerType: string;
  lastMessageSubject: string;
  lastMessagePreview: string;
  lastMessageAt: string;
  unreadCount: number;
  hasUnread: boolean;
}

/**
 * Maintenance Request DTO from backend.
 */
export interface MaintenanceRequestDTO {
  requestId: number;
  propertyId: number;
  propertyName: string;
  propertyAddress: string;
  tenantId: number;
  tenantName: string;
  tenantEmail: string;
  landlordId: number;
  landlordName: string;
  landlordEmail: string;
  assignedToId?: number;
  assignedToName?: string;
  title: string;
  description: string;
  priority: string;
  category: string;
  status: string;
  notes?: string;
  submittedDate?: string;
  startedDate?: string;
  completedDate?: string;
  createdAt: string;
  updatedAt: string;
}

/**
 * Create maintenance request payload.
 */
export interface CreateMaintenanceRequestDTO {
  propertyId: number;
  title: string;
  description: string;
  priority?: string;
  category?: string;
}

/**
 * Update maintenance status payload.
 */
export interface UpdateMaintenanceStatusDTO {
  status?: string;
  assignedToId?: number;
  notes?: string;
}

/**
 * Send message request payload.
 */
export interface SendMessageRequest {
  receiverEmail: string;
  propertyId?: number;
  subject: string;
  messageBody: string;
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

/**
 * Property DTO from backend.
 */
export interface PropertyDTO {
  propertyId: number;
  landlordId: number;
  landlordName?: string;
  landlordEmail?: string;
  propertyManagerId?: number;
  propertyManagerName?: string;
  propertyManagerEmail?: string;
  propertyName: string;
  propertyType: string;
  addressLine1: string;
  addressLine2?: string;
  city: string;
  stateProvince: string;
  postalCode: string;
  country: string;
  fullAddress: string;
  latitude?: number;
  longitude?: number;
  description?: string;
  numberOfBedrooms: number;
  numberOfBathrooms: number;
  squareFootage?: number;
  monthlyRent: number;
  securityDeposit?: number;
  availabilityStatus: string;
  availableFrom?: string;
  isActive: boolean;
  primaryImageUrl?: string;
  images: PropertyImageDTO[];
  createdAt: string;
  updatedAt: string;
}

/**
 * Property Image DTO from backend.
 */
export interface PropertyImageDTO {
  imageId: number;
  propertyId: number;
  imageUrl: string;
  imageDescription?: string;
  displayOrder: number;
  isPrimary: boolean;
  uploadedAt: string;
}

/**
 * Create property request payload.
 */
export interface CreatePropertyRequest {
  propertyName: string;
  propertyType: string;
  addressLine1: string;
  addressLine2?: string;
  city: string;
  stateProvince: string;
  postalCode: string;
  country?: string;
  latitude?: number;
  longitude?: number;
  description?: string;
  numberOfBedrooms: number;
  numberOfBathrooms: number;
  squareFootage?: number;
  monthlyRent: number;
  securityDeposit?: number;
  availableFrom?: string;
  primaryImageUrl?: string;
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

    /**
     * Get all property managers (for landlords to assign to properties).
     */
    getPropertyManagers: async (): Promise<{ id: number; email: string; firstName: string; lastName: string; name: string }[]> => {
      return fetchApi<{ id: number; email: string; firstName: string; lastName: string; name: string }[]>('/user/property-managers');
    },
  },

  /**
   * Messaging methods - send and receive messages between users.
   */
  messages: {
    /**
     * Send a new message.
     * @param senderEmail - Email of the user sending the message
     * @param data - Message data
     */
    send: async (senderEmail: string, data: SendMessageRequest): Promise<MessageDTO> => {
      return fetchApi<MessageDTO>(`${ENDPOINTS.messages.send}?senderEmail=${encodeURIComponent(senderEmail)}`, {
        method: 'POST',
        body: JSON.stringify(data),
      });
    },

    /**
     * Get inbox messages (received).
     * @param email - User email
     */
    getInbox: async (email: string): Promise<MessageDTO[]> => {
      return fetchApi<MessageDTO[]>(`${ENDPOINTS.messages.inbox}?email=${encodeURIComponent(email)}`);
    },

    /**
     * Get sent messages.
     * @param email - User email
     */
    getSent: async (email: string): Promise<MessageDTO[]> => {
      return fetchApi<MessageDTO[]>(`${ENDPOINTS.messages.sent}?email=${encodeURIComponent(email)}`);
    },

    /**
     * Get all conversations for inbox view.
     * @param email - User email
     */
    getConversations: async (email: string): Promise<ConversationDTO[]> => {
      return fetchApi<ConversationDTO[]>(`${ENDPOINTS.messages.conversations}?email=${encodeURIComponent(email)}`);
    },

    /**
     * Get conversation thread between two users.
     * @param email - Current user email
     * @param partnerEmail - Partner user email
     */
    getConversation: async (email: string, partnerEmail: string): Promise<MessageDTO[]> => {
      return fetchApi<MessageDTO[]>(`${ENDPOINTS.messages.conversation}?email=${encodeURIComponent(email)}&partnerEmail=${encodeURIComponent(partnerEmail)}`);
    },

    /**
     * Get all messages for a user (inbox + sent).
     * @param email - User email
     */
    getAll: async (email: string): Promise<MessageDTO[]> => {
      return fetchApi<MessageDTO[]>(`${ENDPOINTS.messages.all}?email=${encodeURIComponent(email)}`);
    },

    /**
     * Get unread messages.
     * @param email - User email
     */
    getUnread: async (email: string): Promise<MessageDTO[]> => {
      return fetchApi<MessageDTO[]>(`${ENDPOINTS.messages.unread}?email=${encodeURIComponent(email)}`);
    },

    /**
     * Get count of unread messages.
     * @param email - User email
     */
    getUnreadCount: async (email: string): Promise<{ unreadCount: number }> => {
      return fetchApi<{ unreadCount: number }>(`${ENDPOINTS.messages.unreadCount}?email=${encodeURIComponent(email)}`);
    },

    /**
     * Mark a message as read.
     * @param messageId - Message ID
     * @param email - User email (receiver)
     */
    markAsRead: async (messageId: number, email: string): Promise<MessageDTO> => {
      return fetchApi<MessageDTO>(`${ENDPOINTS.messages.markAsRead(messageId)}?email=${encodeURIComponent(email)}`, {
        method: 'PUT',
      });
    },

    /**
     * Mark all messages in a conversation as read.
     * @param email - Current user email
     * @param partnerEmail - Partner user email
     */
    markConversationAsRead: async (email: string, partnerEmail: string): Promise<{ markedAsRead: number; message: string }> => {
      return fetchApi<{ markedAsRead: number; message: string }>(`${ENDPOINTS.messages.markConversationAsRead}?email=${encodeURIComponent(email)}&partnerEmail=${encodeURIComponent(partnerEmail)}`, {
        method: 'PUT',
      });
    },

    /**
     * Get a single message by ID.
     * @param messageId - Message ID
     */
    getById: async (messageId: number): Promise<MessageDTO> => {
      return fetchApi<MessageDTO>(ENDPOINTS.messages.single(messageId));
    },

    /**
     * Delete a message.
     * @param messageId - Message ID
     * @param email - User email (for authorization)
     */
    delete: async (messageId: number, email: string): Promise<{ message: string }> => {
      return fetchApi<{ message: string }>(`${ENDPOINTS.messages.delete(messageId)}?email=${encodeURIComponent(email)}`, {
        method: 'DELETE',
      });
    },

    /**
     * Send a message with file attachments.
     * Uses multipart/form-data to upload files along with message.
     * @param senderEmail - Email of the sender
     * @param receiverEmail - Email of the receiver
     * @param subject - Message subject
     * @param messageBody - Message body
     * @param files - Optional array of files to attach
     * @param propertyId - Optional property ID for context
     */
    sendWithAttachments: async (
      senderEmail: string,
      receiverEmail: string,
      subject: string,
      messageBody: string,
      files?: File[],
      propertyId?: number
    ): Promise<MessageDTO> => {
      const formData = new FormData();
      formData.append('senderEmail', senderEmail);
      formData.append('receiverEmail', receiverEmail);
      formData.append('subject', subject);
      formData.append('messageBody', messageBody);
      if (propertyId) {
        formData.append('propertyId', propertyId.toString());
      }
      if (files && files.length > 0) {
        files.forEach(file => {
          formData.append('files', file);
        });
      }

      const response = await fetch(`${API_BASE_URL}/api/messages/with-attachments`, {
        method: 'POST',
        body: formData,
        credentials: 'include',
      });

      if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || error.error || 'Failed to send message');
      }

      return response.json();
    },

    /**
     * Upload attachments to an existing message.
     * @param messageId - The message ID to attach files to
     * @param files - Array of files to upload
     */
    uploadAttachments: async (messageId: number, files: File[]): Promise<{ success: boolean; attachments: MessageAttachmentDTO[] }> => {
      const formData = new FormData();
      files.forEach(file => {
        formData.append('files', file);
      });

      const response = await fetch(`${API_BASE_URL}/api/uploads/messages/${messageId}`, {
        method: 'POST',
        body: formData,
        credentials: 'include',
      });

      if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || error.error || 'Failed to upload attachments');
      }

      return response.json();
    },

    /**
     * Get attachments for a message.
     * @param messageId - The message ID
     */
    getAttachments: async (messageId: number): Promise<MessageAttachmentDTO[]> => {
      return fetchApi<MessageAttachmentDTO[]>(`/api/uploads/attachments/message/${messageId}`);
    },

    /**
     * Delete an attachment.
     * @param attachmentId - The attachment ID to delete
     */
    deleteAttachment: async (attachmentId: number): Promise<{ success: boolean; message: string }> => {
      return fetchApi<{ success: boolean; message: string }>(`/api/uploads/attachments/${attachmentId}`, {
        method: 'DELETE',
      });
    },
  },

  /**
   * Maintenance request methods - CRUD operations for maintenance requests.
   */
  maintenance: {
    /**
     * Create a new maintenance request (tenant).
     * @param email - Tenant email
     * @param data - Request data
     */
    create: async (email: string, data: CreateMaintenanceRequestDTO): Promise<MaintenanceRequestDTO> => {
      return fetchApi<MaintenanceRequestDTO>(`${ENDPOINTS.maintenance.base}?email=${encodeURIComponent(email)}`, {
        method: 'POST',
        body: JSON.stringify(data),
      });
    },

    /**
     * Get a single maintenance request by ID.
     * @param requestId - Request ID
     */
    getById: async (requestId: number): Promise<MaintenanceRequestDTO> => {
      return fetchApi<MaintenanceRequestDTO>(ENDPOINTS.maintenance.single(requestId));
    },

    /**
     * Get all maintenance requests for a tenant.
     * @param email - Tenant email
     */
    getTenantRequests: async (email: string): Promise<MaintenanceRequestDTO[]> => {
      return fetchApi<MaintenanceRequestDTO[]>(`${ENDPOINTS.maintenance.tenant}?email=${encodeURIComponent(email)}`);
    },

    /**
     * Get all maintenance requests for a landlord.
     * @param email - Landlord email
     */
    getLandlordRequests: async (email: string): Promise<MaintenanceRequestDTO[]> => {
      return fetchApi<MaintenanceRequestDTO[]>(`${ENDPOINTS.maintenance.landlord}?email=${encodeURIComponent(email)}`);
    },

    /**
     * Get all maintenance requests for a property.
     * @param propertyId - Property ID
     */
    getByProperty: async (propertyId: number): Promise<MaintenanceRequestDTO[]> => {
      return fetchApi<MaintenanceRequestDTO[]>(ENDPOINTS.maintenance.property(propertyId));
    },

    /**
     * Get all maintenance requests (admin/property manager).
     */
    getAll: async (): Promise<MaintenanceRequestDTO[]> => {
      return fetchApi<MaintenanceRequestDTO[]>(ENDPOINTS.maintenance.all);
    },

    /**
     * Update maintenance request status.
     * @param requestId - Request ID
     * @param email - User email (landlord/property manager)
     * @param data - Status update data
     */
    updateStatus: async (requestId: number, email: string, data: UpdateMaintenanceStatusDTO): Promise<MaintenanceRequestDTO> => {
      return fetchApi<MaintenanceRequestDTO>(`${ENDPOINTS.maintenance.status(requestId)}?email=${encodeURIComponent(email)}`, {
        method: 'PUT',
        body: JSON.stringify(data),
      });
    },

    /**
     * Add notes to a maintenance request.
     * @param requestId - Request ID
     * @param email - User email
     * @param notes - Notes to add
     */
    addNotes: async (requestId: number, email: string, notes: string): Promise<MaintenanceRequestDTO> => {
      return fetchApi<MaintenanceRequestDTO>(`${ENDPOINTS.maintenance.notes(requestId)}?email=${encodeURIComponent(email)}`, {
        method: 'PUT',
        body: JSON.stringify({ notes }),
      });
    },

    /**
     * Cancel a maintenance request.
     * @param requestId - Request ID
     * @param email - User email
     */
    cancel: async (requestId: number, email: string): Promise<MaintenanceRequestDTO> => {
      return fetchApi<MaintenanceRequestDTO>(`${ENDPOINTS.maintenance.cancel(requestId)}?email=${encodeURIComponent(email)}`, {
        method: 'PUT',
      });
    },

    /**
     * Get high priority requests for a landlord.
     * @param email - Landlord email
     */
    getHighPriority: async (email: string): Promise<MaintenanceRequestDTO[]> => {
      return fetchApi<MaintenanceRequestDTO[]>(`${ENDPOINTS.maintenance.highPriority}?email=${encodeURIComponent(email)}`);
    },

    /**
     * Get count of pending requests for a landlord.
     * @param email - Landlord email
     */
    getPendingCount: async (email: string): Promise<{ count: number }> => {
      return fetchApi<{ count: number }>(`${ENDPOINTS.maintenance.pendingCount}?email=${encodeURIComponent(email)}`);
    },
  },

  /**
   * Property methods - CRUD operations for properties.
   */
  properties: {
    /**
     * Get all available properties (for tenants to browse).
     */
    getAvailable: async (): Promise<PropertyDTO[]> => {
      return fetchApi<PropertyDTO[]>('/api/properties/available');
    },

    /**
     * Get all properties.
     */
    getAll: async (): Promise<PropertyDTO[]> => {
      return fetchApi<PropertyDTO[]>('/api/properties/all');
    },

    /**
     * Get a property by ID.
     * @param id - Property ID
     */
    getById: async (id: number): Promise<PropertyDTO> => {
      return fetchApi<PropertyDTO>(`/api/properties/${id}`);
    },

    /**
     * Get properties by landlord ID.
     * @param landlordId - Landlord user ID
     */
    getByLandlordId: async (landlordId: number): Promise<PropertyDTO[]> => {
      return fetchApi<PropertyDTO[]>(`/api/properties/landlord/${landlordId}`);
    },

    /**
     * Get current user's properties (landlord).
     * @param email - Landlord email
     */
    getMyProperties: async (email: string): Promise<PropertyDTO[]> => {
      return fetchApi<PropertyDTO[]>('/api/properties/my-properties', {
        headers: { 'X-User-Email': email },
      });
    },

    /**
     * Get properties managed by the current property manager.
     * @param email - Property manager email
     */
    getManagedProperties: async (email: string): Promise<PropertyDTO[]> => {
      return fetchApi<PropertyDTO[]>('/api/properties/managed', {
        headers: { 'X-User-Email': email },
      });
    },

    /**
     * Create a new property.
     * @param email - Landlord email
     * @param data - Property data
     */
    create: async (email: string, data: CreatePropertyRequest): Promise<PropertyDTO> => {
      return fetchApi<PropertyDTO>('/api/properties', {
        method: 'POST',
        headers: { 'X-User-Email': email },
        body: JSON.stringify(data),
      });
    },

    /**
     * Update a property.
     * @param id - Property ID
     * @param email - Landlord email
     * @param data - Updated property data
     */
    update: async (id: number, email: string, data: CreatePropertyRequest): Promise<PropertyDTO> => {
      return fetchApi<PropertyDTO>(`/api/properties/${id}`, {
        method: 'PUT',
        headers: { 'X-User-Email': email },
        body: JSON.stringify(data),
      });
    },

    /**
     * Delete a property (soft delete).
     * @param id - Property ID
     * @param email - Landlord email
     */
    delete: async (id: number, email: string): Promise<{ message: string; propertyId: string }> => {
      return fetchApi<{ message: string; propertyId: string }>(`/api/properties/${id}`, {
        method: 'DELETE',
        headers: { 'X-User-Email': email },
      });
    },

    /**
     * Update property status.
     * @param id - Property ID
     * @param status - New status
     */
    updateStatus: async (id: number, status: string): Promise<PropertyDTO> => {
      return fetchApi<PropertyDTO>(`/api/properties/${id}/status`, {
        method: 'PATCH',
        body: JSON.stringify({ status }),
      });
    },

    /**
     * Update property active status.
     * @param id - Property ID
     * @param email - User email for authorization
     * @param isActive - New active status
     */
    updateActiveStatus: async (id: number, email: string, isActive: boolean): Promise<PropertyDTO> => {
      return fetchApi<PropertyDTO>(`/api/properties/${id}/active`, {
        method: 'PATCH',
        headers: { 'X-User-Email': email },
        body: JSON.stringify({ isActive }),
      });
    },

    /**
     * Search properties with filters.
     * @param filters - Search filters
     */
    search: async (filters: {
      city?: string;
      propertyType?: string;
      minBedrooms?: number;
      maxBedrooms?: number;
    }): Promise<PropertyDTO[]> => {
      const params = new URLSearchParams();
      if (filters.city) params.append('city', filters.city);
      if (filters.propertyType) params.append('propertyType', filters.propertyType);
      if (filters.minBedrooms) params.append('minBedrooms', filters.minBedrooms.toString());
      if (filters.maxBedrooms) params.append('maxBedrooms', filters.maxBedrooms.toString());
      return fetchApi<PropertyDTO[]>(`/api/properties/search?${params.toString()}`);
    },

    /**
     * Upload images for a property.
     * @param propertyId - Property ID
     * @param email - User email
     * @param images - Array of image files
     * @param primaryIndex - Index of the primary image (default 0)
     */
    uploadImages: async (
      propertyId: number, 
      email: string, 
      images: File[], 
      primaryIndex: number = 0
    ): Promise<{ message: string; images: PropertyImageDTO[] }> => {
      const formData = new FormData();
      images.forEach(image => formData.append('images', image));
      formData.append('primaryIndex', primaryIndex.toString());

      const response = await fetch(`${API_BASE_URL}/api/properties/${propertyId}/images`, {
        method: 'POST',
        headers: { 'X-User-Email': email },
        body: formData,
        credentials: 'include',
      });

      if (!response.ok) {
        const error = await response.json();
        throw new Error(error.error || 'Failed to upload images');
      }

      return response.json();
    },

    /**
     * Get images for a property.
     * @param propertyId - Property ID
     */
    getImages: async (propertyId: number): Promise<PropertyImageDTO[]> => {
      return fetchApi<PropertyImageDTO[]>(`/api/properties/${propertyId}/images`);
    },

    /**
     * Delete an image from a property.
     * @param propertyId - Property ID
     * @param imageId - Image ID
     * @param email - User email
     */
    deleteImage: async (propertyId: number, imageId: number, email: string): Promise<{ message: string }> => {
      return fetchApi<{ message: string }>(`/api/properties/${propertyId}/images/${imageId}`, {
        method: 'DELETE',
        headers: { 'X-User-Email': email },
      });
    },

    /**
     * Set an image as primary for a property.
     * @param propertyId - Property ID
     * @param imageId - Image ID
     * @param email - User email
     */
    setPrimaryImage: async (propertyId: number, imageId: number, email: string): Promise<{ message: string; image: PropertyImageDTO }> => {
      return fetchApi<{ message: string; image: PropertyImageDTO }>(`/api/properties/${propertyId}/images/${imageId}/primary`, {
        method: 'POST',
        headers: { 'X-User-Email': email },
      });
    },

    /**
     * Assign a property manager to a property.
     * Only landlords can assign managers.
     * @param propertyId - Property ID
     * @param email - Landlord email
     * @param managerId - Property manager user ID (null to unassign)
     */
    assignManager: async (propertyId: number, email: string, managerId: number | null): Promise<PropertyDTO> => {
      return fetchApi<PropertyDTO>(`/api/properties/${propertyId}/manager`, {
        method: 'PATCH',
        headers: { 'X-User-Email': email },
        body: JSON.stringify({ managerId }),
      });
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
