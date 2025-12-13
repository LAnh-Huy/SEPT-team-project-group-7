import { useState } from 'react';
import { User } from '../constants/user';
import { Button } from './ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from './ui/tabs';
import { Home, Users, Building2, FileText, BarChart3, LogOut, TrendingUp } from 'lucide-react';
import { PropertyListings } from './PropertyListings';
import { DocumentViewer } from './DocumentViewer';
import { mockProperties, mockPayments, mockMaintenanceRequests } from '../lib/mockData';

interface AdminDashboardProps {
  user: User;
  onLogout: () => void;
}

export function AdminDashboard({ user, onLogout }: AdminDashboardProps) {
  const [activeTab, setActiveTab] = useState('overview');
  
  // System-wide statistics
  const totalUsers = 156;
  const totalProperties = mockProperties.length;
  const totalRevenue = mockPayments.reduce((sum, p) => sum + p.amount, 0);
  const activeRequests = mockMaintenanceRequests.filter(r => r.status !== 'completed').length;
  
  const systemHealth = 98.5;
  const userGrowth = 12.5;
  const revenueGrowth = 8.3;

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
                  <p className="text-3xl">{totalUsers}</p>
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
                    <p className="text-2xl">78</p>
                    <p className="text-xs text-gray-500 mt-1">50% of users</p>
                  </div>
                  <div className="p-4 bg-indigo-50 rounded-lg">
                    <p className="text-sm text-gray-600">Landlords</p>
                    <p className="text-2xl">45</p>
                    <p className="text-xs text-gray-500 mt-1">29% of users</p>
                  </div>
                  <div className="p-4 bg-purple-50 rounded-lg">
                    <p className="text-sm text-gray-600">Property Managers</p>
                    <p className="text-2xl">28</p>
                    <p className="text-xs text-gray-500 mt-1">18% of users</p>
                  </div>
                  <div className="p-4 bg-emerald-50 rounded-lg">
                    <p className="text-sm text-gray-600">Admins</p>
                    <p className="text-2xl">5</p>
                    <p className="text-xs text-gray-500 mt-1">3% of users</p>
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
                <CardDescription>Manage all platform users</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-3">
                  {[
                    { name: 'John Smith', email: 'john.smith@email.com', role: 'Landlord', status: 'Active', joined: '2025-01-15' },
                    { name: 'Mike Wilson', email: 'mike.wilson@email.com', role: 'Tenant', status: 'Active', joined: '2025-02-20' },
                    { name: 'Sarah Johnson', email: 'sarah.j@email.com', role: 'Landlord', status: 'Active', joined: '2025-03-10' },
                    { name: 'Emma Davis', email: 'emma.d@email.com', role: 'Tenant', status: 'Active', joined: '2025-04-05' },
                    { name: 'Tom Parker', email: 'tom.p@email.com', role: 'Property Manager', status: 'Active', joined: '2025-05-12' }
                  ].map((user, i) => (
                    <div key={i} className="flex items-center justify-between p-4 border rounded-lg hover:bg-gray-50">
                      <div className="flex-1">
                        <p className="text-sm">{user.name}</p>
                        <p className="text-xs text-gray-600">{user.email}</p>
                      </div>
                      <div className="flex items-center gap-4">
                        <span className="text-xs px-2 py-1 bg-blue-100 text-blue-700 rounded">
                          {user.role}
                        </span>
                        <span className="text-xs px-2 py-1 bg-green-100 text-green-700 rounded">
                          {user.status}
                        </span>
                        <span className="text-xs text-gray-600">{user.joined}</span>
                        <Button variant="outline" size="sm">Manage</Button>
                      </div>
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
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
