import { useState, useEffect } from 'react';
import { BrowserRouter, Routes, Route, Navigate, useNavigate } from 'react-router-dom';
import { USER_ROLES, User } from './constants/user';

import { LoginPage } from './components/LoginPage';
import { SignupPage } from './components/SignupPage';
import { TenantDashboard } from './components/TenantDashboard';
import { LandlordDashboard } from './components/LandlordDashboard';
import { PropertyManagerDashboard } from './components/PropertyManagerDashboard';
import { AdminDashboard } from './components/AdminDashboard';
import { FloatingChatbox } from './components/FloatingChatbox';
import { PropertyDetailPage } from './components/tenant/PropertyDetailPage';
import { saveSession, loadSession, clearSession } from './lib/session';

// Re-export User type for other components
export type { User } from './constants/user';

export default function App() {
  const [currentUser, setCurrentUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  // Load session on mount
  useEffect(() => {
    const savedUser = loadSession();
    if (savedUser) {
      setCurrentUser(savedUser);
    }
    setIsLoading(false);
  }, []);

  const handleLogin = (user: User) => {
    setCurrentUser(user);
    saveSession(user);
  };

  const handleLogout = () => {
    setCurrentUser(null);
    clearSession();
  };

  // Show loading state while checking session
  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  // Render dashboard based on user role
  const renderDashboard = () => {
    if (!currentUser) return <Navigate to="/login" replace />;
    
    switch (currentUser.role) {
      case USER_ROLES.TENANT:
        return <TenantDashboard user={currentUser} onLogout={handleLogout} />;
      case USER_ROLES.LANDLORD:
        return <LandlordDashboard user={currentUser} onLogout={handleLogout} />;
      case USER_ROLES.PROPERTY_MANAGER:
        return <PropertyManagerDashboard user={currentUser} onLogout={handleLogout} />;
      case USER_ROLES.ADMIN:
        return <AdminDashboard user={currentUser} onLogout={handleLogout} />;
      default:
        return <Navigate to="/login" replace />;
    }
  };

  return (
    <BrowserRouter>
      <div className="relative min-h-screen">
        <Routes>
          <Route path="/login" element={
            currentUser ? <Navigate to="/" replace /> : <LoginPage onLogin={handleLogin} />
          } />
          <Route path="/signup" element={
            currentUser ? <Navigate to="/" replace /> : <SignupPage />
          } />
          <Route path="/property/:propertyId" element={
            currentUser ? <PropertyDetailPage /> : <Navigate to="/login" replace />
          } />
          <Route path="/property/:propertyId/edit" element={
            currentUser ? <PropertyDetailPage /> : <Navigate to="/login" replace />
          } />
          <Route path="/" element={renderDashboard()} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
        {/* Floating chatbox appears on all pages when logged in */}
        {currentUser && <FloatingChatbox userEmail={currentUser.email} userName={currentUser.name} />}
      </div>
    </BrowserRouter>
  );
}
