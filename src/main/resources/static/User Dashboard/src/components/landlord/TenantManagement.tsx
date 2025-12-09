import { Users, Mail, Phone, Home } from 'lucide-react';
import { Card } from '../ui/card';
import { Badge } from '../ui/badge';
import { Button } from '../ui/button';
import { properties, leases } from '../../lib/mockData';

interface TenantManagementProps {
  landlordId: string;
}

// Mock tenant data
const tenants = [
  {
    id: '1',
    name: 'John Tenant',
    email: 'john.tenant@email.com',
    phone: '(555) 123-4567',
    propertyId: 'p3',
    leaseId: 'l1',
    moveInDate: '2025-01-01',
    status: 'active'
  }
];

export function TenantManagement({ landlordId }: TenantManagementProps) {
  const landlordProperties = properties.filter(p => p.landlordId === landlordId);
  const landlordLeases = leases.filter(l =>
    landlordProperties.some(p => p.id === l.propertyId)
  );

  // Get tenants for landlord's properties
  const landlordTenants = tenants.filter(t =>
    landlordProperties.some(p => p.id === t.propertyId)
  );

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-3xl mb-2">Tenant Management</h2>
        <p className="text-gray-600">Manage your tenants and lease agreements</p>
      </div>

      {/* Tenant Stats */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Card className="p-6">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-blue-100 rounded-lg">
              <Users className="w-6 h-6 text-blue-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Active Tenants</p>
              <p className="text-2xl">{landlordTenants.filter(t => t.status === 'active').length}</p>
            </div>
          </div>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-green-100 rounded-lg">
              <Home className="w-6 h-6 text-green-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Occupied Properties</p>
              <p className="text-2xl">{landlordProperties.filter(p => !p.available).length}</p>
            </div>
          </div>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-purple-100 rounded-lg">
              <Users className="w-6 h-6 text-purple-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Vacancy Rate</p>
              <p className="text-2xl">
                {landlordProperties.length > 0
                  ? Math.round((landlordProperties.filter(p => p.available).length / landlordProperties.length) * 100)
                  : 0}%
              </p>
            </div>
          </div>
        </Card>
      </div>

      {/* Tenant List */}
      <Card className="p-6">
        <h3 className="text-xl mb-4">All Tenants</h3>
        <div className="space-y-4">
          {landlordTenants.map(tenant => {
            const property = properties.find(p => p.id === tenant.propertyId);
            const lease = leases.find(l => l.id === tenant.leaseId);

            return (
              <div key={tenant.id} className="p-4 border rounded-lg hover:bg-gray-50">
                <div className="flex items-start justify-between mb-3">
                  <div className="flex items-start gap-4">
                    <div className="w-12 h-12 bg-blue-100 rounded-full flex items-center justify-center">
                      <span className="text-blue-700 text-lg">{tenant.name.charAt(0)}</span>
                    </div>
                    <div>
                      <h4 className="mb-1">{tenant.name}</h4>
                      <div className="flex items-center gap-3 text-sm text-gray-600">
                        <div className="flex items-center gap-1">
                          <Mail className="w-4 h-4" />
                          <span>{tenant.email}</span>
                        </div>
                        <div className="flex items-center gap-1">
                          <Phone className="w-4 h-4" />
                          <span>{tenant.phone}</span>
                        </div>
                      </div>
                    </div>
                  </div>
                  <Badge variant={tenant.status === 'active' ? 'default' : 'secondary'}>
                    {tenant.status}
                  </Badge>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4 pl-16">
                  <div>
                    <p className="text-sm text-gray-600 mb-1">Property</p>
                    <p className="text-sm">{property?.title}</p>
                    <p className="text-sm text-gray-500">{property?.address}</p>
                  </div>
                  <div>
                    <p className="text-sm text-gray-600 mb-1">Lease Details</p>
                    <p className="text-sm">
                      {lease && `${new Date(lease.startDate).toLocaleDateString()} - ${new Date(lease.endDate).toLocaleDateString()}`}
                    </p>
                    <p className="text-sm text-gray-500">
                      {lease && `$${lease.monthlyRent.toLocaleString()}/month`}
                    </p>
                  </div>
                </div>

                <div className="flex gap-2 mt-4 pl-16">
                  <Button variant="outline" size="sm">
                    View Details
                  </Button>
                  <Button variant="outline" size="sm">
                    <Mail className="w-4 h-4 mr-1" />
                    Message
                  </Button>
                  <Button variant="outline" size="sm">
                    View Lease
                  </Button>
                </div>
              </div>
            );
          })}

          {landlordTenants.length === 0 && (
            <div className="text-center py-12 text-gray-500">
              <Users className="w-12 h-12 mx-auto mb-3 text-gray-400" />
              <p>No active tenants</p>
              <p className="text-sm mt-1">Tenants will appear here once properties are rented</p>
            </div>
          )}
        </div>
      </Card>

      {/* Lease Expirations */}
      <Card className="p-6">
        <h3 className="text-xl mb-4">Upcoming Lease Expirations</h3>
        <div className="space-y-3">
          {landlordLeases
            .filter(l => {
              const daysUntilExpiration = Math.ceil(
                (new Date(l.endDate).getTime() - new Date().getTime()) / (1000 * 60 * 60 * 24)
              );
              return daysUntilExpiration > 0 && daysUntilExpiration <= 90;
            })
            .map(lease => {
              const property = properties.find(p => p.id === lease.propertyId);
              const tenant = tenants.find(t => t.leaseId === lease.id);
              const daysUntilExpiration = Math.ceil(
                (new Date(lease.endDate).getTime() - new Date().getTime()) / (1000 * 60 * 60 * 24)
              );

              return (
                <div key={lease.id} className="flex items-center justify-between p-4 bg-orange-50 border border-orange-200 rounded-lg">
                  <div>
                    <p className="mb-1">{property?.title}</p>
                    <p className="text-sm text-gray-600">{tenant?.name}</p>
                  </div>
                  <div className="text-right">
                    <p className="text-sm text-gray-600">Expires in</p>
                    <p className="text-orange-600">{daysUntilExpiration} days</p>
                  </div>
                </div>
              );
            })}

          {landlordLeases.filter(l => {
            const daysUntilExpiration = Math.ceil(
              (new Date(l.endDate).getTime() - new Date().getTime()) / (1000 * 60 * 60 * 24)
            );
            return daysUntilExpiration > 0 && daysUntilExpiration <= 90;
          }).length === 0 && (
            <p className="text-gray-500 text-center py-4">No upcoming lease expirations</p>
          )}
        </div>
      </Card>
    </div>
  );
}
