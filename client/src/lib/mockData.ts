export interface Property {
  id: string;
  title: string;
  address: string;
  city: string;
  type: 'apartment' | 'house' | 'condo' | 'studio';
  price: number;
  bedrooms: number;
  bathrooms: number;
  area: number;
  available: boolean;
  landlordId: string;
  landlordName: string;
  image: string;
  description: string;
}

export interface Payment {
  id: string;
  tenantId: string;
  propertyId: string;
  amount: number;
  dueDate: string;
  paidDate?: string;
  status: 'paid' | 'pending' | 'overdue';
  method?: string;
}

export interface MaintenanceRequest {
  id: string;
  tenantId: string;
  tenantName: string;
  propertyId: string;
  propertyAddress: string;
  title: string;
  description: string;
  status: 'pending' | 'in-progress' | 'completed';
  priority: 'low' | 'medium' | 'high';
  createdAt: string;
  updatedAt: string;
  assignedTo?: string;
}

export interface Message {
  id: string;
  senderId: string;
  senderName: string;
  receiverId: string;
  receiverName: string;
  subject: string;
  content: string;
  timestamp: string;
  read: boolean;
}

export interface Document {
  id: string;
  name: string;
  type: 'lease' | 'inspection' | 'insurance' | 'other';
  uploadedBy: string;
  uploadedAt: string;
  size: string;
  propertyId?: string;
}

export interface Lease {
  id: string;
  tenantId: string;
  propertyId: string;
  startDate: string;
  endDate: string;
  monthlyRent: number;
  deposit: number;
  status: 'active' | 'pending' | 'terminated' | 'expired';
}

export interface Lease {
  id: string;
  tenantId: string;
  propertyId: string;
  startDate: string;
  endDate: string;
  monthlyRent: number;
  status: 'active' | 'pending' | 'terminated' | 'expired';
}

export const mockLeases: Lease[] = [
  {
    id: 'lease1',
    tenantId: 't1',
    propertyId: '1',
    startDate: '2025-01-01',
    endDate: '2025-12-31',
    monthlyRent: 2500,
    deposit: 2500,
    status: 'active',
  },
  {
    id: 'lease2',
    tenantId: 't2',
    propertyId: '3',
    startDate: '2024-06-01',
    endDate: '2025-05-31',
    monthlyRent: 3800,
    deposit: 3800,
    status: 'active',
  },
];


export const mockProperties: Property[] = [
  {
    id: '1',
    title: 'Modern Downtown Apartment',
    address: '123 Main Street, Unit 4B',
    city: 'New York',
    type: 'apartment',
    price: 2500,
    bedrooms: 2,
    bathrooms: 2,
    area: 950,
    available: true,
    landlordId: 'l1',
    landlordName: 'John Smith',
    image: 'https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=800',
    description: 'Beautiful modern apartment in the heart of downtown with stunning city views.'
  },
  {
    id: '2',
    title: 'Cozy Studio Near University',
    address: '456 College Ave',
    city: 'Boston',
    type: 'studio',
    price: 1200,
    bedrooms: 0,
    bathrooms: 1,
    area: 450,
    available: true,
    landlordId: 'l1',
    landlordName: 'John Smith',
    image: 'https://images.unsplash.com/photo-1502672260066-6bc35f0a1e1e?w=800',
    description: 'Perfect for students, walking distance to campus.'
  },
  {
    id: '3',
    title: 'Spacious Family House',
    address: '789 Oak Street',
    city: 'Los Angeles',
    type: 'house',
    price: 3800,
    bedrooms: 4,
    bathrooms: 3,
    area: 2200,
    available: false,
    landlordId: 'l2',
    landlordName: 'Sarah Johnson',
    image: 'https://images.unsplash.com/photo-1568605114967-8130f3a36994?w=800',
    description: 'Large family home with backyard and garage.'
  },
  {
    id: '4',
    title: 'Luxury Condo with Amenities',
    address: '321 Harbor View',
    city: 'Miami',
    type: 'condo',
    price: 3200,
    bedrooms: 3,
    bathrooms: 2,
    area: 1500,
    available: true,
    landlordId: 'l2',
    landlordName: 'Sarah Johnson',
    image: 'https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?w=800',
    description: 'High-rise condo with pool, gym, and concierge service.'
  }
];

