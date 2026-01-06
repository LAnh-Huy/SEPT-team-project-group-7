import { useState, useEffect } from 'react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../ui/card';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from '../ui/dialog';
import { Textarea } from '../ui/textarea';
import { 
  Wrench, 
  Clock, 
  CheckCircle, 
  AlertTriangle, 
  Loader2,
  Calendar,
  Home,
  User,
  XCircle,
  Play,
  X,
  Eye
} from 'lucide-react';
import { api, MaintenanceRequestDTO } from '../../lib/api';

interface LandlordMaintenanceProps {
  userEmail: string;
}

export function LandlordMaintenance({ userEmail }: LandlordMaintenanceProps) {
  const [requests, setRequests] = useState<MaintenanceRequestDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [selectedRequest, setSelectedRequest] = useState<MaintenanceRequestDTO | null>(null);
  const [showDetailsDialog, setShowDetailsDialog] = useState(false);
  const [editableNotes, setEditableNotes] = useState('');
  const [updating, setUpdating] = useState(false);
  const [actionLoading, setActionLoading] = useState<number | null>(null);

  const fetchRequests = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await api.maintenance.getLandlordRequests(userEmail);
      setRequests(data);
    } catch (err) {
      console.error('Error fetching maintenance requests:', err);
      setError('Failed to load maintenance requests');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRequests();
  }, [userEmail]);

  const submittedCount = requests.filter(r => r.status === 'SUBMITTED').length;
  const inProgressCount = requests.filter(r => r.status === 'IN_PROGRESS').length;
  const completedCount = requests.filter(r => r.status === 'COMPLETED').length;
  const highPriorityCount = requests.filter(r => (r.priority === 'HIGH' || r.priority === 'URGENT') && r.status !== 'COMPLETED' && r.status !== 'CANCELLED').length;

  const handleCancelRequest = async (requestId: number, e: React.MouseEvent) => {
    e.stopPropagation();
    if (!confirm('Are you sure you want to cancel this request?')) return;
    
    try {
      setActionLoading(requestId);
      await api.maintenance.updateStatus(requestId, userEmail, {
        status: 'CANCELLED',
        notes: 'Cancelled by landlord'
      });
      await fetchRequests();
    } catch (err) {
      console.error('Error cancelling request:', err);
      alert('Failed to cancel request');
    } finally {
      setActionLoading(null);
    }
  };

  const handleOpenDetails = (request: MaintenanceRequestDTO, e: React.MouseEvent) => {
    e.stopPropagation();
    setSelectedRequest(request);
    setEditableNotes(request.notes || '');
    setShowDetailsDialog(true);
  };

  const handleStartWork = async () => {
    if (!selectedRequest) return;
    
    try {
      setUpdating(true);
      await api.maintenance.updateStatus(selectedRequest.requestId, userEmail, {
        status: 'IN_PROGRESS',
        notes: editableNotes || 'Work started'
      });
      await fetchRequests();
      setShowDetailsDialog(false);
      setSelectedRequest(null);
      setEditableNotes('');
    } catch (err) {
      console.error('Error starting work:', err);
      alert('Failed to start work');
    } finally {
      setUpdating(false);
    }
  };

  const handleMarkComplete = async () => {
    if (!selectedRequest) return;
    
    try {
      setUpdating(true);
      await api.maintenance.updateStatus(selectedRequest.requestId, userEmail, {
        status: 'COMPLETED',
        notes: editableNotes || 'Work completed'
      });
      await fetchRequests();
      setShowDetailsDialog(false);
      setSelectedRequest(null);
      setEditableNotes('');
    } catch (err) {
      console.error('Error completing request:', err);
      alert('Failed to mark as complete');
    } finally {
      setUpdating(false);
    }
  };

  const handleDirectComplete = async (requestId: number, e: React.MouseEvent) => {
    e.stopPropagation();
    if (!confirm('Are you sure you want to mark this request as complete?')) return;
    
    try {
      setActionLoading(requestId);
      await api.maintenance.updateStatus(requestId, userEmail, {
        status: 'COMPLETED',
        notes: 'Work completed'
      });
      await fetchRequests();
    } catch (err) {
      console.error('Error completing request:', err);
      alert('Failed to mark as complete');
    } finally {
      setActionLoading(null);
    }
  };

  const handleSaveNotes = async () => {
    if (!selectedRequest) return;
    
    try {
      setUpdating(true);
      await api.maintenance.addNotes(selectedRequest.requestId, userEmail, editableNotes);
      await fetchRequests();
      setSelectedRequest({ ...selectedRequest, notes: editableNotes });
      alert('Notes saved successfully');
    } catch (err) {
      console.error('Error saving notes:', err);
      alert('Failed to save notes');
    } finally {
      setUpdating(false);
    }
  };

  const getStatusBadge = (status: string) => {
    switch (status) {
      case 'SUBMITTED':
        return <Badge className="bg-orange-100 text-orange-700 hover:bg-orange-100"><Clock className="w-3 h-3 mr-1" />Submitted</Badge>;
      case 'IN_PROGRESS':
        return <Badge className="bg-blue-100 text-blue-700 hover:bg-blue-100"><Wrench className="w-3 h-3 mr-1" />In Progress</Badge>;
      case 'COMPLETED':
        return <Badge className="bg-green-100 text-green-700 hover:bg-green-100"><CheckCircle className="w-3 h-3 mr-1" />Completed</Badge>;
      case 'CANCELLED':
        return <Badge className="bg-gray-100 text-gray-700 hover:bg-gray-100"><XCircle className="w-3 h-3 mr-1" />Cancelled</Badge>;
      default:
        return <Badge variant="outline">{status}</Badge>;
    }
  };

  const getPriorityBadge = (priority: string) => {
    switch (priority) {
      case 'URGENT':
        return <Badge className="bg-red-600 text-white"><AlertTriangle className="w-3 h-3 mr-1" />Urgent</Badge>;
      case 'HIGH':
        return <Badge className="bg-red-100 text-red-700 hover:bg-red-100"><AlertTriangle className="w-3 h-3 mr-1" />High</Badge>;
      case 'MEDIUM':
        return <Badge className="bg-yellow-100 text-yellow-700 hover:bg-yellow-100">Medium</Badge>;
      case 'LOW':
        return <Badge className="bg-gray-100 text-gray-700 hover:bg-gray-100">Low</Badge>;
      default:
        return <Badge variant="outline">{priority}</Badge>;
    }
  };

  const formatDate = (dateString: string | undefined) => {
    if (!dateString) return 'N/A';
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Loader2 className="w-8 h-8 animate-spin text-indigo-600" />
      </div>
    );
  }

  if (error) {
    return (
      <Card>
        <CardContent className="py-8">
          <div className="text-center text-red-600">
            <AlertTriangle className="w-12 h-12 mx-auto mb-4" />
            <p>{error}</p>
            <Button onClick={fetchRequests} className="mt-4">Try Again</Button>
          </div>
        </CardContent>
      </Card>
    );
  }

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <Card>
          <CardHeader className="pb-2">
            <CardDescription>Submitted</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="flex items-center gap-2">
              <Clock className="w-5 h-5 text-orange-600" />
              <span className="text-2xl font-bold text-orange-600">{submittedCount}</span>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="pb-2">
            <CardDescription>In Progress</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="flex items-center gap-2">
              <Wrench className="w-5 h-5 text-blue-600" />
              <span className="text-2xl font-bold text-blue-600">{inProgressCount}</span>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="pb-2">
            <CardDescription>Completed</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="flex items-center gap-2">
              <CheckCircle className="w-5 h-5 text-green-600" />
              <span className="text-2xl font-bold text-green-600">{completedCount}</span>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="pb-2">
            <CardDescription>High Priority</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="flex items-center gap-2">
              <AlertTriangle className="w-5 h-5 text-red-600" />
              <span className="text-2xl font-bold text-red-600">{highPriorityCount}</span>
            </div>
          </CardContent>
        </Card>
      </div>

      {highPriorityCount > 0 && (
        <Card className="border-red-200 bg-red-50">
          <CardHeader>
            <CardTitle className="text-red-700 flex items-center gap-2">
              <AlertTriangle className="w-5 h-5" />
              High Priority Requests
            </CardTitle>
            <CardDescription className="text-red-600">These need immediate attention</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="space-y-3">
              {requests
                .filter(r => (r.priority === 'HIGH' || r.priority === 'URGENT') && r.status !== 'COMPLETED' && r.status !== 'CANCELLED')
                .map((request) => (
                  <div 
                    key={request.requestId} 
                    className="p-4 bg-white border border-red-200 rounded-lg"
                  >
                    <div className="flex items-start justify-between">
                      <div className="flex-1">
                        <h4 className="font-medium">{request.title}</h4>
                        <p className="text-sm text-gray-600 mt-1">{request.propertyAddress}</p>
                        <p className="text-sm text-gray-500 mt-1">Tenant: {request.tenantName}</p>
                      </div>
                      <div className="flex flex-col gap-2 items-end">
                        {getStatusBadge(request.status)}
                        <span className="text-xs text-gray-500">{formatDate(request.submittedDate)}</span>
                        {request.status === 'SUBMITTED' && (
                          <div className="flex gap-2 mt-2">
                            <Button 
                              size="sm" 
                              variant="outline"
                              className="text-red-600 border-red-300 hover:bg-red-50"
                              onClick={(e) => handleCancelRequest(request.requestId, e)}
                              disabled={actionLoading === request.requestId}
                            >
                              {actionLoading === request.requestId ? (
                                <Loader2 className="w-3 h-3 animate-spin" />
                              ) : (
                                <><X className="w-3 h-3 mr-1" />Cancel</>
                              )}
                            </Button>
                            <Button 
                              size="sm"
                              onClick={(e) => handleOpenDetails(request, e)}
                            >
                              <Play className="w-3 h-3 mr-1" />Start Work
                            </Button>
                          </div>
                        )}
                        {request.status === 'IN_PROGRESS' && (
                          <div className="flex gap-2 mt-2">
                            <Button 
                              size="sm"
                              variant="outline"
                              onClick={(e) => handleOpenDetails(request, e)}
                            >
                              <Eye className="w-3 h-3 mr-1" />View
                            </Button>
                            <Button 
                              size="sm"
                              variant="default"
                              style={{ backgroundColor: '#16a34a', color: 'white' }}
                              onClick={(e) => handleDirectComplete(request.requestId, e)}
                              disabled={actionLoading === request.requestId}
                            >
                              {actionLoading === request.requestId ? (
                                <Loader2 className="w-3 h-3 animate-spin" />
                              ) : (
                                <><CheckCircle className="w-3 h-3 mr-1" />Complete</>
                              )}
                            </Button>
                          </div>
                        )}
                      </div>
                    </div>
                  </div>
                ))}
            </div>
          </CardContent>
        </Card>
      )}

      <Card>
        <CardHeader>
          <CardTitle>All Maintenance Requests</CardTitle>
          <CardDescription>
            {requests.length} total requests for your properties
          </CardDescription>
        </CardHeader>
        <CardContent>
          {requests.length === 0 ? (
            <div className="text-center py-8 text-gray-500">
              <Wrench className="w-12 h-12 mx-auto mb-4 text-gray-400" />
              <p>No maintenance requests yet</p>
              <p className="text-sm mt-2">Requests from your tenants will appear here</p>
            </div>
          ) : (
            <div className="space-y-3">
              {requests.map((request) => (
                <div 
                  key={request.requestId} 
                  className="p-4 border rounded-lg hover:bg-gray-50 transition-colors"
                >
                  <div className="flex items-start justify-between">
                    <div className="flex-1">
                      <div className="flex items-center gap-2 mb-1">
                        <h4 className="font-medium">{request.title}</h4>
                        {getPriorityBadge(request.priority)}
                        {getStatusBadge(request.status)}
                      </div>
                      <p className="text-sm text-gray-600 line-clamp-2">{request.description}</p>
                      <div className="flex items-center gap-4 mt-2 text-sm text-gray-500">
                        <span className="flex items-center gap-1">
                          <Home className="w-4 h-4" />
                          {request.propertyName}
                        </span>
                        <span className="flex items-center gap-1">
                          <User className="w-4 h-4" />
                          {request.tenantName}
                        </span>
                        <span className="flex items-center gap-1">
                          <Calendar className="w-4 h-4" />
                          {formatDate(request.submittedDate)}
                        </span>
                      </div>
                    </div>
                    
                    <div className="ml-4 flex gap-2">
                      {request.status === 'SUBMITTED' && (
                        <>
                          <Button 
                            size="sm" 
                            variant="outline"
                            className="text-red-600 border-red-300 hover:bg-red-50"
                            onClick={(e) => handleCancelRequest(request.requestId, e)}
                            disabled={actionLoading === request.requestId}
                          >
                            {actionLoading === request.requestId ? (
                              <Loader2 className="w-3 h-3 animate-spin" />
                            ) : (
                              <><X className="w-3 h-3 mr-1" />Cancel</>
                            )}
                          </Button>
                          <Button 
                            size="sm"
                            onClick={(e) => handleOpenDetails(request, e)}
                          >
                            <Play className="w-3 h-3 mr-1" />Start Work
                          </Button>
                        </>
                      )}
                      {request.status === 'IN_PROGRESS' && (
                        <>
                          <Button 
                            size="sm"
                            variant="outline"
                            onClick={(e) => handleOpenDetails(request, e)}
                          >
                            <Eye className="w-3 h-3 mr-1" />View
                          </Button>
                          <Button 
                            size="sm"
                            variant="default"
                            style={{ backgroundColor: '#16a34a', color: 'white' }}
                            onClick={(e) => handleDirectComplete(request.requestId, e)}
                            disabled={actionLoading === request.requestId}
                          >
                            {actionLoading === request.requestId ? (
                              <Loader2 className="w-3 h-3 animate-spin" />
                            ) : (
                              <><CheckCircle className="w-3 h-3 mr-1" />Complete</>
                            )}
                          </Button>
                        </>
                      )}
                      {(request.status === 'COMPLETED' || request.status === 'CANCELLED') && (
                        <Button 
                          size="sm"
                          variant="outline"
                          onClick={(e) => handleOpenDetails(request, e)}
                        >
                          View Details
                        </Button>
                      )}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </CardContent>
      </Card>

      <Dialog open={showDetailsDialog} onOpenChange={setShowDetailsDialog}>
        <DialogContent className="max-w-2xl">
          <DialogHeader>
            <DialogTitle>Maintenance Request Details</DialogTitle>
            <DialogDescription>
              Request #{selectedRequest?.requestId}
            </DialogDescription>
          </DialogHeader>
          
          {selectedRequest && (
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-semibold">{selectedRequest.title}</h3>
                <div className="flex gap-2">
                  {getPriorityBadge(selectedRequest.priority)}
                  {getStatusBadge(selectedRequest.status)}
                </div>
              </div>

              <div className="grid grid-cols-2 gap-4 text-sm">
                <div>
                  <p className="text-gray-500">Property</p>
                  <p className="font-medium">{selectedRequest.propertyName}</p>
                  <p className="text-gray-600">{selectedRequest.propertyAddress}</p>
                </div>
                <div>
                  <p className="text-gray-500">Tenant</p>
                  <p className="font-medium">{selectedRequest.tenantName}</p>
                  <p className="text-gray-600">{selectedRequest.tenantEmail}</p>
                </div>
              </div>

              <div>
                <p className="text-gray-500 text-sm">Description</p>
                <p className="mt-1 p-3 bg-gray-50 rounded-lg">{selectedRequest.description}</p>
              </div>

              {selectedRequest.category && (
                <div>
                  <p className="text-gray-500 text-sm">Category</p>
                  <p className="font-medium">{selectedRequest.category.replace('_', ' ')}</p>
                </div>
              )}

              <div className="grid grid-cols-3 gap-4 text-sm">
                <div>
                  <p className="text-gray-500">Submitted</p>
                  <p className="font-medium">{formatDate(selectedRequest.submittedDate)}</p>
                </div>
                {selectedRequest.startedDate && (
                  <div>
                    <p className="text-gray-500">Started</p>
                    <p className="font-medium">{formatDate(selectedRequest.startedDate)}</p>
                  </div>
                )}
                {selectedRequest.completedDate && (
                  <div>
                    <p className="text-gray-500">Completed</p>
                    <p className="font-medium">{formatDate(selectedRequest.completedDate)}</p>
                  </div>
                )}
              </div>

              {selectedRequest.assignedToName && (
                <div>
                  <p className="text-gray-500 text-sm">Assigned To</p>
                  <p className="font-medium">{selectedRequest.assignedToName}</p>
                </div>
              )}

              {(selectedRequest.status === 'SUBMITTED' || selectedRequest.status === 'IN_PROGRESS') ? (
                <div>
                  <p className="text-gray-500 text-sm mb-2">Notes</p>
                  <Textarea
                    value={editableNotes}
                    onChange={(e) => setEditableNotes(e.target.value)}
                    placeholder="Add notes about this maintenance request..."
                    rows={4}
                    className="w-full"
                  />
                </div>
              ) : selectedRequest.notes ? (
                <div>
                  <p className="text-gray-500 text-sm">Notes</p>
                  <p className="mt-1 p-3 bg-gray-50 rounded-lg whitespace-pre-wrap text-sm">{selectedRequest.notes}</p>
                </div>
              ) : null}

              <div className="flex gap-2 pt-4 border-t">
                {selectedRequest.status === 'SUBMITTED' && (
                  <>
                    <Button 
                      onClick={handleStartWork}
                      disabled={updating}
                    >
                      {updating ? (
                        <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                      ) : (
                        <Play className="w-4 h-4 mr-2" />
                      )}
                      Start Work
                    </Button>
                    <Button 
                      variant="outline"
                      onClick={handleSaveNotes}
                      disabled={updating}
                    >
                      Add Notes
                    </Button>
                  </>
                )}
                
                {selectedRequest.status === 'IN_PROGRESS' && (
                  <>
                    <Button 
                      onClick={handleMarkComplete}
                      disabled={updating}
                      className="bg-green-600 hover:bg-green-700"
                    >
                      {updating ? (
                        <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                      ) : (
                        <CheckCircle className="w-4 h-4 mr-2" />
                      )}
                      Mark Complete
                    </Button>
                    <Button 
                      variant="outline"
                      onClick={handleSaveNotes}
                      disabled={updating}
                    >
                      Save Notes
                    </Button>
                  </>
                )}

                <Button 
                  variant="outline" 
                  onClick={() => setShowDetailsDialog(false)}
                  className="ml-auto"
                >
                  Close
                </Button>
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>
    </div>
  );
}
