import { useState, useEffect } from 'react';
import { createPortal } from 'react-dom';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../ui/card';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogPortal, DialogOverlay } from '../ui/dialog';
import * as DialogPrimitive from "@radix-ui/react-dialog";
import { Textarea } from '../ui/textarea';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '../ui/select';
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
  Eye,
  Image as ImageIcon,
  ChevronLeft,
  ChevronRight,
  ZoomIn,
  UserPlus
} from 'lucide-react';
import { api, MaintenanceRequestDTO, MaintenanceImageDTO, PropertyManagerDTO, API_BASE_URL } from '../../lib/api';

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
  const [requestImages, setRequestImages] = useState<MaintenanceImageDTO[]>([]);
  const [loadingImages, setLoadingImages] = useState(false);
  const [showImageLightbox, setShowImageLightbox] = useState(false);
  const [selectedImageIndex, setSelectedImageIndex] = useState(0);
  
  // Property manager assignment state
  const [propertyManagers, setPropertyManagers] = useState<PropertyManagerDTO[]>([]);
  const [selectedAssignee, setSelectedAssignee] = useState<string>('');
  const [loadingPropertyManagers, setLoadingPropertyManagers] = useState(false);
  const [assigning, setAssigning] = useState(false);

  // Open image lightbox
  const openImageLightbox = (index: number) => {
    setSelectedImageIndex(index);
    setShowImageLightbox(true);
  };

  // Navigate to previous image
  const prevImage = () => {
    setSelectedImageIndex((prev) => (prev > 0 ? prev - 1 : requestImages.length - 1));
  };

  // Navigate to next image
  const nextImage = () => {
    setSelectedImageIndex((prev) => (prev < requestImages.length - 1 ? prev + 1 : 0));
  };

  // Fetch maintenance requests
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

  // Fetch property managers for assignment dropdown
  const fetchPropertyManagers = async () => {
    try {
      setLoadingPropertyManagers(true);
      const data = await api.users.getPropertyManagers();
      setPropertyManagers(data);
    } catch (err) {
      console.error('Error fetching property managers:', err);
      setPropertyManagers([]);
    } finally {
      setLoadingPropertyManagers(false);
    }
  };

  useEffect(() => {
    fetchPropertyManagers();
  }, []);

  // Fetch images for a request
  const fetchImages = async (requestId: number) => {
    try {
      setLoadingImages(true);
      const images = await api.maintenance.getImages(requestId, userEmail);
      setRequestImages(images);
    } catch (err) {
      console.error('Error fetching images:', err);
      setRequestImages([]);
    } finally {
      setLoadingImages(false);
    }
  };

  // Calculate stats
  const submittedCount = requests.filter(r => r.status === 'SUBMITTED').length;
  const inProgressCount = requests.filter(r => r.status === 'IN_PROGRESS').length;
  const completedCount = requests.filter(r => r.status === 'COMPLETED').length;
  const highPriorityCount = requests.filter(r => (r.priority === 'HIGH' || r.priority === 'URGENT') && r.status !== 'COMPLETED' && r.status !== 'CANCELLED').length;

  // Handle cancel request (from list view)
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

  // Handle opening details dialog
  const handleOpenDetails = (request: MaintenanceRequestDTO, e: React.MouseEvent) => {
    e.stopPropagation();
    setSelectedRequest(request);
    setEditableNotes(request.notes || '');
    setSelectedAssignee(request.assignedToId?.toString() || ''); // Set current assignee
    setRequestImages([]); // Clear previous images
    setShowDetailsDialog(true);
    fetchImages(request.requestId); // Fetch images for this request
  };

  // Handle assigning request to a property manager
  const handleAssignRequest = async () => {
    if (!selectedRequest || !selectedAssignee) return;
    
    try {
      setAssigning(true);
      await api.maintenance.updateStatus(selectedRequest.requestId, userEmail, {
        assignedToId: parseInt(selectedAssignee),
        notes: editableNotes || selectedRequest.notes
      });
      await fetchRequests();
      // Update the selected request with new assignee info
      const assignedManager = propertyManagers.find(pm => pm.id.toString() === selectedAssignee);
      if (assignedManager) {
        setSelectedRequest({
          ...selectedRequest,
          assignedToId: assignedManager.id,
          assignedToName: assignedManager.fullName.trim()
        });
      }
      alert('Request assigned successfully');
    } catch (err) {
      console.error('Error assigning request:', err);
      alert('Failed to assign request');
    } finally {
      setAssigning(false);
    }
  };

  // Handle start work action (set status to IN_PROGRESS)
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

  // Handle mark complete action (from dialog)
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

  // Handle save notes only (for IN_PROGRESS status)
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

  // Get status styling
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

  // Get priority styling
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

  // Format date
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
      {/* Stats Cards */}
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

      {/* High Priority Requests */}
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
                        {/* Action Buttons */}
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

      {/* All Requests */}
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
                        {request.assignedToName && (
                          <span className="flex items-center gap-1 text-indigo-600">
                            <UserPlus className="w-4 h-4" />
                            {request.assignedToName}
                          </span>
                        )}
                      </div>
                    </div>
                    
                    {/* Action Buttons */}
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

      {/* Request Details Dialog */}
      <Dialog 
        open={showDetailsDialog} 
        onOpenChange={(open) => {
          // Don't close the dialog if the image lightbox is open
          if (!open && showImageLightbox) {
            return;
          }
          setShowDetailsDialog(open);
        }}
        modal={!showImageLightbox}
      >
        <DialogContent className={`max-w-2xl max-h-[90vh] overflow-y-auto ${showImageLightbox ? 'pointer-events-none' : ''}`}>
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

              {/* Assignment Section - Editable for SUBMITTED and IN_PROGRESS */}
              {(selectedRequest.status === 'SUBMITTED' || selectedRequest.status === 'IN_PROGRESS') ? (
                <div className="border rounded-lg p-4 bg-gray-50">
                  <p className="text-gray-500 text-sm mb-2 flex items-center gap-2">
                    <UserPlus className="w-4 h-4" />
                    Assign to Property Manager
                  </p>
                  <div className="flex gap-2 items-center">
                    <Select
                      value={selectedAssignee}
                      onValueChange={setSelectedAssignee}
                    >
                      <SelectTrigger className="w-full bg-white">
                        <SelectValue placeholder={loadingPropertyManagers ? "Loading..." : "Select a property manager"} />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="unassigned">-- Unassigned --</SelectItem>
                        {propertyManagers.map((pm) => (
                          <SelectItem key={pm.id} value={pm.id.toString()}>
                            {pm.fullName.trim() || pm.email}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    <Button
                      onClick={handleAssignRequest}
                      disabled={assigning || !selectedAssignee || selectedAssignee === 'unassigned'}
                      size="sm"
                      variant="outline"
                    >
                      {assigning ? (
                        <Loader2 className="w-4 h-4 animate-spin" />
                      ) : (
                        'Assign'
                      )}
                    </Button>
                  </div>
                  {selectedRequest.assignedToName && (
                    <p className="text-sm text-green-600 mt-2">
                      Currently assigned to: <span className="font-medium">{selectedRequest.assignedToName}</span>
                    </p>
                  )}
                  {propertyManagers.length === 0 && !loadingPropertyManagers && (
                    <p className="text-sm text-gray-500 mt-2 italic">
                      No property managers available. Register property managers to enable assignment.
                    </p>
                  )}
                </div>
              ) : selectedRequest.assignedToName ? (
                <div>
                  <p className="text-gray-500 text-sm">Assigned To</p>
                  <p className="font-medium">{selectedRequest.assignedToName}</p>
                </div>
              ) : null}

              {/* Notes Section - Editable for SUBMITTED and IN_PROGRESS */}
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

              {/* Images Section */}
              <div>
                <p className="text-gray-500 text-sm mb-2">Attached Images</p>
                {loadingImages ? (
                  <div className="flex items-center justify-center p-4">
                    <Loader2 className="w-6 h-6 animate-spin text-gray-400" />
                  </div>
                ) : requestImages.length > 0 ? (
                  <div className="grid grid-cols-2 md:grid-cols-3 gap-2">
                    {requestImages.map((image, index) => (
                      <div 
                        key={image.imageId} 
                        className="relative group cursor-pointer"
                        onClick={() => openImageLightbox(index)}
                      >
                        <img
                          src={`${API_BASE_URL}/api/maintenance/${selectedRequest.requestId}/images/${image.imageId}/download?email=${encodeURIComponent(userEmail)}`}
                          alt={image.imageDescription || 'Maintenance image'}
                          className="w-full h-32 object-cover rounded-lg border bg-gray-100 transition-transform hover:scale-105"
                          onError={(e) => {
                            const target = e.target as HTMLImageElement;
                            target.style.display = 'none';
                            const parent = target.parentElement;
                            if (parent && !parent.querySelector('.error-placeholder')) {
                              const placeholder = document.createElement('div');
                              placeholder.className = 'error-placeholder w-full h-32 flex items-center justify-center bg-gray-100 rounded-lg border text-gray-400 text-xs';
                              placeholder.innerHTML = '<span>Image unavailable</span>';
                              parent.insertBefore(placeholder, target);
                            }
                          }}
                        />
                        {/* Zoom icon overlay on hover */}
                        <div className="absolute inset-0 bg-black/0 group-hover:bg-black/30 transition-colors rounded-lg flex items-center justify-center">
                          <ZoomIn className="w-8 h-8 text-white opacity-0 group-hover:opacity-100 transition-opacity" />
                        </div>
                      </div>
                    ))}
                  </div>
                ) : (
                  <p className="text-gray-400 text-sm italic">No images attached</p>
                )}
              </div>

              {/* Action Buttons based on status */}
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
                      className="bg-green-600 hover:bg-green-700 text-white"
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

      {/* Image Lightbox - Portal to render above everything */}
      {showImageLightbox && requestImages.length > 0 && selectedRequest && createPortal(
        <div 
          className="fixed inset-0 flex items-center justify-center"
          style={{ zIndex: 99999, pointerEvents: 'auto' }}
        >
          {/* Solid dark overlay - clicking this closes the lightbox */}
          <div 
            className="absolute inset-0 cursor-pointer"
            style={{ backgroundColor: 'rgba(0, 0, 0, 0.95)', pointerEvents: 'auto' }}
            onClick={() => setShowImageLightbox(false)}
          />
          
          {/* Popup container */}
          <div 
            className="relative bg-gray-900 rounded-xl shadow-2xl p-4 flex flex-col border border-gray-700"
            style={{ zIndex: 100000, maxWidth: '90vw', maxHeight: '85vh', pointerEvents: 'auto' }}
          >
            {/* Header with close button and counter */}
            <div className="flex items-center justify-between mb-3">
              <div className="px-3 py-1 rounded-full bg-gray-700 text-white text-sm font-medium">
                Image {selectedImageIndex + 1} of {requestImages.length}
              </div>
              {/* Close button - white background, black X, very visible */}
              <button
                type="button"
                onClick={() => setShowImageLightbox(false)}
                className="p-2 rounded-full bg-white hover:bg-gray-200 transition-colors shadow-lg cursor-pointer"
              >
                <X className="w-6 h-6 text-black" />
              </button>
            </div>

            {/* Image container with navigation arrows OUTSIDE */}
            <div className="flex items-center gap-4">
              {/* Previous button - LEFT of image, white bg, black arrow */}
              {requestImages.length > 1 ? (
                <button
                  type="button"
                  onClick={() => setSelectedImageIndex((prev) => (prev > 0 ? prev - 1 : requestImages.length - 1))}
                  className="flex-shrink-0 p-3 rounded-full bg-white hover:bg-gray-200 transition-colors shadow-lg cursor-pointer"
                >
                  <ChevronLeft className="w-8 h-8 text-black" />
                </button>
              ) : (
                <div className="w-14" /> 
              )}

              {/* Main image */}
              <img
                src={`${API_BASE_URL}/api/maintenance/${selectedRequest.requestId}/images/${requestImages[selectedImageIndex]?.imageId}/download?email=${encodeURIComponent(userEmail)}`}
                alt={requestImages[selectedImageIndex]?.imageDescription || 'Maintenance image'}
                className="max-h-[65vh] object-contain rounded-lg"
                style={{ maxWidth: 'calc(90vw - 160px)' }}
              />

              {/* Next button - RIGHT of image, white bg, black arrow */}
              {requestImages.length > 1 ? (
                <button
                  type="button"
                  onClick={() => setSelectedImageIndex((prev) => (prev < requestImages.length - 1 ? prev + 1 : 0))}
                  className="flex-shrink-0 p-3 rounded-full bg-white hover:bg-gray-200 transition-colors shadow-lg cursor-pointer"
                >
                  <ChevronRight className="w-8 h-8 text-black" />
                </button>
              ) : (
                <div className="w-14" />
              )}
            </div>
          </div>
        </div>,
        document.body
      )}
    </div>
  );
}
