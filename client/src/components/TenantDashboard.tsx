import { useState, useEffect } from 'react';
import { User } from '../constants/user';
import { Button } from './ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from './ui/tabs';
import { Home, MessageSquare, Wrench, FileText, CreditCard, LogOut, Search, Calendar } from 'lucide-react';
import { PropertySearch } from './PropertySearch';
import { PaymentTracker } from './tenant/PaymentTracker';
import { TenantMaintenance } from './tenant/TenantMaintenance';
import { MessagingCenter } from './MessagingCenter';
import { DocumentViewer } from './DocumentViewer';
import { NotificationPanel } from './NotificationPanel';
import { api, PaymentSummaryDTO, LeaseDTO } from '../lib/api';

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
  const [activeLease, setActiveLease] = useState<LeaseDTO | null>(null);
  const [unreadMessages, setUnreadMessages] = useState(0);
  const [unreadDocuments, setUnreadDocuments] = useState(0);
  const [maintenanceRequests, setMaintenanceRequests] = useState<any[]>([]);

  // Track seen/unseen state for tab badges (false = not seen = show badge)
  // Use v3 key to reset old localStorage data
  const [seenTabs, setSeenTabs] = useState<Record<string, boolean>>(() => {
    const stored = localStorage.getItem(`tenant_seen_tabs_v3_${user.email}`);
    return stored ? JSON.parse(stored) : { maintenance: false, payments: false, messages: false, documents: false };
  });

  // Mark tab as seen when clicked and record the current timestamp
  const handleTabChange = (tab: string) => {
    setActiveTab(tab);
    if (['maintenance', 'payments', 'messages', 'documents'].includes(tab)) {
      const newSeenTabs = { ...seenTabs, [tab]: true };
      setSeenTabs(newSeenTabs);
      localStorage.setItem(`tenant_seen_tabs_v3_${user.email}`, JSON.stringify(newSeenTabs));
      // Record when this tab was last seen
      const lastSeenTimes = JSON.parse(localStorage.getItem(`tenant_last_seen_v3_${user.email}`) || '{}');
      lastSeenTimes[tab] = new Date().toISOString();
      localStorage.setItem(`tenant_last_seen_v3_${user.email}`, JSON.stringify(lastSeenTimes));
    }
  };

  // Fetch pending maintenance count, payment summary, and lease info
  useEffect(() => {
    const fetchData = async () => {
      try {
        const [requests, summary, leases, messagesData, documentsData] = await Promise.all([
          api.maintenance.getTenantRequests(user.email),
          api.payments.getTenantSummary(user.email).catch(() => null),
          api.properties.getMyLeases(user.email).catch(() => []),
          api.messages.getUnreadCount(user.email).catch(() => ({ unreadCount: 0 })),
          api.notifications.getUnreadDocumentCount(user.email).catch(() => ({ count: 0 }))
        ]);
        setMaintenanceRequests(requests);
        const pending = requests.filter((r: any) => r.status !== 'COMPLETED' && r.status !== 'CANCELLED').length;
        setPendingMaintenanceCount(pending);
        setPaymentSummary(summary);
        setUnreadMessages(messagesData.unreadCount);
        setUnreadDocuments(documentsData.count);
        // Get the active lease (first one with ACTIVE status)
        const active = leases.find((l: any) => l.leaseStatus === 'ACTIVE');
        setActiveLease(active || null);

        // Get last seen times
        const lastSeenTimes = JSON.parse(localStorage.getItem(`tenant_last_seen_v3_${user.email}`) || '{}');
        const storedSeenTabs = localStorage.getItem(`tenant_seen_tabs_v3_${user.email}`);
        const currentSeenTabs = storedSeenTabs ? JSON.parse(storedSeenTabs) : { maintenance: false, payments: false, messages: false, documents: false };
        
        const newSeenTabs = { ...currentSeenTabs };
        
        // Check if any maintenance request was updated after last seen
        if (requests.length > 0) {
          const lastSeenMaintenance = lastSeenTimes.maintenance ? new Date(lastSeenTimes.maintenance) : new Date(0);
          const hasNewMaintenanceUpdate = requests.some((r: any) => {
            const updatedAt = r.updatedAt ? new Date(r.updatedAt) : new Date(0);
            return updatedAt > lastSeenMaintenance;
          });
          if (hasNewMaintenanceUpdate) {
            newSeenTabs.maintenance = false;
          }
        }
        
        // Check payments - if count changed
        const storedCounts = localStorage.getItem(`tenant_counts_v3_${user.email}`);
        const prevCounts = storedCounts ? JSON.parse(storedCounts) : { payments: 0, messages: 0 };
        if ((summary?.pendingCount || 0) !== prevCounts.payments) {
          newSeenTabs.payments = false;
        }
        
        // Check messages count increase
        if (messagesData.unreadCount > prevCounts.messages) {
          newSeenTabs.messages = false;
        }
        
        setSeenTabs(newSeenTabs);
        localStorage.setItem(`tenant_seen_tabs_v3_${user.email}`, JSON.stringify(newSeenTabs));
        localStorage.setItem(`tenant_counts_v3_${user.email}`, JSON.stringify({ 
          payments: summary?.pendingCount || 0, 
          messages: messagesData.unreadCount 
        }));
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
        <Tabs value={activeTab} onValueChange={handleTabChange}>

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
              {paymentSummary && paymentSummary.pendingCount > 0 && !seenTabs.payments && (
                <span className="ml-2 px-2 py-0.5 text-xs font-bold rounded-full" style={{ backgroundColor: '#ef4444', color: 'white' }}>
                  {paymentSummary.pendingCount}
                </span>
              )}
            </TabsTrigger>
            <TabsTrigger value="maintenance">
              <Wrench className="w-4 h-4 mr-2" />
              Maintenance
              {pendingMaintenanceCount > 0 && !seenTabs.maintenance && (
                <span className="ml-2 px-2 py-0.5 text-xs font-bold rounded-full" style={{ backgroundColor: '#ef4444', color: 'white' }}>
                  {pendingMaintenanceCount}
                </span>
              )}
            </TabsTrigger>
            <TabsTrigger value="messages">
              <MessageSquare className="w-4 h-4 mr-2" />
              Messages
              {unreadMessages > 0 && !seenTabs.messages && (
                <span className="ml-2 px-2 py-0.5 text-xs font-bold rounded-full" style={{ backgroundColor: '#ef4444', color: 'white' }}>
                  {unreadMessages}
                </span>
              )}
            </TabsTrigger>
            <TabsTrigger value="documents" onClick={() => handleTabChange('documents')}>
              <FileText className="w-4 h-4 mr-2" />
              Documents
              {unreadDocuments > 0 && !seenTabs.documents && (
                <span className="ml-2 px-2 py-0.5 text-xs font-bold rounded-full" style={{ backgroundColor: '#ef4444', color: 'white' }}>
                  {unreadDocuments}
                </span>
              )}
            </TabsTrigger>
          </TabsList>

          {/* Overview Tab */}
          <TabsContent value="overview" className="space-y-6">
            <div className="grid gap-6 md:grid-cols-3">

              {/* Current Property / Lease */}
              <Card className="shadow-md rounded-xl" style={{ backgroundColor: '#FFFFFF' }}>
                <CardHeader>
                  <CardTitle className="flex items-center gap-2">
                    <Home className="w-5 h-5 text-blue-600" />
                    Current Lease
                  </CardTitle>
                  <CardDescription>Your rental information</CardDescription>
                </CardHeader>
                <CardContent>
                  {activeLease ? (
                    <>
                      <p className="text-sm font-medium">{activeLease.propertyName}</p>
                      <p className="text-xs text-gray-600 mt-1">{activeLease.propertyAddress}</p>
                      <p className="text-2xl mt-4">
                        ${activeLease.monthlyRent.toLocaleString()}
                        <span className="text-sm text-gray-600">/month</span>
                      </p>
                      <div className="mt-3 pt-3 border-t text-xs text-gray-600 space-y-1">
                        <div className="flex justify-between">
                          <span>Lease Start:</span>
                          <span className="font-medium">{new Date(activeLease.startDate).toLocaleDateString()}</span>
                        </div>
                        <div className="flex justify-between">
                          <span>Lease End:</span>
                          <span className="font-medium">{new Date(activeLease.endDate).toLocaleDateString()}</span>
                        </div>
                        <div className="flex justify-between">
                          <span>Payment Due:</span>
                          <span className="font-medium">Day {activeLease.paymentDueDay}</span>
                        </div>
                        <div className="flex justify-between">
                          <span>Landlord:</span>
                          <span className="font-medium">{activeLease.landlordName}</span>
                        </div>
                      </div>
                    </>
                  ) : (
                    <div className="text-center py-4">
                      <p className="text-sm text-gray-500">No active lease</p>
                      <Button 
                        variant="outline" 
                        size="sm" 
                        className="mt-2"
                        onClick={() => setActiveTab('search')}
                      >
                        <Search className="w-4 h-4 mr-1" />
                        Find Property
                      </Button>
                    </div>
                  )}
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
