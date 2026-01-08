import { useState, useEffect, useCallback, useRef } from 'react';
import { Plus, Edit, MapPin, Bed, Bath, Square, Trash2, Eye, Loader2, X, Home, Upload, Image, Power, UserPlus, ChevronLeft, ChevronRight, Calendar, DollarSign } from 'lucide-react';
import { Card } from '../ui/card';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger, DialogDescription, DialogFooter } from '../ui/dialog';
import { Input } from '../ui/input';
import { Textarea } from '../ui/textarea';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '../ui/select';
import { Switch } from '../ui/switch';
import { Label } from '../ui/label';
import { api, PropertyDTO, CreatePropertyRequest, PropertyImageDTO, PropertyManagerDTO } from '../../lib/api';
import { AlertDialog, AlertDialogAction, AlertDialogCancel, AlertDialogContent, AlertDialogDescription, AlertDialogFooter, AlertDialogHeader, AlertDialogTitle } from '../ui/alert-dialog';

interface PropertyManagementProps {
  landlordId: string;
  userEmail: string;
}

const PROPERTY_TYPES = ['APARTMENT', 'HOUSE', 'CONDO', 'STUDIO', 'TOWNHOUSE', 'DUPLEX', 'OTHER'];
const MAX_IMAGES = 10;
const MIN_IMAGES = 1;

