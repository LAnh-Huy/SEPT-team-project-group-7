import { useState, useEffect } from 'react';
import { MapPin, Bed, Bath, Square, Loader2, Eye, Home, ChevronLeft, ChevronRight, Power, Calendar, DollarSign } from 'lucide-react';
import { Card } from '../ui/card';
import { Badge } from '../ui/badge';
import { Button } from '../ui/button';
import { Input } from '../ui/input';
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogDescription, DialogFooter } from '../ui/dialog';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '../ui/select';
import { Switch } from '../ui/switch';
import { Label } from '../ui/label';
import { api, PropertyDTO } from '../../lib/api';

// Removed UNAVAILABLE - use isActive toggle instead for inactive status
const AVAILABILITY_STATUSES = ['AVAILABLE', 'RENTED', 'MAINTENANCE'];

interface AllPropertiesProps {
  userEmail: string;
}

export function AllProperties({ userEmail }: AllPropertiesProps) {
  const [properties, setProperties] = useState<PropertyDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [isViewDialogOpen, setIsViewDialogOpen] = useState(false);
  const [currentImageIndex, setCurrentImageIndex] = useState(0);
  const [selectedProperty, setSelectedProperty] = useState<PropertyDTO | null>(null);

  // Fetch only properties assigned to this property manager
  useEffect(() => {
    const fetchProperties = async () => {
      try {
        setLoading(true);
        // Use getManagedProperties to only fetch properties assigned to this manager
        const data = await api.properties.getManagedProperties(userEmail);
        setProperties(data);
        setError(null);
      } catch (err) {
        setError('Failed to load properties');
        console.error('Error fetching properties:', err);
      } finally {
        setLoading(false);
      }
    };

    if (userEmail) {
      fetchProperties();
    }
  }, [userEmail]);

  const filteredProperties = properties.filter(property =>
    property.propertyName.toLowerCase().includes(searchTerm.toLowerCase()) ||
    property.city.toLowerCase().includes(searchTerm.toLowerCase()) ||
    property.fullAddress.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const openViewDialog = (property: PropertyDTO) => {
    setSelectedProperty(property);
    setCurrentImageIndex(0);
    setIsViewDialogOpen(true);
  };

  const getStatusBadgeClass = (status: string) => {
    switch (status) {
      case 'AVAILABLE': return 'bg-green-600';
      case 'RENTED': return 'bg-blue-600';
      case 'MAINTENANCE': return 'bg-orange-600';
      default: return 'bg-gray-600';
    }
  };

  // Helper to get full image URL
  const getImageUrl = (url: string | null | undefined): string => {
    if (!url) return 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600';
    if (url.startsWith('/')) return `http://localhost:8080${url}`;
    return url;
  };

  // Image navigation helpers
  const handlePrevImage = () => {
    if (selectedProperty?.images) {
      setCurrentImageIndex((prev) => 
        prev === 0 ? selectedProperty.images!.length - 1 : prev - 1
      );
    }
  };

  const handleNextImage = () => {
    if (selectedProperty?.images) {
      setCurrentImageIndex((prev) => 
        prev === selectedProperty.images!.length - 1 ? 0 : prev + 1
      );
    }
  };

  const getCurrentImageUrl = () => {
    if (!selectedProperty) return '';
    if (selectedProperty.images && selectedProperty.images.length > 0) {
      return getImageUrl(selectedProperty.images[currentImageIndex]?.imageUrl);
    }
    return getImageUrl(selectedProperty.primaryImageUrl);
  };

  // Check if property is inactive
  const isPropertyInactive = (property: PropertyDTO): boolean => {
    return property.isActive === false;
  };

  // Handle status change directly from card
  const handleStatusChange = async (property: PropertyDTO, newStatus: string) => {
    const userEmail = localStorage.getItem('userEmail');
    if (!userEmail) return;

    try {
      const updatedProperty = await api.properties.update(property.propertyId, userEmail, {
        availabilityStatus: newStatus as PropertyDTO['availabilityStatus']
      });
      setProperties(properties.map(p => 
        p.propertyId === property.propertyId ? updatedProperty : p
      ));
    } catch (err) {
      console.error('Error updating status:', err);
    }
  };

  // Handle active status toggle
  const handleActiveToggle = async (property: PropertyDTO) => {
    const userEmail = localStorage.getItem('userEmail');
    if (!userEmail) return;

    try {
      const updatedProperty = await api.properties.updateActiveStatus(
        property.propertyId, 
        userEmail, 
        !property.isActive
      );
      setProperties(properties.map(p => 
        p.propertyId === property.propertyId ? updatedProperty : p
      ));
    } catch (err) {
      console.error('Error updating active status:', err);
    }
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
        <Button onClick={() => window.location.reload()} className="mt-4">Retry</Button>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-3xl mb-2">All Properties</h2>
        <p className="text-gray-600">Overview of all managed properties</p>
      </div>

      {/* Search */}
      <Card className="p-4">
        <Input
          type="text"
          placeholder="Search properties..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
        />
      </Card>

      {/* Properties Grid */}
      {filteredProperties.length === 0 ? (
        <Card className="p-12 text-center">
          <Home className="w-12 h-12 mx-auto text-gray-400 mb-4" />
          <p className="text-gray-500">No properties found</p>
        </Card>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
          {filteredProperties.map(property => (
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
                    onValueChange={(value) => handleStatusChange(property, value)}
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
                {/* Active Toggle */}
                <button
                  onClick={() => handleActiveToggle(property)}
                  style={{ position: 'absolute', top: 0, right: 0 }}
                  className={`p-1.5 ${
                    property.isActive 
                      ? 'bg-green-500 text-white' 
                      : 'bg-gray-400 text-white'
                  }`}
                  title={property.isActive ? 'Active' : 'Inactive'}
                >
                  <Power className="w-4 h-4" />
                </button>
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
                <div className="flex items-center gap-4 text-sm text-gray-600 mb-4">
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

                {/* Button */}
                <Button 
                  variant="outline" 
                  className="w-full" 
                  onClick={() => openViewDialog(property)}
                >
                  <Eye className="w-4 h-4 mr-2" />
                  View Details
                </Button>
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
                          index === currentImageIndex ? 'border-purple-500' : 'border-transparent'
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
                    <div className="flex items-center justify-center gap-2 text-purple-600 mb-1">
                      <Bed className="w-6 h-6" />
                      <span className="text-2xl font-bold">{selectedProperty.numberOfBedrooms}</span>
                    </div>
                    <p className="text-sm text-gray-500">Bedrooms</p>
                  </div>
                  <div className="text-center p-3">
                    <div className="flex items-center justify-center gap-2 text-purple-600 mb-1">
                      <Bath className="w-6 h-6" />
                      <span className="text-2xl font-bold">{selectedProperty.numberOfBathrooms}</span>
                    </div>
                    <p className="text-sm text-gray-500">Bathrooms</p>
                  </div>
                  <div className="text-center p-3">
                    <div className="flex items-center justify-center gap-2 text-purple-600 mb-1">
                      <Square className="w-6 h-6" />
                      <span className="text-2xl font-bold">{selectedProperty.squareFootage?.toLocaleString() || 'N/A'}</span>
                    </div>
                    <p className="text-sm text-gray-500">Sq Ft</p>
                  </div>
                  <div className="text-center p-3">
                    <div className="flex items-center justify-center gap-2 text-purple-600 mb-1">
                      <Home className="w-6 h-6" />
                      <span className="text-lg font-bold">{selectedProperty.propertyType}</span>
                    </div>
                    <p className="text-sm text-gray-500">Type</p>
                  </div>
                </div>
                
                {/* Active Status Toggle */}
                <div className="flex items-center justify-between p-4 bg-gray-50 rounded-lg">
                  <div>
                    <p className="font-medium text-gray-900">Property Status</p>
                    <p className="text-sm text-gray-500">Toggle to activate or deactivate this property</p>
                  </div>
                  <div className="flex items-center">
                    <Switch
                      checked={selectedProperty.isActive}
                      onCheckedChange={() => handleActiveToggle(selectedProperty)}
                    />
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
                  <div className="flex items-center gap-3 p-4 bg-purple-50 rounded-lg">
                    <DollarSign className="w-5 h-5 text-purple-600" />
                    <div>
                      <p className="text-sm text-gray-500">Monthly Rent</p>
                      <p className="font-medium text-purple-700">${selectedProperty.monthlyRent.toLocaleString()}</p>
                    </div>
                  </div>
                </div>

                {/* Metadata */}
                <div className="flex flex-wrap gap-4 text-sm text-gray-500 pt-4 border-t">
                  <span>Property ID: #{selectedProperty.propertyId}</span>
                  <span>•</span>
                  <span>Landlord ID: #{selectedProperty.landlordId}</span>
                </div>
                
                {/* Footer Actions */}
                <div className="flex flex-col sm:flex-row gap-3 pt-4 border-t">
                  <Button variant="outline" onClick={() => setIsViewDialogOpen(false)} className="flex-1">
                    Close
                  </Button>
                </div>
              </div>
            </>
          )}
        </DialogContent>
      </Dialog>
    </div>
  );
}
