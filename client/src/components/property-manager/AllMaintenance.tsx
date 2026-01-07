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
  ZoomIn
} from 'lucide-react';
import { api, MaintenanceRequestDTO, MaintenanceImageDTO, API_BASE_URL } from '../../lib/api';

interface AllMaintenanceProps {
  userEmail: string;
}

export function AllMaintenance({ userEmail }: AllMaintenanceProps) {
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
  const [statusFilter, setStatusFilter] = useState<string>('all');

  // Stats
  const [pendingCount, setPendingCount] = useState(0);
  const [inProgressCount, setInProgressCount] = useState(0);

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

  // Fetch maintenance requests assigned to this property manager
  const fetchRequests = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await api.maintenance.getAssignedRequests(userEmail);
      setRequests(data);
    } catch (err) {
      console.error('Error fetching maintenance requests:', err);
      setError('Failed to load maintenance requests');
    } finally {
      setLoading(false);
    }
  };

  // Fetch stats
  const fetchStats = async () => {
    try {
      const [pendingRes, inProgressRes] = await Promise.all([
        api.maintenance.getAssignedPendingCount(userEmail),
        api.maintenance.getAssignedInProgressCount(userEmail)
      ]);
      setPendingCount(pendingRes.count || 0);
      setInProgressCount(inProgressRes.count || 0);
    } catch (err) {
      console.error('Error fetching stats:', err);
    }
  };

  useEffect(() => {
    fetchRequests();
    fetchStats();
  }, [userEmail]);

  // Fetch images when a request is selected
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

  // Handle viewing request details
  const handleViewDetails = (request: MaintenanceRequestDTO) => {
    setSelectedRequest(request);
    setEditableNotes(request.notes || '');
    setShowDetailsDialog(true);
    fetchImages(request.requestId);
  };

  // Handle status update
  const handleStatusUpdate = async (requestId: number, newStatus: string) => {
    try {
      setUpdating(true);
      await api.maintenance.updateStatus(requestId, userEmail, { status: newStatus });
      await fetchRequests();
      await fetchStats();
      
      // Refresh selected request if it's the same one
      if (selectedRequest?.requestId === requestId) {
        const updated = await api.maintenance.getById(requestId);
        setSelectedRequest(updated);
      }
    } catch (err) {
      console.error('Error updating status:', err);
    } finally {
      setUpdating(false);
    }
  };

  // Handle quick actions from list
  const handleQuickAction = async (requestId: number, action: 'start' | 'complete') => {
    const newStatus = action === 'start' ? 'IN_PROGRESS' : 'COMPLETED';
    try {
      setActionLoading(requestId);
      await api.maintenance.updateStatus(requestId, userEmail, { status: newStatus });
      await fetchRequests();
      await fetchStats();
    } catch (err) {
      console.error('Error updating status:', err);
    } finally {
      setActionLoading(null);
    }
  };

  // Handle saving notes
  const handleSaveNotes = async () => {
    if (!selectedRequest) return;
    
    try {
      setUpdating(true);
      await api.maintenance.addNotes(selectedRequest.requestId, userEmail, editableNotes);
      await fetchRequests();
      
      // Refresh selected request
      const updated = await api.maintenance.getById(selectedRequest.requestId);
      setSelectedRequest(updated);
    } catch (err) {
      console.error('Error saving notes:', err);
    } finally {
      setUpdating(false);
    }
  };

  // Filter requests based on status
  const filteredRequests = requests.filter(request => {
    if (statusFilter === 'all') return true;
    return request.status?.toLowerCase() === statusFilter.toLowerCase() ||
           request.status?.toLowerCase().replace('_', '-') === statusFilter;
  });

  // Get priority color
  const getPriorityColor = (priority: string) => {
    const p = priority?.toUpperCase();
    switch (p) {
      case 'URGENT':
        return 'bg-red-100 text-red-800 border-red-200';
      case 'HIGH':
        return 'bg-orange-100 text-orange-800 border-orange-200';
      case 'MEDIUM':
        return 'bg-yellow-100 text-yellow-800 border-yellow-200';
      case 'LOW':
        return 'bg-green-100 text-green-800 border-green-200';
      default:
        return 'bg-gray-100 text-gray-800 border-gray-200';
    }
  };

  // Get status color
  const getStatusColor = (status: string) => {
    const s = status?.toUpperCase();
    switch (s) {
      case 'SUBMITTED':
        return 'bg-blue-100 text-blue-800';
      case 'IN_PROGRESS':
        return 'bg-yellow-100 text-yellow-800';
      case 'COMPLETED':
        return 'bg-green-100 text-green-800';
      case 'CANCELLED':
        return 'bg-gray-100 text-gray-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  // Format status for display
  const formatStatus = (status: string) => {
    return status?.replace('_', ' ').toLowerCase().replace(/\b\w/g, l => l.toUpperCase()) || 'Unknown';
  };

  // Completed count
  const completedCount = requests.filter(r => r.status?.toUpperCase() === 'COMPLETED').length;

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Loader2 className="w-8 h-8 animate-spin text-gray-400" />
      </div>
    );
  }

  if (error) {
    return (
      <div className="flex flex-col items-center justify-center h-64">
        <AlertTriangle className="w-12 h-12 text-red-500 mb-4" />
        <p className="text-red-500 mb-4">{error}</p>
        <Button onClick={fetchRequests}>Try Again</Button>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-3xl mb-2">My Assigned Maintenance</h2>
          <p className="text-gray-600">Manage maintenance requests assigned to you</p>
        </div>
        <Button onClick={fetchRequests} variant="outline" size="sm">
          <Loader2 className={`w-4 h-4 mr-2 ${loading ? 'animate-spin' : ''}`} />
          Refresh
        </Button>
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
              <SelectItem value="submitted">Pending</SelectItem>
              <SelectItem value="in_progress">In Progress</SelectItem>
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
              <p className="text-2xl">{pendingCount}</p>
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
              <p className="text-2xl">{inProgressCount}</p>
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
              <p className="text-2xl">{completedCount}</p>
            </div>
          </div>
        </Card>
      </div>

      {/* Maintenance List */}
      <div className="space-y-4">
        {filteredRequests.length === 0 ? (
          <Card className="p-12 text-center">
            <Wrench className="w-12 h-12 mx-auto mb-3 text-gray-400" />
            <p className="text-gray-500">
              {requests.length === 0 
                ? 'No maintenance requests have been assigned to you yet'
                : 'No requests match the selected filter'}
            </p>
          </Card>
        ) : (
          filteredRequests
            .sort((a, b) => new Date(b.createdAt || 0).getTime() - new Date(a.createdAt || 0).getTime())
            .map(request => (
              <Card key={request.requestId} className="p-6">
                <div className="flex items-start justify-between mb-4">
                  <div className="flex-1">
                    <div className="flex items-center gap-2 mb-2">
                      <h3 className="text-lg font-medium">{request.title}</h3>
                      <Badge className={getPriorityColor(request.priority || '')}>
                        {request.priority || 'N/A'}
                      </Badge>
                      <Badge className={getStatusColor(request.status || '')}>
                        {formatStatus(request.status || '')}
                      </Badge>
                    </div>
                    <p className="text-sm text-gray-600 mb-3 line-clamp-2">{request.description}</p>
                    <div className="flex items-center gap-4 text-sm text-gray-500">
                      <span className="flex items-center gap-1">
                        <Home className="w-4 h-4" />
                        {request.propertyName || 'Unknown Property'}
                      </span>
                      <span className="flex items-center gap-1">
                        <User className="w-4 h-4" />
                        {request.tenantName || 'Unknown Tenant'}
                      </span>
                      <span className="flex items-center gap-1">
                        <Calendar className="w-4 h-4" />
                        {request.createdAt ? new Date(request.createdAt).toLocaleDateString() : 'Unknown'}
                      </span>
                    </div>
                  </div>
                </div>

                <div className="flex items-center gap-2">
                  {request.status?.toUpperCase() === 'SUBMITTED' && (
                    <Button 
                      size="sm" 
                      variant="outline"
                      onClick={() => handleQuickAction(request.requestId, 'start')}
                      disabled={actionLoading === request.requestId}
                    >
                      {actionLoading === request.requestId ? (
                        <Loader2 className="w-4 h-4 mr-1 animate-spin" />
                      ) : (
                        <Play className="w-4 h-4 mr-1" />
                      )}
                      Start Work
                    </Button>
                  )}
                  {request.status?.toUpperCase() === 'IN_PROGRESS' && (
                    <Button 
                      size="sm" 
                      variant="outline"
                      onClick={() => handleQuickAction(request.requestId, 'complete')}
                      disabled={actionLoading === request.requestId}
                    >
                      {actionLoading === request.requestId ? (
                        <Loader2 className="w-4 h-4 mr-1 animate-spin" />
                      ) : (
                        <CheckCircle className="w-4 h-4 mr-1" />
                      )}
                      Mark Completed
                    </Button>
                  )}
                  <Button 
                    size="sm" 
                    variant="ghost"
                    onClick={() => handleViewDetails(request)}
                  >
                    <Eye className="w-4 h-4 mr-1" />
                    View Details
                  </Button>
                </div>
              </Card>
            ))
        )}
      </div>

      {/* Details Dialog */}
      <Dialog open={showDetailsDialog} onOpenChange={setShowDetailsDialog}>
        <DialogContent className="max-w-3xl max-h-[90vh] overflow-y-auto">
          {selectedRequest && (
            <>
              <DialogHeader>
                <DialogTitle className="flex items-center gap-2">
                  {selectedRequest.title}
                  <Badge className={getPriorityColor(selectedRequest.priority || '')}>
                    {selectedRequest.priority || 'N/A'}
                  </Badge>
                </DialogTitle>
                <DialogDescription>
                  Request ID: #{selectedRequest.requestId}
                </DialogDescription>
              </DialogHeader>

              <div className="space-y-6">
                {/* Status Section */}
                <div className="flex items-center justify-between p-4 bg-gray-50 rounded-lg">
                  <div>
                    <p className="text-sm text-gray-600">Current Status</p>
                    <Badge className={`mt-1 ${getStatusColor(selectedRequest.status || '')}`}>
                      {formatStatus(selectedRequest.status || '')}
                    </Badge>
                  </div>
                  <div className="flex gap-2">
                    {selectedRequest.status?.toUpperCase() === 'SUBMITTED' && (
                      <Button
                        onClick={() => handleStatusUpdate(selectedRequest.requestId, 'IN_PROGRESS')}
                        disabled={updating}
                        size="sm"
                      >
                        {updating ? <Loader2 className="w-4 h-4 mr-1 animate-spin" /> : <Play className="w-4 h-4 mr-1" />}
                        Start Work
                      </Button>
                    )}
                    {selectedRequest.status?.toUpperCase() === 'IN_PROGRESS' && (
                      <Button
                        onClick={() => handleStatusUpdate(selectedRequest.requestId, 'COMPLETED')}
                        disabled={updating}
                        size="sm"
                        variant="default"
                      >
                        {updating ? <Loader2 className="w-4 h-4 mr-1 animate-spin" /> : <CheckCircle className="w-4 h-4 mr-1" />}
                        Mark Completed
                      </Button>
                    )}
                  </div>
                </div>

                {/* Details Grid */}
                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <p className="text-sm text-gray-600">Property</p>
                    <p className="font-medium">{selectedRequest.propertyName || 'Unknown'}</p>
                    <p className="text-sm text-gray-500">{selectedRequest.propertyAddress || ''}</p>
                  </div>
                  <div>
                    <p className="text-sm text-gray-600">Tenant</p>
                    <p className="font-medium">{selectedRequest.tenantName || 'Unknown'}</p>
                    <p className="text-sm text-gray-500">{selectedRequest.tenantEmail || ''}</p>
                  </div>
                  <div>
                    <p className="text-sm text-gray-600">Category</p>
                    <p className="font-medium">{selectedRequest.category || 'General'}</p>
                  </div>
                  <div>
                    <p className="text-sm text-gray-600">Submitted</p>
                    <p className="font-medium">
                      {selectedRequest.createdAt 
                        ? new Date(selectedRequest.createdAt).toLocaleDateString()
                        : 'Unknown'}
                    </p>
                  </div>
                </div>

                {/* Description */}
                <div>
                  <p className="text-sm text-gray-600 mb-2">Description</p>
                  <p className="p-3 bg-gray-50 rounded-lg">{selectedRequest.description}</p>
                </div>

                {/* Images Section */}
                <div>
                  <p className="text-sm text-gray-600 mb-2">Attached Images</p>
                  {loadingImages ? (
                    <div className="flex items-center justify-center h-24">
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

                {/* Notes Section */}
                <div>
                  <p className="text-sm text-gray-600 mb-2">Notes</p>
                  <Textarea
                    value={editableNotes}
                    onChange={(e) => setEditableNotes(e.target.value)}
                    placeholder="Add notes about this maintenance request..."
                    className="min-h-[100px]"
                  />
                  <Button
                    onClick={handleSaveNotes}
                    disabled={updating || editableNotes === (selectedRequest.notes || '')}
                    className="mt-2"
                    size="sm"
                  >
                    {updating ? <Loader2 className="w-4 h-4 mr-1 animate-spin" /> : null}
                    Save Notes
                  </Button>
                </div>
              </div>
            </>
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