export const mockPayments: Payment[] = [
  {
    id: 'p1',
    tenantId: 't1',
    propertyId: '1',
    amount: 2500,
    dueDate: '2025-12-01',
    paidDate: '2025-11-28',
    status: 'paid',
    method: 'Bank Transfer'
  },
  {
    id: 'p2',
    tenantId: 't1',
    propertyId: '1',
    amount: 2500,
    dueDate: '2026-01-01',
    status: 'pending'
  },
  {
    id: 'p3',
    tenantId: 't1',
    propertyId: '1',
    amount: 2500,
    dueDate: '2025-11-01',
    paidDate: '2025-11-01',
    status: 'paid',
    method: 'Credit Card'
  }
];

export const mockMaintenanceRequests: MaintenanceRequest[] = [
  {
    id: 'm1',
    tenantId: 't1',
    tenantName: 'Mike Wilson',
    propertyId: '1',
    propertyAddress: '123 Main Street, Unit 4B',
    title: 'Leaking Kitchen Faucet',
    description: 'The kitchen faucet has been leaking for the past few days. Water drips constantly even when turned off completely.',
    status: 'in-progress',
    priority: 'high',
    createdAt: '2025-11-18',
    updatedAt: '2025-11-19',
    assignedTo: 'pm1'
  },
  {
    id: 'm2',
    tenantId: 't1',
    tenantName: 'Mike Wilson',
    propertyId: '1',
    propertyAddress: '123 Main Street, Unit 4B',
    title: 'AC Not Cooling Properly',
    description: 'The air conditioning unit is running but not cooling the apartment effectively.',
    status: 'pending',
    priority: 'medium',
    createdAt: '2025-11-20',
    updatedAt: '2025-11-20'
  },
  {
    id: 'm3',
    tenantId: 't2',
    tenantName: 'Emma Davis',
    propertyId: '3',
    propertyAddress: '789 Oak Street',
    title: 'Broken Window Lock',
    description: 'Master bedroom window lock is broken and needs replacement.',
    status: 'completed',
    priority: 'low',
    createdAt: '2025-11-10',
    updatedAt: '2025-11-15',
    assignedTo: 'pm1'
  }
];

export const mockMessages: Message[] = [
  {
    id: 'msg1',
    senderId: 't1',
    senderName: 'Mike Wilson',
    receiverId: 'l1',
    receiverName: 'John Smith',
    subject: 'Question about lease renewal',
    content: 'Hi, I wanted to discuss the possibility of renewing my lease for another year.',
    timestamp: '2025-11-20T10:30:00',
    read: true
  },
  {
    id: 'msg2',
    senderId: 'l1',
    senderName: 'John Smith',
    receiverId: 't1',
    receiverName: 'Mike Wilson',
    subject: 'Re: Question about lease renewal',
    content: 'Hello Mike, I\'d be happy to discuss the renewal. Let\'s schedule a call this week.',
    timestamp: '2025-11-20T14:15:00',
    read: false
  }
];

export const mockDocuments: Document[] = [
  {
    id: 'd1',
    name: 'Lease Agreement 2025.pdf',
    type: 'lease',
    uploadedBy: 'John Smith',
    uploadedAt: '2025-01-15',
    size: '245 KB',
    propertyId: '1',
  },
  {
    id: 'd2',
    name: 'Move In Inspection.pdf',
    type: 'inspection',
    uploadedBy: 'System',
    uploadedAt: '2025-11-01',
    size: '89 KB',
    propertyId: '1',
  },
  {
    id: 'd3',
    name: 'Property Insurance.pdf',
    type: 'insurance',
    uploadedBy: 'Sarah Johnson',
    uploadedAt: '2025-03-10',
    size: '512 KB',
    propertyId: '3',
  },
];
