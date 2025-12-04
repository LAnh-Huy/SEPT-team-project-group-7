import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Search, MapPin, Bed, Bath, Square, Loader2, Eye, Home } from 'lucide-react';
import { Card } from '../ui/card';
import { Input } from '../ui/input';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '../ui/select';
import { api, PropertyDTO } from '../../lib/api';

const PROPERTY_TYPES = ['all', 'APARTMENT', 'HOUSE', 'CONDO', 'STUDIO', 'TOWNHOUSE', 'DUPLEX', 'OTHER'];

export function PropertySearch() {
  const navigate = useNavigate();
  const [properties, setProperties] = useState<PropertyDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [typeFilter, setTypeFilter] = useState<string>('all');
  const [priceRange, setPriceRange] = useState<string>('all');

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

  // Filter properties based on search and filters
  const filteredProperties = properties.filter(property => {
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

    return matchesSearch && matchesType && matchesPrice;
  });

  const viewPropertyDetails = (property: PropertyDTO) => {
    navigate(`/property/${property.propertyId}`);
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
        <h2 className="text-3xl mb-2">Search Properties</h2>
        <p className="text-gray-600">Find your perfect rental home</p>
      </div>

      {/* Search and Filters */}
      <Card className="p-6">
        <div className="space-y-4">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
            <Input
              type="text"
              placeholder="Search by location, address, or property name..."
              value={searchTerm}
              onChange={e => setSearchTerm(e.target.value)}
              className="pl-10"
            />
          </div>

          <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
            <div>
              <label className="text-sm text-gray-600 mb-2 block">
                Property Type
              </label>
              <Select value={typeFilter} onValueChange={setTypeFilter}>
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="all">All Types</SelectItem>
                  {PROPERTY_TYPES.filter(t => t !== 'all').map(type => (
                    <SelectItem key={type} value={type}>{type}</SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>

            <div>
              <label className="text-sm text-gray-600 mb-2 block">
                Price Range
              </label>
              <Select value={priceRange} onValueChange={setPriceRange}>
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="all">All Prices</SelectItem>
                  <SelectItem value="low">Under $2,000</SelectItem>
                  <SelectItem value="medium">$2,000 - $3,500</SelectItem>
                  <SelectItem value="high">$3,500+</SelectItem>
                </SelectContent>
              </Select>
            </div>

            <div className="flex items-end col-span-2">
              <Button
                variant="outline"
                onClick={() => {
                  setSearchTerm('');
                  setTypeFilter('all');
                  setPriceRange('all');
                }}
                className="w-full md:w-auto"
              >
                Clear Filters
              </Button>
            </div>
          </div>
        </div>
      </Card>

      {/* Results */}
      <div>
        <p className="text-sm text-gray-600 mb-4">
          Showing {filteredProperties.length}{' '}
          {filteredProperties.length === 1 ? 'property' : 'properties'}
        </p>

        {filteredProperties.length === 0 ? (
          <Card className="p-12 text-center">
            <Home className="w-12 h-12 mx-auto text-gray-400 mb-4" />
            <p className="text-gray-500">
              No properties found matching your criteria
            </p>
            <Button
              variant="outline"
              onClick={() => {
                setSearchTerm('');
                setTypeFilter('all');
                setPriceRange('all');
              }}
              className="mt-4"
            >
              Clear all filters
            </Button>
          </Card>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {filteredProperties.map(property => (
              <Card
                key={property.propertyId}
                className="overflow-hidden hover:shadow-lg transition-shadow"
              >
                <div className="relative">
                  <img
                    src={getImageUrl(property.primaryImageUrl)}
                    alt={property.propertyName}
                    className="w-full h-48 object-cover"
                    onError={(e) => {
                      (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600';
                    }}
                  />
                  <Badge className={`absolute top-2 right-2 ${getStatusBadgeClass(property.availabilityStatus)}`}>
                    {property.availabilityStatus}
                  </Badge>
                </div>

                <div className="p-4">
                  <div className="flex items-start justify-between mb-2">
                    <h3 className="text-lg font-medium">{property.propertyName}</h3>
                    <p className="text-blue-600 font-semibold">
                      ${property.monthlyRent.toLocaleString()}/mo
                    </p>
                  </div>

                  <div className="flex items-center gap-1 text-gray-600 text-sm mb-3">
                    <MapPin className="w-4 h-4" />
                    <span>{property.city}, {property.stateProvince}</span>
                  </div>

                  <div className="flex items-center gap-4 text-sm text-gray-600 mb-3">
                    {property.numberOfBedrooms > 0 && (
                      <div className="flex items-center gap-1">
                        <Bed className="w-4 h-4" />
                        <span>{property.numberOfBedrooms} bed</span>
                      </div>
                    )}
                    <div className="flex items-center gap-1">
                      <Bath className="w-4 h-4" />
                      <span>{property.numberOfBathrooms} bath</span>
                    </div>
                    {property.squareFootage && (
                      <div className="flex items-center gap-1">
                        <Square className="w-4 h-4" />
                        <span>{property.squareFootage} sqft</span>
                      </div>
                    )}
                  </div>

                  {property.description && (
                    <p className="text-sm text-gray-600 mb-4 line-clamp-2">
                      {property.description}
                    </p>
                  )}

                  <Button className="w-full" onClick={() => viewPropertyDetails(property)}>
                    <Eye className="w-4 h-4 mr-2" />
                    View Details
                  </Button>
                </div>
              </Card>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
