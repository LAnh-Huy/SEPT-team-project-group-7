import { useState, useEffect } from 'react';
import { User } from '../App';
import { Button } from './ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from './ui/tabs';
import { Home, MessageSquare, Building2, FileText, DollarSign, LogOut, Plus, Loader2, Wrench, Users } from 'lucide-react';
import { PropertyManagement } from './landlord/PropertyManagement';
import { LandlordMaintenance } from './landlord/LandlordMaintenance';
import { PaymentOverview } from './landlord/PaymentOverview';
import { MessagingCenter } from './MessagingCenter';
import { DocumentViewer } from './DocumentViewer';
import { NotificationPanel } from './NotificationPanel';
import { api, PropertyDTO, PaymentSummaryDTO, LeaseDTO } from '../lib/api';

interface LandlordDashboardProps {
  user: User;
  onLogout: () => void;
}

export function LandlordDashboard({ user, onLogout }: LandlordDashboardProps) {
  const [activeTab, setActiveTab] = useState('overview');
  const [properties, setProperties] = useState<PropertyDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [pendingMaintenance, setPendingMaintenance] = useState(0);
  const [paymentSummary, setPaymentSummary] = useState<PaymentSummaryDTO | null>(null);
  const [leases, setLeases] = useState<LeaseDTO[]>([]);
  const [unreadMessages, setUnreadMessages] = useState(0);
  const [unreadDocuments, setUnreadDocuments] = useState(0);
  const [maintenanceRequests, setMaintenanceRequests] = useState<any[]>([]);
  
  // Track seen/unseen state for tab badges (false = not seen = show badge)
  // Use v3 key to reset old localStorage data
  const [seenTabs, setSeenTabs] = useState<Record<string, boolean>>(() => {
    const stored = localStorage.getItem(`landlord_seen_tabs_v3_${user.email}`);
    return stored ? JSON.parse(stored) : { maintenance: false, payments: false, messages: false, documents: false };
  });

  // Mark tab as seen when clicked and record the current timestamp
  const handleTabChange = (tab: string) => {
    setActiveTab(tab);
    if (['maintenance', 'payments', 'messages', 'documents'].includes(tab)) {
      const newSeenTabs = { ...seenTabs, [tab]: true };
      setSeenTabs(newSeenTabs);
      localStorage.setItem(`landlord_seen_tabs_v3_${user.email}`, JSON.stringify(newSeenTabs));
      // Record when this tab was last seen
      const lastSeenTimes = JSON.parse(localStorage.getItem(`landlord_last_seen_v3_${user.email}`) || '{}');
      lastSeenTimes[tab] = new Date().toISOString();
      localStorage.setItem(`landlord_last_seen_v3_${user.email}`, JSON.stringify(lastSeenTimes));
    }
  };
  
  // Fetch landlord's properties from API
  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        const [propertiesData, maintenanceData, paymentSum, leasesData, messagesData, documentsData] = await Promise.all([
          api.properties.getMyProperties(user.email),
          api.maintenance.getLandlordRequests(user.email).catch(() => []),
          api.payments.getLandlordSummary(user.email).catch(() => null),
          api.properties.getMyLeases(user.email).catch(() => []),
          api.messages.getUnreadCount(user.email).catch(() => ({ unreadCount: 0 })),
          api.notifications.getUnreadDocumentCount(user.email).catch(() => ({ count: 0 }))
        ]);
        setProperties(propertiesData);
        setMaintenanceRequests(maintenanceData);
        const pendingCount = maintenanceData.filter((r: any) => r.status !== 'COMPLETED' && r.status !== 'CANCELLED').length;
        setPendingMaintenance(pendingCount);
        setPaymentSummary(paymentSum);
        setLeases(leasesData);
        setUnreadMessages(messagesData.unreadCount);
        setUnreadDocuments(documentsData.count);
        
        // Get last seen times
        const lastSeenTimes = JSON.parse(localStorage.getItem(`landlord_last_seen_v3_${user.email}`) || '{}');
        const storedSeenTabs = localStorage.getItem(`landlord_seen_tabs_v3_${user.email}`);
        const currentSeenTabs = storedSeenTabs ? JSON.parse(storedSeenTabs) : { maintenance: false, payments: false, messages: false, documents: false };
        
        const newSeenTabs = { ...currentSeenTabs };
        
        // Check if any maintenance request was updated after last seen
        if (maintenanceData.length > 0) {
          const lastSeenMaintenance = lastSeenTimes.maintenance ? new Date(lastSeenTimes.maintenance) : new Date(0);
          const hasNewMaintenanceUpdate = maintenanceData.some((r: any) => {
            const updatedAt = r.updatedAt ? new Date(r.updatedAt) : new Date(0);
            return updatedAt > lastSeenMaintenance;
          });
          if (hasNewMaintenanceUpdate) {
            newSeenTabs.maintenance = false;
          }
        }
        
        // Check payments - if count changed or new payments
        const storedCounts = localStorage.getItem(`landlord_counts_v3_${user.email}`);
        const prevCounts = storedCounts ? JSON.parse(storedCounts) : { payments: 0, messages: 0 };
        if ((paymentSum?.pendingCount || 0) !== prevCounts.payments) {
          newSeenTabs.payments = false;
        }
        
        // Check messages count increase
        if (messagesData.unreadCount > prevCounts.messages) {
          newSeenTabs.messages = false;
        }
        
        setSeenTabs(newSeenTabs);
        localStorage.setItem(`landlord_seen_tabs_v3_${user.email}`, JSON.stringify(newSeenTabs));
        localStorage.setItem(`landlord_counts_v3_${user.email}`, JSON.stringify({ 
          payments: paymentSum?.pendingCount || 0, 
          messages: messagesData.unreadCount 
        }));
      } catch (err) {
        console.error('Error fetching data:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, [user.email]);
  
  // Calculate stats from real data
  const totalProperties = properties.length;
  const availableProperties = properties.filter(p => p.availabilityStatus === 'AVAILABLE').length;
  const rentedProperties = properties.filter(p => p.availabilityStatus === 'RENTED').length;
  const monthlyRevenue = properties.reduce((sum, p) => sum + p.monthlyRent, 0);
  const activeLeases = leases.filter(l => l.leaseStatus === 'ACTIVE');

  // Helper to get full image URL - prepends backend URL for relative paths
  const getImageUrl = (url: string | null | undefined): string => {
    if (!url) return 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600';
    if (url.startsWith('/')) return `http://localhost:8080${url}`;
    return url;
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 bg-indigo-600 rounded-lg flex items-center justify-center">
                <Building2 className="w-5 h-5 text-white" />
              </div>
              <div>
                <h1 className="text-xl">RentMate</h1>
                <p className="text-sm text-gray-600">Landlord Portal</p>
              </div>
            </div>
            <div className="flex items-center gap-4">
              <NotificationPanel userEmail={user.email} />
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
        <Tabs value={activeTab} onValueChange={handleTabChange}>
          <TabsList className="grid w-full grid-cols-6 mb-8">
            <TabsTrigger value="overview">
              <Home className="w-4 h-4 mr-2" />
              Overview
            </TabsTrigger>
            <TabsTrigger value="properties">
              <Building2 className="w-4 h-4 mr-2" />
              Properties
            </TabsTrigger>
            <TabsTrigger value="maintenance">
              <Wrench className="w-4 h-4 mr-2" />
              Maintenance
              {pendingMaintenance > 0 && !seenTabs.maintenance && (
                <span className="ml-2 px-2 py-0.5 text-xs font-bold rounded-full" style={{ backgroundColor: '#ef4444', color: 'white' }}>
                  {pendingMaintenance}
                </span>
              )}
            </TabsTrigger>
            <TabsTrigger value="payments">
              <DollarSign className="w-4 h-4 mr-2" />
              Payments
              {paymentSummary && paymentSummary.pendingCount > 0 && !seenTabs.payments && (
                <span className="ml-2 px-2 py-0.5 text-xs font-bold rounded-full" style={{ backgroundColor: '#ef4444', color: 'white' }}>
                  {paymentSummary.pendingCount}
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
            <div className="grid gap-6 md:grid-cols-4">
              <Card>
                <CardHeader>
                  <CardTitle>Total Properties</CardTitle>
                  <CardDescription>Your portfolio</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-3xl">{totalProperties}</p>
                  <p className="text-xs text-gray-600 mt-2">{availableProperties} available</p>
                </CardContent>
              </Card>

              <Card>
                <CardHeader>
                  <CardTitle>Monthly Revenue</CardTitle>
                  <CardDescription>Expected income</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-3xl">${monthlyRevenue.toLocaleString()}</p>
                  <p className="text-xs text-green-600 mt-2">↑ 5% from last month</p>
                </CardContent>
              </Card>

              <Card>
                <CardHeader>
                  <CardTitle>Occupancy Rate</CardTitle>
                  <CardDescription>Current status</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-3xl">{totalProperties > 0 ? Math.round((rentedProperties / totalProperties) * 100) : 0}%</p>
                  <p className="text-xs text-gray-600 mt-2">{rentedProperties} of {totalProperties} rented</p>
                </CardContent>
              </Card>

              <Card>
                <CardHeader>
                  <CardTitle>Pending Issues</CardTitle>
                  <CardDescription>Maintenance requests</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-3xl">{pendingMaintenance}</p>
                  <p className="text-xs text-orange-600 mt-2">
                    {pendingMaintenance > 0 ? (
                      <Button 
                        variant="link" 
                        className="p-0 h-auto text-xs text-orange-600"
                        onClick={() => setActiveTab('maintenance')}
                      >
                        View requests →
                      </Button>
                    ) : (
                      'No pending issues'
                    )}
                  </p>
                </CardContent>
              </Card>
            </div>

            {/* Properties Summary */}
            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <div>
                  <CardTitle>Your Properties</CardTitle>
                  <CardDescription>Quick overview of your listings</CardDescription>
                </div>
                <Button onClick={() => setActiveTab('properties')}>
                  <Plus className="w-4 h-4 mr-2" />
                  Add Property
                </Button>
              </CardHeader>
              <CardContent>
                {loading ? (
                  <div className="flex items-center justify-center h-32">
                    <Loader2 className="w-6 h-6 animate-spin" />
                  </div>
                ) : properties.length === 0 ? (
                  <p className="text-gray-500 text-center py-8">No properties yet. Click "Add Property" to get started.</p>
                ) : (
                  <div className="space-y-4">
                    {properties.slice(0, 5).map((property) => (
                      <div key={property.propertyId} className="flex items-center gap-4 p-4 border rounded-lg hover:bg-gray-50">
                        <img
                          src={getImageUrl(property.primaryImageUrl)}
                          alt={property.propertyName}
                          className="w-20 h-20 object-cover rounded-lg"
                          onError={(e) => {
                            (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=200';
                          }}
                        />
                        <div className="flex-1">
                          <h3 className="text-sm">{property.propertyName}</h3>
                          <p className="text-xs text-gray-600">{property.fullAddress}</p>
                          <div className="flex items-center gap-4 mt-2">
                            <span className="text-xs">${property.monthlyRent.toLocaleString()}/mo</span>
                            <span className={`text-xs px-2 py-1 rounded-full ${
                              property.availabilityStatus === 'AVAILABLE' ? 'bg-green-100 text-green-700' : 
                              property.availabilityStatus === 'RENTED' ? 'bg-blue-100 text-blue-700' : 
                              'bg-gray-100 text-gray-700'
                            }`}>
                              {property.availabilityStatus}
                            </span>
                          </div>
                        </div>
                        <Button variant="outline" size="sm" onClick={() => setActiveTab('properties')}>Manage</Button>
                      </div>
                    ))}
                  </div>
                )}
              </CardContent>
            </Card>

            {/* Recent Payments */}
            <Card>
              <CardHeader>
                <CardTitle>Recent Payments</CardTitle>
                <CardDescription>Payment summary</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-3">
                  {paymentSummary ? (
                    <>
                      <div className="flex items-center justify-between p-3 border rounded-lg">
                        <div>
                          <p className="text-sm font-medium">Total Collected</p>
                          <p className="text-xs text-gray-600">All time</p>
                        </div>
                        <span className="text-lg font-semibold text-green-600">
                          ${paymentSummary.totalPaid.toLocaleString()}
                        </span>
                      </div>
                      <div className="flex items-center justify-between p-3 border rounded-lg">
                        <div>
                          <p className="text-sm font-medium">Pending</p>
                          <p className="text-xs text-gray-600">{paymentSummary.pendingCount} payment(s)</p>
                        </div>
                        <span className="text-lg font-semibold text-orange-600">
                          ${paymentSummary.totalPending.toLocaleString()}
                        </span>
                      </div>
                      {paymentSummary.overdueCount > 0 && (
                        <div className="flex items-center justify-between p-3 border border-red-200 bg-red-50 rounded-lg">
                          <div>
                            <p className="text-sm font-medium text-red-700">Overdue</p>
                            <p className="text-xs text-red-600">{paymentSummary.overdueCount} payment(s)</p>
                          </div>
                          <Button 
                            size="sm" 
                            variant="outline" 
                            className="text-red-600 border-red-300"
                            onClick={() => setActiveTab('payments')}
                          >
                            View
                          </Button>
                        </div>
                      )}
                    </>
                  ) : (
                    <p className="text-sm text-gray-500 text-center py-4">No payment data available</p>
                  )}
                </div>
              </CardContent>
            </Card>

            {/* Active Leases */}
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Users className="w-5 h-5 text-green-600" />
                  Active Leases
                </CardTitle>
                <CardDescription>{activeLeases.length} active lease agreement(s)</CardDescription>
              </CardHeader>
              <CardContent>
                {activeLeases.length === 0 ? (
                  <p className="text-sm text-gray-500 text-center py-4">No active leases. Assign tenants to your properties to create leases.</p>
                ) : (
                  <div className="space-y-3">
                    {activeLeases.slice(0, 5).map((lease) => (
                      <div key={lease.leaseId} className="flex items-center justify-between p-3 border rounded-lg hover:bg-gray-50">
                        <div className="flex-1">
                          <p className="text-sm font-medium">{lease.propertyName}</p>
                          <p className="text-xs text-gray-600">Tenant: {lease.tenantName}</p>
                          <div className="flex items-center gap-4 mt-1 text-xs text-gray-500">
                            <span>${lease.monthlyRent.toLocaleString()}/mo</span>
                            <span>•</span>
                            <span>{new Date(lease.startDate).toLocaleDateString()} - {new Date(lease.endDate).toLocaleDateString()}</span>
                          </div>
                        </div>
                        <span className="text-xs px-2 py-1 rounded-full bg-green-100 text-green-700">
                          Active
                        </span>
                      </div>
                    ))}
                    {activeLeases.length > 5 && (
                      <p className="text-xs text-center text-gray-500">
                        And {activeLeases.length - 5} more lease(s)...
                      </p>
                    )}
                  </div>
                )}
              </CardContent>
            </Card>
          </TabsContent>

          {/* Properties Tab */}
          <TabsContent value="properties">
            <PropertyManagement landlordId={user.id} userEmail={user.email} />
          </TabsContent>

          {/* Maintenance Tab */}
          <TabsContent value="maintenance">
            <LandlordMaintenance userEmail={user.email} />
          </TabsContent>

          {/* Payments Tab */}
          <TabsContent value="payments">
            <PaymentOverview userEmail={user.email} />
          </TabsContent>

          {/* Messages Tab */}
          <TabsContent value="messages">
            <MessagingCenter userEmail={user.email} userRole="landlord" />
          </TabsContent>

          {/* Documents Tab */}
          <TabsContent value="documents">
            <DocumentViewer userRole="landlord" />
          </TabsContent>
        </Tabs>
      </main>
    </div>
  );
}
