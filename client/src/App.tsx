import { useState } from 'react';
import { LoginPage } from './components/LoginPage';
import { TenantDashboard } from './components/TenantDashboard';
import { LandlordDashboard } from './components/LandlordDashboard';
import { PropertyManagerDashboard } from './components/PropertyManagerDashboard';
import { AdminDashboard } from './components/AdminDashboard';

export type UserRole = 'tenant' | 'landlord' | 'property-manager' | 'admin' | null;

export interface User {
  id: string;
  name: string;
  email: string;
  role: UserRole;
}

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
    case 'tenant':
      return <TenantDashboard user={currentUser} onLogout={handleLogout} />;
    case 'landlord':
      return <LandlordDashboard user={currentUser} onLogout={handleLogout} />;
    case 'property-manager':
      return <PropertyManagerDashboard user={currentUser} onLogout={handleLogout} />;
    case 'admin':
      return <AdminDashboard user={currentUser} onLogout={handleLogout} />;
    default:
      return <LoginPage onLogin={handleLogin} />;
  }
}
