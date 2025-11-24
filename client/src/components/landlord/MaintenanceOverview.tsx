import { Wrench, Clock, CheckCircle, AlertCircle } from 'lucide-react';
import { Card } from '../ui/card';
import { Badge } from '../ui/badge';
import { Button } from '../ui/button';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '../ui/select';
import { properties, maintenanceRequests } from '../../lib/mockData';

interface MaintenanceOverviewProps {
  landlordId: string;
}

export function MaintenanceOverview({ landlordId }: MaintenanceOverviewProps) {
  const landlordProperties = properties.filter(p => p.landlordId === landlordId);
  const landlordMaintenanceRequests = maintenanceRequests.filter(m =>
    landlordProperties.some(p => p.id === m.propertyId)
  );

  const pendingRequests = landlordMaintenanceRequests.filter(m => m.status === 'pending');
  const inProgressRequests = landlordMaintenanceRequests.filter(m => m.status === 'in-progress');
  const completedRequests = landlordMaintenanceRequests.filter(m => m.status === 'completed');
  const highPriorityRequests = landlordMaintenanceRequests.filter(m => m.priority === 'high' && m.status !== 'completed');

  const getPriorityColor = (priority: string) => {
    switch (priority) {
      case 'high':
        return 'text-red-600 bg-red-50 border-red-200';
      case 'medium':
        return 'text-orange-600 bg-orange-50 border-orange-200';
      case 'low':
        return 'text-blue-600 bg-blue-50 border-blue-200';
      default:
        return 'text-gray-600 bg-gray-50 border-gray-200';
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-3xl mb-2">Maintenance Overview</h2>
        <p className="text-gray-600">Manage and track maintenance requests</p>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <Card className="p-6">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-orange-100 rounded-lg">
              <Clock className="w-6 h-6 text-orange-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Pending</p>
              <p className="text-2xl">{pendingRequests.length}</p>
            </div>
          </div>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-blue-100 rounded-lg">
              <Wrench className="w-6 h-6 text-blue-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">In Progress</p>
              <p className="text-2xl">{inProgressRequests.length}</p>
            </div>
          </div>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-green-100 rounded-lg">
              <CheckCircle className="w-6 h-6 text-green-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Completed</p>
              <p className="text-2xl">{completedRequests.length}</p>
            </div>
          </div>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-red-100 rounded-lg">
              <AlertCircle className="w-6 h-6 text-red-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">High Priority</p>
              <p className="text-2xl text-red-600">{highPriorityRequests.length}</p>
            </div>
          </div>
        </Card>
      </div>

      {/* High Priority Alerts */}
      {highPriorityRequests.length > 0 && (
        <Card className="p-6 bg-red-50 border-red-200">
          <div className="flex items-start gap-3 mb-4">
            <AlertCircle className="w-6 h-6 text-red-600 mt-1" />
            <div>
              <h3 className="text-lg text-red-900 mb-1">High Priority Requests</h3>
              <p className="text-sm text-red-700">These requests require immediate attention</p>
            </div>
          </div>
          <div className="space-y-3">
            {highPriorityRequests.map(request => {
              const property = properties.find(p => p.id === request.propertyId);
              return (
                <div key={request.id} className="p-4 bg-white border border-red-200 rounded-lg">
                  <div className="flex items-start justify-between mb-2">
                    <div className="flex-1">
                      <h4 className="mb-1">{request.title}</h4>
                      <p className="text-sm text-gray-600 mb-2">{property?.title}</p>
                      <p className="text-sm text-gray-600">{request.description}</p>
                    </div>
                    <Badge variant="outline" className="bg-red-100 text-red-700 border-red-300">
                      {request.status}
                    </Badge>
                  </div>
                  <div className="flex gap-2 mt-3">
                    <Button size="sm" variant="outline">Assign</Button>
                    <Button size="sm" variant="outline">View Details</Button>
                  </div>
                </div>
              );
            })}
          </div>
        </Card>
      )}

      {/* All Maintenance Requests */}
      <Card className="p-6">
        <h3 className="text-xl mb-4">All Maintenance Requests</h3>
        <div className="space-y-4">
          {landlordMaintenanceRequests
            .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
            .map(request => {
              const property = properties.find(p => p.id === request.propertyId);
              return (
                <div
                  key={request.id}
                  className={`p-4 border rounded-lg ${getPriorityColor(request.priority)}`}
                >
                  <div className="flex items-start justify-between mb-3">
                    <div className="flex-1">
                      <div className="flex items-center gap-2 mb-2">
                        <h4 className="text-lg">{request.title}</h4>
                        <Badge variant="outline" className="capitalize text-xs">
                          {request.priority} priority
                        </Badge>
                      </div>
                      <p className="text-sm mb-2">{request.description}</p>
                      <div className="flex items-center gap-4 text-sm text-gray-600">
                        <span>{property?.title}</span>
                        <span>•</span>
                        <span>Created: {new Date(request.createdAt).toLocaleDateString()}</span>
                        {request.assignedTo && (
                          <>
                            <span>•</span>
                            <span>Assigned to: {request.assignedTo}</span>
                          </>
                        )}
                      </div>
                    </div>
                    <Badge variant={
                      request.status === 'completed' ? 'default' :
                      request.status === 'in-progress' ? 'secondary' : 'outline'
                    } className="capitalize">
                      {request.status.replace('-', ' ')}
                    </Badge>
                  </div>

                  <div className="flex items-center gap-2">
                    {request.status === 'pending' && (
                      <>
                        <Select defaultValue="">
                          <SelectTrigger className="w-48 h-8">
                            <SelectValue placeholder="Assign to..." />
                          </SelectTrigger>
                          <SelectContent>
                            <SelectItem value="mike">Mike Manager</SelectItem>
                            <SelectItem value="contractor1">ABC Plumbing</SelectItem>
                            <SelectItem value="contractor2">XYZ Electrical</SelectItem>
                          </SelectContent>
                        </Select>
                        <Button size="sm" variant="outline">Mark In Progress</Button>
                      </>
                    )}
                    {request.status === 'in-progress' && (
                      <Button size="sm" variant="outline">Mark Completed</Button>
                    )}
                    <Button size="sm" variant="ghost">View Details</Button>
                  </div>
                </div>
              );
            })}

          {landlordMaintenanceRequests.length === 0 && (
            <div className="text-center py-12 text-gray-500">
              <Wrench className="w-12 h-12 mx-auto mb-3 text-gray-400" />
              <p>No maintenance requests</p>
            </div>
          )}
        </div>
      </Card>
    </div>
  );
}
