import { API_BASE_URL } from '../../lib/api';

export type DocumentType = 'LEASE_AGREEMENT' | 'INVOICE' | 'RECEIPT' | 'OTHER';

export interface DocumentDTO {
  id: number;
  name: string;
  type: DocumentType;
  originalFilename: string;
  contentType?: string | null;
  sizeBytes: number;
  uploadedAt: string;
  uploadedByEmail?: string | null;
  downloadUrl: string;
  previewUrl: string;
  propertyId?: number | null;
  propertyName?: string | null;
}

function buildHeaders(email?: string): HeadersInit {
  const headers: Record<string, string> = {
    Accept: 'application/json',
  };
  if (email) {
    headers['X-User-Email'] = email;
  }
  return headers;
}

export async function listDocuments(email?: string, propertyIds?: number[]): Promise<DocumentDTO[]> {
  let url = `${API_BASE_URL}/api/documents`;
  if (propertyIds && propertyIds.length > 0) {
    const params = new URLSearchParams();
    propertyIds.forEach(id => params.append('propertyIds', id.toString()));
    url += `?${params.toString()}`;
  }
  
  const response = await fetch(url, {
    method: 'GET',
    headers: buildHeaders(email),
    credentials: 'include',
  });

  if (!response.ok) {
    throw new Error('Failed to load documents');
  }

  return response.json();
}

export async function uploadDocument(params: {
  file: File;
  name: string;
  type: DocumentType;
  email?: string;
  propertyId?: number | null;
}): Promise<DocumentDTO> {
  const formData = new FormData();
  formData.append('file', params.file);
  formData.append('name', params.name);
  formData.append('type', params.type);
  if (params.propertyId) {
    formData.append('propertyId', params.propertyId.toString());
  }

  const response = await fetch(`${API_BASE_URL}/api/documents`, {
    method: 'POST',
    headers: params.email ? { 'X-User-Email': params.email } : undefined,
    body: formData,
    credentials: 'include',
  });

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    const message = data?.error || 'Failed to upload document';
    throw new Error(message);
  }

  return data.document as DocumentDTO;
}
