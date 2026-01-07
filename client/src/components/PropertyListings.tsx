import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Button } from './ui/button';
import { Badge } from './ui/badge';
import { Input } from './ui/input';
import { Label } from './ui/label';
import { Textarea } from './ui/textarea';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from './ui/select';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from './ui/dialog';
import { Plus, MapPin, Bed, Bath, Square, Edit, Trash2, ChevronDown, ChevronUp, Eye } from 'lucide-react';
import { ImageWithFallback } from './figma/ImageWithFallback';
import { PropertyDTO } from '../lib/api';

interface PropertyListingsProps {
  properties: PropertyDTO[];
  userRole: 'landlord' | 'property-manager' | 'admin';
  onPropertyCreated?: () => void;
  onPropertyDeleted?: () => void;
}

const PROPERTIES_PER_PAGE = 10;

export function PropertyListings({ properties, userRole, onPropertyCreated, onPropertyDeleted }: PropertyListingsProps) {
  const navigate = useNavigate();
  const [showAddDialog, setShowAddDialog] = useState(false);
  const [visibleCount, setVisibleCount] = useState(PROPERTIES_PER_PAGE);
  const [newProperty, setNewProperty] = useState({
    title: '',
    address: '',
    city: '',
    type: 'apartment',
    price: '',
    bedrooms: '',
    bathrooms: '',
    area: '',
    description: ''
  });

  const handleAddProperty = () => {
    // In real app, this would submit to backend
    console.log('Adding property:', newProperty);
    setShowAddDialog(false);
    // Reset form
    setNewProperty({
      title: '',
      address: '',
      city: '',
      type: 'apartment',
      price: '',
      bedrooms: '',
      bathrooms: '',
      area: '',
      description: ''
    });
  };

  return (
    <div className="space-y-6">
      <Card>
        <CardHeader className="flex flex-row items-center justify-between">
          <div>
            <CardTitle>Property Listings</CardTitle>
            <CardDescription>Manage your properties</CardDescription>
          </div>
          {userRole === 'landlord' && (
            <Dialog open={showAddDialog} onOpenChange={setShowAddDialog}>
              <DialogTrigger asChild>
                <Button>
                  <Plus className="w-4 h-4 mr-2" />
                  Add Property
                </Button>
              </DialogTrigger>
              <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
                <DialogHeader>
                  <DialogTitle>Add New Property</DialogTitle>
                  <DialogDescription>Fill in the details for your new property listing</DialogDescription>
                </DialogHeader>
                <div className="grid gap-4 py-4">
                  <div className="grid gap-2">
                    <Label htmlFor="title">Property Title</Label>
                    <Input
                      id="title"
                      value={newProperty.title}
                      onChange={(e) => setNewProperty({ ...newProperty, title: e.target.value })}
                      placeholder="e.g., Modern Downtown Apartment"
                    />
                  </div>
                  <div className="grid gap-2">
                    <Label htmlFor="address">Address</Label>
                    <Input
                      id="address"
                      value={newProperty.address}
                      onChange={(e) => setNewProperty({ ...newProperty, address: e.target.value })}
                      placeholder="e.g., 123 Main Street, Unit 4B"
                    />
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div className="grid gap-2">
                      <Label htmlFor="city">City</Label>
                      <Input
                        id="city"
                        value={newProperty.city}
                        onChange={(e) => setNewProperty({ ...newProperty, city: e.target.value })}
                        placeholder="e.g., New York"
                      />
                    </div>
                    <div className="grid gap-2">
                      <Label htmlFor="type">Property Type</Label>
                      <Select value={newProperty.type} onValueChange={(value: any) => setNewProperty({ ...newProperty, type: value })}>
                        <SelectTrigger id="type">
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="apartment">Apartment</SelectItem>
                          <SelectItem value="house">House</SelectItem>
                          <SelectItem value="condo">Condo</SelectItem>
                          <SelectItem value="studio">Studio</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div className="grid gap-2">
                      <Label htmlFor="price">Monthly Rent ($)</Label>
                      <Input
                        id="price"
                        type="number"
                        value={newProperty.price}
                        onChange={(e) => setNewProperty({ ...newProperty, price: e.target.value })}
                        placeholder="2500"
                      />
                    </div>
                    <div className="grid gap-2">
                      <Label htmlFor="area">Area (sq ft)</Label>
                      <Input
                        id="area"
                        type="number"
                        value={newProperty.area}
                        onChange={(e) => setNewProperty({ ...newProperty, area: e.target.value })}
                        placeholder="950"
                      />
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div className="grid gap-2">
                      <Label htmlFor="bedrooms">Bedrooms</Label>
                      <Input
                        id="bedrooms"
                        type="number"
                        value={newProperty.bedrooms}
                        onChange={(e) => setNewProperty({ ...newProperty, bedrooms: e.target.value })}
                        placeholder="2"
                      />
                    </div>
                    <div className="grid gap-2">
                      <Label htmlFor="bathrooms">Bathrooms</Label>
                      <Input
                        id="bathrooms"
                        type="number"
                        value={newProperty.bathrooms}
                        onChange={(e) => setNewProperty({ ...newProperty, bathrooms: e.target.value })}
                        placeholder="2"
                      />
                    </div>
                  </div>
                  <div className="grid gap-2">
                    <Label htmlFor="description">Description</Label>
                    <Textarea
                      id="description"
                      value={newProperty.description}
                      onChange={(e) => setNewProperty({ ...newProperty, description: e.target.value })}
                      placeholder="Describe the property features, amenities, etc."
                      rows={4}
                    />
                  </div>
                </div>
                <div className="flex justify-end gap-3">
                  <Button variant="outline" onClick={() => setShowAddDialog(false)}>Cancel</Button>
                  <Button onClick={handleAddProperty}>Add Property</Button>
                </div>
              </DialogContent>
            </Dialog>
          )}
        </CardHeader>
        <CardContent>
          <div className="grid gap-6 md:grid-cols-2">
            {properties.slice(0, visibleCount).map((property) => (
              <Card key={property.propertyId} className="overflow-hidden hover:shadow-lg transition-shadow">
                <div className="aspect-video relative">
                  <ImageWithFallback
                    src={property.primaryImageUrl || 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600'}
                    alt={property.propertyName}
                    className="w-full h-full object-cover"
                  />
                  <Badge className={`absolute top-3 right-3 ${
                    property.availabilityStatus === 'AVAILABLE' ? 'bg-green-500' : 
                    property.availabilityStatus === 'RENTED' ? 'bg-blue-500' : 
                    'bg-gray-500'
                  }`}>
                    {property.availabilityStatus}
                  </Badge>
                </div>
                <CardContent className="p-4">
                  <h3 className="text-lg font-semibold mb-2">{property.propertyName}</h3>
                  <div className="flex items-center gap-2 text-sm text-gray-600 mb-3">
                    <MapPin className="w-4 h-4" />
                    <span>{property.city}, {property.stateProvince}</span>
                  </div>
                  <div className="flex items-center gap-4 text-sm text-gray-600 mb-4">
                    <div className="flex items-center gap-1">
                      <Bed className="w-4 h-4" />
                      <span>{property.numberOfBedrooms || 'Studio'}</span>
                    </div>
                    <div className="flex items-center gap-1">
                      <Bath className="w-4 h-4" />
                      <span>{property.numberOfBathrooms || 1}</span>
                    </div>
                    {property.squareFootage && (
                      <div className="flex items-center gap-1">
                        <Square className="w-4 h-4" />
                        <span>{property.squareFootage} sq ft</span>
                      </div>
                    )}
                  </div>
                  <div className="flex items-center justify-between">
                    <span className="text-2xl font-bold">${property.monthlyRent}<span className="text-sm text-gray-600 font-normal">/mo</span></span>
                    <div className="flex gap-2">
                      {userRole === 'landlord' && (
                        <>
                          <Button 
                            variant="outline" 
                            size="sm"
                            onClick={() => navigate(`/property/${property.propertyId}/edit`)}
                          >
                            <Edit className="w-4 h-4" />
                          </Button>
                          <Button 
                            variant="outline" 
                            size="sm"
                            onClick={() => onPropertyDeleted && onPropertyDeleted()}
                          >
                            <Trash2 className="w-4 h-4 text-red-600" />
                          </Button>
                        </>
                      )}
                      <Button 
                        variant="outline" 
                        size="sm"
                        onClick={() => navigate(`/property/${property.propertyId}`)}
                      >
                        <Eye className="w-4 h-4 mr-1" />
                        View
                      </Button>
                    </div>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>

          {/* Lazy Loading Controls */}
          {properties.length > PROPERTIES_PER_PAGE && (
            <div className="flex justify-center gap-4 mt-8">
              {visibleCount < properties.length && (
                <Button 
                  variant="outline" 
                  onClick={() => setVisibleCount(prev => Math.min(prev + PROPERTIES_PER_PAGE, properties.length))}
                >
                  <ChevronDown className="w-4 h-4 mr-2" />
                  View More ({properties.length - visibleCount} remaining)
                </Button>
              )}
              {visibleCount > PROPERTIES_PER_PAGE && (
                <Button 
                  variant="outline" 
                  onClick={() => setVisibleCount(PROPERTIES_PER_PAGE)}
                >
                  <ChevronUp className="w-4 h-4 mr-2" />
                  Show Less
                </Button>
              )}
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
