import { useEffect, useMemo, useRef, useState } from 'react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Button } from './ui/button';
import { Input } from './ui/input';
import { Label } from './ui/label';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from './ui/select';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from './ui/dialog';
import { Badge } from './ui/badge';
import { Plus, FileText, Download, Eye, Upload, Building } from 'lucide-react';
import { API_BASE_URL, api } from '../lib/api';
import { loadSession } from '../lib/session';
import { listDocuments, uploadDocument, type DocumentDTO, type DocumentType } from '../api/documents/documentApi';

interface Property {
  propertyId: number;
  propertyName: string;
}

interface DocumentViewerProps {
  userRole: 'tenant' | 'landlord' | 'property-manager' | 'admin';
}

export function DocumentViewer({ userRole }: DocumentViewerProps) {
  const [showUploadDialog, setShowUploadDialog] = useState(false);
  const [filter, setFilter] = useState<string>('all');
  const [newDocument, setNewDocument] = useState({
    name: '',
    type: 'OTHER' as DocumentType,
    propertyId: null as number | null,
  });
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [documents, setDocuments] = useState<DocumentDTO[]>([]);
  const [loadingDocuments, setLoadingDocuments] = useState<boolean>(true);
  const [uploading, setUploading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);
  
  // Properties for dropdown
  const [properties, setProperties] = useState<Property[]>([]);
  const [loadingProperties, setLoadingProperties] = useState<boolean>(true);

  const [previewOpen, setPreviewOpen] = useState<boolean>(false);
  const [previewDoc, setPreviewDoc] = useState<DocumentDTO | null>(null);

  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const sessionUser = useMemo(() => loadSession(), []);
  const email = sessionUser?.email;

  const refreshDocuments = async (propertyList?: Property[]) => {
    setLoadingDocuments(true);
    setError(null);
    try {
      // Use passed properties or current state
      const propsToUse = propertyList ?? properties;
      const propertyIds = propsToUse.map(p => p.propertyId);
      const docs = await listDocuments(email, propertyIds);
      setDocuments(docs);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed to load documents');
    } finally {
      setLoadingDocuments(false);
    }
  };

  // Fetch properties based on user role
  const fetchProperties = async () => {
    setLoadingProperties(true);
    try {
      let props: Property[] = [];
      
      if (userRole === 'landlord') {
        // Landlord: get all their properties
        const response = await api.properties.getMyProperties(email || '');
        props = response.map((p: any) => ({ propertyId: p.propertyId, propertyName: p.propertyName }));
      } else if (userRole === 'property-manager') {
        // Property Manager: get assigned properties
        const response = await api.properties.getManagedProperties(email || '');
        props = response.map((p: any) => ({ propertyId: p.propertyId, propertyName: p.propertyName }));
      } else if (userRole === 'tenant') {
        // Tenant: get properties from rented properties
        const response = await api.properties.getRentedProperties(email || '');
        props = response.map((p: any) => ({ propertyId: p.propertyId, propertyName: p.propertyName }));
      }
      
      setProperties(props);
      // Immediately refresh documents with the new properties
      await refreshDocuments(props);
    } catch (e) {
      console.error('Failed to load properties:', e);
    } finally {
      setLoadingProperties(false);
    }
  };

  useEffect(() => {
    fetchProperties();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const isAllowedFile = (file: File) => {
    const ext = file.name.split('.').pop()?.toLowerCase();
    return ext === 'pdf' || ext === 'doc' || ext === 'docx';
  };

  const setFileFromPickerOrDrop = (file: File | null) => {
    if (!file) {
      setSelectedFile(null);
      return;
    }
    if (!isAllowedFile(file)) {
      setError('Only PDF, DOC, or DOCX files are allowed');
      setSelectedFile(null);
      return;
    }
    setError(null);
    setSelectedFile(file);
  };

  const handleUpload = async () => {
    if (!newDocument.name.trim()) {
      setError('Document name is required');
      return;
    }
    if (!selectedFile) {
      setError('Please choose a file');
      return;
    }

    setUploading(true);
    setError(null);
    try {
      await uploadDocument({
        file: selectedFile,
        name: newDocument.name.trim(),
        type: newDocument.type,
        email,
        propertyId: newDocument.propertyId,
      });
      setShowUploadDialog(false);
      setNewDocument({ name: '', type: 'OTHER', propertyId: null });
      setSelectedFile(null);
      await refreshDocuments(properties);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Upload failed');
    } finally {
      setUploading(false);
    }
  };

  const filteredDocuments = filter === 'all'
    ? documents
    : documents.filter(doc => doc.type === filter);

  const getDocumentIcon = (_type: string) => {
    return <FileText className="w-5 h-5" />;
  };

  const getTypeColor = (type: string) => {
    switch (type) {
      case 'LEASE_AGREEMENT':
        return 'bg-blue-100 text-blue-700';
      case 'INVOICE':
        return 'bg-purple-100 text-purple-700';
      case 'RECEIPT':
        return 'bg-green-100 text-green-700';
      default:
        return 'bg-gray-100 text-gray-700';
    }
  };

  const getTypeLabel = (type: string) => {
    switch (type) {
      case 'LEASE_AGREEMENT':
        return 'Lease Agreement';
      case 'INVOICE':
        return 'Invoice';
      case 'RECEIPT':
        return 'Receipt';
      default:
        return 'Other';
    }
  };

  const formatBytes = (bytes: number) => {
    if (!Number.isFinite(bytes) || bytes < 0) return '-';
    if (bytes < 1024) return `${bytes} B`;
    const kb = bytes / 1024;
    if (kb < 1024) return `${kb.toFixed(0)} KB`;
    const mb = kb / 1024;
    return `${mb.toFixed(1)} MB`;
  };

  const handleDownload = (doc: DocumentDTO) => {
    window.open(`${API_BASE_URL}${doc.downloadUrl}`, '_blank', 'noopener,noreferrer');
  };

  const handlePreview = (doc: DocumentDTO) => {
    if (canInlinePreview(doc)) {
      window.open(`${API_BASE_URL}${doc.previewUrl}`, '_blank', 'noopener,noreferrer');
      return;
    }

    setPreviewDoc(doc);
    setPreviewOpen(true);
  };

  const canInlinePreview = (doc: DocumentDTO) => {
    const ct = (doc.contentType || '').toLowerCase();
    return ct.includes('pdf') || doc.originalFilename.toLowerCase().endsWith('.pdf');
  };

  const handleDialogOpenChange = (open: boolean) => {
    setShowUploadDialog(open);
    if (!open) {
      setError(null);
      setSelectedFile(null);
      setNewDocument({ name: '', type: 'OTHER', propertyId: null });
    }
  };

  return (
    <div className="space-y-6">
      {/* Summary */}
      <div className="grid gap-6 md:grid-cols-4">
        <Card>
          <CardHeader>
            <CardTitle>Total Documents</CardTitle>
            <CardDescription>All files</CardDescription>
          </CardHeader>
          <CardContent>
            <p className="text-3xl">{documents.length}</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Leases</CardTitle>
            <CardDescription>Active agreements</CardDescription>
          </CardHeader>
          <CardContent>
            <p className="text-3xl">{documents.filter(d => d.type === 'LEASE_AGREEMENT').length}</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Receipts</CardTitle>
            <CardDescription>Payment records</CardDescription>
          </CardHeader>
          <CardContent>
            <p className="text-3xl">{documents.filter(d => d.type === 'RECEIPT').length}</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Storage Used</CardTitle>
            <CardDescription>Total size</CardDescription>
          </CardHeader>
          <CardContent>
            <p className="text-3xl">{formatBytes(documents.reduce((sum, d) => sum + (d.sizeBytes || 0), 0))}</p>
          </CardContent>
        </Card>
      </div>

      {/* Documents List */}
      <Card>
        <CardHeader className="flex flex-row items-center justify-between">
          <div>
            <CardTitle>Documents</CardTitle>
            <CardDescription>Manage your rental documents</CardDescription>
          </div>
          <div className="flex gap-2">
            <Select value={filter} onValueChange={setFilter}>
              <SelectTrigger className="w-40">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Documents</SelectItem>
                <SelectItem value="LEASE_AGREEMENT">Leases</SelectItem>
                <SelectItem value="INVOICE">Invoices</SelectItem>
                <SelectItem value="RECEIPT">Receipts</SelectItem>
                <SelectItem value="OTHER">Other</SelectItem>
              </SelectContent>
            </Select>
            <Dialog open={showUploadDialog} onOpenChange={handleDialogOpenChange}>
              <DialogTrigger asChild>
                <Button>
                  <Plus className="w-4 h-4 mr-2" />
                  Upload
                </Button>
              </DialogTrigger>
              <DialogContent>
                <DialogHeader>
                  <DialogTitle>Upload Document</DialogTitle>
                  <DialogDescription>Add a new document to your files</DialogDescription>
                </DialogHeader>
                <div className="grid gap-4 py-4">
                  {error && (
                    <div className="text-sm text-red-600">{error}</div>
                  )}
                  <div className="grid gap-2">
                    <Label htmlFor="docName">Document Name</Label>
                    <Input
                      id="docName"
                      value={newDocument.name}
                      onChange={(e) => setNewDocument({ ...newDocument, name: e.target.value })}
                      placeholder="e.g., Lease Agreement 2026"
                    />
                  </div>
                  <div className="grid gap-2">
                    <Label htmlFor="docType">Document Type</Label>
                    <Select value={newDocument.type} onValueChange={(value) => setNewDocument({ ...newDocument, type: value as DocumentType })}>
                      <SelectTrigger id="docType">
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="LEASE_AGREEMENT">Lease Agreement</SelectItem>
                        <SelectItem value="INVOICE">Invoice</SelectItem>
                        <SelectItem value="RECEIPT">Receipt</SelectItem>
                        <SelectItem value="OTHER">Other</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  {/* Property Dropdown */}
                  <div className="grid gap-2">
                    <Label htmlFor="propertySelect">Share with Property (Optional)</Label>
                    <Select 
                      value={newDocument.propertyId?.toString() || 'none'} 
                      onValueChange={(value) => setNewDocument({ ...newDocument, propertyId: value === 'none' ? null : parseInt(value) })}
                    >
                      <SelectTrigger id="propertySelect">
                        <SelectValue placeholder="Select a property..." />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="none">
                          <div className="flex items-center gap-2">
                            <Building className="w-4 h-4 text-gray-400" />
                            <span>No property (private)</span>
                          </div>
                        </SelectItem>
                        {properties.map((property) => (
                          <SelectItem key={property.propertyId} value={property.propertyId.toString()}>
                            <div className="flex items-center gap-2">
                              <Building className="w-4 h-4 text-blue-500" />
                              <span>{property.propertyName}</span>
                            </div>
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    <p className="text-xs text-gray-500">
                      {userRole === 'landlord' && 'Documents shared with a property can be viewed by tenants and managers assigned to that property.'}
                      {userRole === 'tenant' && 'Documents shared with a property can be viewed by the landlord and property manager.'}
                      {userRole === 'property-manager' && 'Documents shared with a property can be viewed by the landlord and tenants of that property.'}
                    </p>
                  </div>
                  <div className="grid gap-2">
                    <Label htmlFor="file">File</Label>
                    <input
                      ref={fileInputRef}
                      type="file"
                      accept=".pdf,.doc,.docx,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                      className="hidden"
                      onChange={(e) => setFileFromPickerOrDrop(e.target.files?.[0] || null)}
                    />
                    <div
                      className="border-2 border-dashed rounded-lg p-8 text-center hover:bg-gray-50 cursor-pointer"
                      onClick={() => fileInputRef.current?.click()}
                      onDragOver={(e) => {
                        e.preventDefault();
                        e.stopPropagation();
                      }}
                      onDrop={(e) => {
                        e.preventDefault();
                        e.stopPropagation();
                        const file = e.dataTransfer.files?.[0] || null;
                        setFileFromPickerOrDrop(file);
                      }}
                      role="button"
                      tabIndex={0}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter' || e.key === ' ') {
                          e.preventDefault();
                          fileInputRef.current?.click();
                        }
                      }}
                    >
                      <Upload className="w-8 h-8 text-gray-400 mx-auto mb-2" />
                      <p className="text-sm text-gray-600">Click to upload or drag and drop</p>
                      <p className="text-xs text-gray-500 mt-1">PDF, DOC, or DOCX (max. 10MB)</p>
                      {selectedFile && (
                        <p className="text-xs text-gray-700 mt-3">
                          Selected: {selectedFile.name} ({formatBytes(selectedFile.size)})
                        </p>
                      )}
                    </div>
                  </div>
                </div>
                <div className="flex justify-end gap-3">
                  <Button variant="outline" onClick={() => setShowUploadDialog(false)}>Cancel</Button>
                  <Button onClick={handleUpload} disabled={uploading}>
                    {uploading ? 'Uploading...' : 'Upload'}
                  </Button>
                </div>
              </DialogContent>
            </Dialog>
          </div>
        </CardHeader>
        <CardContent>
          <div className="space-y-2">
            {loadingDocuments ? (
              <div className="text-sm text-gray-600">Loading...</div>
            ) : filteredDocuments.length === 0 ? (
              <div className="text-sm text-gray-600">No documents found.</div>
            ) : filteredDocuments.map((document) => (
              <div key={document.id} className="flex items-center justify-between p-4 border rounded-lg hover:bg-gray-50">
                <div className="flex items-center gap-4 flex-1">
                  <div className="w-10 h-10 bg-blue-100 rounded-lg flex items-center justify-center">
                    {getDocumentIcon(document.type)}
                  </div>
                  <div className="flex-1">
                    <div className="flex items-center gap-2 mb-1">
                      <p className="text-sm font-medium">{document.name}</p>
                      <Badge className={getTypeColor(document.type)}>
                        {getTypeLabel(document.type)}
                      </Badge>
                      {document.propertyName && (
                        <Badge variant="outline" className="flex items-center gap-1">
                          <Building className="w-3 h-3" />
                          {document.propertyName}
                        </Badge>
                      )}
                    </div>
                    <div className="flex items-center gap-4 text-xs text-gray-600">
                      <span>Uploaded by: {document.uploadedByEmail || '—'}</span>
                      <span>Date: {new Date(document.uploadedAt).toLocaleDateString()}</span>
                      <span>Size: {formatBytes(document.sizeBytes)}</span>
                    </div>
                  </div>
                </div>
                <div className="flex gap-2">
                  <Button variant="outline" size="sm" onClick={() => handlePreview(document)}>
                    <Eye className="w-4 h-4" />
                  </Button>
                  <Button variant="outline" size="sm" onClick={() => handleDownload(document)}>
                    <Download className="w-4 h-4" />
                  </Button>
                </div>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>

      <Dialog open={previewOpen} onOpenChange={(open) => {
        setPreviewOpen(open);
        if (!open) setPreviewDoc(null);
      }}>
        <DialogContent className="max-w-4xl">
          <DialogHeader>
            <DialogTitle>Preview Document</DialogTitle>
            <DialogDescription>
              {previewDoc ? previewDoc.name : ''}
            </DialogDescription>
          </DialogHeader>

          {previewDoc ? (
            canInlinePreview(previewDoc) ? (
              <div className="w-full" style={{ height: '70vh' }}>
                <iframe
                  title="Document preview"
                  className="w-full h-full rounded-md border"
                  src={`${API_BASE_URL}${previewDoc.previewUrl}`}
                />
              </div>
            ) : (
              <div className="text-sm text-gray-700">
                <p className="mb-3">
                  Inline preview is only supported for PDF files in the browser.
                  For DOC/DOCX, please download to view.
                </p>
                <Button variant="outline" onClick={() => handleDownload(previewDoc)}>
                  <Download className="w-4 h-4 mr-2" />
                  Download
                </Button>
              </div>
            )
          ) : null}
        </DialogContent>
      </Dialog>
    </div>
  );
}
