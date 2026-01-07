import { useState, useEffect } from 'react';
import { User } from '../constants/user';
import { Button } from './ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from './ui/tabs';
import { Home, MessageSquare, Wrench, FileText, Building2, LogOut, AlertCircle, Loader2 } from 'lucide-react';
import { AllProperties } from './property-manager/AllProperties';
import { AllMaintenance } from './property-manager/AllMaintenance';
import { MessagingCenter } from './MessagingCenter';
import { DocumentViewer } from './DocumentViewer';
import { NotificationPanel } from './NotificationPanel';
import { api, PropertyDTO, MaintenanceRequestDTO } from '../lib/api';

interface PropertyManagerDashboardProps {
  user: User;
  onLogout: () => void;
}

export function PropertyManagerDashboard({ user, onLogout }: PropertyManagerDashboardProps) {
  const [activeTab, setActiveTab] = useState('overview');
  const [properties, setProperties] = useState<PropertyDTO[]>([]);
  const [maintenanceRequests, setMaintenanceRequests] = useState<MaintenanceRequestDTO[]>([]);
  const [loading, setLoading] = useState(true);
  
  // Fetch all properties and assigned maintenance requests from API
  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        const [propertiesData, maintenanceData] = await Promise.all([
          api.properties.getAll(),
          api.maintenance.getAssignedRequests(user.email)
        ]);
        setProperties(propertiesData);
        setMaintenanceRequests(maintenanceData);
      } catch (err) {
        console.error('Error fetching data:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, [user.email]);
  
  // Use real property data for stats
  const managedProperties = properties;
  const allRequests = maintenanceRequests;
  const pendingRequests = allRequests.filter(r => r.status?.toUpperCase() === 'SUBMITTED').length;
  const inProgressRequests = allRequests.filter(r => r.status?.toUpperCase() === 'IN_PROGRESS').length;
  const completedToday = allRequests.filter(r => {
    if (r.status?.toUpperCase() !== 'COMPLETED') return false;
    const today = new Date().toISOString().split('T')[0];
    return r.completedDate?.startsWith(today) || r.updatedAt?.startsWith(today);
  }).length;

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 bg-purple-600 rounded-lg flex items-center justify-center">
                <Wrench className="w-5 h-5 text-white" />
              </div>
              <div>
                <h1 className="text-xl">RentMate</h1>
                <p className="text-sm text-gray-600">Property Manager Portal</p>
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
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList className="grid w-full grid-cols-5 mb-8">
            <TabsTrigger value="overview">
              <Home className="w-4 h-4 mr-2" />
              Overview
            </TabsTrigger>
            <TabsTrigger value="maintenance">
              <Wrench className="w-4 h-4 mr-2" />
              Maintenance
            </TabsTrigger>
            <TabsTrigger value="properties">
              <Building2 className="w-4 h-4 mr-2" />
              Properties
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
            <div className="grid gap-6 md:grid-cols-4">
              <Card>
                <CardHeader>
                  <CardTitle>Managed Properties</CardTitle>
                  <CardDescription>Under your management</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-3xl">{managedProperties.length}</p>
                  <p className="text-xs text-gray-600 mt-2">Active properties</p>
                </CardContent>
              </Card>

              <Card>
                <CardHeader>
                  <CardTitle>Pending Requests</CardTitle>
                  <CardDescription>Awaiting assignment</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-3xl text-orange-600">{pendingRequests}</p>
                  <p className="text-xs text-gray-600 mt-2">Needs attention</p>
                </CardContent>
              </Card>

              <Card>
                <CardHeader>
                  <CardTitle>In Progress</CardTitle>
                  <CardDescription>Currently working on</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-3xl text-blue-600">{inProgressRequests}</p>
                  <p className="text-xs text-gray-600 mt-2">Active tasks</p>
                </CardContent>
              </Card>

              <Card>
                <CardHeader>
                  <CardTitle>Completed Today</CardTitle>
                  <CardDescription>Finished tasks</CardDescription>
                </CardHeader>
                <CardContent>
                  <p className="text-3xl text-green-600">{completedToday}</p>
                  <p className="text-xs text-gray-600 mt-2">Great work!</p>
                </CardContent>
              </Card>
            </div>

            {/* Priority Maintenance Requests */}
            <Card>
              <CardHeader>
                <CardTitle>High Priority Requests</CardTitle>
                <CardDescription>Urgent maintenance issues</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-3">
                  {allRequests
                    .filter(r => (r.priority?.toUpperCase() === 'HIGH' || r.priority?.toUpperCase() === 'URGENT') && r.status?.toUpperCase() !== 'COMPLETED')
                    .map((request) => (
                      <div key={request.requestId} className="flex items-start gap-3 p-4 border border-red-200 rounded-lg bg-red-50">
                        <AlertCircle className="w-5 h-5 text-red-600 mt-0.5" />
                        <div className="flex-1">
                          <h3 className="text-sm">{request.title}</h3>
                          <p className="text-xs text-gray-600 mt-1">{request.propertyAddress}</p>
                          <p className="text-xs text-gray-600">Tenant: {request.tenantName}</p>
                          <div className="flex items-center gap-2 mt-2">
                            <span className="text-xs px-2 py-1 bg-red-100 text-red-700 rounded">
                              {request.priority}
                            </span>
                            <span className="text-xs px-2 py-1 bg-orange-100 text-orange-700 rounded">
                              {request.status}
                            </span>
                          </div>
                        </div>
                        <Button size="sm" onClick={() => setActiveTab('maintenance')}>
                          View
                        </Button>
                      </div>
                    ))}
                </div>
              </CardContent>
            </Card>

            {/* Recent Activity */}
            <div className="grid gap-6 md:grid-cols-2">
              <Card>
                <CardHeader>
                  <CardTitle>Recent Requests</CardTitle>
                  <CardDescription>Latest maintenance submissions</CardDescription>
                </CardHeader>
                <CardContent>
                  <div className="space-y-3">
                    {allRequests.slice(0, 4).map((request) => (
                      <div key={request.requestId} className="flex items-center justify-between p-3 border rounded-lg">
                        <div className="flex-1">
                          <p className="text-sm">{request.title}</p>
                          <p className="text-xs text-gray-600">{request.propertyAddress}</p>
                        </div>
                        <span className={`text-xs px-2 py-1 rounded-full ${
                          request.status?.toUpperCase() === 'COMPLETED' ? 'bg-green-100 text-green-700' :
                          request.status?.toUpperCase() === 'IN_PROGRESS' ? 'bg-blue-100 text-blue-700' :
                          'bg-orange-100 text-orange-700'
                        }`}>
                          {request.status}
                        </span>
                      </div>
                    ))}
                  </div>
                </CardContent>
              </Card>

              <Card>
                <CardHeader>
                  <CardTitle>Property Health</CardTitle>
                  <CardDescription>Maintenance overview by property</CardDescription>
                </CardHeader>
                <CardContent>
                  {loading ? (
                    <div className="flex items-center justify-center h-32">
                      <Loader2 className="w-6 h-6 animate-spin" />
                    </div>
                  ) : properties.length === 0 ? (
                    <p className="text-gray-500 text-center py-4">No properties available</p>
                  ) : (
                    <div className="space-y-3">
                      {properties.slice(0, 4).map((property) => {
                        return (
                          <div key={property.propertyId} className="flex items-center justify-between p-3 border rounded-lg">
                            <div className="flex-1">
                              <p className="text-sm">{property.propertyName}</p>
                              <p className="text-xs text-gray-600">{property.fullAddress}</p>
                            </div>
                            <div className="text-right">
                              <span className={`text-xs px-2 py-1 rounded-full ${
                                property.availabilityStatus === 'AVAILABLE' ? 'bg-green-100 text-green-700' : 
                                property.availabilityStatus === 'RENTED' ? 'bg-blue-100 text-blue-700' : 
                                'bg-gray-100 text-gray-700'
                              }`}>
                                {property.availabilityStatus}
                              </span>
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  )}
                </CardContent>
              </Card>
            </div>
          </TabsContent>

          {/* Maintenance Tab */}
          <TabsContent value="maintenance">
            <AllMaintenance userEmail={user.email} />
          </TabsContent>

          {/* Properties Tab */}
          <TabsContent value="properties">
            <AllProperties />
          </TabsContent>

          {/* Messages Tab */}
          <TabsContent value="messages">
            <MessagingCenter userEmail={user.email} userRole="property-manager" />
          </TabsContent>

          {/* Documents Tab */}
          <TabsContent value="documents">
            <DocumentViewer userRole="property-manager" />
          </TabsContent>
        </Tabs>
      </main>
    </div>
  );
}
