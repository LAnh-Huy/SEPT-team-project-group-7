import { Home, DollarSign, Wrench, MessageSquare } from 'lucide-react';
import { Card } from '../ui/card';
import { Badge } from '../ui/badge';
import { User } from '../../App';

// use the actual exported mock arrays from mockData.ts
import {
  mockProperties,
  mockPayments,
  mockMaintenanceRequests,
  mockMessages,
  mockLeases,
} from '../../lib/mockData';

interface TenantOverviewProps {
  user: User;
}

export function TenantOverview({ user }: TenantOverviewProps) {
  // Get tenant's active lease
  const activeLease = mockLeases.find(
    l => l.tenantId === user.id && l.status === 'active'
  );
  const currentProperty = activeLease
    ? mockProperties.find(p => p.id === activeLease.propertyId)
    : null;

  // Get upcoming payment
  const upcomingPayment = mockPayments
    .filter(p => p.tenantId === user.id && p.status === 'pending')
    .sort(
      (a, b) =>
        new Date(a.dueDate).getTime() - new Date(b.dueDate).getTime()
    )[0];

  // Get pending maintenance requests
  const pendingMaintenance = mockMaintenanceRequests.filter(
    m => m.tenantId === user.id && m.status !== 'completed'
  );

  // Get unread messages
  const unreadMessages = mockMessages.filter(
    m => m.receiverId === user.id && !m.read
  );

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-3xl mb-2">
          Welcome back, {user.name.split(' ')[0]}!
        </h2>
        <p className="text-gray-600">
          Here&apos;s an overview of your rental information
        </p>
      </div>

      {/* Current Property */}
      {currentProperty && activeLease && (
        <Card className="p-6">
          <h3 className="text-xl mb-4">Current Residence</h3>
          <div className="flex flex-col md:flex-row gap-6">
            <img
              src={currentProperty.image}
              alt={currentProperty.title}
              className="w-full md:w-48 h-48 object-cover rounded-lg"
            />
            <div className="flex-1">
              <h4 className="text-lg mb-2">{currentProperty.title}</h4>
              <p className="text-gray-600 mb-2">
                {currentProperty.address}
              </p>
              <p className="text-gray-600 mb-4">
                {currentProperty.city}
              </p>
              <div className="flex flex-wrap gap-4 text-sm">
                <div>
                  <span className="text-gray-500">Monthly Rent:</span>
                  <span className="ml-2">
                    ${activeLease.monthlyRent.toLocaleString()}
                  </span>
                </div>
                <div>
                  <span className="text-gray-500">Lease End:</span>
                  <span className="ml-2">
                    {new Date(
                      activeLease.endDate
                    ).toLocaleDateString()}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </Card>
      )}

      {/* Quick Stats */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <Card className="p-6">
          <div className="flex items-center justify-between mb-2">
            <DollarSign className="w-8 h-8 text-green-600" />
            {upcomingPayment && (
              <Badge
                variant={
                  upcomingPayment.status === 'overdue'
                    ? 'destructive'
                    : 'secondary'
                }
              >
                {upcomingPayment.status}
              </Badge>
            )}
          </div>
          <h4 className="text-sm text-gray-600 mb-1">Next Payment</h4>
          {upcomingPayment ? (
            <>
              <p className="text-2xl">
                ${upcomingPayment.amount.toLocaleString()}
              </p>
              <p className="text-sm text-gray-500 mt-1">
                Due{' '}
                {new Date(
                  upcomingPayment.dueDate
                ).toLocaleDateString()}
              </p>
            </>
          ) : (
            <p className="text-gray-500">No upcoming payments</p>
          )}
        </Card>

        <Card className="p-6">
          <div className="flex items-center justify-between mb-2">
            <Wrench className="w-8 h-8 text-orange-600" />
            {pendingMaintenance.length > 0 && (
              <Badge>{pendingMaintenance.length}</Badge>
            )}
          </div>
          <h4 className="text-sm text-gray-600 mb-1">Maintenance</h4>
          <p className="text-2xl">{pendingMaintenance.length}</p>
          <p className="text-sm text-gray-500 mt-1">
            Active requests
          </p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center justify-between mb-2">
            <MessageSquare className="w-8 h-8 text-blue-600" />
            {unreadMessages.length > 0 && (
              <Badge variant="destructive">
                {unreadMessages.length}
              </Badge>
            )}
          </div>
          <h4 className="text-sm text-gray-600 mb-1">Messages</h4>
          <p className="text-2xl">{unreadMessages.length}</p>
          <p className="text-sm text-gray-500 mt-1">
            Unread messages
          </p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center justify-between mb-2">
            <Home className="w-8 h-8 text-purple-600" />
          </div>
          <h4 className="text-sm text-gray-600 mb-1">Lease Status</h4>
          <p className="text-2xl capitalize">
            {activeLease?.status || 'N/A'}
          </p>
          {activeLease && (
            <p className="text-sm text-gray-500 mt-1">
              {Math.ceil(
                (new Date(activeLease.endDate).getTime() -
                  new Date().getTime()) /
                  (1000 * 60 * 60 * 24)
              )}{' '}
              days remaining
            </p>
          )}
        </Card>
      </div>

      {/* Recent Activity */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <Card className="p-6">
          <h3 className="text-lg mb-4">
            Recent Maintenance Requests
          </h3>
          <div className="space-y-3">
            {mockMaintenanceRequests
              .filter(m => m.tenantId === user.id)
              .slice(0, 3)
              .map(request => (
                <div
                  key={request.id}
                  className="flex items-start justify-between p-3 bg-gray-50 rounded-lg"
                >
                  <div className="flex-1">
                    <p className="mb-1">{request.title}</p>
                    <p className="text-sm text-gray-500">
                      {new Date(
                        request.createdAt
                      ).toLocaleDateString()}
                    </p>
                  </div>
                  <Badge
                    variant={
                      request.status === 'completed'
                        ? 'default'
                        : request.status === 'in-progress'
                        ? 'secondary'
                        : 'outline'
                    }
                  >
                    {request.status}
                  </Badge>
                </div>
              ))}
            {mockMaintenanceRequests.filter(
              m => m.tenantId === user.id
            ).length === 0 && (
              <p className="text-gray-500 text-center py-4">
                No maintenance requests
              </p>
            )}
          </div>
        </Card>

        <Card className="p-6">
          <h3 className="text-lg mb-4">Payment History</h3>
          <div className="space-y-3">
            {mockPayments
              .filter(p => p.tenantId === user.id)
              .sort(
                (a, b) =>
                  new Date(b.dueDate).getTime() -
                  new Date(a.dueDate).getTime()
              )
              .slice(0, 3)
              .map(payment => (
                <div
                  key={payment.id}
                  className="flex items-start justify-between p-3 bg-gray-50 rounded-lg"
                >
                  <div className="flex-1">
                    <p className="mb-1">
                      ${payment.amount.toLocaleString()}
                    </p>
                    <p className="text-sm text-gray-500">
                      Due:{' '}
                      {new Date(
                        payment.dueDate
                      ).toLocaleDateString()}
                    </p>
                  </div>
                  <Badge
                    variant={
                      payment.status === 'paid'
                        ? 'default'
                        : payment.status === 'overdue'
                        ? 'destructive'
                        : 'secondary'
                    }
                  >
                    {payment.status}
                  </Badge>
                </div>
              ))}
          </div>
        </Card>
      </div>
    </div>
  );
}
