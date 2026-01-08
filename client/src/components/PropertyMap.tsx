import { MapContainer, TileLayer, Marker, Popup, Circle, useMap } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { PropertyDTO } from '../lib/api';
import { useEffect } from 'react';

// Fix for default marker icons
delete (L.Icon.Default.prototype as any)._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon-2x.png',
  iconUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon.png',
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png',
});

export interface PropertyMapProps {
  properties: PropertyDTO[];
  selectedPropertyId?: number | null;
  onPropertySelect?: (property: PropertyDTO) => void;
  centerLocation?: { lat: number; lng: number } | null;
  radiusKm?: number;
  className?: string;
}

export function calculateDistance(lat1: number, lng1: number, lat2: number, lng2: number): number {
  const R = 6371;
  const dLat = ((lat2 - lat1) * Math.PI) / 180;
  const dLng = ((lng2 - lng1) * Math.PI) / 180;
  const a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos((lat1 * Math.PI) / 180) * Math.cos((lat2 * Math.PI) / 180) * Math.sin(dLng / 2) * Math.sin(dLng / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return R * c;
}

// Component to handle map resize when container becomes visible
function MapResizer() {
  const map = useMap();
  useEffect(() => {
    const timers = [100, 300, 500, 1000, 2000].map(delay =>
      setTimeout(() => {
        map.invalidateSize();
      }, delay)
    );
    return () => timers.forEach(clearTimeout);
  }, [map]);
  return null;
}

// Component to fit bounds
function FitBounds({ properties, centerLocation }: { properties: PropertyDTO[]; centerLocation?: { lat: number; lng: number } | null }) {
  const map = useMap();
  
  useEffect(() => {
    if (centerLocation) {
      map.setView([centerLocation.lat, centerLocation.lng], 12);
    } else if (properties.length > 0) {
      const validProps = properties.filter(p => p.latitude && p.longitude);
      if (validProps.length > 0) {
        const bounds = L.latLngBounds(validProps.map(p => [p.latitude!, p.longitude!] as [number, number]));
        map.fitBounds(bounds, { padding: [50, 50], maxZoom: 14 });
      }
    }
  }, [map, properties, centerLocation]);
  
  return null;
}

export function PropertyMap({ properties, selectedPropertyId, onPropertySelect, centerLocation, radiusKm }: PropertyMapProps) {
  const validProperties = properties.filter(p => p.latitude && p.longitude && !isNaN(p.latitude) && !isNaN(p.longitude));

  const getCenter = (): [number, number] => {
    if (centerLocation) return [centerLocation.lat, centerLocation.lng];
    if (validProperties.length > 0) {
      const avgLat = validProperties.reduce((sum, p) => sum + p.latitude!, 0) / validProperties.length;
      const avgLng = validProperties.reduce((sum, p) => sum + p.longitude!, 0) / validProperties.length;
      return [avgLat, avgLng];
    }
    return [-37.8136, 144.9631]; // Melbourne default
  };

  const createPropertyIcon = (isSelected: boolean) => {
    const bgColor = isSelected ? '#2563eb' : '#1e40af';
    return L.divIcon({
      className: 'custom-property-marker',
      html: `<div style="width: 32px; height: 32px; background: ${bgColor}; border: 2px solid white; border-radius: 50% 50% 50% 0; transform: rotate(-45deg); display: flex; align-items: center; justify-content: center; box-shadow: 0 2px 4px rgba(0,0,0,0.3);"><span style="transform: rotate(45deg); font-size: 12px;">🏠</span></div>`,
      iconSize: [32, 32],
      iconAnchor: [16, 32],
    });
  };

  const centerIcon = L.divIcon({
    className: 'custom-center-marker',
    html: '<div style="width: 16px; height: 16px; background: #dc2626; border: 2px solid white; border-radius: 50%; box-shadow: 0 2px 4px rgba(0,0,0,0.3);"></div>',
    iconSize: [16, 16],
    iconAnchor: [8, 8],
  });

  return (
    <div style={{ position: 'absolute', top: 0, left: 0, right: 0, bottom: 0, borderRadius: '0.5rem', overflow: 'hidden' }}>
      <MapContainer
        center={getCenter()}
        zoom={12}
        scrollWheelZoom={true}
        style={{ width: '100%', height: '100%' }}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        <MapResizer />
        <FitBounds properties={validProperties} centerLocation={centerLocation} />
        
        {/* Search location marker and radius */}
        {centerLocation && radiusKm && (
          <>
            <Circle
              center={[centerLocation.lat, centerLocation.lng]}
              radius={radiusKm * 1000}
              pathOptions={{ color: '#2563eb', fillColor: '#3b82f6', fillOpacity: 0.1, weight: 2 }}
            />
            <Marker position={[centerLocation.lat, centerLocation.lng]} icon={centerIcon}>
              <Popup>Search Location</Popup>
            </Marker>
          </>
        )}

        {/* Property markers */}
        {validProperties.map((property) => (
          <Marker
            key={property.propertyId}
            position={[property.latitude!, property.longitude!]}
            icon={createPropertyIcon(property.propertyId === selectedPropertyId)}
            eventHandlers={{
              click: () => onPropertySelect?.(property),
            }}
          >
            <Popup>
              <div style={{ minWidth: '180px' }}>
                <h3 style={{ fontWeight: 600, marginBottom: '4px' }}>{property.propertyName}</h3>
                <p style={{ fontSize: '12px', color: '#666', marginBottom: '4px' }}>{property.city}, {property.stateProvince}</p>
                <p style={{ fontWeight: 600, color: '#1e40af' }}>${property.monthlyRent}/mo</p>
              </div>
            </Popup>
          </Marker>
        ))}
      </MapContainer>
      
      {/* Legend */}
      <div style={{ 
        position: 'absolute', 
        bottom: 16, 
        left: 16, 
        background: 'white', 
        borderRadius: 8, 
        padding: 12, 
        fontSize: 12, 
        boxShadow: '0 2px 8px rgba(0,0,0,0.15)', 
        zIndex: 1000 
      }}>
        <div style={{ fontWeight: 600, marginBottom: 8 }}>Legend</div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 4 }}>
          <div style={{ width: 12, height: 12, background: '#1e40af', borderRadius: '50%' }}></div>
          <span>Property</span>
        </div>
        {centerLocation && (
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <div style={{ width: 12, height: 12, background: '#dc2626', borderRadius: '50%' }}></div>
            <span>Search Location</span>
          </div>
        )}
      </div>
    </div>
  );
}
