import { useState } from 'react';
import { Search, Filter, MapPin, Bed, Bath, Square } from 'lucide-react';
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
import { mockProperties } from '../../lib/mockData';

export function PropertySearch() {
  const [searchTerm, setSearchTerm] = useState('');
  const [typeFilter, setTypeFilter] = useState<string>('all');
  const [priceRange, setPriceRange] = useState<string>('all');
  const [showAvailableOnly, setShowAvailableOnly] = useState(true);

  const filteredProperties = mockProperties.filter(property => {
    const matchesSearch =
      property.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
      property.city.toLowerCase().includes(searchTerm.toLowerCase()) ||
      property.address.toLowerCase().includes(searchTerm.toLowerCase());

    const matchesType = typeFilter === 'all' || property.type === typeFilter;

    const matchesPrice =
      priceRange === 'all' ||
      (priceRange === 'low' && property.price < 2000) ||
      (priceRange === 'medium' &&
        property.price >= 2000 &&
        property.price < 3500) ||
      (priceRange === 'high' && property.price >= 3500);

    const matchesAvailability = !showAvailableOnly || property.available;

    return matchesSearch && matchesType && matchesPrice && matchesAvailability;
  });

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
                  <SelectItem value="apartment">Apartment</SelectItem>
                  <SelectItem value="house">House</SelectItem>
                  <SelectItem value="condo">Condo</SelectItem>
                  <SelectItem value="studio">Studio</SelectItem>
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

            <div className="flex items-end">
              <label className="flex items-center gap-2 cursor-pointer">
                <input
                  type="checkbox"
                  checked={showAvailableOnly}
                  onChange={e => setShowAvailableOnly(e.target.checked)}
                  className="w-4 h-4"
                />
                <span className="text-sm">Available only</span>
              </label>
            </div>

            <div className="flex items-end">
              <Button
                variant="outline"
                onClick={() => {
                  setSearchTerm('');
                  setTypeFilter('all');
                  setPriceRange('all');
                }}
                className="w-full"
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

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {filteredProperties.map(property => (
            <Card
              key={property.id}
              className="overflow-hidden hover:shadow-lg transition-shadow"
            >
              <div className="relative">
                <img
                  src={property.image}
                  alt={property.title}
                  className="w-full h-48 object-cover"
                />
                {property.available ? (
                  <Badge className="absolute top-2 right-2 bg-green-600">
                    Available
                  </Badge>
                ) : (
                  <Badge className="absolute top-2 right-2 bg-gray-600">
                    Rented
                  </Badge>
                )}
              </div>

              <div className="p-4">
                <div className="flex items-start justify-between mb-2">
                  <h3 className="text-lg">{property.title}</h3>
                  <p className="text-blue-600">
                    ${property.price.toLocaleString()}/mo
                  </p>
                </div>

                <div className="flex items-center gap-1 text-gray-600 text-sm mb-3">
                  <MapPin className="w-4 h-4" />
                  <span>{property.city}</span>
                </div>

                <div className="flex items-center gap-4 text-sm text-gray-600 mb-3">
                  {property.bedrooms > 0 && (
                    <div className="flex items-center gap-1">
                      <Bed className="w-4 h-4" />
                      <span>{property.bedrooms} bed</span>
                    </div>
                  )}
                  <div className="flex items-center gap-1">
                    <Bath className="w-4 h-4" />
                    <span>{property.bathrooms} bath</span>
                  </div>
                  <div className="flex items-center gap-1">
                    <Square className="w-4 h-4" />
                    <span>{property.area} sqft</span>
                  </div>
                </div>

                <p className="text-sm text-gray-600 mb-4 line-clamp-2">
                  {property.description}
                </p>

                <Button className="w-full" disabled={!property.available}>
                  {property.available ? 'View Details' : 'Not Available'}
                </Button>
              </div>
            </Card>
          ))}
        </div>

        {filteredProperties.length === 0 && (
          <Card className="p-12 text-center">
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
        )}
      </div>
    </div>
  );
}
