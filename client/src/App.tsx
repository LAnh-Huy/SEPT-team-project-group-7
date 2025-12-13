import { useState } from 'react';
import { USER_ROLES,User } from './constants/user';

import { LoginPage } from './components/LoginPage';
import { TenantDashboard } from './components/TenantDashboard';
import { LandlordDashboard } from './components/LandlordDashboard';
import { PropertyManagerDashboard } from './components/PropertyManagerDashboard';
import { AdminDashboard } from './components/AdminDashboard';

export default function App() {
  const [currentUser, setCurrentUser] = useState<User | null>(null);

  const handleLogin = (user: User) => {
    setCurrentUser(user);
  };

  const handleLogout = () => {
    setCurrentUser(null);
  };

  if (!currentUser) {
    return <LoginPage onLogin={handleLogin} />;
  }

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
}
