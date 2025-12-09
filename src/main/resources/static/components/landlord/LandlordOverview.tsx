import { Building2, DollarSign, Users, Wrench, TrendingUp } from 'lucide-react';
import { Card } from '../ui/card';
import { Badge } from '../ui/badge';
import { User } from '../../App';
import { properties, payments, maintenanceRequests, leases } from '../../lib/mockData';

interface LandlordOverviewProps {
  user: User;
}

export function LandlordOverview({ user }: LandlordOverviewProps) {
  // Get landlord's properties
  const landlordProperties = properties.filter(p => p.landlordId === user.id);
  const availableProperties = landlordProperties.filter(p => p.available);
  const rentedProperties = landlordProperties.filter(p => !p.available);

  // Get active leases for landlord's properties
  const activeLeas es = leases.filter(l => 
    landlordProperties.some(p => p.id === l.propertyId) && l.status === 'active'
  );

  // Calculate total monthly income
  const totalMonthlyIncome = activeLeases.reduce((sum, l) => sum + l.monthlyRent, 0);

  // Get maintenance requests for landlord's properties
  const propertyMaintenanceRequests = maintenanceRequests.filter(m =>
    landlordProperties.some(p => p.id === m.propertyId)
  );
  const pendingMaintenance = propertyMaintenanceRequests.filter(m => m.status === 'pending');

  // Get recent payments for landlord's properties
  const propertyPayments = payments.filter(p =>
    landlordProperties.some(prop => prop.id === p.propertyId)
  );
  const recentPayments = propertyPayments
    .sort((a, b) => {
      const dateA = a.paidDate ? new Date(a.paidDate).getTime() : 0;
      const dateB = b.paidDate ? new Date(b.paidDate).getTime() : 0;
      return dateB - dateA;
    })
    .slice(0, 5);

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-3xl mb-2">Dashboard Overview</h2>
        <p className="text-gray-600">Monitor your properties and rental income</p>
      </div>

      {/* Key Metrics */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <Card className="p-6">
          <div className="flex items-center justify-between mb-2">
            <Building2 className="w-8 h-8 text-green-600" />
          </div>
          <h4 className="text-sm text-gray-600 mb-1">Total Properties</h4>
          <p className="text-3xl mb-1">{landlordProperties.length}</p>
          <p className="text-sm text-gray-500">
            {availableProperties.length} available, {rentedProperties.length} rented
          </p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center justify-between mb-2">
            <DollarSign className="w-8 h-8 text-blue-600" />
            <TrendingUp className="w-5 h-5 text-green-600" />
          </div>
          <h4 className="text-sm text-gray-600 mb-1">Monthly Income</h4>
          <p className="text-3xl mb-1">${totalMonthlyIncome.toLocaleString()}</p>
          <p className="text-sm text-green-600">Active leases</p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center justify-between mb-2">
            <Users className="w-8 h-8 text-purple-600" />
          </div>
          <h4 className="text-sm text-gray-600 mb-1">Active Tenants</h4>
          <p className="text-3xl mb-1">{activeLeases.length}</p>
          <p className="text-sm text-gray-500">Current occupancy</p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center justify-between mb-2">
            <Wrench className="w-8 h-8 text-orange-600" />
            {pendingMaintenance.length > 0 && (
              <Badge variant="destructive">{pendingMaintenance.length}</Badge>
            )}
          </div>
          <h4 className="text-sm text-gray-600 mb-1">Maintenance</h4>
          <p className="text-3xl mb-1">{pendingMaintenance.length}</p>
          <p className="text-sm text-gray-500">Pending requests</p>
        </Card>
      </div>

      {/* Property Status */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <Card className="p-6">
          <h3 className="text-xl mb-4">Property Portfolio</h3>
          <div className="space-y-3">
            {landlordProperties.map(property => (
              <div key={property.id} className="flex items-start justify-between p-4 bg-gray-50 rounded-lg">
                <div className="flex gap-3 flex-1">
                  <img
                    src={property.imageUrl}
                    alt={property.title}
                    className="w-16 h-16 rounded object-cover"
                  />
                  <div className="flex-1">
                    <p className="mb-1">{property.title}</p>
                    <p className="text-sm text-gray-500">{property.city}, {property.state}</p>
                    <p className="text-sm text-gray-600 mt-1">${property.price.toLocaleString()}/mo</p>
                  </div>
                </div>
                <Badge variant={property.available ? 'secondary' : 'default'}>
                  {property.available ? 'Available' : 'Rented'}
                </Badge>
              </div>
            ))}
          </div>
        </Card>

        <Card className="p-6">
          <h3 className="text-xl mb-4">Recent Payments</h3>
          <div className="space-y-3">
            {recentPayments.map(payment => {
              const property = properties.find(p => p.id === payment.propertyId);
              return (
                <div key={payment.id} className="flex items-center justify-between p-4 bg-gray-50 rounded-lg">
                  <div>
                    <p className="mb-1">{property?.title}</p>
                    <p className="text-sm text-gray-500">
                      {payment.paidDate ? new Date(payment.paidDate).toLocaleDateString() : 'Pending'}
                    </p>
                  </div>
                  <div className="text-right">
                    <p className="mb-1">${payment.amount.toLocaleString()}</p>
                    <Badge variant={payment.status === 'paid' ? 'default' : 'secondary'}>
                      {payment.status}
                    </Badge>
                  </div>
                </div>
              );
            })}
            {recentPayments.length === 0 && (
              <p className="text-gray-500 text-center py-4">No payment activity</p>
            )}
          </div>
        </Card>
      </div>

      {/* Maintenance Requests */}
      <Card className="p-6">
        <h3 className="text-xl mb-4">Recent Maintenance Requests</h3>
        <div className="space-y-3">
          {propertyMaintenanceRequests
            .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
            .slice(0, 5)
            .map(request => {
              const property = properties.find(p => p.id === request.propertyId);
              return (
                <div key={request.id} className="flex items-start justify-between p-4 bg-gray-50 rounded-lg">
                  <div className="flex-1">
                    <div className="flex items-center gap-2 mb-1">
                      <p>{request.title}</p>
                      <Badge variant="outline" className="capitalize text-xs">
                        {request.priority}
                      </Badge>
                    </div>
                    <p className="text-sm text-gray-600 mb-1">{property?.title}</p>
                    <p className="text-sm text-gray-500">
                      {new Date(request.createdAt).toLocaleDateString()}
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
          {propertyMaintenanceRequests.length === 0 && (
            <p className="text-gray-500 text-center py-4">No maintenance requests</p>
          )}
        </div>
      </Card>
    </div>
  );
}
