import { useState } from 'react';
import { Plus, Edit, MapPin, Bed, Bath, Square } from 'lucide-react';
import { Card } from '../ui/card';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from '../ui/dialog';
import { Input } from '../ui/input';
import { Textarea } from '../ui/textarea';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '../ui/select';
import { properties } from '../../lib/mockData';

interface PropertyManagementProps {
  landlordId: string;
}

export function PropertyManagement({ landlordId }: PropertyManagementProps) {
  const [isDialogOpen, setIsDialogOpen] = useState(false);
  const landlordProperties = properties.filter(p => p.landlordId === landlordId);

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-3xl mb-2">Property Management</h2>
          <p className="text-gray-600">Manage your rental properties</p>
        </div>
        <Dialog open={isDialogOpen} onOpenChange={setIsDialogOpen}>
          <DialogTrigger asChild>
            <Button>
              <Plus className="w-4 h-4 mr-2" />
              Add Property
            </Button>
          </DialogTrigger>
          <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
            <DialogHeader>
              <DialogTitle>Add New Property</DialogTitle>
            </DialogHeader>
            <form className="space-y-4 mt-4">
              <div className="grid grid-cols-2 gap-4">
                <div className="col-span-2">
                  <label className="text-sm mb-2 block">Property Title</label>
                  <Input placeholder="e.g., Modern Downtown Apartment" />
                </div>
                <div className="col-span-2">
                  <label className="text-sm mb-2 block">Address</label>
                  <Input placeholder="Street address" />
                </div>
                <div>
                  <label className="text-sm mb-2 block">City</label>
                  <Input placeholder="City" />
                </div>
                <div>
                  <label className="text-sm mb-2 block">State</label>
                  <Input placeholder="State" />
                </div>
                <div>
                  <label className="text-sm mb-2 block">ZIP Code</label>
                  <Input placeholder="ZIP" />
                </div>
                <div>
                  <label className="text-sm mb-2 block">Monthly Rent ($)</label>
                  <Input type="number" placeholder="2500" />
                </div>
                <div>
                  <label className="text-sm mb-2 block">Property Type</label>
                  <Select>
                    <SelectTrigger>
                      <SelectValue placeholder="Select type" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="apartment">Apartment</SelectItem>
                      <SelectItem value="house">House</SelectItem>
                      <SelectItem value="condo">Condo</SelectItem>
                      <SelectItem value="studio">Studio</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <label className="text-sm mb-2 block">Bedrooms</label>
                  <Input type="number" placeholder="2" />
                </div>
                <div>
                  <label className="text-sm mb-2 block">Bathrooms</label>
                  <Input type="number" step="0.5" placeholder="2" />
                </div>
                <div>
                  <label className="text-sm mb-2 block">Square Feet</label>
                  <Input type="number" placeholder="1200" />
                </div>
                <div className="col-span-2">
                  <label className="text-sm mb-2 block">Description</label>
                  <Textarea placeholder="Describe the property..." rows={3} />
                </div>
                <div className="col-span-2">
                  <label className="text-sm mb-2 block">Amenities (comma separated)</label>
                  <Input placeholder="Parking, Gym, Pool, Pet Friendly" />
                </div>
              </div>
              <div className="flex gap-2 justify-end pt-4">
                <Button type="button" variant="outline" onClick={() => setIsDialogOpen(false)}>
                  Cancel
                </Button>
                <Button type="submit">Add Property</Button>
              </div>
            </form>
          </DialogContent>
        </Dialog>
      </div>

      {/* Property Stats */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Card className="p-6">
          <h4 className="text-sm text-gray-600 mb-2">Total Properties</h4>
          <p className="text-3xl">{landlordProperties.length}</p>
        </Card>
        <Card className="p-6">
          <h4 className="text-sm text-gray-600 mb-2">Available</h4>
          <p className="text-3xl text-green-600">
            {landlordProperties.filter(p => p.available).length}
          </p>
        </Card>
        <Card className="p-6">
          <h4 className="text-sm text-gray-600 mb-2">Rented</h4>
          <p className="text-3xl text-blue-600">
            {landlordProperties.filter(p => !p.available).length}
          </p>
        </Card>
      </div>

      {/* Properties Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {landlordProperties.map(property => (
          <Card key={property.id} className="overflow-hidden">
            <div className="relative">
              <img
                src={property.imageUrl}
                alt={property.title}
                className="w-full h-48 object-cover"
              />
              <Badge className={`absolute top-2 right-2 ${property.available ? 'bg-green-600' : 'bg-gray-600'}`}>
                {property.available ? 'Available' : 'Rented'}
              </Badge>
            </div>

            <div className="p-4">
              <div className="flex items-start justify-between mb-2">
                <h3 className="text-lg">{property.title}</h3>
                <p className="text-green-600">${property.price.toLocaleString()}/mo</p>
              </div>

              <div className="flex items-center gap-1 text-gray-600 text-sm mb-3">
                <MapPin className="w-4 h-4" />
                <span>{property.address}</span>
              </div>

              <div className="flex items-center gap-4 text-sm text-gray-600 mb-4">
                {property.bedrooms > 0 && (
                  <div className="flex items-center gap-1">
                    <Bed className="w-4 h-4" />
                    <span>{property.bedrooms}</span>
                  </div>
                )}
                <div className="flex items-center gap-1">
                  <Bath className="w-4 h-4" />
                  <span>{property.bathrooms}</span>
                </div>
                <div className="flex items-center gap-1">
                  <Square className="w-4 h-4" />
                  <span>{property.sqft} sqft</span>
                </div>
              </div>

              <div className="flex gap-2">
                <Button variant="outline" className="flex-1" size="sm">
                  <Edit className="w-4 h-4 mr-1" />
                  Edit
                </Button>
                <Button variant="outline" className="flex-1" size="sm">
                  View Details
                </Button>
              </div>
            </div>
          </Card>
        ))}
      </div>
    </div>
  );
}
