import { Building2, Wrench, Users, AlertTriangle } from 'lucide-react';
import { Card } from '../ui/card';
import { Badge } from '../ui/badge';
import { User } from '../../App';
import { properties, maintenanceRequests, leases } from '../../lib/mockData';

interface PropertyManagerOverviewProps {
  user: User;
}

export function PropertyManagerOverview({ user }: PropertyManagerOverviewProps) {
  const totalProperties = properties.length;
  const availableProperties = properties.filter(p => p.available).length;
  const occupiedProperties = properties.filter(p => !p.available).length;

  const totalMaintenance = maintenanceRequests.length;
  const pendingMaintenance = maintenanceRequests.filter(m => m.status === 'pending').length;
  const inProgressMaintenance = maintenanceRequests.filter(m => m.status === 'in-progress').length;

  const activeLeases = leases.filter(l => l.status === 'active').length;

  const urgentRequests = maintenanceRequests.filter(
    m => m.priority === 'high' && m.status !== 'completed'
  );

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-3xl mb-2">Property Management Overview</h2>
        <p className="text-gray-600">Monitor all properties and maintenance activities</p>
      </div>

      {/* Key Metrics */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-purple-100 rounded-lg">
              <Building2 className="w-6 h-6 text-purple-600" />
            </div>
          </div>
          <h4 className="text-sm text-gray-600 mb-1">Total Properties</h4>
          <p className="text-3xl mb-1">{totalProperties}</p>
          <p className="text-sm text-gray-500">{occupiedProperties} occupied, {availableProperties} available</p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-blue-100 rounded-lg">
              <Users className="w-6 h-6 text-blue-600" />
            </div>
          </div>
          <h4 className="text-sm text-gray-600 mb-1">Active Leases</h4>
          <p className="text-3xl mb-1">{activeLeases}</p>
          <p className="text-sm text-gray-500">Current tenants</p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-orange-100 rounded-lg">
              <Wrench className="w-6 h-6 text-orange-600" />
            </div>
          </div>
          <h4 className="text-sm text-gray-600 mb-1">Maintenance Tasks</h4>
          <p className="text-3xl mb-1">{pendingMaintenance + inProgressMaintenance}</p>
          <p className="text-sm text-gray-500">{pendingMaintenance} pending, {inProgressMaintenance} in progress</p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-red-100 rounded-lg">
              <AlertTriangle className="w-6 h-6 text-red-600" />
            </div>
          </div>
          <h4 className="text-sm text-gray-600 mb-1">Urgent Requests</h4>
          <p className="text-3xl mb-1 text-red-600">{urgentRequests.length}</p>
          <p className="text-sm text-gray-500">High priority</p>
        </Card>
      </div>

      {/* Urgent Maintenance */}
      {urgentRequests.length > 0 && (
        <Card className="p-6 bg-red-50 border-red-200">
          <div className="flex items-start gap-3 mb-4">
            <AlertTriangle className="w-6 h-6 text-red-600 mt-1" />
            <div>
              <h3 className="text-lg text-red-900 mb-1">Urgent Maintenance Requests</h3>
              <p className="text-sm text-red-700">These requests require immediate attention</p>
            </div>
          </div>
          <div className="space-y-3">
            {urgentRequests.map(request => {
              const property = properties.find(p => p.id === request.propertyId);
              return (
                <div key={request.id} className="p-4 bg-white border border-red-200 rounded-lg">
                  <div className="flex items-start justify-between">
                    <div>
                      <h4 className="mb-1">{request.title}</h4>
                      <p className="text-sm text-gray-600 mb-1">{property?.title}</p>
                      <p className="text-sm text-gray-500">
                        Created: {new Date(request.createdAt).toLocaleDateString()}
                      </p>
                    </div>
                    <Badge className="bg-red-600">High Priority</Badge>
                  </div>
                </div>
              );
            })}
          </div>
        </Card>
      )}

      {/* Properties Overview */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <Card className="p-6">
          <h3 className="text-xl mb-4">Properties by Status</h3>
          <div className="space-y-3">
            <div className="flex items-center justify-between p-4 bg-green-50 border border-green-200 rounded-lg">
              <span>Available Properties</span>
              <span className="text-2xl text-green-600">{availableProperties}</span>
            </div>
            <div className="flex items-center justify-between p-4 bg-blue-50 border border-blue-200 rounded-lg">
              <span>Occupied Properties</span>
              <span className="text-2xl text-blue-600">{occupiedProperties}</span>
            </div>
          </div>
        </Card>

        <Card className="p-6">
          <h3 className="text-xl mb-4">Maintenance by Status</h3>
          <div className="space-y-3">
            <div className="flex items-center justify-between p-4 bg-orange-50 border border-orange-200 rounded-lg">
              <span>Pending</span>
              <span className="text-2xl text-orange-600">{pendingMaintenance}</span>
            </div>
            <div className="flex items-center justify-between p-4 bg-blue-50 border border-blue-200 rounded-lg">
              <span>In Progress</span>
              <span className="text-2xl text-blue-600">{inProgressMaintenance}</span>
            </div>
          </div>
        </Card>
      </div>

      {/* Recent Maintenance Activity */}
      <Card className="p-6">
        <h3 className="text-xl mb-4">Recent Maintenance Activity</h3>
        <div className="space-y-3">
          {maintenanceRequests
            .sort((a, b) => new Date(b.updatedAt).getTime() - new Date(a.updatedAt).getTime())
            .slice(0, 5)
            .map(request => {
              const property = properties.find(p => p.id === request.propertyId);
              return (
                <div key={request.id} className="flex items-start justify-between p-4 bg-gray-50 rounded-lg">
                  <div className="flex-1">
                    <div className="flex items-center gap-2 mb-1">
                      <p>{request.title}</p>
                      <Badge variant="outline" className="text-xs capitalize">
                        {request.priority}
                      </Badge>
                    </div>
                    <p className="text-sm text-gray-600 mb-1">{property?.title}</p>
                    <p className="text-sm text-gray-500">
                      Updated: {new Date(request.updatedAt).toLocaleDateString()}
                    </p>
                  </div>
                  <Badge variant={
                    request.status === 'completed' ? 'default' :
                    request.status === 'in-progress' ? 'secondary' : 'outline'
                  }>
                    {request.status}
                  </Badge>
                </div>
              );
            })}
        </div>
      </Card>
    </div>
  );
}
