import { useEffect, useRef } from 'react';
import L from 'leaflet';

export function TestMap() {
  const mapRef = useRef<HTMLDivElement>(null);
  const mapInstanceRef = useRef<L.Map | null>(null);

  useEffect(() => {
    if (!mapRef.current || mapInstanceRef.current) return;

    // Create map
    const map = L.map(mapRef.current).setView([-37.8136, 144.9631], 12);

    // Add tile layer
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '© OpenStreetMap'
    }).addTo(map);

    mapInstanceRef.current = map;

    // Force resize
    setTimeout(() => map.invalidateSize(), 100);

    return () => {
      map.remove();
      mapInstanceRef.current = null;
    };
  }, []);

  return (
    <div style={{ width: '100%', height: '500px', border: '3px solid red', background: 'lightblue' }}>
      <div 
        ref={mapRef} 
        style={{ width: '100%', height: '100%' }}
      />
    </div>
  );
}
