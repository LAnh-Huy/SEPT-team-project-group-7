import { useState, useEffect } from 'react';
import { User } from '../constants/user';
import { Button } from './ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from './ui/tabs';
import { Badge } from './ui/badge';
import { Home, Users, Building2, FileText, BarChart3, LogOut, TrendingUp, Edit, Trash2, Save, X, ChevronDown, ChevronUp, Download, RefreshCcw } from 'lucide-react';
import { DocumentViewer } from './DocumentViewer';
import { Input } from './ui/input';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from './ui/select';
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from './ui/dialog';
import { ENDPOINTS, API_BASE_URL } from '../lib/api';

interface AdminUser {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
  isActive: boolean;
  phoneNumber: string;
  profileImageUrl: string;
}

interface AdminDashboardProps {
  user: User;
  onLogout: () => void;
}

// Property interface for admin view
interface AdminProperty {
  id: number;
  propertyName: string;
  propertyType: string;
  address: string;
  city: string;
  stateProvince: string;
  monthlyRent: number;
  availabilityStatus: string;
  isActive: boolean;
  landlordName: string;
  landlordEmail: string;
  propertyManagerName?: string;
  currentTenantName?: string;
}

// Dashboard stats interface
interface DashboardStats {
  totalUsers: number;
  totalTenants: number;
  totalLandlords: number;
  totalPropertyManagers: number;
  totalAdmins: number;
  activeUsers: number;
  totalProperties: number;
  availableProperties: number;
  rentedProperties: number;
  totalPayments: number;
  paidPayments: number;
  pendingPayments: number;
  latePayments: number;
  totalRevenue: number;
  totalMaintenanceRequests: number;
  submittedRequests: number;
  inProgressRequests: number;
  urgentRequests: number;
  systemHealthScore: number;
  userGrowthPercentage: number;
  revenueGrowthPercentage: number;
}

// Analytics interfaces
interface MonthlyRevenue {
  month: number;
  monthName: string;
  year: number;
  totalRevenue: number;
  paymentCount: number;
}

interface MonthlyUserGrowth {
  month: number;
  monthName: string;
  year: number;
  newUsers: number;
  totalUsersAtEndOfMonth: number;
}

