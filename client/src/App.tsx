import { useState, useEffect } from 'react';
import { USER_ROLES, User } from './constants/user';

import { LoginPage } from './components/LoginPage';
import { TenantDashboard } from './components/TenantDashboard';
import { LandlordDashboard } from './components/LandlordDashboard';
import { PropertyManagerDashboard } from './components/PropertyManagerDashboard';
import { AdminDashboard } from './components/AdminDashboard';
import { FloatingChatbox } from './components/FloatingChatbox';
import { saveSession, loadSession, clearSession } from './lib/session';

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

  if (!currentUser) {
    return <LoginPage onLogin={handleLogin} />;
  }

  // Render dashboard with floating chatbox
  const renderDashboard = () => {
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
        return <LoginPage onLogin={handleLogin} />;
    }
  };

  return (
    <div className="relative min-h-screen">
      {renderDashboard()}
      {/* Floating chatbox appears on all pages when logged in */}
      <FloatingChatbox userEmail={currentUser.email} userName={currentUser.name} />
    </div>
  );
}