export function PropertyManagement({ landlordId, userEmail }: PropertyManagementProps) {
  const [properties, setProperties] = useState<PropertyDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [isDialogOpen, setIsDialogOpen] = useState(false);
  const [isViewDialogOpen, setIsViewDialogOpen] = useState(false);
  const [isEditDialogOpen, setIsEditDialogOpen] = useState(false);
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false);
  const [isImageDialogOpen, setIsImageDialogOpen] = useState(false);
  const [selectedProperty, setSelectedProperty] = useState<PropertyDTO | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [imageFiles, setImageFiles] = useState<File[]>([]);
  const [imagePreviews, setImagePreviews] = useState<string[]>([]);
  const [primaryImageIndex, setPrimaryImageIndex] = useState(0);
  const [uploadingImages, setUploadingImages] = useState(false);
  const [existingImages, setExistingImages] = useState<PropertyImageDTO[]>([]);
  const [deletingImageId, setDeletingImageId] = useState<number | null>(null);
  const [editIsActive, setEditIsActive] = useState(true);
  const [currentImageIndex, setCurrentImageIndex] = useState(0);
  const fileInputRef = useRef<HTMLInputElement>(null);
  const editFileInputRef = useRef<HTMLInputElement>(null);
  
  // Manager assignment state
  const [isManagerDialogOpen, setIsManagerDialogOpen] = useState(false);
  const [propertyManagers, setPropertyManagers] = useState<PropertyManagerDTO[]>([]);
  const [selectedManagerId, setSelectedManagerId] = useState<number | null>(null);
  const [managerSearchQuery, setManagerSearchQuery] = useState('');
  const [assigningManager, setAssigningManager] = useState(false);
  const [loadingManagers, setLoadingManagers] = useState(false);
  
  // Form state
  const [formData, setFormData] = useState<CreatePropertyRequest>({
    propertyName: '',
    propertyType: 'APARTMENT',
    addressLine1: '',
    addressLine2: '',
    city: '',
    stateProvince: '',
    postalCode: '',
    country: 'USA',
    description: '',
    numberOfBedrooms: 1,
    numberOfBathrooms: 1,
    squareFootage: 0,
    monthlyRent: 0,
    securityDeposit: 0,
    primaryImageUrl: '',
  });

  // Get user email - use prop directly
  const getUserEmail = () => userEmail;

  // Fetch properties - wrapped in useCallback to use as dependency
  const fetchProperties = useCallback(async () => {
    const email = getUserEmail();
    if (!email) {
      setError('User not logged in');
      setLoading(false);
      return;
    }

    try {
      setLoading(true);
      const data = await api.properties.getMyProperties(email);
      setProperties(data);
      setError(null);
    } catch (err) {
      setError('Failed to load properties');
      console.error('Error fetching properties:', err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchProperties();
  }, [fetchProperties]);

  // Reset form
  const resetForm = () => {
    setFormData({
      propertyName: '',
      propertyType: 'APARTMENT',
      addressLine1: '',
      addressLine2: '',
      city: '',
      stateProvince: '',
      postalCode: '',
      country: 'USA',
      description: '',
      numberOfBedrooms: 1,
      numberOfBathrooms: 1,
      squareFootage: 0,
      monthlyRent: 0,
      securityDeposit: 0,
      primaryImageUrl: '',
    });
    setImageFiles([]);
    setImagePreviews([]);
    setPrimaryImageIndex(0);
  };

  // Handle image file selection
  const handleImageChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files || []);
    const remainingSlots = MAX_IMAGES - imageFiles.length;
    const newFiles = files.slice(0, remainingSlots);
    
    if (newFiles.length > 0) {
      const newPreviews = newFiles.map(file => URL.createObjectURL(file));
      setImageFiles(prev => [...prev, ...newFiles]);
      setImagePreviews(prev => [...prev, ...newPreviews]);
    }
    
    if (e.target) e.target.value = '';
  };

  // Remove an image from selection
  const removeImage = (index: number) => {
    URL.revokeObjectURL(imagePreviews[index]);
    setImageFiles(prev => prev.filter((_, i) => i !== index));
    setImagePreviews(prev => prev.filter((_, i) => i !== index));
    if (primaryImageIndex === index) {
      setPrimaryImageIndex(0);
    } else if (primaryImageIndex > index) {
      setPrimaryImageIndex(prev => prev - 1);
    }
  };

  // Handle form submit for creating property
  const handleCreateProperty = async (e: React.FormEvent) => {
    e.preventDefault();
    const email = getUserEmail();
    if (!email) return;

    // Validate at least one image for new property
    if (imageFiles.length < MIN_IMAGES) {
      alert(`Please upload at least ${MIN_IMAGES} image for the property`);
      return;
    }

    try {
      setSubmitting(true);
      // Create property first
      const createdProperty = await api.properties.create(email, formData);
      
      // Then upload images
      if (imageFiles.length > 0) {
        await api.properties.uploadImages(createdProperty.propertyId, email, imageFiles, primaryImageIndex);
      }
      
      setIsDialogOpen(false);
      resetForm();
      await fetchProperties(); // Refresh the list
    } catch (err) {
      console.error('Error creating property:', err);
      alert('Failed to create property');
    } finally {
      setSubmitting(false);
    }
  };

  // Handle edit submit
  const handleEditProperty = async (e: React.FormEvent) => {
    e.preventDefault();
    const email = getUserEmail();
    if (!email || !selectedProperty) return;

    try {
      setSubmitting(true);
      await api.properties.update(selectedProperty.propertyId, email, formData);
      
      // Update active status if changed
      if (editIsActive !== selectedProperty.isActive) {
        await api.properties.updateActiveStatus(selectedProperty.propertyId, email, editIsActive);
      }
      
      // Upload any new images
      if (imageFiles.length > 0) {
        await api.properties.uploadImages(selectedProperty.propertyId, email, imageFiles, primaryImageIndex);
      }
      
      setIsEditDialogOpen(false);
      setSelectedProperty(null);
      resetForm();
      await fetchProperties(); // Refresh the list
    } catch (err) {
      console.error('Error updating property:', err);
      alert('Failed to update property');
    } finally {
      setSubmitting(false);
    }
  };

  // Delete existing image
  const handleDeleteExistingImage = async (imageId: number) => {
    const email = getUserEmail();
    if (!email || !selectedProperty) return;

    // Check if this would leave property with no images
    if (existingImages.length + imageFiles.length <= MIN_IMAGES) {
      alert(`Property must have at least ${MIN_IMAGES} image`);
      return;
    }

    try {
      setDeletingImageId(imageId);
      await api.properties.deleteImage(selectedProperty.propertyId, imageId, email);
      setExistingImages(prev => prev.filter(img => img.imageId !== imageId));
      await fetchProperties(); // Refresh to update property list
    } catch (err) {
      console.error('Error deleting image:', err);
      alert('Failed to delete image');
    } finally {
      setDeletingImageId(null);
    }
  };

  // Set existing image as primary
  const handleSetPrimaryImage = async (imageId: number) => {
    const email = getUserEmail();
    if (!email || !selectedProperty) return;

    try {
      await api.properties.setPrimaryImage(selectedProperty.propertyId, imageId, email);
      setExistingImages(prev => prev.map(img => ({
        ...img,
        isPrimary: img.imageId === imageId
      })));
      await fetchProperties(); // Refresh to update property card images
    } catch (err) {
      console.error('Error setting primary image:', err);
      alert('Failed to set primary image');
    }
  };

  // Handle new image selection in edit mode  
  const handleEditImageChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = e.target.files;
    if (!files) return;

    const totalImages = existingImages.length + imageFiles.length + files.length;
    if (totalImages > MAX_IMAGES) {
      alert(`Maximum ${MAX_IMAGES} images allowed. You have ${existingImages.length + imageFiles.length} images.`);
      return;
    }

    const newFiles: File[] = [];
    const newPreviews: string[] = [];

    Array.from(files).forEach(file => {
      if (file.size > 5 * 1024 * 1024) {
        alert(`File ${file.name} is too large. Maximum 5MB.`);
        return;
      }
      newFiles.push(file);
      newPreviews.push(URL.createObjectURL(file));
    });

    setImageFiles(prev => [...prev, ...newFiles]);
    setImagePreviews(prev => [...prev, ...newPreviews]);
    
    if (editFileInputRef.current) {
      editFileInputRef.current.value = '';
    }
  };

  // Handle delete
  const handleDeleteProperty = async () => {
    const email = getUserEmail();
    if (!email || !selectedProperty) return;

    try {
      setSubmitting(true);
      await api.properties.delete(selectedProperty.propertyId, email);
      setIsDeleteDialogOpen(false);
      setSelectedProperty(null);
      await fetchProperties(); // Refresh the list immediately
    } catch (err) {
      console.error('Error deleting property:', err);
      alert('Failed to delete property');
    } finally {
      setSubmitting(false);
    }
  };

  // Open edit dialog with property data
  const openEditDialog = async (property: PropertyDTO) => {
    setSelectedProperty(property);
    setFormData({
      propertyName: property.propertyName,
      propertyType: property.propertyType,
      addressLine1: property.addressLine1,
      addressLine2: property.addressLine2 || '',
      city: property.city,
      stateProvince: property.stateProvince,
      postalCode: property.postalCode,
      country: property.country,
      description: property.description || '',
      numberOfBedrooms: property.numberOfBedrooms,
      numberOfBathrooms: property.numberOfBathrooms,
      squareFootage: property.squareFootage || 0,
      monthlyRent: property.monthlyRent,
      securityDeposit: property.securityDeposit || 0,
      primaryImageUrl: property.primaryImageUrl || '',
    });
    // Load existing images for this property
    setExistingImages(property.images || []);
    setEditIsActive(property.isActive);
    setImageFiles([]);
    setImagePreviews([]);
    setPrimaryImageIndex(0);
    setIsEditDialogOpen(true);
  };

  // Open view details dialog
  const openViewDialog = (property: PropertyDTO) => {
    setSelectedProperty(property);
    setCurrentImageIndex(0);
    setIsViewDialogOpen(true);
  };

  // Image navigation for view dialog
  const handlePrevImage = () => {
    if (selectedProperty?.images && selectedProperty.images.length > 0) {
      setCurrentImageIndex((prev) => 
        prev === 0 ? selectedProperty.images.length - 1 : prev - 1
      );
    }
  };

  const handleNextImage = () => {
    if (selectedProperty?.images && selectedProperty.images.length > 0) {
      setCurrentImageIndex((prev) => 
        prev === selectedProperty.images.length - 1 ? 0 : prev + 1
      );
    }
  };

  const getCurrentImageUrl = (): string => {
    if (selectedProperty?.images && selectedProperty.images.length > 0) {
      return getImageUrl(selectedProperty.images[currentImageIndex].imageUrl);
    }
    return getImageUrl(selectedProperty?.primaryImageUrl);
  };

  // Open delete dialog
  const openDeleteDialog = (property: PropertyDTO) => {
    setSelectedProperty(property);
    setIsDeleteDialogOpen(true);
  };

  // Handle status change directly from card
  const handleStatusChange = async (propertyId: number, newStatus: string) => {
    try {
      await api.properties.updateStatus(propertyId, newStatus);
      await fetchProperties(); // Refresh the list
    } catch (err) {
      console.error('Error updating status:', err);
      alert('Failed to update property status');
    }
  };

  // Handle active status toggle
  const handleActiveToggle = async (propertyId: number, isActive: boolean) => {
    try {
      await api.properties.updateActiveStatus(propertyId, getUserEmail(), isActive);
      await fetchProperties(); // Refresh the list
    } catch (err) {
      console.error('Error updating active status:', err);
      alert('Failed to update active status');
    }
  };

  // Open manager assignment dialog
  const openManagerDialog = async (property: PropertyDTO) => {
    setSelectedProperty(property);
    setSelectedManagerId(property.propertyManagerId || null);
    setManagerSearchQuery(property.propertyManagerEmail || '');
    setIsManagerDialogOpen(true);
    
    // Fetch available property managers
    try {
      setLoadingManagers(true);
      const managers = await api.users.getPropertyManagers();
      setPropertyManagers(managers);
    } catch (err) {
      console.error('Error fetching property managers:', err);
      setPropertyManagers([]);
    } finally {
      setLoadingManagers(false);
    }
  };

  // Filter managers based on search query - only show results when user starts typing
  const filteredManagers = propertyManagers.filter(manager => {
    if (!managerSearchQuery.trim()) return false; // Don't show any managers until user types
    const query = managerSearchQuery.toLowerCase();
    return (
      manager.email.toLowerCase().includes(query) ||
      manager.fullName.toLowerCase().includes(query) ||
      manager.firstName.toLowerCase().includes(query) ||
      manager.lastName.toLowerCase().includes(query)
    );
  });

  // Select a manager from filtered list
  const selectManager = (manager: PropertyManagerDTO) => {
    setSelectedManagerId(manager.id);
    setManagerSearchQuery(manager.email);
  };

  // Clear manager selection
  const clearManagerSelection = () => {
    setSelectedManagerId(null);
    setManagerSearchQuery('');
  };

  // Assign manager to property
  const handleAssignManager = async () => {
    if (!selectedProperty) return;
    
    try {
      setAssigningManager(true);
      await api.properties.assignManager(selectedProperty.propertyId, getUserEmail(), selectedManagerId);
      setIsManagerDialogOpen(false);
      await fetchProperties(); // Refresh the list
    } catch (err) {
      console.error('Error assigning manager:', err);
      alert('Failed to assign manager');
    } finally {
      setAssigningManager(false);
    }
  };

  const getStatusBadgeClass = (status: string) => {
    switch (status) {
      case 'AVAILABLE': return 'bg-green-600 hover:bg-green-700';
      case 'RENTED': return 'bg-blue-600 hover:bg-blue-700';
      case 'MAINTENANCE': return 'bg-orange-600 hover:bg-orange-700';
      case 'UNAVAILABLE': return 'bg-gray-600 hover:bg-gray-700';
      default: return 'bg-gray-600 hover:bg-gray-700';
    }
  };

  const AVAILABILITY_STATUSES = ['AVAILABLE', 'RENTED', 'MAINTENANCE', 'UNAVAILABLE'];

  // Helper to get full image URL
  const getImageUrl = (url: string | null | undefined): string => {
    if (!url) return 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600';
    if (url.startsWith('/')) return `http://localhost:8080${url}`;
    return url;
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Loader2 className="w-8 h-8 animate-spin" />
        <span className="ml-2">Loading properties...</span>
      </div>
    );
  }

  if (error) {
    return (
      <div className="text-center p-8 text-red-600">
        <p>{error}</p>
        <Button onClick={fetchProperties} className="mt-4">Retry</Button>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-3xl mb-2">Property Management</h2>
          <p className="text-gray-600">Manage your rental properties</p>
        </div>
        <Dialog open={isDialogOpen} onOpenChange={setIsDialogOpen}>
          <DialogTrigger asChild>
            <Button onClick={() => { resetForm(); setIsDialogOpen(true); }} className="bg-blue-600 hover:bg-blue-700">
              <Plus className="w-4 h-4 mr-2" />
              Add Property
            </Button>
          </DialogTrigger>
          <DialogContent className="max-w-4xl max-h-[90vh] overflow-y-auto">
            <DialogHeader className="pb-4 border-b">
              <DialogTitle className="text-2xl flex items-center gap-2">
                <Home className="w-6 h-6 text-blue-600" />
                Add New Property
              </DialogTitle>
              <DialogDescription>Fill in the details below to list a new property</DialogDescription>
            </DialogHeader>
            <form onSubmit={handleCreateProperty} className="space-y-6 mt-6">
              {/* Property Name - Featured */}
              <div className="bg-blue-50 rounded-xl p-4">
                <label className="text-sm font-medium text-blue-900 mb-2 block">Property Name *</label>
                <Input 
                  placeholder="e.g., Modern Downtown Apartment" 
                  value={formData.propertyName}
                  onChange={(e) => setFormData({...formData, propertyName: e.target.value})}
                  required
                  className="text-lg bg-white"
                />
              </div>
                
              {/* Image Upload Section */}
              <div className="bg-gray-50 rounded-xl p-4">
                <label className="text-sm font-medium text-gray-700 mb-3 block flex items-center gap-2">
                  <Image className="w-4 h-4" />
                  Property Images * (min {MIN_IMAGES}, max {MAX_IMAGES})
                </label>
                <div className="border-2 border-dashed border-gray-300 rounded-lg p-4 bg-white">
                  <input
                    ref={fileInputRef}
                    type="file"
                    accept="image/jpeg,image/png,image/gif,image/webp"
                    multiple
                    onChange={handleImageChange}
                    className="hidden"
                  />
                  
                  {imagePreviews.length > 0 ? (
                    <div className="space-y-4">
                      <div className="grid grid-cols-5 gap-3">
                        {imagePreviews.map((preview, index) => (
                          <div key={index} className="relative group">
                            <img 
                              src={preview} 
                              alt={`Preview ${index + 1}`}
                              className={`w-full h-24 object-cover rounded-lg cursor-pointer transition-all ${
                                primaryImageIndex === index ? 'ring-3 ring-blue-500 scale-105' : 'hover:scale-105'
                              }`}
                              onClick={() => setPrimaryImageIndex(index)}
                            />
                            {primaryImageIndex === index && (
                              <Badge className="absolute -top-2 -left-2 bg-blue-600 text-xs px-2">Primary</Badge>
                            )}
                            <button
                              type="button"
                              onClick={() => removeImage(index)}
                              className="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 opacity-0 group-hover:opacity-100 transition-opacity shadow-lg"
                            >
                              <X className="w-3 h-3" />
                            </button>
                          </div>
                        ))}
                      </div>
                      <p className="text-xs text-gray-500 text-center">
                        Click an image to set as primary. {imageFiles.length}/{MAX_IMAGES} images uploaded.
                      </p>
                      {imageFiles.length < MAX_IMAGES && (
                        <Button 
                          type="button" 
                          variant="outline" 
                          size="sm" 
                          onClick={() => fileInputRef.current?.click()}
                          className="w-full"
                        >
                          <Upload className="w-4 h-4 mr-2" />
                          Add More Images
                        </Button>
                      )}
                    </div>
                  ) : (
                    <div 
                      className="flex flex-col items-center justify-center py-8 cursor-pointer hover:bg-gray-50 rounded-lg transition-colors"
                      onClick={() => fileInputRef.current?.click()}
                    >
                      <div className="w-16 h-16 bg-blue-100 rounded-full flex items-center justify-center mb-3">
                        <Upload className="w-8 h-8 text-blue-600" />
                      </div>
                      <p className="text-sm font-medium text-gray-700">Click to upload images</p>
                      <p className="text-xs text-gray-400 mt-1">JPEG, PNG, GIF, WebP (max 5MB each)</p>
                    </div>
                  )}
                </div>
              </div>
              
              {/* Location Section */}
              <div className="bg-gray-50 rounded-xl p-4">
                <label className="text-sm font-medium text-gray-700 mb-3 block flex items-center gap-2">
                  <MapPin className="w-4 h-4" />
                  Location Details
                </label>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div className="md:col-span-2">
                    <label className="text-xs text-gray-500 mb-1 block">Address *</label>
                    <Input 
                      placeholder="Street address" 
                      value={formData.addressLine1}
                      onChange={(e) => setFormData({...formData, addressLine1: e.target.value})}
                      required
                      className="bg-white"
                    />
                  </div>
                  <div className="md:col-span-2">
                    <label className="text-xs text-gray-500 mb-1 block">Address Line 2</label>
                    <Input 
                      placeholder="Apt, Suite, Unit (optional)" 
                      value={formData.addressLine2}
                      onChange={(e) => setFormData({...formData, addressLine2: e.target.value})}
                      className="bg-white"
                    />
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">City *</label>
                    <Input 
                      placeholder="City" 
                      value={formData.city}
                      onChange={(e) => setFormData({...formData, city: e.target.value})}
                      required
                      className="bg-white"
                    />
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">State *</label>
                    <Input 
                      placeholder="State" 
                      value={formData.stateProvince}
                      onChange={(e) => setFormData({...formData, stateProvince: e.target.value})}
                      required
                      className="bg-white"
                    />
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">ZIP Code *</label>
                    <Input 
                      placeholder="ZIP" 
                      value={formData.postalCode}
                      onChange={(e) => setFormData({...formData, postalCode: e.target.value})}
                      required
                      className="bg-white"
                    />
                  </div>
                </div>
              </div>
              
              {/* Pricing Section */}
              <div className="bg-green-50 rounded-xl p-4">
                <label className="text-sm font-medium text-green-900 mb-3 block">💰 Pricing</label>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">Monthly Rent ($) *</label>
                    <Input 
                    type="number" 
                    placeholder="2500" 
                    value={formData.monthlyRent || ''}
                    onChange={(e) => setFormData({...formData, monthlyRent: parseFloat(e.target.value) || 0})}
                    required
                    className="bg-white"
                  />
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">Security Deposit ($)</label>
                    <Input 
                      type="number" 
                      placeholder="2500" 
                      value={formData.securityDeposit || ''}
                      onChange={(e) => setFormData({...formData, securityDeposit: parseFloat(e.target.value) || 0})}
                      className="bg-white"
                    />
                  </div>
                </div>
              </div>
              
              {/* Property Details Section */}
              <div className="bg-purple-50 rounded-xl p-4">
                <label className="text-sm font-medium text-purple-900 mb-3 block">🏠 Property Details</label>
                <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">Property Type *</label>
                    <Select value={formData.propertyType} onValueChange={(v) => setFormData({...formData, propertyType: v})}>
                      <SelectTrigger className="bg-white">
                        <SelectValue placeholder="Select type" />
                      </SelectTrigger>
                      <SelectContent>
                        {PROPERTY_TYPES.map(type => (
                          <SelectItem key={type} value={type}>{type}</SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">Bedrooms *</label>
                    <Input 
                      type="number" 
                      placeholder="2" 
                      value={formData.numberOfBedrooms || ''}
                      onChange={(e) => setFormData({...formData, numberOfBedrooms: parseInt(e.target.value) || 0})}
                      required
                      className="bg-white"
                    />
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">Bathrooms *</label>
                    <Input 
                      type="number" 
                      step="0.5" 
                      placeholder="2" 
                      value={formData.numberOfBathrooms || ''}
                      onChange={(e) => setFormData({...formData, numberOfBathrooms: parseFloat(e.target.value) || 0})}
                      required
                      className="bg-white"
                    />
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">Square Feet</label>
                    <Input 
                      type="number" 
                      placeholder="1200" 
                      value={formData.squareFootage || ''}
                      onChange={(e) => setFormData({...formData, squareFootage: parseFloat(e.target.value) || 0})}
                      className="bg-white"
                    />
                  </div>
                </div>
              </div>
              
              {/* Description Section */}
              <div>
                <label className="text-sm font-medium text-gray-700 mb-2 block">📝 Description</label>
                <Textarea 
                  placeholder="Describe the property features, amenities, and highlights..." 
                  rows={4}
                  value={formData.description}
                  onChange={(e) => setFormData({...formData, description: e.target.value})}
                  className="resize-none"
                />
              </div>
              
              {/* Submit Buttons */}
              <div className="flex gap-3 justify-end pt-6 border-t">
                <Button type="button" variant="outline" onClick={() => setIsDialogOpen(false)} className="px-6">
                  Cancel
                </Button>
                <Button type="submit" disabled={submitting} className="px-6 bg-blue-600 hover:bg-blue-700">
                  {submitting ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Plus className="w-4 h-4 mr-2" />}
                  Add Property
                </Button>
              </div>
            </form>
          </DialogContent>
        </Dialog>
      </div>

      {/* Property Stats */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Card className="p-6">
          <h4 className="text-sm text-gray-600 mb-2">Total Properties</h4>
          <p className="text-3xl">{properties.length}</p>
        </Card>
        <Card className="p-6">
          <h4 className="text-sm text-gray-600 mb-2">Available</h4>
          <p className="text-3xl text-green-600">
            {properties.filter(p => p.availabilityStatus === 'AVAILABLE').length}
          </p>
        </Card>
        <Card className="p-6">
          <h4 className="text-sm text-gray-600 mb-2">Rented</h4>
          <p className="text-3xl text-blue-600">
            {properties.filter(p => p.availabilityStatus === 'RENTED').length}
          </p>
        </Card>
        <Card className="p-6">
          <h4 className="text-sm text-gray-600 mb-2">Inactive</h4>
          <p className="text-3xl text-gray-600">
            {properties.filter(p => !p.isActive).length}
          </p>
        </Card>
      </div>

      {/* Properties Grid */}
      {properties.length === 0 ? (
        <Card className="p-8 text-center border-dashed border-2">
          <Home className="w-16 h-16 mx-auto text-gray-300 mb-4" />
          <h3 className="text-lg font-medium mb-2">No Properties Yet</h3>
          <p className="text-gray-600 mb-4">Add your first property to get started</p>
          <Button onClick={() => setIsDialogOpen(true)} className="bg-blue-600 hover:bg-blue-700">
            <Plus className="w-4 h-4 mr-2" />
            Add Property
          </Button>
        </Card>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
          {properties.map(property => (
            <Card 
              key={property.propertyId} 
              className="overflow-hidden bg-white rounded-lg shadow-sm hover:shadow-md transition-shadow"
            >
              {/* Image Section */}
              <div style={{ position: 'relative' }}>
                <img
                  src={getImageUrl(property.primaryImageUrl)}
                  alt={property.propertyName}
                  style={{ width: '100%', height: '192px', objectFit: 'cover' }}
                  className={!property.isActive ? 'grayscale' : ''}
                  onError={(e) => {
                    (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600';
                  }}
                />
                {/* Status Dropdown */}
                <div style={{ position: 'absolute', top: 0, left: 0 }}>
                  <Select 
                    value={property.availabilityStatus} 
                    onValueChange={(value) => handleStatusChange(property.propertyId, value)}
                  >
                    <SelectTrigger className={`w-[110px] h-7 text-xs font-medium text-white border-0 rounded-none ${
                      property.availabilityStatus === 'AVAILABLE' 
                        ? 'bg-green-500' 
                        : property.availabilityStatus === 'RENTED'
                        ? 'bg-blue-500'
                        : property.availabilityStatus === 'MAINTENANCE'
                        ? 'bg-yellow-500'
                        : 'bg-gray-500'
                    }`}>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      {AVAILABILITY_STATUSES.map(status => (
                        <SelectItem key={status} value={status}>
                          {status}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>
                {/* Inactive Overlay */}
                {!property.isActive && (
                  <div style={{ position: 'absolute', top: 0, left: 0, right: 0, bottom: 0, backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                    <span className="bg-white text-gray-900 text-sm font-medium px-4 py-2 rounded">
                      Inactive
                    </span>
                  </div>
                )}
              </div>

              {/* Content */}
              <div className="p-4">
                {/* Price */}
                <p className="text-xl font-bold text-gray-900 mb-1">
                  ${property.monthlyRent.toLocaleString()}<span className="text-sm font-normal text-gray-500">/mo</span>
                </p>
                
                {/* Title */}
                <h3 className="font-medium text-gray-900 mb-1 truncate">{property.propertyName}</h3>
                
                {/* Location */}
                <p className="text-sm text-gray-500 mb-3 flex items-center gap-1">
                  <MapPin className="w-4 h-4" />
                  {property.city}, {property.stateProvince}
                </p>
                
                {/* Features */}
                <div className="flex items-center gap-4 text-sm text-gray-600 mb-2">
                  <span className="flex items-center gap-1">
                    <Bed className="w-4 h-4" /> {property.numberOfBedrooms || 0}
                  </span>
                  <span className="flex items-center gap-1">
                    <Bath className="w-4 h-4" /> {property.numberOfBathrooms}
                  </span>
                  {property.squareFootage && (
                    <span className="flex items-center gap-1">
                      <Square className="w-4 h-4" /> {property.squareFootage}
                    </span>
                  )}
                </div>

                {/* Manager Info */}
                <div className="mb-3">
                  {property.propertyManagerId ? (
                    <div className="flex items-center justify-between text-xs bg-blue-50 rounded-lg px-2 py-1.5">
                      <span className="text-blue-700">
                        <UserPlus className="w-3 h-3 inline mr-1" />
                        Manager: {property.propertyManagerName || 'Assigned'}
                      </span>
                      <Button 
                        variant="ghost" 
                        size="sm" 
                        className="h-6 px-2 text-xs text-blue-600 hover:text-blue-800"
                        onClick={() => openManagerDialog(property)}
                      >
                        Change
                      </Button>
                    </div>
                  ) : (
                    <Button 
                      variant="outline" 
                      size="sm" 
                      className="w-full text-xs h-7"
                      onClick={() => openManagerDialog(property)}
                    >
                      <UserPlus className="w-3 h-3 mr-1" />
                      Assign Manager
                    </Button>
                  )}
                </div>

                {/* Buttons */}
                <div className="flex gap-2">
                  <Button variant="outline" size="sm" onClick={() => openEditDialog(property)} className="flex-1">
                    <Edit className="w-4 h-4 mr-1" />
                    Edit
                  </Button>
                  <Button variant="outline" size="sm" onClick={() => openViewDialog(property)} className="flex-1">
                    <Eye className="w-4 h-4 mr-1" />
                    View
                  </Button>
                  <Button variant="outline" size="sm" onClick={() => openDeleteDialog(property)} className="text-red-600 hover:bg-red-50">
                    <Trash2 className="w-4 h-4" />
                  </Button>
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}

      {/* View Details Dialog */}
      <Dialog open={isViewDialogOpen} onOpenChange={setIsViewDialogOpen}>
        <DialogContent className="max-w-4xl max-h-[90vh] overflow-y-auto p-0">
          {selectedProperty && (
            <>
              {/* Image Gallery Section */}
              <div className="relative bg-gray-900">
                <div className="aspect-[16/9] relative">
                  <img
                    src={getCurrentImageUrl()}
                    alt={selectedProperty.propertyName}
                    className="w-full h-full object-cover"
                    onError={(e) => {
                      (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600';
                    }}
                  />
                  
                  {/* Image Navigation Arrows */}
                  {selectedProperty.images && selectedProperty.images.length > 1 && (
                    <>
                      <button
                        onClick={handlePrevImage}
                        className="absolute left-4 top-1/2 -translate-y-1/2 bg-black/50 hover:bg-black/70 text-white p-3 rounded-full transition-all"
                      >
                        <ChevronLeft className="w-6 h-6" />
                      </button>
                      <button
                        onClick={handleNextImage}
                        className="absolute right-4 top-1/2 -translate-y-1/2 bg-black/50 hover:bg-black/70 text-white p-3 rounded-full transition-all"
                      >
                        <ChevronRight className="w-6 h-6" />
                      </button>
                      <div className="absolute bottom-4 left-1/2 -translate-x-1/2 bg-black/60 text-white px-4 py-2 rounded-full text-sm">
                        {currentImageIndex + 1} / {selectedProperty.images.length}
                      </div>
                    </>
                  )}
                  
                  {/* Status Badge */}
                  <div className="absolute top-4 left-4 flex items-center gap-2">
                    <span className={`px-3 py-1.5 rounded text-sm font-medium ${
                      selectedProperty.availabilityStatus === 'AVAILABLE' && selectedProperty.isActive
                        ? 'bg-green-500 text-white' 
                        : selectedProperty.availabilityStatus === 'RENTED'
                        ? 'bg-blue-500 text-white'
                        : selectedProperty.availabilityStatus === 'MAINTENANCE'
                        ? 'bg-yellow-500 text-white'
                        : 'bg-gray-500 text-white'
                    }`}>
                      {selectedProperty.availabilityStatus}
                    </span>
                    {!selectedProperty.isActive && (
                      <span className="px-3 py-1.5 rounded text-sm font-medium bg-gray-800/80 text-white">
                        Inactive
                      </span>
                    )}
                  </div>
                </div>
                
                {/* Thumbnail Strip */}
                {selectedProperty.images && selectedProperty.images.length > 1 && (
                  <div className="flex gap-2 p-3 bg-gray-100 overflow-x-auto">
                    {selectedProperty.images.map((img, index) => (
                      <button
                        key={img.imageId}
                        onClick={() => setCurrentImageIndex(index)}
                        className={`flex-shrink-0 w-20 h-14 rounded overflow-hidden border-2 ${
                          index === currentImageIndex ? 'border-blue-500' : 'border-transparent'
                        }`}
                      >
                        <img
                          src={getImageUrl(img.imageUrl)}
                          alt={`View ${index + 1}`}
                          className="w-full h-full object-cover"
                        />
                      </button>
                    ))}
                  </div>
                )}
              </div>
              
              {/* Property Details Section */}
              <div className="p-6 space-y-6">
                {/* Header */}
                <div className="flex flex-col md:flex-row md:items-start md:justify-between gap-4">
                  <div>
                    <h2 className="text-2xl font-bold text-gray-900">{selectedProperty.propertyName}</h2>
                    <p className="text-gray-500 mt-1 flex items-center gap-1">
                      <MapPin className="w-4 h-4" />
                      {selectedProperty.fullAddress}
                    </p>
                  </div>
                  <div className="text-left md:text-right">
                    <p className="text-2xl font-bold text-gray-900">
                      ${selectedProperty.monthlyRent.toLocaleString()}
                      <span className="text-base font-normal text-gray-500">/mo</span>
                    </p>
                    {selectedProperty.securityDeposit && (
                      <p className="text-sm text-gray-500 mt-1">
                        Security Deposit: ${selectedProperty.securityDeposit.toLocaleString()}
                      </p>
                    )}
                  </div>
                </div>
                
                {/* Key Features Grid */}
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4 p-4 bg-gray-50 rounded-xl">
                  <div className="text-center p-3">
                    <div className="flex items-center justify-center gap-2 text-blue-600 mb-1">
                      <Bed className="w-6 h-6" />
                      <span className="text-2xl font-bold">{selectedProperty.numberOfBedrooms}</span>
                    </div>
                    <p className="text-sm text-gray-500">Bedrooms</p>
                  </div>
                  <div className="text-center p-3">
                    <div className="flex items-center justify-center gap-2 text-blue-600 mb-1">
                      <Bath className="w-6 h-6" />
                      <span className="text-2xl font-bold">{selectedProperty.numberOfBathrooms}</span>
                    </div>
                    <p className="text-sm text-gray-500">Bathrooms</p>
                  </div>
                  <div className="text-center p-3">
                    <div className="flex items-center justify-center gap-2 text-blue-600 mb-1">
                      <Square className="w-6 h-6" />
                      <span className="text-2xl font-bold">{selectedProperty.squareFootage?.toLocaleString() || 'N/A'}</span>
                    </div>
                    <p className="text-sm text-gray-500">Sq Ft</p>
                  </div>
                  <div className="text-center p-3">
                    <div className="flex items-center justify-center gap-2 text-blue-600 mb-1">
                      <Home className="w-6 h-6" />
                      <span className="text-lg font-bold">{selectedProperty.propertyType}</span>
                    </div>
                    <p className="text-sm text-gray-500">Type</p>
                  </div>
                </div>
                
                {/* Description */}
                {selectedProperty.description && (
                  <div>
                    <h4 className="text-lg font-semibold mb-3">About This Property</h4>
                    <p className="text-gray-600 leading-relaxed">{selectedProperty.description}</p>
                  </div>
                )}
                
                {/* Additional Details */}
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {selectedProperty.availableFrom && (
                    <div className="flex items-center gap-3 p-4 bg-green-50 rounded-lg">
                      <Calendar className="w-5 h-5 text-green-600" />
                      <div>
                        <p className="text-sm text-gray-500">Available From</p>
                        <p className="font-medium text-green-700">
                          {new Date(selectedProperty.availableFrom).toLocaleDateString('en-US', { 
                            year: 'numeric', 
                            month: 'long', 
                            day: 'numeric' 
                          })}
                        </p>
                      </div>
                    </div>
                  )}
                  <div className="flex items-center gap-3 p-4 bg-blue-50 rounded-lg">
                    <DollarSign className="w-5 h-5 text-blue-600" />
                    <div>
                      <p className="text-sm text-gray-500">Monthly Rent</p>
                      <p className="font-medium text-blue-700">${selectedProperty.monthlyRent.toLocaleString()}</p>
                    </div>
                  </div>
                </div>
                
                {/* Manager Info (if assigned) */}
                {selectedProperty.propertyManagerId && (
                  <div className="flex items-center gap-3 p-4 bg-purple-50 rounded-lg">
                    <UserPlus className="w-5 h-5 text-purple-600" />
                    <div>
                      <p className="text-sm text-gray-500">Assigned Manager</p>
                      <p className="font-medium text-purple-700">
                        {selectedProperty.propertyManagerName || selectedProperty.propertyManagerEmail}
                      </p>
                    </div>
                  </div>
                )}

                {/* Metadata */}
                <div className="flex flex-wrap gap-4 text-sm text-gray-500 pt-4 border-t">
                  <span>Created: {new Date(selectedProperty.createdAt).toLocaleDateString()}</span>
                  <span>•</span>
                  <span>Updated: {new Date(selectedProperty.updatedAt).toLocaleDateString()}</span>
                  <span>•</span>
                  <span>ID: #{selectedProperty.propertyId}</span>
                </div>
                
                {/* Footer Actions */}
                <div className="flex flex-col sm:flex-row gap-3 pt-4 border-t">
                  <Button variant="outline" onClick={() => setIsViewDialogOpen(false)} className="flex-1">
                    Close
                  </Button>
                  <Button 
                    onClick={() => { setIsViewDialogOpen(false); if (selectedProperty) openEditDialog(selectedProperty); }}
                    className="flex-1 bg-blue-600 hover:bg-blue-700"
                  >
                    <Edit className="w-4 h-4 mr-2" />
                    Edit Property
                  </Button>
                </div>
              </div>
            </>
          )}
        </DialogContent>
      </Dialog>

      {/* Edit Dialog */}
      <Dialog open={isEditDialogOpen} onOpenChange={setIsEditDialogOpen}>
        <DialogContent className="max-w-4xl max-h-[90vh] overflow-y-auto">
          <DialogHeader className="pb-4 border-b">
            <DialogTitle className="text-2xl flex items-center gap-2">
              <Edit className="w-6 h-6 text-blue-600" />
              Edit Property
            </DialogTitle>
            <DialogDescription>Update property details and settings</DialogDescription>
          </DialogHeader>
          <form onSubmit={handleEditProperty} className="space-y-6 mt-6">
            {/* Active Status Toggle - Featured */}
            <div className="flex items-center justify-between p-4 bg-gradient-to-r from-gray-50 to-gray-100 rounded-xl border">
              <div className="flex items-center gap-3">
                <div className={`w-10 h-10 rounded-full flex items-center justify-center ${editIsActive ? 'bg-green-100' : 'bg-gray-200'}`}>
                  <Power className={`w-5 h-5 ${editIsActive ? 'text-green-600' : 'text-gray-400'}`} />
                </div>
                <div>
                  <Label htmlFor="active-status" className="text-sm font-medium">
                    Property Visibility
                  </Label>
                  <p className="text-xs text-gray-500">
                    {editIsActive ? 'This property is visible to tenants' : 'This property is hidden from tenants'}
                  </p>
                </div>
              </div>
              <div className="flex items-center gap-2">
                <span className={`text-sm ${!editIsActive ? 'font-medium' : 'text-gray-400'}`}>Inactive</span>
                <Switch
                  id="active-status"
                  checked={editIsActive}
                  onCheckedChange={setEditIsActive}
                />
                <span className={`text-sm ${editIsActive ? 'font-medium text-green-600' : 'text-gray-400'}`}>Active</span>
              </div>
            </div>

            {/* Property Name - Featured */}
            <div className="bg-blue-50 rounded-xl p-4">
              <label className="text-sm font-medium text-blue-900 mb-2 block">Property Name *</label>
              <Input 
                placeholder="e.g., Modern Downtown Apartment" 
                value={formData.propertyName}
                onChange={(e) => setFormData({...formData, propertyName: e.target.value})}
                required
                className="text-lg bg-white"
              />
            </div>
              
            {/* Image Management Section */}
            <div className="bg-gray-50 rounded-xl p-4">
              <label className="text-sm font-medium text-gray-700 mb-3 block flex items-center gap-2">
                <Image className="w-4 h-4" />
                Property Images (min {MIN_IMAGES}, max {MAX_IMAGES})
              </label>
              <div className="border-2 border-dashed border-gray-300 rounded-lg p-4 space-y-4 bg-white">
                {/* Existing Images */}
                {existingImages.length > 0 && (
                  <div>
                    <p className="text-xs text-gray-500 mb-2 font-medium">Current Images ({existingImages.length})</p>
                    <div className="grid grid-cols-5 gap-3">
                      {existingImages.map((img) => (
                        <div key={img.imageId} className="relative group">
                          <img 
                            src={img.imageUrl.startsWith('/') ? `http://localhost:8080${img.imageUrl}` : img.imageUrl} 
                            alt={img.imageDescription || 'Property image'}
                            className={`w-full h-24 object-cover rounded-lg cursor-pointer transition-all ${
                              img.isPrimary ? 'ring-3 ring-blue-500 scale-105' : 'hover:scale-105'
                            }`}
                            onClick={() => handleSetPrimaryImage(img.imageId)}
                          />
                          {img.isPrimary && (
                            <Badge className="absolute -top-2 -left-2 bg-blue-600 text-xs px-2">Primary</Badge>
                          )}
                          <button
                            type="button"
                            onClick={() => handleDeleteExistingImage(img.imageId)}
                            disabled={deletingImageId === img.imageId}
                            className="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 opacity-0 group-hover:opacity-100 transition-opacity disabled:opacity-50 shadow-lg"
                          >
                            {deletingImageId === img.imageId ? (
                              <Loader2 className="w-3 h-3 animate-spin" />
                            ) : (
                              <X className="w-3 h-3" />
                            )}
                            </button>
                          </div>
                        ))}
                      </div>
                      <p className="text-xs text-gray-500 mt-2">Click an image to set as primary.</p>
                    </div>
                  )}
                  
                  {/* New Images to Upload */}
                  {imagePreviews.length > 0 && (
                    <div>
                      <p className="text-xs text-gray-500 mb-2">New Images to Upload ({imagePreviews.length})</p>
                      <div className="grid grid-cols-5 gap-2">
                        {imagePreviews.map((preview, index) => (
                          <div key={index} className="relative group">
                            <img 
                              src={preview} 
                              alt={`New ${index + 1}`}
                              className="w-full h-20 object-cover rounded"
                            />
                            <button
                              type="button"
                              onClick={() => removeImage(index)}
                              className="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 opacity-0 group-hover:opacity-100 transition-opacity"
                            >
                              <X className="w-3 h-3" />
                            </button>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}
                  
                  {/* Upload Button */}
                  <input
                    ref={editFileInputRef}
                    type="file"
                    accept="image/jpeg,image/png,image/gif,image/webp"
                    multiple
                    onChange={handleEditImageChange}
                    className="hidden"
                  />
                  {existingImages.length + imageFiles.length < MAX_IMAGES && (
                    <Button 
                      type="button" 
                      variant="outline" 
                      size="sm" 
                      onClick={() => editFileInputRef.current?.click()}
                      className="w-full"
                    >
                      <Upload className="w-4 h-4 mr-2" />
                      Add More Images ({existingImages.length + imageFiles.length}/{MAX_IMAGES})
                    </Button>
                  )}
                </div>
              </div>
              
              {/* Location Section */}
              <div className="bg-gray-50 rounded-xl p-4">
                <label className="text-sm font-medium text-gray-700 mb-3 block flex items-center gap-2">
                  <MapPin className="w-4 h-4" />
                  Location Details
                </label>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div className="md:col-span-2">
                    <label className="text-xs text-gray-500 mb-1 block">Address *</label>
                    <Input 
                      placeholder="Street address" 
                      value={formData.addressLine1}
                      onChange={(e) => setFormData({...formData, addressLine1: e.target.value})}
                      required
                      className="bg-white"
                    />
                  </div>
                  <div className="md:col-span-2">
                    <label className="text-xs text-gray-500 mb-1 block">Address Line 2</label>
                    <Input 
                      placeholder="Apt, Suite, Unit (optional)" 
                      value={formData.addressLine2}
                      onChange={(e) => setFormData({...formData, addressLine2: e.target.value})}
                      className="bg-white"
                    />
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">City *</label>
                    <Input 
                      placeholder="City" 
                      value={formData.city}
                      onChange={(e) => setFormData({...formData, city: e.target.value})}
                      required
                      className="bg-white"
                    />
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">State *</label>
                    <Input 
                      placeholder="State" 
                      value={formData.stateProvince}
                      onChange={(e) => setFormData({...formData, stateProvince: e.target.value})}
                      required
                      className="bg-white"
                    />
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">ZIP Code *</label>
                    <Input 
                      placeholder="ZIP" 
                      value={formData.postalCode}
                      onChange={(e) => setFormData({...formData, postalCode: e.target.value})}
                      required
                      className="bg-white"
                    />
                  </div>
                </div>
              </div>
              
              {/* Pricing Section */}
              <div className="bg-green-50 rounded-xl p-4">
                <label className="text-sm font-medium text-green-900 mb-3 block">💰 Pricing</label>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">Monthly Rent ($) *</label>
                    <Input 
                      type="number" 
                      placeholder="2500" 
                      value={formData.monthlyRent || ''}
                      onChange={(e) => setFormData({...formData, monthlyRent: parseFloat(e.target.value) || 0})}
                      required
                      className="bg-white"
                    />
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">Security Deposit ($)</label>
                    <Input 
                      type="number" 
                      placeholder="2500" 
                      value={formData.securityDeposit || ''}
                      onChange={(e) => setFormData({...formData, securityDeposit: parseFloat(e.target.value) || 0})}
                      className="bg-white"
                    />
                  </div>
                </div>
              </div>
              
              {/* Property Details Section */}
              <div className="bg-purple-50 rounded-xl p-4">
                <label className="text-sm font-medium text-purple-900 mb-3 block">🏠 Property Details</label>
                <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">Property Type *</label>
                    <Select value={formData.propertyType} onValueChange={(v) => setFormData({...formData, propertyType: v})}>
                      <SelectTrigger className="bg-white">
                        <SelectValue placeholder="Select type" />
                      </SelectTrigger>
                      <SelectContent>
                        {PROPERTY_TYPES.map(type => (
                          <SelectItem key={type} value={type}>{type}</SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">Bedrooms *</label>
                    <Input 
                      type="number" 
                      placeholder="2" 
                      value={formData.numberOfBedrooms || ''}
                      onChange={(e) => setFormData({...formData, numberOfBedrooms: parseInt(e.target.value) || 0})}
                      required
                      className="bg-white"
                    />
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">Bathrooms *</label>
                    <Input 
                      type="number" 
                      step="0.5" 
                      placeholder="2" 
                      value={formData.numberOfBathrooms || ''}
                      onChange={(e) => setFormData({...formData, numberOfBathrooms: parseFloat(e.target.value) || 0})}
                      required
                      className="bg-white"
                    />
                  </div>
                  <div>
                    <label className="text-xs text-gray-500 mb-1 block">Square Feet</label>
                    <Input 
                      type="number" 
                      placeholder="1200" 
                      value={formData.squareFootage || ''}
                      onChange={(e) => setFormData({...formData, squareFootage: parseFloat(e.target.value) || 0})}
                      className="bg-white"
                    />
                  </div>
                </div>
              </div>
              
              {/* Description Section */}
              <div>
                <label className="text-sm font-medium text-gray-700 mb-2 block">📝 Description</label>
                <Textarea 
                  placeholder="Describe the property features, amenities, and highlights..." 
                  rows={4}
                  value={formData.description}
                  onChange={(e) => setFormData({...formData, description: e.target.value})}
                  className="resize-none"
                />
              </div>
            
              {/* Submit Buttons */}
              <div className="flex gap-3 justify-end pt-6 border-t">
                <Button type="button" variant="outline" onClick={() => setIsEditDialogOpen(false)} className="px-6">
                  Cancel
                </Button>
                <Button type="submit" disabled={submitting} className="px-6 bg-blue-600 hover:bg-blue-700">
                  {submitting ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Edit className="w-4 h-4 mr-2" />}
                  Save Changes
              </Button>
            </div>
          </form>
        </DialogContent>
      </Dialog>

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={isDeleteDialogOpen} onOpenChange={setIsDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Property</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete "{selectedProperty?.propertyName}"? This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction onClick={handleDeleteProperty} className="bg-red-600 hover:bg-red-700" disabled={submitting}>
              {submitting ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : null}
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>

      {/* Assign Manager Dialog */}
      <Dialog open={isManagerDialogOpen} onOpenChange={setIsManagerDialogOpen}>
        <DialogContent className="max-w-md max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <UserPlus className="w-5 h-5 text-blue-600" />
              Assign Property Manager
            </DialogTitle>
            <DialogDescription>
              Search and select a property manager for "{selectedProperty?.propertyName}"
            </DialogDescription>
          </DialogHeader>
          
          <div className="py-4 space-y-3">
            <Label className="text-sm font-medium">Property Manager Email</Label>
            
            {/* Search Input */}
            <div className="relative">
              <Input
                placeholder="Type to search manager by email..."
                value={managerSearchQuery}
                onChange={(e) => {
                  setManagerSearchQuery(e.target.value);
                  // Clear selection if user modifies the input
                  if (selectedManagerId) {
                    const selectedManager = propertyManagers.find(m => m.id === selectedManagerId);
                    if (selectedManager && e.target.value !== selectedManager.email) {
                      setSelectedManagerId(null);
                    }
                  }
                }}
                className="pr-8"
              />
              {managerSearchQuery && (
                <button
                  type="button"
                  onClick={clearManagerSelection}
                  className="absolute right-2 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600"
                >
                  <X className="w-4 h-4" />
                </button>
              )}
            </div>

            {/* Selected Manager Badge */}
            {selectedManagerId && (
              <div className="flex items-center gap-2 p-2 bg-blue-50 rounded-lg border border-blue-200">
                <UserPlus className="w-4 h-4 text-blue-600" />
                <span className="text-sm text-blue-700 flex-1">
                  {propertyManagers.find(m => m.id === selectedManagerId)?.fullName || managerSearchQuery}
                </span>
                <button
                  type="button"
                  onClick={clearManagerSelection}
                  className="text-blue-600 hover:text-blue-800"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>
            )}

            {/* Filtered Results */}
            {loadingManagers ? (
              <div className="flex items-center justify-center py-4">
                <Loader2 className="w-5 h-5 animate-spin text-gray-400" />
                <span className="ml-2 text-sm text-gray-500">Loading managers...</span>
              </div>
            ) : !selectedManagerId && managerSearchQuery.trim() && (
              <div className="border rounded-lg max-h-48 overflow-y-auto">
                {filteredManagers.length > 0 ? (
                  filteredManagers.map(manager => (
                    <button
                      key={manager.id}
                      type="button"
                      onClick={() => selectManager(manager)}
                      className="w-full text-left px-3 py-2 hover:bg-gray-50 border-b last:border-b-0 transition-colors"
                    >
                      <div className="text-sm font-medium text-gray-900">{manager.email}</div>
                      <div className="text-xs text-gray-500">{manager.fullName || 'No name'}</div>
                    </button>
                  ))
                ) : (
                  <div className="px-3 py-4 text-center text-sm text-gray-500">
                    No managers found matching "{managerSearchQuery}"
                  </div>
                )}
              </div>
            )}
            
            {/* Helper text when no search query */}
            {!selectedManagerId && !managerSearchQuery.trim() && !loadingManagers && (
              <div className="text-xs text-gray-500 mt-1">
                Start typing to search for property managers by email or name
              </div>
            )}
            
            <p className="text-xs text-gray-500 mt-2">
              {selectedManagerId 
                ? 'Tenants will contact this manager instead of you.'
                : 'Leave empty to remove the manager (tenants will contact you directly).'}
            </p>
          </div>
          
          <DialogFooter>
            <Button variant="outline" onClick={() => setIsManagerDialogOpen(false)}>
              Cancel
            </Button>
            <Button 
              onClick={handleAssignManager} 
              disabled={assigningManager}
              className="bg-blue-600 hover:bg-blue-700"
            >
              {assigningManager ? (
                <>
                  <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                  Saving...
                </>
              ) : (
                'Save'
              )}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
