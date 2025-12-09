import { useState } from 'react';
import { User } from '../App';
import { Button } from './ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from './ui/tabs';
import { Home, MessageSquare, Wrench, FileText, CreditCard, LogOut, Search } from 'lucide-react';
import { PropertySearch } from './PropertySearch';
import { PaymentHistory } from './PaymentHistory';
import { MaintenanceRequestForm } from './MaintenanceRequestForm';
import { MessagingCenter } from './MessagingCenter';
import { DocumentViewer } from './DocumentViewer';
import { mockPayments, mockMaintenanceRequests, mockProperties } from '../lib/mockData';

interface TenantDashboardProps {
  user: User;
  onLogout: () => void;
}

export function TenantDashboard({ user, onLogout }: TenantDashboardProps) {
  const [activeTab, setActiveTab] = useState('overview');
  
  // Mock tenant's current property
  const currentProperty = mockProperties[0];
  const tenantPayments = mockPayments;
  const tenantRequests = mockMaintenanceRequests.filter(r => r.tenantId === 't1');
  
  const nextPayment = tenantPayments.find(p => p.status === 'pending');
  const pendingRequests = tenantRequests.filter(r => r.status !== 'completed').length;

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 bg-blue-600 rounded-lg flex items-center justify-center">
                <Home className="w-5 h-5 text-white" />
              </div>
              <div>
                <h1 className="text-xl">RentMate</h1>
                <p className="text-sm text-gray-600">Tenant Portal</p>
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
          <TabsList className="grid w-full grid-cols-6 mb-8">
            <TabsTrigger value="overview">
              <Home className="w-4 h-4 mr-2" />
              Overview
            </TabsTrigger>
            <TabsTrigger value="search">
              <Search className="w-4 h-4 mr-2" />
              Search
            </TabsTrigger>
            <TabsTrigger value="payments">
              <CreditCard className="w-4 h-4 mr-2" />
              Payments
            </TabsTrigger>
            <TabsTrigger value="maintenance">
              <Wrench className="w-4 h-4 mr-2" />
              Maintenance
            </TabsTrigger>
            <TabsTrigger value="messages">
              <MessageSquare className="w-4 h-4 mr-2" />
              Messages
            </TabsTrigger>
            <TabsTrigger value="documents">
              <FileText className="w-4 h-4 mr-2" />
              Documents
            </TabsTrigger>
          </TabsList>

          {/* Overview Tab */}
          <TabsContent value="overview" className="space-y-6">
            <div className="grid gap-6 md:grid-cols-3">
              <Card>
                <CardHeader>
                  <CardTitle>Current Property</CardTitle>
                  <CardDescription>Your rental information</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-sm">{currentProperty.title}</p>
                  <p className="text-xs text-gray-600 mt-1">{currentProperty.address}</p>
                  <p className="text-2xl mt-4">${currentProperty.price}<span className="text-sm text-gray-600">/month</span></p>
                </CardContent>
              </Card>

              <Card>
                <CardHeader>
                  <CardTitle>Next Payment</CardTitle>
                  <CardDescription>Upcoming rent due</CardDescription>
                </CardHeader>
                <CardContent>
                  {nextPayment ? (
                    <>
                      <p className="text-2xl">${nextPayment.amount}</p>
                      <p className="text-sm text-gray-600 mt-2">Due: {new Date(nextPayment.dueDate).toLocaleDateString()}</p>
                      <Button className="mt-4 w-full" size="sm">
                        Pay Now
                      </Button>
                    </>
                  ) : (
                    <p className="text-sm text-gray-600">No pending payments</p>
                  )}
                </CardContent>
              </Card>

              <Card>
                <CardHeader>
                  <CardTitle>Maintenance Requests</CardTitle>
                  <CardDescription>Open requests</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-2xl">{pendingRequests}</p>
                  <p className="text-sm text-gray-600 mt-2">Active requests</p>
                  <Button className="mt-4 w-full" variant="outline" size="sm" onClick={() => setActiveTab('maintenance')}>
                    View All
                  </Button>
                </CardContent>
              </Card>
            </div>

            {/* Recent Activity */}
            <Card>
              <CardHeader>
                <CardTitle>Recent Activity</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  <div className="flex items-start gap-3 pb-3 border-b">
                    <div className="w-8 h-8 bg-green-100 rounded-full flex items-center justify-center">
                      <CreditCard className="w-4 h-4 text-green-600" />
                    </div>
                    <div className="flex-1">
                      <p className="text-sm">Payment received</p>
                      <p className="text-xs text-gray-600">December rent payment processed successfully</p>
                      <p className="text-xs text-gray-500 mt-1">Nov 28, 2025</p>
                    </div>
                  </div>
                  <div className="flex items-start gap-3 pb-3 border-b">
                    <div className="w-8 h-8 bg-blue-100 rounded-full flex items-center justify-center">
                      <Wrench className="w-4 h-4 text-blue-600" />
                    </div>
                    <div className="flex-1">
                      <p className="text-sm">Maintenance update</p>
                      <p className="text-xs text-gray-600">Kitchen faucet repair in progress</p>
                      <p className="text-xs text-gray-500 mt-1">Nov 19, 2025</p>
                    </div>
                  </div>
                  <div className="flex items-start gap-3">
                    <div className="w-8 h-8 bg-purple-100 rounded-full flex items-center justify-center">
                      <MessageSquare className="w-4 h-4 text-purple-600" />
                    </div>
                    <div className="flex-1">
                      <p className="text-sm">New message</p>
                      <p className="text-xs text-gray-600">Response from landlord about lease renewal</p>
                      <p className="text-xs text-gray-500 mt-1">Nov 20, 2025</p>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>
          </TabsContent>

          {/* Search Tab */}
          <TabsContent value="search">
            <PropertySearch />
          </TabsContent>

          {/* Payments Tab */}
          <TabsContent value="payments">
            <PaymentHistory payments={tenantPayments} userRole="tenant" />
          </TabsContent>

          {/* Maintenance Tab */}
          <TabsContent value="maintenance">
            <MaintenanceRequestForm requests={tenantRequests} userRole="tenant" />
          </TabsContent>

          {/* Messages Tab */}
          <TabsContent value="messages">
            <MessagingCenter userId={user.id} userRole="tenant" />
          </TabsContent>

          {/* Documents Tab */}
          <TabsContent value="documents">
            <DocumentViewer userRole="tenant" />
          </TabsContent>
        </Tabs>
      </main>
    </div>
  );
}
