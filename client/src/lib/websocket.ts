/**
 * =============================================================================
 * WEBSOCKET SERVICE FOR REAL-TIME MESSAGING
 * =============================================================================
 * 
 * Handles WebSocket connections for real-time message updates.
 * Falls back to polling if WebSocket is not available.
 * 
 * =============================================================================
 */

import { API_BASE_URL } from './api';

type MessageHandler = (data: any) => void;

class WebSocketService {
  private ws: WebSocket | null = null;
  private messageHandlers: Set<MessageHandler> = new Set();
  private reconnectAttempts = 0;
  private maxReconnectAttempts = 5;
  private reconnectDelay = 3000;
  private userEmail: string | null = null;
  private isConnecting = false;

  /**
   * Connect to WebSocket server
   */
  connect(userEmail: string): void {
    if (this.isConnecting || (this.ws && this.ws.readyState === WebSocket.OPEN)) {
      return;
    }

    this.userEmail = userEmail;
    this.isConnecting = true;

    try {
      // Convert http to ws protocol
      const wsUrl = API_BASE_URL.replace('http', 'ws') + '/ws/messages?email=' + encodeURIComponent(userEmail);
      this.ws = new WebSocket(wsUrl);

      this.ws.onopen = () => {
        console.log('WebSocket connected');
        this.reconnectAttempts = 0;
        this.isConnecting = false;
      };

      this.ws.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data);
          this.notifyHandlers(data);
        } catch (error) {
          console.error('Failed to parse WebSocket message:', error);
        }
      };

      this.ws.onclose = () => {
        console.log('WebSocket disconnected');
        this.isConnecting = false;
        this.attemptReconnect();
      };

      this.ws.onerror = (error) => {
        console.error('WebSocket error:', error);
        this.isConnecting = false;
      };
    } catch (error) {
      console.error('Failed to create WebSocket:', error);
      this.isConnecting = false;
    }
  }

  /**
   * Disconnect from WebSocket server
   */
  disconnect(): void {
    if (this.ws) {
      this.ws.close();
      this.ws = null;
    }
    this.userEmail = null;
    this.reconnectAttempts = this.maxReconnectAttempts; // Prevent reconnection
  }

  /**
   * Attempt to reconnect after disconnection
   */
  private attemptReconnect(): void {
    if (this.reconnectAttempts >= this.maxReconnectAttempts || !this.userEmail) {
      return;
    }

    this.reconnectAttempts++;
    console.log(`Attempting to reconnect (${this.reconnectAttempts}/${this.maxReconnectAttempts})...`);

    setTimeout(() => {
      if (this.userEmail) {
        this.connect(this.userEmail);
      }
    }, this.reconnectDelay);
  }

  /**
   * Subscribe to message updates
   */
  subscribe(handler: MessageHandler): () => void {
    this.messageHandlers.add(handler);
    return () => {
      this.messageHandlers.delete(handler);
    };
  }

  /**
   * Notify all handlers of new message
   */
  private notifyHandlers(data: any): void {
    this.messageHandlers.forEach(handler => {
      try {
        handler(data);
      } catch (error) {
        console.error('Error in message handler:', error);
      }
    });
  }

  /**
   * Check if connected
   */
  isConnected(): boolean {
    return this.ws !== null && this.ws.readyState === WebSocket.OPEN;
  }
}

// Singleton instance
export const webSocketService = new WebSocketService();

/**
 * =============================================================================
 * POLLING SERVICE (FALLBACK)
 * =============================================================================
 * 
 * Polls for new messages when WebSocket is not available.
 * 
 * =============================================================================
 */

class PollingService {
  private intervalId: NodeJS.Timeout | null = null;
  private handlers: Set<MessageHandler> = new Set();
  private userEmail: string | null = null;
  private pollInterval = 5000; // 5 seconds
  private lastCheckTime: string | null = null;

  /**
   * Start polling for messages
   */
  start(userEmail: string, fetchMessages: () => Promise<any[]>): void {
    this.userEmail = userEmail;
    this.stop(); // Clear any existing interval

    const poll = async () => {
      try {
        const messages = await fetchMessages();
        // Notify handlers with new messages
        this.handlers.forEach(handler => handler({ type: 'messages', data: messages }));
      } catch (error) {
        console.error('Polling error:', error);
      }
    };

    // Initial poll
    poll();

    // Set up interval
    this.intervalId = setInterval(poll, this.pollInterval);
  }

  /**
   * Stop polling
   */
  stop(): void {
    if (this.intervalId) {
      clearInterval(this.intervalId);
      this.intervalId = null;
    }
  }

  /**
   * Subscribe to updates
   */
  subscribe(handler: MessageHandler): () => void {
    this.handlers.add(handler);
    return () => {
      this.handlers.delete(handler);
    };
  }
}

export const pollingService = new PollingService();
