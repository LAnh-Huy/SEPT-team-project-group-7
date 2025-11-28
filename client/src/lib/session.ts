/**
 * =============================================================================
 * SESSION MANAGEMENT
 * =============================================================================
 * 
 * Handles user session persistence using localStorage.
 * Allows users to stay logged in across page reloads.
 * 
 * =============================================================================
 */

import { User } from '../constants/user';

const SESSION_KEY = 'rentmate_user_session';
const TOKEN_KEY = 'authToken';

/**
 * Save user session to localStorage
 */
export function saveSession(user: User): void {
  try {
    localStorage.setItem(SESSION_KEY, JSON.stringify(user));
  } catch (error) {
    console.error('Failed to save session:', error);
  }
}

/**
 * Load user session from localStorage
 */
export function loadSession(): User | null {
  try {
    const stored = localStorage.getItem(SESSION_KEY);
    if (stored) {
      return JSON.parse(stored) as User;
    }
  } catch (error) {
    console.error('Failed to load session:', error);
    clearSession();
  }
  return null;
}

/**
 * Clear user session from localStorage
 */
export function clearSession(): void {
  try {
    localStorage.removeItem(SESSION_KEY);
    localStorage.removeItem(TOKEN_KEY);
  } catch (error) {
    console.error('Failed to clear session:', error);
  }
}

/**
 * Check if a valid session exists
 */
export function hasSession(): boolean {
  return loadSession() !== null;
}
