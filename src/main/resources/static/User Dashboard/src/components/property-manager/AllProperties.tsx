import { MapPin, Bed, Bath, Square } from 'lucide-react';
import { Card } from '../ui/card';
import { Badge } from '../ui/badge';
import { Button } from '../ui/button';
import { Input } from '../ui/input';
import { properties } from '../../lib/mockData';
import { useState } from 'react';

export function AllProperties() {
  const [searchTerm, setSearchTerm] = useState('');

  const filteredProperties = properties.filter(property =>
    property.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
    property.city.toLowerCase().includes(searchTerm.toLowerCase()) ||
    property.address.toLowerCase().includes(searchTerm.toLowerCase())
  );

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
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {filteredProperties.map(property => (
          <Card key={property.id} className="overflow-hidden">
            <div className="relative">
              <img
                src={property.imageUrl}
                alt={property.title}
                className="w-full h-48 object-cover"
              />
              <Badge className={`absolute top-2 right-2 ${property.available ? 'bg-green-600' : 'bg-gray-600'}`}>
                {property.available ? 'Available' : 'Occupied'}
              </Badge>
            </div>

            <div className="p-4">
              <div className="flex items-start justify-between mb-2">
                <h3 className="text-lg">{property.title}</h3>
                <p className="text-purple-600">${property.price.toLocaleString()}/mo</p>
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

              <Button variant="outline" className="w-full" size="sm">
                View Details
              </Button>
            </div>
          </Card>
        ))}
      </div>
    </div>
  );
}
