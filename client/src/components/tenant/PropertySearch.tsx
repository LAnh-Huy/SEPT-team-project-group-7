import { useState, useEffect, useMemo } from 'react';
import { Search, MapPin, Bed, Bath, Square, Loader2, Eye, Home, Navigation, X, DollarSign, Calendar, ChevronLeft, ChevronRight, Mail, User } from 'lucide-react';
import { Card } from '../ui/card';
import { Input } from '../ui/input';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';
import { Slider } from '../ui/slider';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '../ui/select';
import { api, PropertyDTO } from '../../lib/api';
import { PropertyMap, calculateDistance } from '../PropertyMap';

const PROPERTY_TYPES = ['all', 'APARTMENT', 'HOUSE', 'CONDO', 'STUDIO', 'TOWNHOUSE', 'DUPLEX', 'OTHER'];

// Geocoding service using Nominatim (free OpenStreetMap geocoding)
async function geocodeAddress(address: string): Promise<{ lat: number; lng: number } | null> {
  try {
    const response = await fetch(
      `https://nominatim.openstreetmap.org/search?format=json&q=${encodeURIComponent(address)}&limit=1`,
      {
        headers: {
          'User-Agent': 'RentMate Property Search',
        },
      }
    );
    const data = await response.json();
    if (data.length > 0) {
      return {
        lat: parseFloat(data[0].lat),
        lng: parseFloat(data[0].lon),
      };
    }
    return null;
  } catch (error) {
    console.error('Geocoding error:', error);
    return null;
  }
}

