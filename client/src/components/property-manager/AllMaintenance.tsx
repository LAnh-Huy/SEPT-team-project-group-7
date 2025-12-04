import { Wrench, Clock, CheckCircle } from 'lucide-react';
import { Card } from '../ui/card';
import { Badge } from '../ui/badge';
import { Button } from '../ui/button';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '../ui/select';
import { properties, maintenanceRequests } from '../../lib/mockData';
import { useState } from 'react';

export function AllMaintenance() {
  const [statusFilter, setStatusFilter] = useState<string>('all');

  const filteredRequests = maintenanceRequests.filter(request =>
    statusFilter === 'all' || request.status === statusFilter
  );

  const getPriorityColor = (priority: string) => {
    switch (priority) {
      case 'high':
        return 'border-red-300 bg-red-50';
      case 'medium':
        return 'border-orange-300 bg-orange-50';
      case 'low':
        return 'border-blue-300 bg-blue-50';
      default:
        return 'border-gray-300 bg-gray-50';
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-3xl mb-2">All Maintenance Requests</h2>
          <p className="text-gray-600">Manage and track all maintenance activities</p>
        </div>
      </div>

      {/* Filter */}
      <Card className="p-4">
        <div className="flex items-center gap-4">
          <label className="text-sm">Filter by status:</label>
          <Select value={statusFilter} onValueChange={setStatusFilter}>
            <SelectTrigger className="w-48">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All Requests</SelectItem>
              <SelectItem value="pending">Pending</SelectItem>
              <SelectItem value="in-progress">In Progress</SelectItem>
              <SelectItem value="completed">Completed</SelectItem>
            </SelectContent>
          </Select>
        </div>
      </Card>

      {/* Stats */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Card className="p-6">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-orange-100 rounded-lg">
              <Clock className="w-6 h-6 text-orange-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Pending</p>
              <p className="text-2xl">
                {maintenanceRequests.filter(m => m.status === 'pending').length}
              </p>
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
              <p className="text-2xl">
                {maintenanceRequests.filter(m => m.status === 'in-progress').length}
              </p>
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
              <p className="text-2xl">
                {maintenanceRequests.filter(m => m.status === 'completed').length}
              </p>
            </div>
          </div>
        </Card>
      </div>

      {/* Maintenance List */}
      <div className="space-y-4">
        {filteredRequests
          .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
          .map(request => {
            const property = properties.find(p => p.id === request.propertyId);
            return (
              <Card key={request.id} className={`p-6 border-2 ${getPriorityColor(request.priority)}`}>
                <div className="flex items-start justify-between mb-4">
                  <div className="flex-1">
                    <div className="flex items-center gap-2 mb-2">
                      <h3 className="text-lg">{request.title}</h3>
                      <Badge variant="outline" className="capitalize text-xs">
                        {request.priority} priority
                      </Badge>
                    </div>
                    <p className="text-sm text-gray-600 mb-3">{request.description}</p>
                    <div className="flex items-center gap-4 text-sm text-gray-600">
                      <span>{property?.title}</span>
                      <span>•</span>
                      <span>{property?.address}</span>
                      <span>•</span>
                      <span>Created: {new Date(request.createdAt).toLocaleDateString()}</span>
                    </div>
                    {request.assignedTo && (
                      <p className="text-sm text-gray-600 mt-2">
                        Assigned to: {request.assignedTo}
                      </p>
                    )}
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
                        <SelectTrigger className="w-48">
                          <SelectValue placeholder="Assign to..." />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="self">Assign to myself</SelectItem>
                          <SelectItem value="contractor1">ABC Plumbing</SelectItem>
                          <SelectItem value="contractor2">XYZ Electrical</SelectItem>
                        </SelectContent>
                      </Select>
                      <Button size="sm" variant="outline">Assign & Start</Button>
                    </>
                  )}
                  {request.status === 'in-progress' && (
                    <Button size="sm" variant="outline">
                      <CheckCircle className="w-4 h-4 mr-1" />
                      Mark Completed
                    </Button>
                  )}
                  <Button size="sm" variant="ghost">View Details</Button>
                  <Button size="sm" variant="ghost">Contact Tenant</Button>
                </div>
              </Card>
            );
          })}

        {filteredRequests.length === 0 && (
          <Card className="p-12 text-center">
            <Wrench className="w-12 h-12 mx-auto mb-3 text-gray-400" />
            <p className="text-gray-500">No maintenance requests found</p>
          </Card>
        )}
      </div>
    </div>
  );
}
