import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ArrowLeft, MapPin, Bed, Bath, Square, Calendar, DollarSign, Home, Loader2, ChevronLeft, ChevronRight } from 'lucide-react';
import { Card, CardContent, CardHeader, CardTitle } from '../ui/card';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';
import { api, PropertyDTO } from '../../lib/api';

/**
 * PropertyDetailPage - Full page view for property details
 * Accessible to tenants to view property details without popup
 */
export function PropertyDetailPage() {
  const { propertyId } = useParams<{ propertyId: string }>();
  const navigate = useNavigate();
  const [property, setProperty] = useState<PropertyDTO | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [currentImageIndex, setCurrentImageIndex] = useState(0);

  useEffect(() => {
    const fetchProperty = async () => {
      if (!propertyId) {
        setError('Property ID not provided');
        setLoading(false);
        return;
      }

      try {
        setLoading(true);
        const data = await api.properties.getById(parseInt(propertyId));
        setProperty(data);
        setError(null);
      } catch (err) {
        setError('Failed to load property details');
        console.error('Error fetching property:', err);
      } finally {
        setLoading(false);
      }
    };

    fetchProperty();
  }, [propertyId]);

  const getStatusBadgeClass = (status: string) => {
    switch (status) {
      case 'AVAILABLE': return 'bg-green-600';
      case 'RENTED': return 'bg-blue-600';
      case 'PENDING': return 'bg-yellow-600';
      case 'MAINTENANCE': return 'bg-orange-600';
      default: return 'bg-gray-600';
    }
  };

  const handlePrevImage = () => {
    if (property?.images && property.images.length > 0) {
      setCurrentImageIndex((prev) => 
        prev === 0 ? property.images.length - 1 : prev - 1
      );
    }
  };

  const handleNextImage = () => {
    if (property?.images && property.images.length > 0) {
      setCurrentImageIndex((prev) => 
        prev === property.images.length - 1 ? 0 : prev + 1
      );
    }
  };

  const getCurrentImageUrl = (): string => {
    if (property?.images && property.images.length > 0) {
      return `http://localhost:8080${property.images[currentImageIndex].imageUrl}`;
    }
    if (property?.primaryImageUrl) {
      if (property.primaryImageUrl.startsWith('http')) {
        return property.primaryImageUrl;
      }
      return `http://localhost:8080${property.primaryImageUrl}`;
    }
    return '/placeholder-property.jpg';
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <Loader2 className="w-8 h-8 animate-spin" />
        <span className="ml-2">Loading property details...</span>
      </div>
    );
  }

  if (error || !property) {
    return (
      <div className="min-h-screen bg-gray-50 flex flex-col items-center justify-center">
        <p className="text-red-600 mb-4">{error || 'Property not found'}</p>
        <Button onClick={() => navigate(-1)}>
          <ArrowLeft className="w-4 h-4 mr-2" />
          Go Back
        </Button>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-200 sticky top-0 z-10">
        <div className="max-w-6xl mx-auto px-4 py-4">
          <Button variant="ghost" onClick={() => navigate(-1)}>
            <ArrowLeft className="w-4 h-4 mr-2" />
            Back to Properties
          </Button>
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-6xl mx-auto px-4 py-8">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Left Column - Images and Details */}
          <div className="lg:col-span-2 space-y-6">
            {/* Image Gallery */}
            <Card className="overflow-hidden">
              <div className="relative aspect-video bg-gray-200">
                <img
                  src={getCurrentImageUrl()}
                  alt={property.propertyName}
                  className="w-full h-full object-cover"
                  onError={(e) => {
                    const target = e.target as HTMLImageElement;
                    target.src = '/placeholder-property.jpg';
                  }}
                />
                
                {/* Image Navigation */}
                {property.images && property.images.length > 1 && (
                  <>
                    <button
                      onClick={handlePrevImage}
                      className="absolute left-2 top-1/2 -translate-y-1/2 bg-black/50 hover:bg-black/70 text-white p-2 rounded-full"
                    >
                      <ChevronLeft className="w-6 h-6" />
                    </button>
                    <button
                      onClick={handleNextImage}
                      className="absolute right-2 top-1/2 -translate-y-1/2 bg-black/50 hover:bg-black/70 text-white p-2 rounded-full"
                    >
                      <ChevronRight className="w-6 h-6" />
                    </button>
                    <div className="absolute bottom-4 left-1/2 -translate-x-1/2 bg-black/50 text-white px-3 py-1 rounded-full text-sm">
                      {currentImageIndex + 1} / {property.images.length}
                    </div>
                  </>
                )}

                {/* Status Badge */}
                <Badge className={`absolute top-4 right-4 ${getStatusBadgeClass(property.availabilityStatus)}`}>
                  {property.availabilityStatus}
                </Badge>
              </div>

              {/* Image Thumbnails */}
              {property.images && property.images.length > 1 && (
                <div className="p-4 flex gap-2 overflow-x-auto">
                  {property.images.map((image, index) => (
                    <button
                      key={image.imageId}
                      onClick={() => setCurrentImageIndex(index)}
                      className={`flex-shrink-0 w-20 h-16 rounded overflow-hidden border-2 ${
                        index === currentImageIndex ? 'border-blue-600' : 'border-transparent'
                      }`}
                    >
                      <img
                        src={`http://localhost:8080${image.imageUrl}`}
                        alt={`${property.propertyName} ${index + 1}`}
                        className="w-full h-full object-cover"
                        onError={(e) => {
                          const target = e.target as HTMLImageElement;
                          target.src = '/placeholder-property.jpg';
                        }}
                      />
                    </button>
                  ))}
                </div>
              )}
            </Card>

            {/* Property Info */}
            <Card>
              <CardHeader>
                <div className="flex items-start justify-between">
                  <div>
                    <CardTitle className="text-2xl">{property.propertyName}</CardTitle>
                    <div className="flex items-center text-gray-600 mt-2">
                      <MapPin className="w-4 h-4 mr-1" />
                      <span>{property.fullAddress}</span>
                    </div>
                  </div>
                  <Badge variant="outline" className="text-lg">
                    {property.propertyType}
                  </Badge>
                </div>
              </CardHeader>
              <CardContent className="space-y-6">
                {/* Key Features */}
                <div className="grid grid-cols-3 gap-4">
                  <div className="flex items-center gap-2 p-4 bg-gray-50 rounded-lg">
                    <Bed className="w-5 h-5 text-gray-600" />
                    <div>
                      <div className="text-xl">{property.numberOfBedrooms}</div>
                      <div className="text-sm text-gray-600">Bedrooms</div>
                    </div>
                  </div>
                  <div className="flex items-center gap-2 p-4 bg-gray-50 rounded-lg">
                    <Bath className="w-5 h-5 text-gray-600" />
                    <div>
                      <div className="text-xl">{property.numberOfBathrooms}</div>
                      <div className="text-sm text-gray-600">Bathrooms</div>
                    </div>
                  </div>
                  <div className="flex items-center gap-2 p-4 bg-gray-50 rounded-lg">
                    <Square className="w-5 h-5 text-gray-600" />
                    <div>
                      <div className="text-xl">{property.squareFootage?.toLocaleString() || 'N/A'}</div>
                      <div className="text-sm text-gray-600">Sq Ft</div>
                    </div>
                  </div>
                </div>

                {/* Description */}
                {property.description && (
                  <div>
                    <h3 className="text-lg mb-2">Description</h3>
                    <p className="text-gray-600 whitespace-pre-wrap">{property.description}</p>
                  </div>
                )}
              </CardContent>
            </Card>
          </div>

          {/* Right Column - Pricing and Contact */}
          <div className="space-y-6">
            {/* Pricing Card */}
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <DollarSign className="w-5 h-5" />
                  Pricing
                </CardTitle>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="flex justify-between items-center">
                  <span className="text-gray-600">Monthly Rent</span>
                  <span className="text-2xl text-green-600">
                    ${property.monthlyRent.toLocaleString()}
                  </span>
                </div>
                {property.securityDeposit && (
                  <div className="flex justify-between items-center">
                    <span className="text-gray-600">Security Deposit</span>
                    <span className="text-lg">${property.securityDeposit.toLocaleString()}</span>
                  </div>
                )}
                {property.availableFrom && (
                  <div className="flex items-center gap-2 text-gray-600">
                    <Calendar className="w-4 h-4" />
                    <span>Available from: {new Date(property.availableFrom).toLocaleDateString()}</span>
                  </div>
                )}
              </CardContent>
            </Card>

            {/* Property Details Card */}
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Home className="w-5 h-5" />
                  Property Details
                </CardTitle>
              </CardHeader>
              <CardContent>
                <dl className="space-y-3">
                  <div className="flex justify-between">
                    <dt className="text-gray-600">Type</dt>
                    <dd>{property.propertyType}</dd>
                  </div>
                  <div className="flex justify-between">
                    <dt className="text-gray-600">City</dt>
                    <dd>{property.city}</dd>
                  </div>
                  <div className="flex justify-between">
                    <dt className="text-gray-600">State</dt>
                    <dd>{property.stateProvince}</dd>
                  </div>
                  <div className="flex justify-between">
                    <dt className="text-gray-600">Postal Code</dt>
                    <dd>{property.postalCode}</dd>
                  </div>
                  <div className="flex justify-between">
                    <dt className="text-gray-600">Country</dt>
                    <dd>{property.country}</dd>
                  </div>
                </dl>
              </CardContent>
            </Card>

            {/* Contact Button */}
            {property.availabilityStatus === 'AVAILABLE' && (
              <Button className="w-full" size="lg">
                Contact Landlord
              </Button>
            )}
          </div>
        </div>
      </main>
    </div>
  );
}
