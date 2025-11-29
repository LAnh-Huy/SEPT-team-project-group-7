import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Button } from './ui/button';
import { Input } from './ui/input';
import { Label } from './ui/label';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from './ui/select';
import { AlertCircle, CheckCircle2, Home, Loader2 } from 'lucide-react';
import { User, UserRole } from '../constants/user';
// ============================================================================
// FRONTEND → BACKEND CONNECTION
// ============================================================================
// The 'api' object is imported from lib/api.ts
// It contains methods to call the backend REST API on http://localhost:8080
// 
// Example: api.auth.login() → POST http://localhost:8080/api/auth/login
//          api.health.full() → GET http://localhost:8080/api/health/full
// ============================================================================
import { api, isBackendAvailable } from '../lib/api';

/**
 * =============================================================================
 * LOGIN PAGE - FRONTEND COMPONENT THAT CALLS BACKEND API
 * =============================================================================
 * 
 * This component demonstrates the Frontend → Backend connection:
 * 
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │                         LOGIN FLOW                                      │
 * ├─────────────────────────────────────────────────────────────────────────┤
 * │                                                                         │
 * │   1. User enters email/password and clicks "Sign In"                    │
 * │                        │                                                │
 * │                        ▼                                                │
 * │   2. handleSubmit() calls api.auth.login(email, password, role)         │
 * │                        │                                                │
 * │                        ▼                                                │
 * │   3. api.ts sends HTTP POST to http://localhost:8080/api/auth/login     │
 * │                        │                                                │
 * │                        ▼                                                │
 * │   4. Backend (TempAuthController.java) receives request                 │
 * │                        │                                                │
 * │                        ▼                                                │
 * │   5. Backend queries MySQL database for user                            │
 * │                        │                                                │
 * │                        ▼                                                │
 * │   6. Backend returns JSON: { success: true, user: {...} }               │
 * │                        │                                                │
 * │                        ▼                                                │
 * │   7. LoginPage receives response and calls onLogin(user)                │
 * │                        │                                                │
 * │                        ▼                                                │
 * │   8. App.tsx shows the appropriate dashboard                            │
 * │                                                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 * 
 * RELATED BACKEND FILES:
 * - TempAuthController.java - Handles the /api/auth/login endpoint
 * - TempCorsConfig.java - Allows this frontend to call the backend
 * - UserRepository.java - Queries the MySQL database
 * 
 * @author RentMate Team
 */

type BackendStatus = 'checking' | 'online' | 'offline';

interface LoginPageProps {
  onLogin: (user: User) => void;
}

export function LoginPage({ onLogin }: LoginPageProps) {
  // Form state
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [selectedRole, setSelectedRole] = useState<UserRole | null>(null);
  const [backendStatus, setBackendStatus] = useState<BackendStatus>('checking');
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  useEffect(() => {
      let mounted = true;

      async function checkBackend() {
        try {
          const available = await isBackendAvailable();
          if (mounted) {
            setBackendStatus(available ? 'online' : 'offline');
          }
        } catch {
          if (mounted) {
            setBackendStatus('offline');
          }
        }
      }

      checkBackend();

      return () => {
        mounted = false;
      };
    }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    // Validate form inputs
    if (!email || !password || !selectedRole) {
      setError('Please fill in all fields');
      return;
    }

    setIsLoading(true);
    setError(null);

    try {
      // Attempt to login via backend API
      const response = await api.auth.login(email, password, selectedRole);

      if (response.success && response.user) {
        // Login successful - use data from backend
        const user: User = {
          id: response.user.id,
          name: response.user.name,
          email: response.user.email,
          role: response.user.role as UserRole
        };
        onLogin(user);
      } else {
        // Login failed - show error message
        setError(response.message || 'Login failed. Please check your credentials.');
      }
    } catch (err) {
      // Handle connection errors
      console.warn('Backend login failed, using mock login:', err);

      // Fallback to mock login for development when backend is unavailable
      if (backendStatus === 'offline') {
        // Mock login - allows frontend development without backend
        const user: User = {
          id: '1',
          name: email.split('@')[0],
          email: email,
          role: selectedRole
        };
        onLogin(user);
      } else {
        setError(err instanceof Error ? err.message : 'Login failed. Please try again.');
      }
    } finally {
      setIsLoading(false);
    }
    

  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-indigo-50 flex items-center justify-center p-4">
      <Card className="w-full max-w-md">
        <CardHeader className="space-y-4 text-center">
          <div className="mx-auto w-12 h-12 bg-blue-600 rounded-xl flex items-center justify-center">
            <Home className="w-6 h-6 text-white" />
          </div>
          <CardTitle className="text-3xl">Welcome to RentMate</CardTitle>
          <CardDescription>
            Smart Rental Property Management System
          </CardDescription>

          {/* Backend Status Indicator */}
          <div className="flex items-center justify-center gap-2 text-sm">
            {backendStatus === 'checking' && (
              <>
                <Loader2 className="w-4 h-4 animate-spin text-gray-500" />
                <span className="text-gray-500">Checking server...</span>
              </>
            )}
            {backendStatus === 'online' && (
              <>
                <CheckCircle2 className="w-4 h-4 text-green-500" />
                <span className="text-green-600">Server connected</span>
              </>
            )}
            {backendStatus === 'offline' && (
              <>
                <AlertCircle className="w-4 h-4 text-yellow-500" />
                <span className="text-yellow-600">Server offline (demo mode)</span>
              </>
            )}
          </div>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit} className="space-y-4">
            {/* Error Message */}
            {error && (
              <div className="p-3 rounded-md bg-red-50 border border-red-200 flex items-center gap-2">
                <AlertCircle className="w-4 h-4 text-red-500 flex-shrink-0" />
                <span className="text-sm text-red-600">{error}</span>
              </div>
            )}

            <div className="space-y-2">
              <Label htmlFor="email">Email</Label>
              <Input
                id="email"
                type="email"
                placeholder="Enter your email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                disabled={isLoading}
                required
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="password">Password</Label>
              <Input
                id="password"
                type="password"
                placeholder="Enter your password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                disabled={isLoading}
                required
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="role">Login As</Label>
              <Select value={selectedRole || ''} onValueChange={(value: string) => setSelectedRole(value as UserRole)}>
                <SelectTrigger id="role">
                  <SelectValue placeholder="Select your role" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="tenant">Tenant</SelectItem>
                  <SelectItem value="landlord">Landlord</SelectItem>
                  <SelectItem value="property-manager">Property Manager</SelectItem>
                  <SelectItem value="admin">Admin</SelectItem>
                </SelectContent>
              </Select>
            </div>

            <Button type="submit" className="w-full" disabled={isLoading}>
              {isLoading ? (
                <>
                  <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                  Signing in...
                </>
              ) : (
                'Sign In'
              )}
            </Button>
          </form>

          <div className="mt-6 text-center text-sm text-gray-600">
            {backendStatus === 'online' ? (
              <p>Use your registered email and password to login</p>
            ) : (
              <p>Demo mode: Any email/password with role selection</p>
            )}
          </div>

          <div className="mt-4 text-center">
            <span className="text-sm text-gray-600">Don't have an account? </span>
            <Link 
              to="/signup" 
              className="text-sm text-blue-600 hover:text-blue-800 hover:underline font-medium"
            >
              Sign Up
            </Link>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