export function PropertySearch() {
  const [properties, setProperties] = useState<PropertyDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [typeFilter, setTypeFilter] = useState<string>('all');
  const [priceRange, setPriceRange] = useState<string>('all');
  
  // Distance search state
  const [locationSearch, setLocationSearch] = useState('');
  const [centerLocation, setCenterLocation] = useState<{ lat: number; lng: number } | null>(null);
  const [radiusKm, setRadiusKm] = useState<number>(10);
  const [isSearchingLocation, setIsSearchingLocation] = useState(false);
  const [hoveredPropertyId, setHoveredPropertyId] = useState<number | null>(null);
  
  // Property details panel state
  const [selectedProperty, setSelectedProperty] = useState<PropertyDTO | null>(null);
  const [currentImageIndex, setCurrentImageIndex] = useState(0);

  // Fetch available properties
  useEffect(() => {
    const fetchProperties = async () => {
      try {
        setLoading(true);
        const data = await api.properties.getAvailable();
        setProperties(data);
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

  // Handle location search
  const handleLocationSearch = async () => {
    if (!locationSearch.trim()) {
      setCenterLocation(null);
      return;
    }
    
    setIsSearchingLocation(true);
    const coords = await geocodeAddress(locationSearch);
    if (coords) {
      setCenterLocation(coords);
    } else {
      alert('Could not find location. Please try a different address.');
    }
    setIsSearchingLocation(false);
  };

  // Use current location
  const handleUseCurrentLocation = () => {
    if (navigator.geolocation) {
      setIsSearchingLocation(true);
      navigator.geolocation.getCurrentPosition(
        (position) => {
          setCenterLocation({
            lat: position.coords.latitude,
            lng: position.coords.longitude,
          });
          setLocationSearch('Current Location');
          setIsSearchingLocation(false);
        },
        (error) => {
          console.error('Geolocation error:', error);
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

  // Filter properties based on search and filters (including distance)
  const filteredProperties = useMemo(() => {
    return properties.filter(property => {
      const matchesSearch =
        property.propertyName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        property.city.toLowerCase().includes(searchTerm.toLowerCase()) ||
        property.fullAddress.toLowerCase().includes(searchTerm.toLowerCase());

      const matchesType = typeFilter === 'all' || property.propertyType === typeFilter;

      const matchesPrice =
        priceRange === 'all' ||
        (priceRange === 'low' && property.monthlyRent < 2000) ||
        (priceRange === 'medium' && property.monthlyRent >= 2000 && property.monthlyRent < 3500) ||
        (priceRange === 'high' && property.monthlyRent >= 3500);

      // Distance filter
      let matchesDistance = true;
      if (centerLocation && property.latitude && property.longitude) {
        const distance = calculateDistance(
          centerLocation.lat,
          centerLocation.lng,
          property.latitude,
          property.longitude
        );
        matchesDistance = distance <= radiusKm;
      }

      return matchesSearch && matchesType && matchesPrice && matchesDistance;
    });
  }, [properties, searchTerm, typeFilter, priceRange, centerLocation, radiusKm]);

  // Calculate distances for display
  const propertiesWithDistance = useMemo(() => {
    if (!centerLocation) return filteredProperties.map(p => ({ ...p, distance: undefined }));
    
    return filteredProperties
      .map(property => ({
        ...property,
        distance: property.latitude && property.longitude
          ? calculateDistance(centerLocation.lat, centerLocation.lng, property.latitude, property.longitude)
          : undefined,
      }))
      .sort((a, b) => {
        if (a.distance === undefined) return 1;
        if (b.distance === undefined) return -1;
        return a.distance - b.distance;
      });
  }, [filteredProperties, centerLocation]);

  // Open property details panel
  const viewPropertyDetails = (property: PropertyDTO) => {
    setSelectedProperty(property);
    setCurrentImageIndex(0);
  };

  // Close property details panel
  const closePropertyDetails = () => {
    setSelectedProperty(null);
    setCurrentImageIndex(0);
  };

  const getStatusBadgeClass = (status: string) => {
    switch (status) {
      case 'AVAILABLE': return 'bg-green-600';
      case 'RENTED': return 'bg-blue-600';
      case 'PENDING': return 'bg-yellow-600';
      default: return 'bg-gray-600';
    }
  };

  // Helper to get full image URL
  const getImageUrl = (url: string | null | undefined): string => {
    if (!url) return 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600';
    if (url.startsWith('/')) return `http://localhost:8080${url}`;
    return url;
  };

  // Get all images for selected property
  const getPropertyImages = (property: PropertyDTO): string[] => {
    const images: string[] = [];
    if (property.primaryImageUrl) {
      images.push(getImageUrl(property.primaryImageUrl));
    }
    if (property.images && property.images.length > 0) {
      property.images.forEach(img => {
        const url = getImageUrl(img.imageUrl);
        if (!images.includes(url)) {
          images.push(url);
        }
      });
    }
    if (images.length === 0) {
      images.push('https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600');
    }
    return images;
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <Loader2 className="w-10 h-10 animate-spin text-blue-600" />
        <span className="ml-3 text-lg text-gray-600">Loading properties...</span>
      </div>
    );
  }

  if (error) {
    return (
      <div className="text-center p-12 text-red-600">
        <p className="text-lg">{error}</p>
        <Button onClick={() => window.location.reload()} className="mt-4">Retry</Button>
      </div>
    );
  }

  // Property Details Panel Component
  const PropertyDetailsPanel = () => {
    if (!selectedProperty) return null;
    
    const images = getPropertyImages(selectedProperty);
    
    return (
      <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4">
        <div className="bg-white rounded-2xl shadow-2xl w-full max-w-5xl max-h-[90vh] overflow-hidden">
          {/* Header */}
          <div className="flex items-center justify-between p-4 border-b bg-gray-50">
            <h2 className="text-xl font-bold text-gray-900">Property Details</h2>
            <Button variant="ghost" size="sm" onClick={closePropertyDetails}>
              <X className="w-5 h-5" />
            </Button>
          </div>
          
          {/* Content */}
          <div className="overflow-y-auto max-h-[calc(90vh-80px)]">
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-0">
              {/* Left: Images */}
              <div className="relative bg-gray-900">
                <img
                  src={images[currentImageIndex]}
                  alt={selectedProperty.propertyName}
                  className="w-full h-80 lg:h-[500px] object-cover"
                  onError={(e) => {
                    (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600';
                  }}
                />
                
                {/* Image navigation */}
                {images.length > 1 && (
                  <>
                    <button
                      onClick={() => setCurrentImageIndex(prev => (prev - 1 + images.length) % images.length)}
                      className="absolute left-3 top-1/2 -translate-y-1/2 bg-white/90 hover:bg-white rounded-full p-2 shadow-lg transition-all"
                    >
                      <ChevronLeft className="w-5 h-5" />
                    </button>
                    <button
                      onClick={() => setCurrentImageIndex(prev => (prev + 1) % images.length)}
                      className="absolute right-3 top-1/2 -translate-y-1/2 bg-white/90 hover:bg-white rounded-full p-2 shadow-lg transition-all"
                    >
                      <ChevronRight className="w-5 h-5" />
                    </button>
                    <div className="absolute bottom-4 left-1/2 -translate-x-1/2 flex gap-2">
                      {images.map((_, idx) => (
                        <button
                          key={idx}
                          onClick={() => setCurrentImageIndex(idx)}
                          className={`w-2.5 h-2.5 rounded-full transition-all ${
                            idx === currentImageIndex ? 'bg-white scale-125' : 'bg-white/50 hover:bg-white/75'
                          }`}
                        />
                      ))}
                    </div>
                  </>
                )}
                
                {/* Status badge */}
                <Badge className={`absolute top-4 left-4 ${getStatusBadgeClass(selectedProperty.availabilityStatus)} text-sm px-3 py-1`}>
                  {selectedProperty.availabilityStatus}
                </Badge>
              </div>
              
              {/* Right: Details */}
              <div className="p-6 space-y-6">
                {/* Title and Price */}
                <div>
                  <h3 className="text-2xl font-bold text-gray-900 mb-2">{selectedProperty.propertyName}</h3>
                  <div className="flex items-center gap-2 text-gray-600 mb-3">
                    <MapPin className="w-4 h-4" />
                    <span>{selectedProperty.fullAddress}</span>
                  </div>
                  <div className="flex items-baseline gap-2">
                    <span className="text-3xl font-bold text-blue-600">${selectedProperty.monthlyRent.toLocaleString()}</span>
                    <span className="text-gray-500">/month</span>
                  </div>
                </div>
                
                {/* Property features */}
                <div className="grid grid-cols-3 gap-4 py-4 border-y">
                  <div className="text-center">
                    <Bed className="w-6 h-6 mx-auto text-blue-600 mb-1" />
                    <p className="text-lg font-semibold">{selectedProperty.numberOfBedrooms || 0}</p>
                    <p className="text-xs text-gray-500">Bedrooms</p>
                  </div>
                  <div className="text-center">
                    <Bath className="w-6 h-6 mx-auto text-blue-600 mb-1" />
                    <p className="text-lg font-semibold">{selectedProperty.numberOfBathrooms || 0}</p>
                    <p className="text-xs text-gray-500">Bathrooms</p>
                  </div>
                  <div className="text-center">
                    <Square className="w-6 h-6 mx-auto text-blue-600 mb-1" />
                    <p className="text-lg font-semibold">{selectedProperty.squareFootage || 'N/A'}</p>
                    <p className="text-xs text-gray-500">Sq Ft</p>
                  </div>
                </div>
                
                {/* Details grid */}
                <div className="grid grid-cols-2 gap-4 text-sm">
                  <div className="flex items-center gap-2">
                    <Home className="w-4 h-4 text-gray-400" />
                    <span className="text-gray-600">Type:</span>
                    <span className="font-medium">{selectedProperty.propertyType}</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <DollarSign className="w-4 h-4 text-gray-400" />
                    <span className="text-gray-600">Deposit:</span>
                    <span className="font-medium">${selectedProperty.securityDeposit?.toLocaleString() || 'N/A'}</span>
                  </div>
                  {selectedProperty.availableFrom && (
                    <div className="flex items-center gap-2 col-span-2">
                      <Calendar className="w-4 h-4 text-gray-400" />
                      <span className="text-gray-600">Available from:</span>
                      <span className="font-medium">{new Date(selectedProperty.availableFrom).toLocaleDateString()}</span>
                    </div>
                  )}
                </div>
                
                {/* Description */}
                {selectedProperty.description && (
                  <div>
                    <h4 className="font-semibold text-gray-900 mb-2">Description</h4>
                    <p className="text-gray-600 text-sm leading-relaxed">{selectedProperty.description}</p>
                  </div>
                )}
                
                {/* Landlord info */}
                {selectedProperty.landlordName && (
                  <div className="bg-gray-50 rounded-lg p-4">
                    <h4 className="font-semibold text-gray-900 mb-3 flex items-center gap-2">
                      <User className="w-4 h-4" />
                      Contact Landlord
                    </h4>
                    <div className="space-y-2 text-sm">
                      <p className="font-medium">{selectedProperty.landlordName}</p>
                      {selectedProperty.landlordEmail && (
                        <div className="flex items-center gap-2 text-gray-600">
                          <Mail className="w-4 h-4" />
                          <span>{selectedProperty.landlordEmail}</span>
                        </div>
                      )}
                    </div>
                  </div>
                )}
                
                {/* Action buttons */}
                <div className="flex gap-3 pt-2">
                  <Button className="flex-1 bg-blue-600 hover:bg-blue-700">
                    <Mail className="w-4 h-4 mr-2" />
                    Contact Landlord
                  </Button>
                  <Button variant="outline" className="flex-1">
                    Schedule Viewing
                  </Button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  };

  return (
    <div className="space-y-4">
      {/* Header */}
      <div>
        <h2 className="text-2xl font-bold text-gray-900">Search Properties</h2>
        <p className="text-gray-600">Find your perfect rental home</p>
      </div>

      {/* Search and Filters - Compact */}
      <Card className="p-4">
        <div className="space-y-3">
          {/* Main search row */}
          <div className="flex flex-col md:flex-row gap-3">
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-4 h-4" />
              <Input
                type="text"
                placeholder="Search by name, city, or address..."
                value={searchTerm}
                onChange={e => setSearchTerm(e.target.value)}
                className="pl-9 h-10"
              />
            </div>
            
            <Select value={typeFilter} onValueChange={setTypeFilter}>
              <SelectTrigger className="w-full md:w-40 h-10">
                <SelectValue placeholder="Type" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Types</SelectItem>
                {PROPERTY_TYPES.filter(t => t !== 'all').map(type => (
                  <SelectItem key={type} value={type}>{type}</SelectItem>
                ))}
              </SelectContent>
            </Select>
            
            <Select value={priceRange} onValueChange={setPriceRange}>
              <SelectTrigger className="w-full md:w-40 h-10">
                <SelectValue placeholder="Price" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Prices</SelectItem>
                <SelectItem value="low">Under $2,000</SelectItem>
                <SelectItem value="medium">$2,000 - $3,500</SelectItem>
                <SelectItem value="high">$3,500+</SelectItem>
              </SelectContent>
            </Select>
          </div>

          {/* Distance search row */}
          <div className="flex flex-col md:flex-row gap-3 items-end">
            <div className="flex-1 flex gap-2">
              <div className="relative flex-1">
                <MapPin className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-4 h-4" />
                <Input
                  type="text"
                  placeholder="Search by location for distance filter..."
                  value={locationSearch}
                  onChange={e => setLocationSearch(e.target.value)}
                  onKeyDown={e => e.key === 'Enter' && handleLocationSearch()}
                  className="pl-9 h-10"
                />
                {centerLocation && (
                  <button
                    onClick={handleClearLocation}
                    className="absolute right-3 top-1/2 transform -translate-y-1/2 text-gray-400 hover:text-gray-600"
                  >
                    <X className="w-4 h-4" />
                  </button>
                )}
              </div>
              <Button 
                onClick={handleLocationSearch}
                disabled={isSearchingLocation}
                size="sm"
                className="h-10 px-4"
              >
                {isSearchingLocation ? <Loader2 className="w-4 h-4 animate-spin" /> : 'Search'}
              </Button>
              <Button 
                variant="outline"
                onClick={handleUseCurrentLocation}
                disabled={isSearchingLocation}
                size="sm"
                className="h-10 px-3"
                title="Use my location"
              >
                <Navigation className="w-4 h-4" />
              </Button>
            </div>
            
            <div className="flex items-center gap-3 min-w-[200px]">
              <span className="text-sm text-gray-600 whitespace-nowrap">Radius:</span>
              <Slider
                value={[radiusKm]}
                onValueChange={(value) => setRadiusKm(value[0])}
                min={1}
                max={50}
                step={1}
                className="flex-1"
              />
              <span className="text-sm font-medium w-12">{radiusKm} km</span>
            </div>
            
            <Button
              variant="ghost"
              size="sm"
              onClick={() => {
                setSearchTerm('');
                setTypeFilter('all');
                setPriceRange('all');
                handleClearLocation();
              }}
              className="h-10"
            >
              Clear All
            </Button>
          </div>
          
          {centerLocation && (
            <p className="text-xs text-green-600 flex items-center gap-1">
              <MapPin className="w-3 h-3" />
              Filtering properties within {radiusKm} km of search location
            </p>
          )}
        </div>
      </Card>

      {/* Results count */}
      <p className="text-sm text-gray-600 px-1">
        Found <span className="font-semibold">{propertiesWithDistance.length}</span> properties
        {centerLocation && ` within ${radiusKm} km`}
      </p>

      {/* Main Content: Property List (Left) + Map (Right) - Side by Side */}
      <div className="flex gap-4" style={{ height: 'calc(100vh - 380px)', minHeight: '500px' }}>
        {/* Property List - Left Side */}
        <div className="w-1/2 overflow-y-auto pr-2 space-y-3">
          {propertiesWithDistance.length === 0 ? (
            <Card className="p-12 text-center h-full flex flex-col items-center justify-center">
              <Home className="w-16 h-16 text-gray-300 mb-4" />
              <p className="text-gray-500 text-lg">No properties found</p>
              <p className="text-gray-400 text-sm mt-1">Try adjusting your filters</p>
              <Button
                variant="outline"
                onClick={() => {
                  setSearchTerm('');
                  setTypeFilter('all');
                  setPriceRange('all');
                  handleClearLocation();
                }}
                className="mt-4"
              >
                Clear all filters
              </Button>
            </Card>
          ) : (
            propertiesWithDistance.map(property => (
              <Card
                key={property.propertyId}
                data-property-id={property.propertyId}
                className={`overflow-hidden cursor-pointer transition-all duration-200 ${
                  hoveredPropertyId === property.propertyId 
                    ? 'ring-2 ring-blue-500 shadow-lg' 
                    : 'hover:shadow-md border border-gray-200'
                }`}
                onClick={() => viewPropertyDetails(property)}
                onMouseEnter={() => setHoveredPropertyId(property.propertyId)}
                onMouseLeave={() => setHoveredPropertyId(null)}
              >
                <div className="flex h-36">
                  {/* Image */}
                  <div className="relative w-44 flex-shrink-0">
                    <img
                      src={getImageUrl(property.primaryImageUrl)}
                      alt={property.propertyName}
                      className="w-full h-full object-cover"
                      onError={(e) => {
                        (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600';
                      }}
                    />
                    <Badge className={`absolute top-2 left-2 ${getStatusBadgeClass(property.availabilityStatus)} text-xs`}>
                      {property.availabilityStatus}
                    </Badge>
                  </div>
                  
                  {/* Content */}
                  <div className="flex-1 p-3 flex flex-col justify-between">
                    <div>
                      <div className="flex justify-between items-start mb-1">
                        <h3 className="font-semibold text-gray-900 line-clamp-1 text-sm">
                          {property.propertyName}
                        </h3>
                        <p className="text-lg font-bold text-blue-600 whitespace-nowrap ml-2">
                          ${property.monthlyRent.toLocaleString()}
                        </p>
                      </div>
                      <div className="flex items-center gap-1 text-gray-500 text-xs mb-2">
                        <MapPin className="w-3 h-3 flex-shrink-0" />
                        <span className="line-clamp-1">{property.city}, {property.stateProvince}</span>
                      </div>
                      
                      <div className="flex items-center gap-3 text-gray-600 text-xs">
                        {property.numberOfBedrooms > 0 && (
                          <span className="flex items-center gap-1">
                            <Bed className="w-3 h-3" /> {property.numberOfBedrooms} bed
                          </span>
                        )}
                        <span className="flex items-center gap-1">
                          <Bath className="w-3 h-3" /> {property.numberOfBathrooms} bath
                        </span>
                        {property.squareFootage && (
                          <span className="flex items-center gap-1">
                            <Square className="w-3 h-3" /> {property.squareFootage} sqft
                          </span>
                        )}
                      </div>
                    </div>
                    
                    <div className="flex items-center justify-between">
                      {property.distance !== undefined && (
                        <span className="text-xs text-green-600 flex items-center gap-1">
                          <Navigation className="w-3 h-3" />
                          {property.distance.toFixed(1)} km away
                        </span>
                      )}
                      <Button 
                        size="sm" 
                        variant="ghost"
                        className="text-blue-600 hover:text-blue-700 hover:bg-blue-50 h-7 text-xs ml-auto"
                        onClick={(e) => {
                          e.stopPropagation();
                          viewPropertyDetails(property);
                        }}
                      >
                        <Eye className="w-3 h-3 mr-1" />
                        View Details
                      </Button>
                    </div>
                  </div>
                </div>
              </Card>
            ))
          )}
        </div>

        {/* Map - Right Side */}
        <div className="w-1/2 rounded-xl overflow-hidden border border-gray-200 shadow-sm">
          <PropertyMap
            properties={filteredProperties}
            selectedPropertyId={hoveredPropertyId}
            onPropertySelect={(property) => {
              setHoveredPropertyId(property.propertyId);
              viewPropertyDetails(property);
            }}
            centerLocation={centerLocation}
            radiusKm={centerLocation ? radiusKm : undefined}
            className="h-full"
          />
        </div>
      </div>
      
      {/* Property Details Panel */}
      <PropertyDetailsPanel />
    </div>
  );
}
