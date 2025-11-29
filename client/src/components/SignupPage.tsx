import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Button } from './ui/button';
import { Input } from './ui/input';
import { Label } from './ui/label';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from './ui/select';
import { AlertCircle, CheckCircle2, Home, Loader2, ArrowLeft } from 'lucide-react';
import { api, isBackendAvailable } from '../lib/api';

/**
 * =============================================================================
 * SIGNUP PAGE - USER REGISTRATION COMPONENT
 * =============================================================================
 * 
 * Allows new users to create accounts with the following roles:
 * - TENANT: Renters looking for properties
 * - LANDLORD: Property owners managing rentals
 * - PROPERTY_MANAGER: Professionals managing properties for landlords
 * 
 * Note: ADMIN accounts cannot be created through signup (security restriction)
 * 
 * Required fields:
 * - Email (unique)
 * - Password
 * - First Name
 * - Last Name
 * - User Type/Role
 * 
 * Optional fields:
 * - Phone Number
 * 
 * @author RentMate Team
 */

type BackendStatus = 'checking' | 'online' | 'offline';

interface SignupPageProps {
  onSignupSuccess?: () => void;
}

export function SignupPage({ onSignupSuccess }: SignupPageProps) {
  // Form state
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [phoneNumber, setPhoneNumber] = useState('');
  const [selectedRole, setSelectedRole] = useState<string>('');
  
  // UI state
  const [backendStatus, setBackendStatus] = useState<BackendStatus>('checking');
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  // Check backend status on mount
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

  // Validate form inputs
  const validateForm = (): string | null => {
    if (!email) return 'Email is required';
    if (!password) return 'Password is required';
    if (password.length < 6) return 'Password must be at least 6 characters';
    if (password !== confirmPassword) return 'Passwords do not match';
    if (!firstName) return 'First name is required';
    if (!lastName) return 'Last name is required';
    if (!selectedRole) return 'Please select a role';
    
    // Email format validation
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) return 'Please enter a valid email address';
    
    return null;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    // Validate form
    const validationError = validateForm();
    if (validationError) {
      setError(validationError);
      return;
    }

    setIsLoading(true);
    setError(null);
    setSuccess(null);

    try {
      // Check if backend is available
      if (backendStatus === 'offline') {
        setError('Server is offline. Please try again later.');
        setIsLoading(false);
        return;
      }

      // Call registration API
      const response = await api.auth.register({
        email,
        password,
        firstName,
        lastName,
        phoneNumber: phoneNumber || undefined,
        role: selectedRole
      });

      if (response.success) {
        setSuccess('Account created successfully! You can now login.');
        // Clear form
        setEmail('');
        setPassword('');
        setConfirmPassword('');
        setFirstName('');
        setLastName('');
        setPhoneNumber('');
        setSelectedRole('');
        
        // Callback for parent component
        if (onSignupSuccess) {
          setTimeout(() => onSignupSuccess(), 2000);
        }
      } else {
        setError(response.message || 'Registration failed. Please try again.');
      }
    } catch (err) {
      console.error('Registration error:', err);
      setError(err instanceof Error ? err.message : 'Registration failed. Please try again.');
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
          <CardTitle className="text-3xl">Create Account</CardTitle>
          <CardDescription>
            Join RentMate - Smart Rental Property Management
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
                <span className="text-yellow-600">Server offline</span>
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

            {/* Success Message */}
            {success && (
              <div className="p-3 rounded-md bg-green-50 border border-green-200 flex items-center gap-2">
                <CheckCircle2 className="w-4 h-4 text-green-500 flex-shrink-0" />
                <span className="text-sm text-green-600">{success}</span>
              </div>
            )}

            {/* Name Fields - Side by Side */}
            <div className="grid grid-cols-2 gap-3">
              <div className="space-y-2">
                <Label htmlFor="firstName">First Name *</Label>
                <Input
                  id="firstName"
                  type="text"
                  placeholder="John"
                  value={firstName}
                  onChange={(e) => setFirstName(e.target.value)}
                  disabled={isLoading}
                  required
                  maxLength={100}
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="lastName">Last Name *</Label>
                <Input
                  id="lastName"
                  type="text"
                  placeholder="Doe"
                  value={lastName}
                  onChange={(e) => setLastName(e.target.value)}
                  disabled={isLoading}
                  required
                  maxLength={100}
                />
              </div>
            </div>

            <div className="space-y-2">
              <Label htmlFor="email">Email *</Label>
              <Input
                id="email"
                type="email"
                placeholder="john.doe@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                disabled={isLoading}
                required
                maxLength={255}
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="phoneNumber">Phone Number (Optional)</Label>
              <Input
                id="phoneNumber"
                type="tel"
                placeholder="123-456-7890"
                value={phoneNumber}
                onChange={(e) => setPhoneNumber(e.target.value)}
                disabled={isLoading}
                maxLength={20}
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="password">Password *</Label>
              <Input
                id="password"
                type="password"
                placeholder="Minimum 6 characters"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                disabled={isLoading}
                required
                minLength={6}
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="confirmPassword">Confirm Password *</Label>
              <Input
                id="confirmPassword"
                type="password"
                placeholder="Re-enter your password"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                disabled={isLoading}
                required
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="role">I am a... *</Label>
              <Select value={selectedRole} onValueChange={setSelectedRole} disabled={isLoading}>
                <SelectTrigger id="role">
                  <SelectValue placeholder="Select your role" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="tenant">
                    <div className="flex flex-col">
                      <span>Tenant</span>
                      <span className="text-xs text-gray-500">Looking to rent a property</span>
                    </div>
                  </SelectItem>
                  <SelectItem value="landlord">
                    <div className="flex flex-col">
                      <span>Landlord</span>
                      <span className="text-xs text-gray-500">Property owner with rentals</span>
                    </div>
                  </SelectItem>
                  <SelectItem value="property-manager">
                    <div className="flex flex-col">
                      <span>Property Manager</span>
                      <span className="text-xs text-gray-500">Managing properties professionally</span>
                    </div>
                  </SelectItem>
                </SelectContent>
              </Select>
              <p className="text-xs text-gray-500 mt-1">
                Note: Admin accounts require manual creation by system administrators.
              </p>
            </div>

            <Button 
              type="submit" 
              className="w-full" 
              disabled={isLoading || backendStatus === 'offline'}
            >
              {isLoading ? (
                <>
                  <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                  Creating Account...
                </>
              ) : (
                'Create Account'
              )}
            </Button>
          </form>

          <div className="mt-6 text-center">
            <Link 
              to="/login" 
              className="inline-flex items-center text-sm text-blue-600 hover:text-blue-800 hover:underline"
            >
              <ArrowLeft className="w-4 h-4 mr-1" />
              Back to Login
            </Link>
          </div>

          <div className="mt-4 text-center text-xs text-gray-500">
            By creating an account, you agree to our Terms of Service and Privacy Policy.
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
