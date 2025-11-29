import { useState, useEffect } from 'react';
import { User } from '../constants/user';
import { Button } from './ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from './ui/tabs';
import { Home, Users, Building2, FileText, BarChart3, LogOut, TrendingUp, Edit, Trash2, Save, X, ChevronDown, ChevronUp } from 'lucide-react';
import { PropertyListings } from './PropertyListings';
import { DocumentViewer } from './DocumentViewer';
import { mockProperties, mockPayments, mockMaintenanceRequests } from '../lib/mockData';
import { Input } from './ui/input';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from './ui/select';
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from './ui/dialog';
import { ENDPOINTS } from '../lib/api';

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
  
  // System-wide statistics
  const totalProperties = mockProperties.length;
  const totalRevenue = mockPayments.reduce((sum, p) => sum + p.amount, 0);
  const activeRequests = mockMaintenanceRequests.filter(r => r.status !== 'completed').length;
  
  const systemHealth = 98.5;
  const userGrowth = 12.5;
  const revenueGrowth = 8.3;

  // Fetch users from API
  const fetchUsers = async () => {
    setLoadingUsers(true);
    try {
      const response = await fetch(ENDPOINTS.admin.users.list, {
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

  useEffect(() => {
    if (activeTab === 'users') {
      fetchUsers();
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
      const response = await fetch(ENDPOINTS.admin.users.update(editingUser.id), {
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
      const response = await fetch(ENDPOINTS.admin.users.delete(deleteConfirm.id), {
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
            <div className="grid gap-6 md:grid-cols-4">
              <Card>
                <CardHeader>
                  <CardTitle>Total Users</CardTitle>
                  <CardDescription>Platform members</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-3xl">{users.length > 0 ? users.length : '—'}</p>
                  <p className="text-xs text-green-600 mt-2 flex items-center">
                    <TrendingUp className="w-3 h-3 mr-1" />
                    +{userGrowth}% this month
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
                  <p className="text-xs text-gray-600 mt-2">Across all landlords</p>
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
                    +{revenueGrowth}% this month
                  </p>
                </CardContent>
              </Card>

              <Card>
                <CardHeader>
                  <CardTitle>System Health</CardTitle>
                  <CardDescription>Platform status</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-3xl text-green-600">{systemHealth}%</p>
                  <p className="text-xs text-gray-600 mt-2">All systems operational</p>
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
                    <p className="text-2xl">{userDistribution.tenants || '—'}</p>
                    <p className="text-xs text-gray-500 mt-1">{users.length > 0 ? Math.round((userDistribution.tenants / users.length) * 100) : 0}% of users</p>
                  </div>
                  <div className="p-4 bg-indigo-50 rounded-lg">
                    <p className="text-sm text-gray-600">Landlords</p>
                    <p className="text-2xl">{userDistribution.landlords || '—'}</p>
                    <p className="text-xs text-gray-500 mt-1">{users.length > 0 ? Math.round((userDistribution.landlords / users.length) * 100) : 0}% of users</p>
                  </div>
                  <div className="p-4 bg-purple-50 rounded-lg">
                    <p className="text-sm text-gray-600">Property Managers</p>
                    <p className="text-2xl">{userDistribution.propertyManagers || '—'}</p>
                    <p className="text-xs text-gray-500 mt-1">{users.length > 0 ? Math.round((userDistribution.propertyManagers / users.length) * 100) : 0}% of users</p>
                  </div>
                  <div className="p-4 bg-emerald-50 rounded-lg">
                    <p className="text-sm text-gray-600">Admins</p>
                    <p className="text-2xl">{userDistribution.admins || '—'}</p>
                    <p className="text-xs text-gray-500 mt-1">{users.length > 0 ? Math.round((userDistribution.admins / users.length) * 100) : 0}% of users</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Recent Activity */}
            <div className="grid gap-6 md:grid-cols-2">
              <Card>
                <CardHeader>
                  <CardTitle>Recent Registrations</CardTitle>
                  <CardDescription>New users this week</CardDescription>
                </CardHeader>
                <CardContent>
                  <div className="space-y-3">
                    {['sarah.johnson@email.com', 'mike.chen@email.com', 'emma.wilson@email.com', 'david.brown@email.com'].map((email, i) => (
                      <div key={i} className="flex items-center justify-between p-3 border rounded-lg">
                        <div className="flex-1">
                          <p className="text-sm">{email}</p>
                          <p className="text-xs text-gray-600">Registered {i + 1} day(s) ago</p>
                        </div>
                        <span className="text-xs px-2 py-1 bg-blue-100 text-blue-700 rounded">
                          {i % 2 === 0 ? 'Tenant' : 'Landlord'}
                        </span>
                      </div>
                    ))}
                  </div>
                </CardContent>
              </Card>

              <Card>
                <CardHeader>
                  <CardTitle>System Activity</CardTitle>
                  <CardDescription>Platform engagement</CardDescription>
                </CardHeader>
                <CardContent>
                  <div className="space-y-3">
                    <div className="flex items-center justify-between p-3 border rounded-lg">
                      <div>
                        <p className="text-sm">New Properties Listed</p>
                        <p className="text-xs text-gray-600">Last 7 days</p>
                      </div>
                      <p className="text-2xl">12</p>
                    </div>
                    <div className="flex items-center justify-between p-3 border rounded-lg">
                      <div>
                        <p className="text-sm">Payments Processed</p>
                        <p className="text-xs text-gray-600">Last 7 days</p>
                      </div>
                      <p className="text-2xl">89</p>
                    </div>
                    <div className="flex items-center justify-between p-3 border rounded-lg">
                      <div>
                        <p className="text-sm">Maintenance Requests</p>
                        <p className="text-xs text-gray-600">Active</p>
                      </div>
                      <p className="text-2xl">{activeRequests}</p>
                    </div>
                    <div className="flex items-center justify-between p-3 border rounded-lg">
                      <div>
                        <p className="text-sm">Messages Sent</p>
                        <p className="text-xs text-gray-600">Last 7 days</p>
                      </div>
                      <p className="text-2xl">234</p>
                    </div>
                  </div>
                </CardContent>
              </Card>
            </div>
          </TabsContent>

          {/* Analytics Tab */}
          <TabsContent value="analytics">
            <Card>
              <CardHeader>
                <CardTitle>Platform Analytics</CardTitle>
                <CardDescription>Detailed metrics and insights</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-6">
                  <div>
                    <h3 className="text-sm mb-3">Monthly Active Users</h3>
                    <div className="h-64 flex items-end gap-2">
                      {[45, 52, 61, 58, 72, 68, 78, 85, 92, 88, 95, 102].map((value, i) => (
                        <div key={i} className="flex-1 bg-blue-500 rounded-t" style={{ height: `${(value / 102) * 100}%` }} title={`${value} users`} />
                      ))}
                    </div>
                    <div className="flex justify-between text-xs text-gray-600 mt-2">
                      {['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'].map((month, i) => (
                        <span key={i}>{month}</span>
                      ))}
                    </div>
                  </div>

                  <div className="grid gap-4 md:grid-cols-3">
                    <div className="p-4 border rounded-lg">
                      <p className="text-sm text-gray-600">Avg. Time on Platform</p>
                      <p className="text-2xl mt-2">24.5 min</p>
                      <p className="text-xs text-green-600 mt-1">↑ 15% from last month</p>
                    </div>
                    <div className="p-4 border rounded-lg">
                      <p className="text-sm text-gray-600">Property Views</p>
                      <p className="text-2xl mt-2">1,247</p>
                      <p className="text-xs text-green-600 mt-1">↑ 22% from last month</p>
                    </div>
                    <div className="p-4 border rounded-lg">
                      <p className="text-sm text-gray-600">Conversion Rate</p>
                      <p className="text-2xl mt-2">3.8%</p>
                      <p className="text-xs text-gray-600 mt-1">→ No change</p>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>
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
            <PropertyListings properties={mockProperties} userRole="admin" />
          </TabsContent>

          {/* Documents Tab */}
          <TabsContent value="documents">
            <DocumentViewer userRole="admin" />
          </TabsContent>
        </Tabs>
      </main>
    </div>
  );
}
