import { useState, useEffect } from 'react';
import { User } from '../constants/user';
import { Button } from './ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from './ui/tabs';
import { Home, MessageSquare, Wrench, FileText, CreditCard, LogOut, Search } from 'lucide-react';
import { PropertySearch } from './PropertySearch';
import { PaymentTracker } from './tenant/PaymentTracker';
import { TenantMaintenance } from './tenant/TenantMaintenance';
import { MessagingCenter } from './MessagingCenter';
import { DocumentViewer } from './DocumentViewer';
import { NotificationPanel } from './NotificationPanel';
import { mockProperties } from '../lib/mockData';
import { api, PaymentSummaryDTO } from '../lib/api';

// Logo import - file at src/styles/RentMateLogo.png
import RentMateLogo from '../styles/RentMateLogo.png';

interface TenantDashboardProps {
  user: User;
  onLogout: () => void;
}

export function TenantDashboard({ user, onLogout }: TenantDashboardProps) {
  const [activeTab, setActiveTab] = useState('overview');
  const [pendingMaintenanceCount, setPendingMaintenanceCount] = useState(0);
  const [paymentSummary, setPaymentSummary] = useState<PaymentSummaryDTO | null>(null);

  const currentProperty = mockProperties[0];

  // Fetch pending maintenance count and payment summary
  useEffect(() => {
    const fetchData = async () => {
      try {
        const [requests, summary] = await Promise.all([
          api.maintenance.getTenantRequests(user.email),
          api.payments.getTenantSummary(user.email).catch(() => null),
        ]);
        const pending = requests.filter(r => r.status !== 'COMPLETED' && r.status !== 'CANCELLED').length;
        setPendingMaintenanceCount(pending);
        setPaymentSummary(summary);
      } catch (err) {
        console.error('Error fetching dashboard data:', err);
      }
    };
    fetchData();
  }, [user.email]);

  return (
    <div className="min-h-screen" style={{ backgroundColor: '#F9F8F6' }}>
      {/* Header */}
      <header
        className="border-b border-gray-300 flex items-center"
        style={{ backgroundColor: '#D9CFC7', height: '70px' }}
      >
        <div className="w-full px-6 flex items-center justify-between">

          {/* Left side: RentMate logo, clickable */}
          <a href="/tenant/home">
            <img
              src={RentMateLogo}
              alt="RentMate Logo"
              className="w-auto object-contain hover:opacity-80 transition"
              style={{ maxHeight: '85px' }}
            />
          </a>

          {/* Right side: Notifications + Welcome + Logout */}
          <div className="flex items-center gap-4">
            <NotificationPanel userEmail={user.email} />
            <span className="text-sm text-gray-600">Welcome, {user.name}</span>
            <Button variant="outline" size="sm" onClick={onLogout}>
              <LogOut className="w-4 h-4 mr-2" />
              Logout
            </Button>
          </div>

        </div>
      </header>


      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <Tabs value={activeTab} onValueChange={setActiveTab}>

          <TabsList
            className="grid w-full grid-cols-6 mb-8 rounded-lg shadow-sm"
            style={{ backgroundColor: '#EDE9E5' }}
          >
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

              {/* Current Property */}
              <Card className="shadow-md rounded-xl" style={{ backgroundColor: '#FFFFFF' }}>
                <CardHeader>
                  <CardTitle>Current Property</CardTitle>
                  <CardDescription>Your rental information</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-sm">{currentProperty.title}</p>
                  <p className="text-xs text-gray-600 mt-1">{currentProperty.address}</p>
                  <p className="text-2xl mt-4">
                    ${currentProperty.price}
                    <span className="text-sm text-gray-600">/month</span>
                  </p>
                </CardContent>
              </Card>

              {/* Next Payment */}
              <Card className="shadow-md rounded-xl" style={{ backgroundColor: '#FFFFFF' }}>
                <CardHeader>
                  <CardTitle>Next Payment</CardTitle>
                  <CardDescription>Upcoming rent due</CardDescription>
                </CardHeader>
                <CardContent>
                  {paymentSummary && paymentSummary.pendingCount > 0 ? (
                    <>
                      <p className="text-2xl">${paymentSummary.totalPending.toLocaleString()}</p>
                      <p className="text-sm text-gray-600 mt-2">
                        {paymentSummary.pendingCount} pending payment(s)
                      </p>
                      <Button 
                        className="mt-4 w-full" 
                        size="sm"
                        onClick={() => setActiveTab('payments')}
                      >
                        Pay Now
                      </Button>
                    </>
                  ) : (
                    <p className="text-sm text-gray-600">No pending payments</p>
                  )}
                </CardContent>
              </Card>

              {/* Maintenance Requests */}
              <Card className="shadow-md rounded-xl" style={{ backgroundColor: '#FFFFFF' }}>
                <CardHeader>
                  <CardTitle>Maintenance Requests</CardTitle>
                  <CardDescription>Open requests</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-2xl">{pendingMaintenanceCount}</p>
                  <p className="text-sm text-gray-600 mt-2">Active requests</p>
                  <Button
                    className="mt-4 w-full"
                    variant="outline"
                    size="sm"
                    onClick={() => setActiveTab('maintenance')}
                  >
                    View All
                  </Button>
                </CardContent>
              </Card>

            </div>

            {/* Recent Activity */}
            <Card className="shadow-md rounded-xl" style={{ backgroundColor: '#FFFFFF' }}>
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

          {/* Other Tabs */}
          <TabsContent value="search" className="w-full">
            <PropertySearch />
          </TabsContent>
          <TabsContent value="payments">
            <PaymentTracker userEmail={user.email} />
          </TabsContent>
          <TabsContent value="maintenance">
            <TenantMaintenance userEmail={user.email} />
          </TabsContent>
          <TabsContent value="messages">
            <MessagingCenter userEmail={user.email} userRole="tenant" />
          </TabsContent>
          <TabsContent value="documents">
            <DocumentViewer userRole="tenant" />
          </TabsContent>

        </Tabs>
      </main>
    </div>
  );
}
