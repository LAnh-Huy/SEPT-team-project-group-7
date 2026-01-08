import { useState, useEffect, useMemo } from 'react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Input } from './ui/input';
import { Label } from './ui/label';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from './ui/select';
import { Button } from './ui/button';
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogDescription, DialogFooter } from './ui/dialog';
import { Textarea } from './ui/textarea';
import { Search, MapPin, Home, Bed, Bath, Square, Loader2, Eye, Calendar, DollarSign, ChevronLeft, ChevronRight, Mail, Send, Navigation, X, Map } from 'lucide-react';
import { Badge } from './ui/badge';
import { api, PropertyDTO, SendMessageRequest } from '../lib/api';
import { ImageWithFallback } from './figma/ImageWithFallback';
import { loadSession } from '../lib/session';
import { PropertyMap, calculateDistance } from './PropertyMap';

// Geocoding service using Nominatim (free OpenStreetMap geocoding)
async function geocodeAddress(address: string): Promise<{ lat: number; lng: number } | null> {
  try {
    const response = await fetch(
      `https://nominatim.openstreetmap.org/search?format=json&q=${encodeURIComponent(address)}&limit=1`,
      { headers: { 'User-Agent': 'RentMate Property Search' } }
    );
    const data = await response.json();
    if (data.length > 0) {
      return { lat: parseFloat(data[0].lat), lng: parseFloat(data[0].lon) };
    }
    return null;
  } catch (error) {
    console.error('Geocoding error:', error);
    return null;
  }
}

