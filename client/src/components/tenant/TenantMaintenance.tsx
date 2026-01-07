import { useState, useEffect, useRef } from 'react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '../ui/card';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';
import { Input } from '../ui/input';
import { Textarea } from '../ui/textarea';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '../ui/select';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from '../ui/dialog';
import { 
  Plus, Wrench, Clock, CheckCircle, XCircle, AlertTriangle, 
  Eye, Loader2, Home, Upload, X, Image as ImageIcon
} from 'lucide-react';
import { api, MaintenanceRequestDTO, MaintenanceImageDTO, RentedPropertyDTO } from '../../lib/api';

interface TenantMaintenanceProps {
  userEmail: string;
}

export function TenantMaintenance({ userEmail }: TenantMaintenanceProps) {
  const [requests, setRequests] = useState<MaintenanceRequestDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  
  // Rented properties for dropdown
  const [rentedProperties, setRentedProperties] = useState<RentedPropertyDTO[]>([]);
  const [loadingProperties, setLoadingProperties] = useState(true);
  
  // Create dialog state
  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [creating, setCreating] = useState(false);
  const [newRequest, setNewRequest] = useState({
    propertyId: 0,
    title: '',
    description: '',
    priority: 'MEDIUM',
    category: 'OTHER'
  });
  
  // Details dialog state
  const [showDetailsDialog, setShowDetailsDialog] = useState(false);
  const [selectedRequest, setSelectedRequest] = useState<MaintenanceRequestDTO | null>(null);
  
  // Image upload state
  const [selectedImages, setSelectedImages] = useState<File[]>([]);
  const [imagePreviewUrls, setImagePreviewUrls] = useState<string[]>([]);
  const [requestImages, setRequestImages] = useState<MaintenanceImageDTO[]>([]);
  const [loadingImages, setLoadingImages] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);

  // Fetch requests
  const fetchRequests = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await api.maintenance.getTenantRequests(userEmail);
      setRequests(data);
    } catch (err) {
      console.error('Error fetching maintenance requests:', err);
      setError('Failed to load maintenance requests');
    } finally {
      setLoading(false);
    }
  };

  // Fetch rented properties for dropdown
  const fetchRentedProperties = async () => {
    try {
      setLoadingProperties(true);
      const properties = await api.properties.getRentedProperties(userEmail);
      setRentedProperties(properties);
    } catch (err) {
      console.error('Error fetching rented properties:', err);
    } finally {
      setLoadingProperties(false);
    }
  };

  useEffect(() => {
    fetchRequests();
    fetchRentedProperties();
  }, [userEmail]);

  // Calculate stats
  const submittedCount = requests.filter(r => r.status === 'SUBMITTED').length;
  const inProgressCount = requests.filter(r => r.status === 'IN_PROGRESS').length;
  const completedCount = requests.filter(r => r.status === 'COMPLETED').length;

  // Handle file selection for images
  const handleImageSelect = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files || []);
    const remainingSlots = 5 - selectedImages.length;
    const newFiles = files.slice(0, remainingSlots);
    
    if (files.length > remainingSlots) {
      alert(`Maximum 5 images allowed. Only first ${remainingSlots} were added.`);
    }
    
    setSelectedImages(prev => [...prev, ...newFiles]);
    
    // Create preview URLs
    newFiles.forEach(file => {
      const reader = new FileReader();
      reader.onloadend = () => {
        setImagePreviewUrls(prev => [...prev, reader.result as string]);
      };
      reader.readAsDataURL(file);
    });
  };

  // Remove selected image
  const handleRemoveImage = (index: number) => {
    setSelectedImages(prev => prev.filter((_, i) => i !== index));
    setImagePreviewUrls(prev => prev.filter((_, i) => i !== index));
  };

  // Fetch images for a request
  const fetchRequestImages = async (requestId: number) => {
    try {
      setLoadingImages(true);
      const images = await api.maintenance.getImages(requestId, userEmail);
      setRequestImages(images);
    } catch (err) {
      console.error('Error fetching images:', err);
    } finally {
      setLoadingImages(false);
    }
  };

  // Handle create request
  const handleCreateRequest = async () => {
    if (!newRequest.title || !newRequest.description || !newRequest.propertyId) {
      alert('Please fill in all required fields');
      return;
    }

    try {
      setCreating(true);
      const createdRequest = await api.maintenance.create(userEmail, {
        propertyId: newRequest.propertyId,
        title: newRequest.title,
        description: newRequest.description,
        priority: newRequest.priority,
        category: newRequest.category
      });
      
      // Upload images if any
      if (selectedImages.length > 0) {
        try {
          await api.maintenance.uploadImages(
            createdRequest.requestId,
            userEmail,
            selectedImages,
            'Attached images for maintenance request'
          );
        } catch (imgErr) {
          console.error('Error uploading images:', imgErr);
          // Don't fail the whole request if images fail
        }
      }
      
      await fetchRequests();
      setShowCreateDialog(false);
      setNewRequest({
        propertyId: 0,
        title: '',
        description: '',
        priority: 'MEDIUM',
        category: 'OTHER'
      });
      setSelectedImages([]);
      setImagePreviewUrls([]);
    } catch (err) {
      console.error('Error creating request:', err);
      alert('Failed to submit request. Please try again.');
    } finally {
      setCreating(false);
    }
  };

  // Get status badge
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

  // Get priority badge
  const getPriorityBadge = (priority: string) => {
    switch (priority) {
      case 'URGENT':
        return <Badge className="bg-red-600 text-white">Urgent</Badge>;
      case 'HIGH':
        return <Badge className="bg-red-100 text-red-700">High</Badge>;
      case 'MEDIUM':
        return <Badge className="bg-yellow-100 text-yellow-700">Medium</Badge>;
      case 'LOW':
        return <Badge className="bg-gray-100 text-gray-700">Low</Badge>;
      default:
        return <Badge variant="outline">{priority}</Badge>;
    }
  };

  // Format date
  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-AU', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <Loader2 className="w-8 h-8 animate-spin text-gray-400" />
        <span className="ml-2 text-gray-600">Loading maintenance requests...</span>
      </div>
    );
  }

  if (error) {
    return (
      <div className="text-center py-12">
        <AlertTriangle className="w-12 h-12 mx-auto text-red-400 mb-4" />
        <p className="text-red-600">{error}</p>
        <Button onClick={fetchRequests} className="mt-4">Try Again</Button>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold">Maintenance Requests</h2>
          <p className="text-gray-600">Submit and track repair requests for your property</p>
        </div>
        <Button onClick={() => setShowCreateDialog(true)}>
          <Plus className="w-4 h-4 mr-2" />
          New Request
        </Button>
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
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
      </div>

      {/* Requests List */}
      <Card>
        <CardHeader>
          <CardTitle>All Requests</CardTitle>
          <CardDescription>Your maintenance request history</CardDescription>
        </CardHeader>
        <CardContent>
          {requests.length === 0 ? (
            <div className="text-center py-8 text-gray-500">
              <Wrench className="w-12 h-12 mx-auto mb-3 text-gray-400" />
              <p>No maintenance requests yet</p>
              <p className="text-sm mt-1">Submit a request using the button above</p>
            </div>
          ) : (
            <div className="space-y-4">
              {requests
                .sort((a, b) => new Date(b.submittedDate || 0).getTime() - new Date(a.submittedDate || 0).getTime())
                .map(request => (
                  <div
                    key={request.requestId}
                    className="p-4 border rounded-lg hover:bg-gray-50 transition-colors"
                  >
                    <div className="flex items-start justify-between">
                      <div className="flex-1">
                        <div className="flex items-center gap-2 mb-2">
                          <h4 className="font-medium">{request.title}</h4>
                          {getStatusBadge(request.status)}
                          {getPriorityBadge(request.priority)}
                        </div>
                        <p className="text-sm text-gray-600 mb-2 line-clamp-2">{request.description}</p>
                        <div className="flex items-center gap-4 text-xs text-gray-500">
                          <span className="flex items-center gap-1">
                            <Home className="w-3 h-3" />
                            {request.propertyName || `Property #${request.propertyId}`}
                          </span>
                          <span>Submitted: {request.submittedDate ? formatDate(request.submittedDate) : 'N/A'}</span>
                          {request.category && <span>Category: {request.category}</span>}
                        </div>
                      </div>
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => {
                          setSelectedRequest(request);
                          setRequestImages([]);
                          fetchRequestImages(request.requestId);
                          setShowDetailsDialog(true);
                        }}
                      >
                        <Eye className="w-4 h-4" />
                      </Button>
                    </div>
                  </div>
                ))}
            </div>
          )}
        </CardContent>
      </Card>

      {/* Create Request Dialog */}
      <Dialog open={showCreateDialog} onOpenChange={setShowCreateDialog}>
        <DialogContent className="max-w-md">
          <DialogHeader>
            <DialogTitle>Submit Maintenance Request</DialogTitle>
            <DialogDescription>
              Describe the issue and we'll get it resolved as soon as possible.
            </DialogDescription>
          </DialogHeader>
          
          <div className="space-y-4 mt-4">
            <div>
              <label className="text-sm font-medium">Property *</label>
              {loadingProperties ? (
                <div className="flex items-center gap-2 mt-1 text-gray-500">
                  <Loader2 className="w-4 h-4 animate-spin" />
                  <span className="text-sm">Loading properties...</span>
                </div>
              ) : rentedProperties.length === 0 ? (
                <div className="mt-1 p-3 bg-yellow-50 border border-yellow-200 rounded-lg">
                  <p className="text-sm text-yellow-700">
                    No rented properties found. You need an active lease to submit maintenance requests.
                  </p>
                </div>
              ) : (
                <Select 
                  value={newRequest.propertyId ? String(newRequest.propertyId) : ""} 
                  onValueChange={(value) => setNewRequest({...newRequest, propertyId: parseInt(value)})}
                >
                  <SelectTrigger className="mt-1">
                    <SelectValue placeholder="Select a property..." />
                  </SelectTrigger>
                  <SelectContent>
                    {rentedProperties.map((property) => (
                      <SelectItem key={property.propertyId} value={String(property.propertyId)}>
                        <div className="flex flex-col items-start py-1">
                          <span className="font-medium text-sm">{property.propertyName}</span>
                          <span className="text-xs text-gray-500">{property.address}</span>
                        </div>
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              )}
            </div>

            <div>
              <label className="text-sm font-medium">Issue Title *</label>
              <Input
                value={newRequest.title}
                onChange={(e) => setNewRequest({...newRequest, title: e.target.value})}
                placeholder="e.g., Leaking faucet in kitchen"
                className="mt-1"
              />
            </div>

            <div>
              <label className="text-sm font-medium">Description *</label>
              <Textarea
                value={newRequest.description}
                onChange={(e) => setNewRequest({...newRequest, description: e.target.value})}
                placeholder="Please provide details about the issue..."
                rows={4}
                className="mt-1"
              />
            </div>

            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="text-sm font-medium">Priority</label>
                <Select 
                  value={newRequest.priority} 
                  onValueChange={(value) => setNewRequest({...newRequest, priority: value})}
                >
                  <SelectTrigger className="mt-1">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="LOW">Low</SelectItem>
                    <SelectItem value="MEDIUM">Medium</SelectItem>
                    <SelectItem value="HIGH">High</SelectItem>
                    <SelectItem value="URGENT">Urgent</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <div>
                <label className="text-sm font-medium">Category</label>
                <Select 
                  value={newRequest.category} 
                  onValueChange={(value) => setNewRequest({...newRequest, category: value})}
                >
                  <SelectTrigger className="mt-1">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="PLUMBING">Plumbing</SelectItem>
                    <SelectItem value="ELECTRICAL">Electrical</SelectItem>
                    <SelectItem value="HVAC">HVAC</SelectItem>
                    <SelectItem value="APPLIANCE">Appliance</SelectItem>
                    <SelectItem value="STRUCTURAL">Structural</SelectItem>
                    <SelectItem value="OTHER">Other</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </div>

            {/* Image Upload Section */}
            <div>
              <label className="text-sm font-medium">Attach Photos (Optional)</label>
              <p className="text-xs text-gray-500 mb-2">Upload up to 5 images to help describe the issue</p>
              
              <input
                ref={fileInputRef}
                type="file"
                accept="image/*"
                multiple
                onChange={handleImageSelect}
                className="hidden"
              />
              
              <div className="flex flex-wrap gap-2 mt-2">
                {imagePreviewUrls.map((url, index) => (
                  <div key={index} className="relative">
                    <img
                      src={url}
                      alt={`Preview ${index + 1}`}
                      className="w-16 h-16 object-cover rounded border"
                    />
                    <button
                      type="button"
                      onClick={() => handleRemoveImage(index)}
                      className="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-0.5"
                    >
                      <X className="w-3 h-3" />
                    </button>
                  </div>
                ))}
                
                {selectedImages.length < 5 && (
                  <button
                    type="button"
                    onClick={() => fileInputRef.current?.click()}
                    className="w-16 h-16 border-2 border-dashed border-gray-300 rounded flex items-center justify-center hover:border-gray-400 transition"
                  >
                    <Upload className="w-5 h-5 text-gray-400" />
                  </button>
                )}
              </div>
              
              {selectedImages.length > 0 && (
                <p className="text-xs text-gray-500 mt-1">{selectedImages.length}/5 images selected</p>
              )}
            </div>

            <div className="flex gap-2 justify-end pt-4">
              <Button variant="outline" onClick={() => {
                setShowCreateDialog(false);
                setSelectedImages([]);
                setImagePreviewUrls([]);
              }}>
                Cancel
              </Button>
              <Button onClick={handleCreateRequest} disabled={creating}>
                {creating ? (
                  <>
                    <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                    Submitting...
                  </>
                ) : (
                  'Submit Request'
                )}
              </Button>
            </div>
          </div>
        </DialogContent>
      </Dialog>

      {/* Request Details Dialog */}
      <Dialog open={showDetailsDialog} onOpenChange={setShowDetailsDialog}>
        <DialogContent className="max-w-lg">
          <DialogHeader>
            <DialogTitle>Request Details</DialogTitle>
          </DialogHeader>
          
          {selectedRequest && (
            <div className="space-y-4 mt-4">
              <div className="flex items-center gap-2">
                {getStatusBadge(selectedRequest.status)}
                {getPriorityBadge(selectedRequest.priority)}
                {selectedRequest.category && (
                  <Badge variant="outline">{selectedRequest.category}</Badge>
                )}
              </div>

              <div>
                <h3 className="font-semibold text-lg">{selectedRequest.title}</h3>
                <p className="text-gray-600 mt-2">{selectedRequest.description}</p>
              </div>

              <div className="grid grid-cols-2 gap-4 text-sm">
                <div>
                  <p className="text-gray-500">Property</p>
                  <p className="font-medium">{selectedRequest.propertyName || `Property #${selectedRequest.propertyId}`}</p>
                </div>
                <div>
                  <p className="text-gray-500">Submitted</p>
                  <p className="font-medium">{selectedRequest.submittedDate ? formatDate(selectedRequest.submittedDate) : 'N/A'}</p>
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

              {selectedRequest.notes && (
                <div className="bg-gray-50 p-3 rounded-lg">
                  <p className="text-gray-500 text-sm mb-1">Notes from Landlord</p>
                  <p className="text-sm">{selectedRequest.notes}</p>
                </div>
              )}

              {/* Attached Images */}
              <div>
                <p className="text-gray-500 text-sm mb-2 flex items-center gap-1">
                  <ImageIcon className="w-4 h-4" />
                  Attached Photos
                </p>
                {loadingImages ? (
                  <div className="flex items-center gap-2 text-gray-500">
                    <Loader2 className="w-4 h-4 animate-spin" />
                    <span className="text-sm">Loading images...</span>
                  </div>
                ) : requestImages.length > 0 ? (
                  <div className="flex flex-wrap gap-2">
                    {requestImages.map((image) => (
                      <a
                        key={image.imageId}
                        href={image.imageUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="block"
                      >
                        <img
                          src={image.imageUrl}
                          alt={image.imageDescription || 'Maintenance image'}
                          className="w-20 h-20 object-cover rounded border hover:opacity-80 transition"
                        />
                      </a>
                    ))}
                  </div>
                ) : (
                  <p className="text-sm text-gray-400">No photos attached</p>
                )}
              </div>

              <div className="flex justify-end pt-4">
                <Button variant="outline" onClick={() => setShowDetailsDialog(false)}>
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