export function AdminDashboard({ user, onLogout }: AdminDashboardProps) {
  const [activeTab, setActiveTab] = useState('overview');
  
  // User management state
  const [users, setUsers] = useState<AdminUser[]>([]);
  const [loadingUsers, setLoadingUsers] = useState(false);
  const [editingUser, setEditingUser] = useState<AdminUser | null>(null);
  const [editForm, setEditForm] = useState<Partial<AdminUser>>({});
  const [deleteConfirm, setDeleteConfirm] = useState<AdminUser | null>(null);
  const [usersPerPage] = useState(10);
  const [visibleUsersCount, setVisibleUsersCount] = useState(10);

  // Property management state
  const [properties, setProperties] = useState<AdminProperty[]>([]);
  const [loadingProperties, setLoadingProperties] = useState(false);

  // Dashboard stats state
  const [dashboardStats, setDashboardStats] = useState<DashboardStats | null>(null);
  const [loadingStats, setLoadingStats] = useState(false);

  // Analytics state
  const [revenueData, setRevenueData] = useState<MonthlyRevenue[]>([]);
  const [userGrowthData, setUserGrowthData] = useState<MonthlyUserGrowth[]>([]);
  const [loadingAnalytics, setLoadingAnalytics] = useState(false);

  // Documents state
  interface AdminDocument {
    id: number;
    name: string;
    type: string;
    originalFilename: string;
    contentType: string;
    sizeBytes: number;
    uploadedAt: string;
    uploadedByEmail: string;
    downloadUrl: string;
  }
  const [documents, setDocuments] = useState<AdminDocument[]>([]);
  const [loadingDocuments, setLoadingDocuments] = useState(false);
  const [documentFilter, setDocumentFilter] = useState('all');
  const [deleteDocConfirm, setDeleteDocConfirm] = useState<AdminDocument | null>(null);
  
  // System-wide statistics (from API or fallback)
  const totalUsers = dashboardStats?.totalUsers ?? users.length;
  const totalProperties = dashboardStats?.totalProperties ?? properties.length;
  const totalRevenue = dashboardStats?.totalRevenue ?? 0;
  const activeRequests = dashboardStats?.submittedRequests ?? 0;
  const pendingPayments = dashboardStats?.pendingPayments ?? 0;
  const availableProperties = dashboardStats?.availableProperties ?? 0;
  const rentedProperties = dashboardStats?.rentedProperties ?? 0;
  
  const systemHealth = dashboardStats?.systemHealthScore ?? 98.5;
  const userGrowth = dashboardStats?.userGrowthPercentage ?? 0;
  const revenueGrowth = dashboardStats?.revenueGrowthPercentage ?? 0;

  // Fetch dashboard stats from API
  const fetchDashboardStats = async () => {
    setLoadingStats(true);
    try {
      const response = await fetch(`${API_BASE_URL}${ENDPOINTS.admin.dashboard.stats}`, {
        credentials: 'include',
      });
      if (response.ok) {
        const data = await response.json();
        setDashboardStats(data);
      }
    } catch (error) {
      console.error('Failed to fetch dashboard stats:', error);
    } finally {
      setLoadingStats(false);
    }
  };

  // Fetch users from API
  const fetchUsers = async () => {
    setLoadingUsers(true);
    try {
      const response = await fetch(`${API_BASE_URL}${ENDPOINTS.admin.users.list}`, {
        credentials: 'include',
      });
      if (response.ok) {
        const data = await response.json();
        setUsers(data);
      }
    } catch (error) {
      console.error('Failed to fetch users:', error);
    } finally {
      setLoadingUsers(false);
    }
  };

  // Fetch properties from API
  const fetchProperties = async () => {
    setLoadingProperties(true);
    try {
      const response = await fetch(`${API_BASE_URL}${ENDPOINTS.admin.properties.list}`, {
        credentials: 'include',
      });
      if (response.ok) {
        const data = await response.json();
        setProperties(data);
      }
    } catch (error) {
      console.error('Failed to fetch properties:', error);
    } finally {
      setLoadingProperties(false);
    }
  };

  // Fetch analytics data from API
  const fetchAnalytics = async () => {
    setLoadingAnalytics(true);
    try {
      const [revenueRes, userGrowthRes] = await Promise.all([
        fetch(`${API_BASE_URL}${ENDPOINTS.admin.analytics.revenue}?months=12`, { credentials: 'include' }),
        fetch(`${API_BASE_URL}${ENDPOINTS.admin.analytics.userGrowth}?months=12`, { credentials: 'include' }),
      ]);
      
      if (revenueRes.ok) {
        const data = await revenueRes.json();
        setRevenueData(data);
      }
      if (userGrowthRes.ok) {
        const data = await userGrowthRes.json();
        setUserGrowthData(data);
      }
    } catch (error) {
      console.error('Failed to fetch analytics:', error);
    } finally {
      setLoadingAnalytics(false);
    }
  };

  const fetchDocuments = async () => {
    setLoadingDocuments(true);
    try {
      const response = await fetch(`${API_BASE_URL}${ENDPOINTS.admin.documents.list}`, {
        credentials: 'include',
      });
      if (response.ok) {
        const data = await response.json();
        setDocuments(data);
      }
    } catch (error) {
      console.error('Failed to fetch documents:', error);
    } finally {
      setLoadingDocuments(false);
    }
  };

  const handleDeleteDocument = async (doc: AdminDocument) => {
    try {
      const response = await fetch(`${API_BASE_URL}${ENDPOINTS.admin.documents.delete(doc.id)}`, {
        method: 'DELETE',
        credentials: 'include',
      });
      if (response.ok) {
        setDocuments(documents.filter(d => d.id !== doc.id));
        setDeleteDocConfirm(null);
      } else {
        console.error('Failed to delete document');
      }
    } catch (error) {
      console.error('Failed to delete document:', error);
    }
  };

  useEffect(() => {
    // Fetch all dashboard data on mount
    fetchDashboardStats();
    fetchUsers();
    fetchProperties();
    fetchAnalytics();
  }, []);

  useEffect(() => {
    // Refresh data when switching to specific tabs
    if (activeTab === 'users') {
      fetchUsers();
    } else if (activeTab === 'properties') {
      fetchProperties();
    } else if (activeTab === 'analytics') {
      fetchAnalytics();
    } else if (activeTab === 'documents') {
      fetchDocuments();
    }
  }, [activeTab]);

  // Handle edit user
  const handleEditUser = (userToEdit: AdminUser) => {
    setEditingUser(userToEdit);
    setEditForm({
      firstName: userToEdit.firstName,
      lastName: userToEdit.lastName,
      phoneNumber: userToEdit.phoneNumber,
      role: userToEdit.role,
      isActive: userToEdit.isActive,
    });
  };

  const handleSaveUser = async () => {
    if (!editingUser) return;
    try {
      const response = await fetch(`${API_BASE_URL}${ENDPOINTS.admin.users.update(editingUser.id)}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(editForm),
      });
      if (response.ok) {
        await fetchUsers();
        setEditingUser(null);
      }
    } catch (error) {
      console.error('Failed to update user:', error);
    }
  };

  const handleDeleteUser = async () => {
    if (!deleteConfirm) return;
    try {
      const response = await fetch(`${API_BASE_URL}${ENDPOINTS.admin.users.delete(deleteConfirm.id)}`, {
        method: 'DELETE',
        credentials: 'include',
      });
      if (response.ok) {
        await fetchUsers();
        setDeleteConfirm(null);
      }
    } catch (error) {
      console.error('Failed to delete user:', error);
    }
  };

  // Lazy loading for users
  const displayedUsers = users.slice(0, visibleUsersCount);
  const hasMoreUsers = visibleUsersCount < users.length;

  const handleViewMoreUsers = () => {
    setVisibleUsersCount(prev => prev + usersPerPage);
  };

  const handleViewLessUsers = () => {
    setVisibleUsersCount(usersPerPage);
  };

  // User distribution from actual data
  const userDistribution = {
    tenants: users.filter(u => u.role === 'TENANT').length,
    landlords: users.filter(u => u.role === 'LANDLORD').length,
    propertyManagers: users.filter(u => u.role === 'PROPERTY_MANAGER').length,
    admins: users.filter(u => u.role === 'ADMIN').length,
  };

  const getRoleBadgeColor = (role: string) => {
    switch (role) {
      case 'TENANT': return 'bg-blue-100 text-blue-700';
      case 'LANDLORD': return 'bg-indigo-100 text-indigo-700';
      case 'PROPERTY_MANAGER': return 'bg-purple-100 text-purple-700';
      case 'ADMIN': return 'bg-emerald-100 text-emerald-700';
      default: return 'bg-gray-100 text-gray-700';
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 bg-emerald-600 rounded-lg flex items-center justify-center">
                <BarChart3 className="w-5 h-5 text-white" />
              </div>
              <div>
                <h1 className="text-xl">RentMate</h1>
                <p className="text-sm text-gray-600">Admin Portal</p>
              </div>
            </div>
            <div className="flex items-center gap-4">
              <span className="text-sm text-gray-600">Welcome, {user.name}</span>
              <Button variant="outline" size="sm" onClick={onLogout}>
                <LogOut className="w-4 h-4 mr-2" />
                Logout
              </Button>
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList className="grid w-full grid-cols-5 mb-8">
            <TabsTrigger value="overview">
              <Home className="w-4 h-4 mr-2" />
              Overview
            </TabsTrigger>
            <TabsTrigger value="analytics">
              <BarChart3 className="w-4 h-4 mr-2" />
              Analytics
            </TabsTrigger>
            <TabsTrigger value="users">
              <Users className="w-4 h-4 mr-2" />
              Users
            </TabsTrigger>
            <TabsTrigger value="properties">
              <Building2 className="w-4 h-4 mr-2" />
              Properties
            </TabsTrigger>
            <TabsTrigger value="documents">
              <FileText className="w-4 h-4 mr-2" />
              Documents
            </TabsTrigger>
          </TabsList>

          {/* Overview Tab */}
          <TabsContent value="overview" className="space-y-6">
            {loadingStats ? (
              <div className="flex justify-center py-8">
                <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary"></div>
              </div>
            ) : (
              <>
                <div className="grid gap-6 md:grid-cols-4">
                  <Card>
                    <CardHeader>
                      <CardTitle>Total Users</CardTitle>
                      <CardDescription>Platform members</CardDescription>
                    </CardHeader>
                    <CardContent>
                      <p className="text-3xl">{totalUsers}</p>
                      <p className="text-xs text-green-600 mt-2 flex items-center">
                        <TrendingUp className="w-3 h-3 mr-1" />
                        +{userGrowth.toFixed(1)}% this month
                      </p>
                    </CardContent>
                  </Card>

                  <Card>
                    <CardHeader>
                      <CardTitle>Total Properties</CardTitle>
                      <CardDescription>Listed on platform</CardDescription>
                    </CardHeader>
                    <CardContent>
                      <p className="text-3xl">{totalProperties}</p>
                      <p className="text-xs text-gray-600 mt-2">
                        {availableProperties} available, {rentedProperties} rented
                      </p>
                    </CardContent>
                  </Card>

                  <Card>
                    <CardHeader>
                      <CardTitle>Total Revenue</CardTitle>
                      <CardDescription>Platform earnings</CardDescription>
                    </CardHeader>
                    <CardContent>
                      <p className="text-3xl">${totalRevenue.toLocaleString()}</p>
                      <p className="text-xs text-green-600 mt-2 flex items-center">
                        <TrendingUp className="w-3 h-3 mr-1" />
                        +{revenueGrowth.toFixed(1)}% this month
                      </p>
                    </CardContent>
                  </Card>

                  <Card>
                    <CardHeader>
                      <CardTitle>Maintenance</CardTitle>
                      <CardDescription>Active requests</CardDescription>
                    </CardHeader>
                    <CardContent>
                      <p className="text-3xl">{activeRequests}</p>
                      <p className="text-xs text-gray-600 mt-2">
                        {dashboardStats?.urgentRequests ?? 0} urgent
                      </p>
                    </CardContent>
                  </Card>
                </div>

                {/* User Distribution */}
                <Card>
                  <CardHeader>
                    <CardTitle>User Distribution</CardTitle>
                    <CardDescription>Platform users by role</CardDescription>
                  </CardHeader>
                  <CardContent>
                    <div className="grid grid-cols-4 gap-4">
                      <div className="p-4 bg-blue-50 rounded-lg">
                        <p className="text-sm text-gray-600">Tenants</p>
                        <p className="text-2xl">{dashboardStats?.totalTenants ?? userDistribution.tenants}</p>
                        <p className="text-xs text-gray-500 mt-1">
                          {totalUsers > 0 ? Math.round(((dashboardStats?.totalTenants ?? userDistribution.tenants) / totalUsers) * 100) : 0}% of users
                        </p>
                      </div>
                      <div className="p-4 bg-indigo-50 rounded-lg">
                        <p className="text-sm text-gray-600">Landlords</p>
                        <p className="text-2xl">{dashboardStats?.totalLandlords ?? userDistribution.landlords}</p>
                        <p className="text-xs text-gray-500 mt-1">
                          {totalUsers > 0 ? Math.round(((dashboardStats?.totalLandlords ?? userDistribution.landlords) / totalUsers) * 100) : 0}% of users
                        </p>
                      </div>
                      <div className="p-4 bg-purple-50 rounded-lg">
                        <p className="text-sm text-gray-600">Property Managers</p>
                        <p className="text-2xl">{dashboardStats?.totalPropertyManagers ?? userDistribution.propertyManagers}</p>
                        <p className="text-xs text-gray-500 mt-1">
                          {totalUsers > 0 ? Math.round(((dashboardStats?.totalPropertyManagers ?? userDistribution.propertyManagers) / totalUsers) * 100) : 0}% of users
                        </p>
                      </div>
                      <div className="p-4 bg-emerald-50 rounded-lg">
                        <p className="text-sm text-gray-600">Admins</p>
                        <p className="text-2xl">{dashboardStats?.totalAdmins ?? userDistribution.admins}</p>
                        <p className="text-xs text-gray-500 mt-1">
                          {totalUsers > 0 ? Math.round(((dashboardStats?.totalAdmins ?? userDistribution.admins) / totalUsers) * 100) : 0}% of users
                        </p>
                      </div>
                    </div>
                  </CardContent>
                </Card>

                {/* Quick Stats */}
                <div className="grid gap-6 md:grid-cols-2">
                  <Card>
                    <CardHeader>
                      <CardTitle>Recent Users</CardTitle>
                      <CardDescription>Latest registered users</CardDescription>
                    </CardHeader>
                    <CardContent>
                      <div className="space-y-3">
                        {users.slice(0, 5).map((u) => (
                          <div key={u.id} className="flex items-center justify-between p-3 border rounded-lg">
                            <div className="flex-1">
                              <p className="text-sm">{u.firstName} {u.lastName}</p>
                              <p className="text-xs text-gray-600">{u.email}</p>
                            </div>
                            <span className={`text-xs px-2 py-1 rounded ${
                              u.role === 'TENANT' ? 'bg-blue-100 text-blue-700' :
                              u.role === 'LANDLORD' ? 'bg-indigo-100 text-indigo-700' :
                              u.role === 'PROPERTY_MANAGER' ? 'bg-purple-100 text-purple-700' :
                              'bg-emerald-100 text-emerald-700'
                            }`}>
                              {u.role.replace('_', ' ')}
                            </span>
                          </div>
                        ))}
                        {users.length === 0 && (
                          <p className="text-sm text-gray-500 text-center py-4">No users found</p>
                        )}
                      </div>
                    </CardContent>
                  </Card>

                  <Card>
                    <CardHeader>
                      <CardTitle>Platform Summary</CardTitle>
                      <CardDescription>Key metrics at a glance</CardDescription>
                    </CardHeader>
                    <CardContent>
                      <div className="space-y-3">
                        <div className="flex items-center justify-between p-3 border rounded-lg">
                          <div>
                            <p className="text-sm">Active Users</p>
                            <p className="text-xs text-gray-600">Currently active</p>
                          </div>
                          <p className="text-2xl">{dashboardStats?.activeUsers ?? 0}</p>
                        </div>
                        <div className="flex items-center justify-between p-3 border rounded-lg">
                          <div>
                            <p className="text-sm">Pending Payments</p>
                            <p className="text-xs text-gray-600">Awaiting processing</p>
                          </div>
                          <p className="text-2xl">{pendingPayments}</p>
                        </div>
                        <div className="flex items-center justify-between p-3 border rounded-lg">
                          <div>
                            <p className="text-sm">Late Payments</p>
                            <p className="text-xs text-gray-600">Overdue</p>
                          </div>
                          <p className="text-2xl text-red-600">{dashboardStats?.latePayments ?? 0}</p>
                        </div>
                        <div className="flex items-center justify-between p-3 border rounded-lg">
                          <div>
                            <p className="text-sm">Total Payments</p>
                            <p className="text-xs text-gray-600">All time</p>
                          </div>
                          <p className="text-2xl">{dashboardStats?.totalPayments ?? 0}</p>
                        </div>
                      </div>
                    </CardContent>
                  </Card>
                </div>
              </>
            )}
          </TabsContent>

          {/* Analytics Tab */}
          <TabsContent value="analytics">
            {loadingAnalytics ? (
              <div className="flex justify-center py-8">
                <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary"></div>
              </div>
            ) : (
              <div className="space-y-6">
                {/* Revenue Chart */}
                <Card>
                  <CardHeader>
                    <CardTitle>Monthly Revenue</CardTitle>
                    <CardDescription>Revenue collected over the past 12 months</CardDescription>
                  </CardHeader>
                  <CardContent>
                    {revenueData.length > 0 ? (
                      <>
                        <div className="h-64 flex items-end gap-2">
                          {(() => {
                            const maxRevenue = Math.max(...revenueData.map(r => r.totalRevenue), 1);
                            return revenueData.map((item, i) => (
                              <div 
                                key={i} 
                                className="flex-1 bg-emerald-500 rounded-t hover:bg-emerald-600 transition-colors cursor-pointer relative group" 
                                style={{ height: `${(item.totalRevenue / maxRevenue) * 100}%`, minHeight: '4px' }}
                              >
                                <div className="absolute bottom-full left-1/2 transform -translate-x-1/2 mb-2 hidden group-hover:block bg-gray-800 text-white text-xs py-1 px-2 rounded whitespace-nowrap z-10">
                                  ${item.totalRevenue.toLocaleString()} ({item.paymentCount} payments)
                                </div>
                              </div>
                            ));
                          })()}
                        </div>
                        <div className="flex justify-between text-xs text-gray-600 mt-2">
                          {revenueData.map((item, i) => (
                            <span key={i}>{item.monthName?.substring(0, 3) ?? item.month}</span>
                          ))}
                        </div>
                      </>
                    ) : (
                      <p className="text-center text-gray-500 py-8">No revenue data available</p>
                    )}
                  </CardContent>
                </Card>

                {/* User Growth Chart */}
                <Card>
                  <CardHeader>
                    <CardTitle>User Growth</CardTitle>
                    <CardDescription>New user registrations over the past 12 months</CardDescription>
                  </CardHeader>
                  <CardContent>
                    {userGrowthData.length > 0 ? (
                      <>
                        <div className="h-64 flex items-end gap-2">
                          {(() => {
                            const maxUsers = Math.max(...userGrowthData.map(u => u.newUsers), 1);
                            return userGrowthData.map((item, i) => (
                              <div 
                                key={i} 
                                className="flex-1 bg-blue-500 rounded-t hover:bg-blue-600 transition-colors cursor-pointer relative group" 
                                style={{ height: `${(item.newUsers / maxUsers) * 100}%`, minHeight: '4px' }}
                              >
                                <div className="absolute bottom-full left-1/2 transform -translate-x-1/2 mb-2 hidden group-hover:block bg-gray-800 text-white text-xs py-1 px-2 rounded whitespace-nowrap z-10">
                                  {item.newUsers} new users
                                </div>
                              </div>
                            ));
                          })()}
                        </div>
                        <div className="flex justify-between text-xs text-gray-600 mt-2">
                          {userGrowthData.map((item, i) => (
                            <span key={i}>{item.monthName?.substring(0, 3) ?? item.month}</span>
                          ))}
                        </div>
                      </>
                    ) : (
                      <p className="text-center text-gray-500 py-8">No user growth data available</p>
                    )}
                  </CardContent>
                </Card>

                {/* Summary Stats */}
                <div className="grid gap-4 md:grid-cols-4">
                  <Card>
                    <CardContent className="pt-6">
                      <p className="text-sm text-gray-600">Total Revenue (12 mo)</p>
                      <p className="text-2xl mt-2">
                        ${revenueData.reduce((sum, r) => sum + r.totalRevenue, 0).toLocaleString()}
                      </p>
                    </CardContent>
                  </Card>
                  <Card>
                    <CardContent className="pt-6">
                      <p className="text-sm text-gray-600">Avg Monthly Revenue</p>
                      <p className="text-2xl mt-2">
                        ${revenueData.length > 0 
                          ? Math.round(revenueData.reduce((sum, r) => sum + r.totalRevenue, 0) / revenueData.length).toLocaleString()
                          : 0}
                      </p>
                    </CardContent>
                  </Card>
                  <Card>
                    <CardContent className="pt-6">
                      <p className="text-sm text-gray-600">Total New Users (12 mo)</p>
                      <p className="text-2xl mt-2">
                        {userGrowthData.reduce((sum, u) => sum + u.newUsers, 0)}
                      </p>
                    </CardContent>
                  </Card>
                  <Card>
                    <CardContent className="pt-6">
                      <p className="text-sm text-gray-600">Total Payments (12 mo)</p>
                      <p className="text-2xl mt-2">
                        {revenueData.reduce((sum, r) => sum + r.paymentCount, 0)}
                      </p>
                    </CardContent>
                  </Card>
                </div>
              </div>
            )}
          </TabsContent>

          {/* Users Tab */}
          <TabsContent value="users">
            <Card>
              <CardHeader>
                <CardTitle>User Management</CardTitle>
                <CardDescription>Manage all platform users ({users.length} total)</CardDescription>
              </CardHeader>
              <CardContent>
                {loadingUsers ? (
                  <div className="text-center py-8 text-gray-500">Loading users...</div>
                ) : users.length === 0 ? (
                  <div className="text-center py-8 text-gray-500">No users found. Make sure the backend is running.</div>
                ) : (
                  <>
                    <div className="space-y-3">
                      {displayedUsers.map((u) => (
                        <div key={u.id} className="flex items-center justify-between p-4 border rounded-lg hover:bg-gray-50">
                          <div className="flex items-center gap-3 flex-1">
                            {u.profileImageUrl && (
                              <img 
                                src={u.profileImageUrl} 
                                alt={`${u.firstName} ${u.lastName}`}
                                className="w-10 h-10 rounded-full"
                              />
                            )}
                            <div>
                              <p className="text-sm font-medium">{u.firstName} {u.lastName}</p>
                              <p className="text-xs text-gray-600">{u.email}</p>
                              {u.phoneNumber && <p className="text-xs text-gray-500">{u.phoneNumber}</p>}
                            </div>
                          </div>
                          <div className="flex items-center gap-3">
                            <span className={`text-xs px-2 py-1 rounded ${getRoleBadgeColor(u.role)}`}>
                              {u.role.replace('_', ' ')}
                            </span>
                            <span className={`text-xs px-2 py-1 rounded ${u.isActive ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
                              {u.isActive ? 'Active' : 'Inactive'}
                            </span>
                            <Button variant="outline" size="sm" onClick={() => handleEditUser(u)}>
                              <Edit className="w-4 h-4" />
                            </Button>
                            <Button variant="outline" size="sm" className="text-red-600 hover:bg-red-50" onClick={() => setDeleteConfirm(u)}>
                              <Trash2 className="w-4 h-4" />
                            </Button>
                          </div>
                        </div>
                      ))}
                    </div>

                    {/* View More / View Less Controls */}
                    <div className="flex justify-center gap-4 mt-6">
                      {hasMoreUsers && (
                        <Button variant="outline" onClick={handleViewMoreUsers}>
                          <ChevronDown className="w-4 h-4 mr-2" />
                          View More ({users.length - visibleUsersCount} remaining)
                        </Button>
                      )}
                      {visibleUsersCount > usersPerPage && (
                        <Button variant="outline" onClick={handleViewLessUsers}>
                          <ChevronUp className="w-4 h-4 mr-2" />
                          Show Less
                        </Button>
                      )}
                    </div>
                  </>
                )}
              </CardContent>
            </Card>

            {/* Edit User Dialog */}
            <Dialog open={!!editingUser} onOpenChange={() => setEditingUser(null)}>
              <DialogContent>
                <DialogHeader>
                  <DialogTitle>Edit User</DialogTitle>
                  <DialogDescription>Update user information</DialogDescription>
                </DialogHeader>
                <div className="space-y-4 py-4">
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="text-sm font-medium">First Name</label>
                      <Input
                        value={editForm.firstName || ''}
                        onChange={(e) => setEditForm({ ...editForm, firstName: e.target.value })}
                      />
                    </div>
                    <div>
                      <label className="text-sm font-medium">Last Name</label>
                      <Input
                        value={editForm.lastName || ''}
                        onChange={(e) => setEditForm({ ...editForm, lastName: e.target.value })}
                      />
                    </div>
                  </div>
                  <div>
                    <label className="text-sm font-medium">Phone Number</label>
                    <Input
                      value={editForm.phoneNumber || ''}
                      onChange={(e) => setEditForm({ ...editForm, phoneNumber: e.target.value })}
                    />
                  </div>
                  <div>
                    <label className="text-sm font-medium">Role</label>
                    <Select 
                      value={editForm.role || ''} 
                      onValueChange={(value) => setEditForm({ ...editForm, role: value })}
                    >
                      <SelectTrigger>
                        <SelectValue placeholder="Select role" />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="TENANT">Tenant</SelectItem>
                        <SelectItem value="LANDLORD">Landlord</SelectItem>
                        <SelectItem value="PROPERTY_MANAGER">Property Manager</SelectItem>
                        <SelectItem value="ADMIN">Admin</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div className="flex items-center gap-2">
                    <input
                      type="checkbox"
                      id="isActive"
                      checked={editForm.isActive ?? true}
                      onChange={(e) => setEditForm({ ...editForm, isActive: e.target.checked })}
                      className="rounded"
                    />
                    <label htmlFor="isActive" className="text-sm font-medium">Active</label>
                  </div>
                </div>
                <DialogFooter>
                  <Button variant="outline" onClick={() => setEditingUser(null)}>
                    <X className="w-4 h-4 mr-2" />
                    Cancel
                  </Button>
                  <Button onClick={handleSaveUser}>
                    <Save className="w-4 h-4 mr-2" />
                    Save Changes
                  </Button>
                </DialogFooter>
              </DialogContent>
            </Dialog>

            {/* Delete Confirmation Dialog */}
            <Dialog open={!!deleteConfirm} onOpenChange={() => setDeleteConfirm(null)}>
              <DialogContent>
                <DialogHeader>
                  <DialogTitle>Deactivate User</DialogTitle>
                  <DialogDescription>
                    Are you sure you want to deactivate {deleteConfirm?.firstName} {deleteConfirm?.lastName}? 
                    This will prevent them from logging in.
                  </DialogDescription>
                </DialogHeader>
                <DialogFooter>
                  <Button variant="outline" onClick={() => setDeleteConfirm(null)}>Cancel</Button>
                  <Button variant="destructive" onClick={handleDeleteUser}>Deactivate</Button>
                </DialogFooter>
              </DialogContent>
            </Dialog>
          </TabsContent>

          {/* Properties Tab */}
          <TabsContent value="properties">
            <Card>
              <CardHeader>
                <CardTitle>All Properties</CardTitle>
                <CardDescription>Manage all properties in the system</CardDescription>
              </CardHeader>
              <CardContent>
                {loadingProperties ? (
                  <div className="flex justify-center py-8">
                    <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary"></div>
                  </div>
                ) : properties.length === 0 ? (
                  <p className="text-center text-muted-foreground py-8">No properties found</p>
                ) : (
                  <div className="space-y-4">
                    <div className="rounded-md border">
                      <table className="w-full">
                        <thead className="bg-muted">
                          <tr>
                            <th className="px-4 py-3 text-left text-sm font-medium">Property</th>
                            <th className="px-4 py-3 text-left text-sm font-medium">Type</th>
                            <th className="px-4 py-3 text-left text-sm font-medium">Location</th>
                            <th className="px-4 py-3 text-left text-sm font-medium">Rent</th>
                            <th className="px-4 py-3 text-left text-sm font-medium">Status</th>
                            <th className="px-4 py-3 text-left text-sm font-medium">Landlord</th>
                            <th className="px-4 py-3 text-left text-sm font-medium">Property Manager</th>
                          </tr>
                        </thead>
                        <tbody>
                          {properties.map((property) => (
                            <tr key={property.id} className="border-t">
                              <td className="px-4 py-3 text-sm font-medium">{property.propertyName}</td>
                              <td className="px-4 py-3 text-sm capitalize">{property.propertyType}</td>
                              <td className="px-4 py-3 text-sm">{property.city}, {property.stateProvince}</td>
                              <td className="px-4 py-3 text-sm">${property.monthlyRent?.toLocaleString() ?? 'N/A'}/mo</td>
                              <td className="px-4 py-3 text-sm">
                                <Badge variant={property.availabilityStatus === 'AVAILABLE' ? 'default' : 'secondary'}>
                                  {property.availabilityStatus}
                                </Badge>
                              </td>
                              <td className="px-4 py-3 text-sm">{property.landlordName || 'N/A'}</td>
                              <td className="px-4 py-3 text-sm">{property.propertyManagerName || 'N/A'}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </div>
                )}
              </CardContent>
            </Card>
          </TabsContent>

          {/* Documents Tab */}
          <TabsContent value="documents">
            <Card>
              <CardHeader>
                <CardTitle>All Documents</CardTitle>
                <CardDescription>View and manage all documents in the system</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="flex gap-4 mb-4">
                  <select
                    className="px-3 py-2 border rounded-md"
                    value={documentFilter}
                    onChange={(e) => setDocumentFilter(e.target.value)}
                  >
                    <option value="all">All Types</option>
                    <option value="LEASE">Lease Agreements</option>
                    <option value="ID">ID Documents</option>
                    <option value="PAYMENT">Payment Records</option>
                    <option value="MAINTENANCE">Maintenance</option>
                    <option value="OTHER">Other</option>
                  </select>
                  <Button variant="outline" onClick={fetchDocuments}>
                    <RefreshCcw className="h-4 w-4 mr-2" /> Refresh
                  </Button>
                </div>

                {loadingDocuments ? (
                  <div className="flex justify-center py-8">
                    <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary"></div>
                  </div>
                ) : documents.length === 0 ? (
                  <p className="text-center text-muted-foreground py-8">No documents found</p>
                ) : (
                  <div className="rounded-md border">
                    <table className="w-full">
                      <thead className="bg-muted">
                        <tr>
                          <th className="px-4 py-3 text-left text-sm font-medium">Document</th>
                          <th className="px-4 py-3 text-left text-sm font-medium">Type</th>
                          <th className="px-4 py-3 text-left text-sm font-medium">Uploaded By</th>
                          <th className="px-4 py-3 text-left text-sm font-medium">Size</th>
                          <th className="px-4 py-3 text-left text-sm font-medium">Uploaded</th>
                          <th className="px-4 py-3 text-left text-sm font-medium">Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {documents
                          .filter(doc => documentFilter === 'all' || doc.type === documentFilter)
                          .map((doc) => (
                            <tr key={doc.id} className="border-t">
                              <td className="px-4 py-3 text-sm">
                                <div className="flex items-center gap-2">
                                  <FileText className="h-4 w-4 text-muted-foreground" />
                                  <span className="font-medium">{doc.originalFilename || doc.name}</span>
                                </div>
                              </td>
                              <td className="px-4 py-3 text-sm">
                                <Badge variant="outline">{doc.type}</Badge>
                              </td>
                              <td className="px-4 py-3 text-sm">{doc.uploadedByEmail || 'Unknown'}</td>
                              <td className="px-4 py-3 text-sm">
                                {doc.sizeBytes ? `${(doc.sizeBytes / 1024).toFixed(1)} KB` : 'N/A'}
                              </td>
                              <td className="px-4 py-3 text-sm">
                                {doc.uploadedAt ? new Date(doc.uploadedAt).toLocaleDateString() : 'N/A'}
                              </td>
                              <td className="px-4 py-3 text-sm">
                                <div className="flex gap-2">
                                  <a
                                    href={doc.downloadUrl || `${API_BASE_URL}/api/documents/${doc.id}/download`}
                                    target="_blank"
                                    rel="noopener noreferrer"
                                    className="inline-flex items-center px-2 py-1 text-xs bg-blue-100 text-blue-700 rounded hover:bg-blue-200"
                                  >
                                    <Download className="h-3 w-3 mr-1" /> Download
                                  </a>
                                  <button
                                    onClick={() => setDeleteDocConfirm(doc)}
                                    className="inline-flex items-center px-2 py-1 text-xs bg-red-100 text-red-700 rounded hover:bg-red-200"
                                  >
                                    <Trash2 className="h-3 w-3 mr-1" /> Delete
                                  </button>
                                </div>
                              </td>
                            </tr>
                          ))}
                      </tbody>
                    </table>
                  </div>
                )}

                {/* Delete Confirmation Dialog */}
                {deleteDocConfirm && (
                  <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
                    <div className="bg-white rounded-lg p-6 max-w-md w-full mx-4">
                      <h3 className="text-lg font-semibold mb-2">Delete Document</h3>
                      <p className="text-muted-foreground mb-4">
                        Are you sure you want to delete "{deleteDocConfirm.originalFilename || deleteDocConfirm.name}"? This action cannot be undone.
                      </p>
                      <div className="flex justify-end gap-2">
                        <Button variant="outline" onClick={() => setDeleteDocConfirm(null)}>
                          Cancel
                        </Button>
                        <Button variant="destructive" onClick={() => handleDeleteDocument(deleteDocConfirm)}>
                          Delete
                        </Button>
                      </div>
                    </div>
                  </div>
                )}
              </CardContent>
            </Card>
          </TabsContent>
        </Tabs>
      </main>
    </div>
  );
}