export function PropertySearch() {
  const [propertyType, setPropertyType] = useState('all');
  const [maxPrice, setMaxPrice] = useState('');
  const [properties, setProperties] = useState<PropertyDTO[]>([]);
  const [filteredProperties, setFilteredProperties] = useState<PropertyDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [isViewDialogOpen, setIsViewDialogOpen] = useState(false);
  const [selectedProperty, setSelectedProperty] = useState<PropertyDTO | null>(null);
  const [currentImageIndex, setCurrentImageIndex] = useState(0);
  
  // Contact Landlord state
  const [isContactDialogOpen, setIsContactDialogOpen] = useState(false);
  const [messageSubject, setMessageSubject] = useState('');
  const [messageBody, setMessageBody] = useState('');
  const [sendingMessage, setSendingMessage] = useState(false);
  const [messageSent, setMessageSent] = useState(false);
  const [messageError, setMessageError] = useState<string | null>(null);
  
  // Map and distance search state
  const [locationSearch, setLocationSearch] = useState('');
  const [centerLocation, setCenterLocation] = useState<{ lat: number; lng: number } | null>(null);
  const [radiusKm, setRadiusKm] = useState<number>(10);
  const [isSearchingLocation, setIsSearchingLocation] = useState(false);
  const [hoveredPropertyId, setHoveredPropertyId] = useState<number | null>(null);

  // Fetch available properties on mount
  useEffect(() => {
    const fetchProperties = async () => {
      try {
        setLoading(true);
        const data = await api.properties.getAvailable();
        setProperties(data);
        setFilteredProperties(data);
        setError(null);
      } catch (err) {
        setError('Failed to load properties');
        console.error('Error fetching properties:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchProperties();
  }, []);

  const handleSearch = () => {
    let filtered = properties.filter(p => p.availabilityStatus === 'AVAILABLE');

    // Apply keyword filter from locationSearch (searches name, address, city)
    if (locationSearch && !centerLocation) {
      const searchLower = locationSearch.toLowerCase();
      filtered = filtered.filter(p => 
        p.propertyName.toLowerCase().includes(searchLower) ||
        p.fullAddress.toLowerCase().includes(searchLower) ||
        p.city.toLowerCase().includes(searchLower) ||
        (p.description && p.description.toLowerCase().includes(searchLower))
      );
    }

    if (propertyType !== 'all') {
      filtered = filtered.filter(p => p.propertyType.toLowerCase() === propertyType.toLowerCase());
    }

    if (maxPrice) {
      filtered = filtered.filter(p => p.monthlyRent <= parseInt(maxPrice));
    }

    // Apply distance filter if location is set
    if (centerLocation) {
      filtered = filtered.filter(p => {
        if (!p.latitude || !p.longitude) return false; // Exclude properties without coordinates when radius search is active
        const distance = calculateDistance(centerLocation.lat, centerLocation.lng, p.latitude, p.longitude);
        return distance <= radiusKm;
      });
    }

    setFilteredProperties(filtered);
  };

  // Handle location search - tries geocoding first, falls back to keyword search
  const handleLocationSearch = async () => {
    if (!locationSearch.trim()) {
      setCenterLocation(null);
      handleSearch();
      return;
    }
    
    setIsSearchingLocation(true);
    
    // Try to geocode the address first
    const coords = await geocodeAddress(locationSearch);
    if (coords) {
      // Found coordinates - enable radius search
      setCenterLocation(coords);
    } else {
      // No coordinates found - treat as keyword search
      setCenterLocation(null);
      // Search will be triggered by the useEffect
    }
    
    setIsSearchingLocation(false);
  };

  // Use current GPS location
  const handleUseCurrentLocation = () => {
    if (navigator.geolocation) {
      setIsSearchingLocation(true);
      navigator.geolocation.getCurrentPosition(
        (position) => {
          setCenterLocation({ lat: position.coords.latitude, lng: position.coords.longitude });
          setLocationSearch('Current Location');
          setIsSearchingLocation(false);
        },
        () => {
          alert('Could not get your location. Please enter an address manually.');
          setIsSearchingLocation(false);
        }
      );
    } else {
      alert('Geolocation is not supported by your browser.');
    }
  };

  // Clear location filter
  const handleClearLocation = () => {
    setCenterLocation(null);
    setLocationSearch('');
  };

  // Re-run search when filters change
  useEffect(() => {
    if (properties.length > 0) {
      handleSearch();
    }
  }, [centerLocation, radiusKm, propertyType, maxPrice]);

  const openViewDialog = (property: PropertyDTO) => {
    setSelectedProperty(property);
    setIsViewDialogOpen(true);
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

  // Image navigation for dialog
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

  // Check if property is inactive or unavailable (dimmed for tenants)
  const isPropertyInactive = (property: PropertyDTO) => {
    // Show as unavailable if: not active OR status is not AVAILABLE
    return !property.isActive || property.availabilityStatus !== 'AVAILABLE';
  };
  
  // Get the unavailability reason for display
  const getUnavailabilityReason = (property: PropertyDTO): string | null => {
    if (!property.isActive) return 'Currently Inactive';
    if (property.availabilityStatus === 'RENTED') return 'Currently Rented';
    if (property.availabilityStatus === 'MAINTENANCE') return 'Under Maintenance';
    if (property.availabilityStatus === 'UNAVAILABLE') return 'Currently Unavailable';
    return null;
  };

  // Helper to get full image URL - prepends backend URL for relative paths
  const getImageUrl = (url: string | null | undefined): string => {
    if (!url) return 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600';
    if (url.startsWith('/')) return `http://localhost:8080${url}`;
    return url;
  };

  // Open contact landlord dialog
  const openContactDialog = () => {
    if (!selectedProperty) return;
    setMessageSubject(`Inquiry about ${selectedProperty.propertyName}`);
    setMessageBody('');
    setMessageSent(false);
    setMessageError(null);
    setIsContactDialogOpen(true);
  };

  // Get contact info - returns manager if assigned, otherwise landlord
  const getContactInfo = () => {
    if (!selectedProperty) return { email: null, name: null, role: 'landlord' };
    
    // If property has a manager assigned, contact the manager
    if (selectedProperty.propertyManagerId && selectedProperty.propertyManagerEmail) {
      return {
        email: selectedProperty.propertyManagerEmail,
        name: selectedProperty.propertyManagerName || 'Property Manager',
        role: 'property manager'
      };
    }
    
    // Otherwise contact the landlord
    return {
      email: selectedProperty.landlordEmail,
      name: selectedProperty.landlordName || 'Landlord',
      role: 'landlord'
    };
  };

  // Send message to landlord or manager
  const handleSendMessage = async () => {
    const session = loadSession();
    const userEmail = session?.email;
    if (!userEmail) {
      setMessageError('You must be logged in to send messages');
      return;
    }
    
    const contactInfo = getContactInfo();
    if (!contactInfo.email) {
      setMessageError('Unable to contact - email not available');
      return;
    }
    if (!messageSubject.trim() || !messageBody.trim()) {
      setMessageError('Please fill in both subject and message');
      return;
    }

    try {
      setSendingMessage(true);
      setMessageError(null);
      
      const request: SendMessageRequest = {
        receiverEmail: contactInfo.email,
        propertyId: selectedProperty?.propertyId,
        subject: messageSubject,
        messageBody: messageBody
      };
      
      await api.messages.send(userEmail, request);
      setMessageSent(true);
      
      // Close after 2 seconds
      setTimeout(() => {
        setIsContactDialogOpen(false);
        setMessageSent(false);
      }, 2000);
    } catch (err) {
      console.error('Error sending message:', err);
      setMessageError('Failed to send message. Please try again.');
    } finally {
      setSendingMessage(false);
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
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Search className="w-5 h-5" />
            Search Properties
          </CardTitle>
          <CardDescription>Find your perfect rental home by location, radius, and filters</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          {/* Main Search Row */}
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-6">
            {/* Location/Keyword Search */}
            <div className="space-y-2 lg:col-span-3">
              <Label htmlFor="location">Search Location or Keywords</Label>
              <div className="flex gap-2">
                <Input
                  id="location"
                  placeholder="Enter address, suburb, or property name..."
                  value={locationSearch}
                  onChange={(e) => setLocationSearch(e.target.value)}
                  onKeyDown={(e) => e.key === 'Enter' && handleLocationSearch()}
                  className="flex-1"
                />
                <Button 
                  onClick={handleLocationSearch}
                  disabled={isSearchingLocation}
                  title="Search"
                >
                  {isSearchingLocation ? <Loader2 className="w-4 h-4 animate-spin" /> : <Search className="w-4 h-4" />}
                </Button>
                <Button 
                  onClick={handleUseCurrentLocation}
                  disabled={isSearchingLocation}
                  variant="outline"
                  title="Use my current location"
                  className="bg-blue-50 hover:bg-blue-100 border-blue-200"
                >
                  <Navigation className="w-4 h-4 text-blue-600" />
                </Button>
              </div>
            </div>

            {/* Radius */}
            <div className="space-y-2">
              <Label htmlFor="radius" className="flex items-center gap-1">
                Radius (km)
                {centerLocation && <Badge className="ml-1 bg-green-600 text-xs">Active</Badge>}
              </Label>
              <div className="flex items-center gap-2">
                <Input
                  id="radius"
                  type="number"
                  placeholder="10"
                  value={radiusKm}
                  onChange={(e) => {
                    const val = parseInt(e.target.value);
                    if (val >= 1 && val <= 100) setRadiusKm(val);
                  }}
                  min={1}
                  max={100}
                  disabled={!centerLocation}
                  className={!centerLocation ? 'bg-gray-100 text-gray-400' : ''}
                />
                {centerLocation && (
                  <Button 
                    variant="ghost" 
                    size="icon"
                    onClick={handleClearLocation}
                    className="h-9 w-9 text-red-500 hover:text-red-600 hover:bg-red-50"
                    title="Clear location"
                  >
                    <X className="w-4 h-4" />
                  </Button>
                )}
              </div>
              {!centerLocation && (
                <p className="text-xs text-gray-400">Search a location first</p>
              )}
            </div>

            {/* Property Type */}
            <div className="space-y-2">
              <Label htmlFor="type">Property Type</Label>
              <Select value={propertyType} onValueChange={setPropertyType}>
                <SelectTrigger id="type">
                  <SelectValue placeholder="All types" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="all">All Types</SelectItem>
                  <SelectItem value="apartment">Apartment</SelectItem>
                  <SelectItem value="house">House</SelectItem>
                  <SelectItem value="condo">Condo</SelectItem>
                  <SelectItem value="studio">Studio</SelectItem>
                  <SelectItem value="townhouse">Townhouse</SelectItem>
                  <SelectItem value="duplex">Duplex</SelectItem>
                </SelectContent>
              </Select>
            </div>

            {/* Max Price */}
            <div className="space-y-2">
              <Label htmlFor="price">Max Price ($/month)</Label>
              <Input
                id="price"
                type="number"
                placeholder="No limit"
                value={maxPrice}
                onChange={(e) => setMaxPrice(e.target.value)}
              />
            </div>
          </div>

          {/* Active Location Status - Only show when location is set */}
          {centerLocation && (
            <div className="flex items-center gap-2 p-2 bg-green-50 rounded-lg border border-green-200 text-sm text-green-700">
              <MapPin className="w-4 h-4" />
              <span>Showing properties within <strong>{radiusKm} km</strong> of: <em>{locationSearch}</em></span>
            </div>
          )}
        </CardContent>
      </Card>

      {/* Map Section - Full Width on Top */}
      <Card className="overflow-hidden">
        <CardHeader className="pb-2">
          <CardTitle className="text-lg flex items-center gap-2">
            <Map className="w-5 h-5" />
            Property Map
            <span className="text-sm font-normal text-gray-500 ml-2">
              ({filteredProperties.filter(p => p.latitude && p.longitude).length} properties with locations)
            </span>
          </CardTitle>
        </CardHeader>
        <CardContent className="p-0">
          <div style={{ width: '100%', height: '450px', position: 'relative' }}>
            <PropertyMap
              properties={filteredProperties}
              centerLocation={centerLocation}
              radiusKm={radiusKm}
              onPropertySelect={(property) => {
                setCurrentImageIndex(0);
                openViewDialog(property);
              }}
              selectedPropertyId={hoveredPropertyId}
            />
          </div>
        </CardContent>
      </Card>

      {/* Property List - Full Width */}
      <div>
        <h3 className="text-lg font-semibold mb-4">{filteredProperties.length} Properties Found</h3>
        <div className="grid gap-4 grid-cols-1 sm:grid-cols-2 lg:grid-cols-3">
          {filteredProperties.map((property) => {
            const isAvailable = property.isActive && property.availabilityStatus === 'AVAILABLE';
            
            return (
              <Card 
                key={property.propertyId} 
                className="overflow-hidden bg-white rounded-lg shadow-sm hover:shadow-md transition-shadow"
              >
                {/* Image Section */}
                <div className="relative">
                  <img
                    src={getImageUrl(property.primaryImageUrl)}
                    alt={property.propertyName}
                    style={{ width: '100%', height: '192px', objectFit: 'cover' }}
                    className={!isAvailable ? 'grayscale' : ''}
                    onError={(e) => {
                      (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600';
                    }}
                  />
                  {/* Status Badge */}
                  <span 
                    style={{ position: 'absolute', top: 0, left: 0, width: '110px', textAlign: 'center', padding: '6px 0', fontSize: '12px', fontWeight: 500 }} 
                    className={`${
                      property.availabilityStatus === 'AVAILABLE'
                        ? 'bg-green-500 text-white' 
                        : property.availabilityStatus === 'RENTED'
                        ? 'bg-blue-500 text-white'
                        : property.availabilityStatus === 'MAINTENANCE'
                        ? 'bg-yellow-500 text-white'
                        : 'bg-gray-500 text-white'
                    }`}
                  >
                    {property.availabilityStatus}
                  </span>
                  {/* Overlay for unavailable */}
                  {!isAvailable && (
                    <div className="absolute inset-0 bg-black/50 flex items-center justify-center">
                      <span className="bg-white text-gray-900 text-sm font-medium px-4 py-2 rounded">
                        {!property.isActive ? 'Inactive' : property.availabilityStatus}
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
                    onClick={() => { setCurrentImageIndex(0); openViewDialog(property); }}
                  >
                    View Details
                  </Button>
                </div>
              </Card>
            );
          })}
        </div>

        {filteredProperties.length === 0 && (
          <Card className="border-dashed border-2">
            <CardContent className="py-16 text-center">
              <Home className="w-16 h-16 text-gray-300 mx-auto mb-4" />
              <h3 className="text-lg font-medium text-gray-600 mb-2">No properties found</h3>
              <p className="text-gray-600">No properties found matching your criteria.</p>
              <p className="text-sm text-gray-500 mt-2">Try adjusting your search filters.</p>
            </CardContent>
          </Card>
        )}
      </div>

      {/* View Details Dialog - Enhanced */}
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
                  <span className={`absolute top-4 left-4 px-3 py-1.5 rounded text-sm font-medium ${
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
                
                {/* Footer Actions */}
                <div className="flex flex-col sm:flex-row gap-3 pt-4 border-t">
                  <Button variant="outline" onClick={() => setIsViewDialogOpen(false)} className="flex-1">
                    Close
                  </Button>
                  <Button 
                    className="flex-1 bg-blue-600 hover:bg-blue-700"
                    onClick={openContactDialog}
                  >
                    <Mail className="w-4 h-4 mr-2" />
                    {selectedProperty?.propertyManagerId ? 'Contact Manager' : 'Contact Landlord'}
                  </Button>
                </div>
              </div>
            </>
          )}
        </DialogContent>
      </Dialog>

      {/* Contact Dialog */}
      <Dialog open={isContactDialogOpen} onOpenChange={setIsContactDialogOpen}>
        <DialogContent className="max-w-lg">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <Mail className="w-5 h-5 text-blue-600" />
              Contact {selectedProperty?.propertyManagerId ? 'Property Manager' : 'Landlord'}
            </DialogTitle>
            <DialogDescription>
              Send a message about {selectedProperty?.propertyName}
              {selectedProperty?.propertyManagerId && selectedProperty?.propertyManagerName && (
                <span className="block mt-1 text-blue-600">
                  Manager: {selectedProperty.propertyManagerName}
                </span>
              )}
            </DialogDescription>
          </DialogHeader>
          
          {messageSent ? (
            <div className="py-8 text-center">
              <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
                <Send className="w-8 h-8 text-green-600" />
              </div>
              <h3 className="text-lg font-semibold text-green-700">Message Sent!</h3>
              <p className="text-gray-600 mt-2">
                {selectedProperty?.propertyManagerId 
                  ? 'The property manager will receive your message shortly.'
                  : 'The landlord will receive your message shortly.'}
              </p>
            </div>
          ) : (
            <div className="space-y-4 py-4">
              {messageError && (
                <div className="p-3 bg-red-50 border border-red-200 rounded-lg text-red-700 text-sm">
                  {messageError}
                </div>
              )}
              
              <div className="space-y-2">
                <Label htmlFor="message-subject">Subject</Label>
                <Input
                  id="message-subject"
                  value={messageSubject}
                  onChange={(e) => setMessageSubject(e.target.value)}
                  placeholder="Subject of your message"
                />
              </div>
              
              <div className="space-y-2">
                <Label htmlFor="message-body">Message</Label>
                <Textarea
                  id="message-body"
                  value={messageBody}
                  onChange={(e) => setMessageBody(e.target.value)}
                  placeholder="Write your message to the landlord..."
                  rows={5}
                  className="resize-none"
                />
              </div>
              
              <DialogFooter className="gap-2">
                <Button 
                  variant="outline" 
                  onClick={() => setIsContactDialogOpen(false)}
                  disabled={sendingMessage}
                >
                  Cancel
                </Button>
                <Button 
                  onClick={handleSendMessage}
                  disabled={sendingMessage || !messageSubject.trim() || !messageBody.trim()}
                  className="bg-blue-600 hover:bg-blue-700"
                >
                  {sendingMessage ? (
                    <>
                      <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                      Sending...
                    </>
                  ) : (
                    <>
                      <Send className="w-4 h-4 mr-2" />
                      Send Message
                    </>
                  )}
                </Button>
              </DialogFooter>
            </div>
          )}
        </DialogContent>
      </Dialog>
    </div>
  );
}
