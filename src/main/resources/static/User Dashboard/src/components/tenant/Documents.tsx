// src/components/tenant/Documents.tsx
import { FileText, Download, Upload, File } from 'lucide-react';
import { Card } from '../ui/card';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';
import { mockDocuments, mockLeases } from '../../lib/mockData';

interface DocumentsProps {
  tenantId: string;
}

export function Documents({ tenantId }: DocumentsProps) {
  // Find the active lease for this tenant
  const activeLease = mockLeases.find(
    lease => lease.tenantId === tenantId && lease.status === 'active'
  );

  // Filter documents by the property in the active lease
  const tenantDocuments = activeLease
    ? mockDocuments.filter(doc => doc.propertyId === activeLease.propertyId)
    : [];

  const leaseDocs = tenantDocuments.filter(d => d.type === 'lease');
  const inspectionDocs = tenantDocuments.filter(d => d.type === 'inspection');
  const insuranceDocs = tenantDocuments.filter(d => d.type === 'insurance');
  const otherDocs = tenantDocuments.filter(
    d => !['lease', 'inspection', 'insurance'].includes(d.type)
  );

  const getDocumentIcon = (type: string) => {
    switch (type) {
      case 'lease':
        return <FileText className="w-5 h-5 text-blue-600" />;
      case 'inspection':
        return <FileText className="w-5 h-5 text-orange-600" />;
      case 'insurance':
        return <FileText className="w-5 h-5 text-green-600" />;
      default:
        return <File className="w-5 h-5 text-gray-600" />;
    }
  };

  const getDocumentTypeLabel = (type: string) => {
    switch (type) {
      case 'lease':
        return 'Lease Agreement';
      case 'inspection':
        return 'Inspection Report';
      case 'insurance':
        return 'Insurance';
      default:
        return 'Other';
    }
  };

  const renderSection = (title: string, docs: typeof tenantDocuments) => {
    if (docs.length === 0) return null;

    return (
      <div className="mb-6">
        <h3 className="text-lg font-semibold mb-3">{title}</h3>
        <div className="border rounded-lg overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-gray-50">
              <tr>
                <th className="text-left py-3 px-4">Document Name</th>
                <th className="text-left py-3 px-4">Type</th>
                <th className="text-left py-3 px-4">Uploaded Date</th>
                <th className="text-left py-3 px-4">Actions</th>
              </tr>
            </thead>
            <tbody>
              {docs
                .sort(
                  (a, b) =>
                    new Date(b.uploadedAt).getTime() -
                    new Date(a.uploadedAt).getTime()
                )
                .map(doc => (
                  <tr key={doc.id} className="border-t hover:bg-gray-50">
                    <td className="py-3 px-4">
                      <div className="flex items-center gap-3">
                        {getDocumentIcon(doc.type)}
                        <span>{doc.name}</span>
                      </div>
                    </td>
                    <td className="py-3 px-4">
                      <Badge variant="outline">
                        {getDocumentTypeLabel(doc.type)}
                      </Badge>
                    </td>
                    <td className="py-3 px-4">
                      {new Date(doc.uploadedAt).toLocaleDateString()}
                    </td>
                    <td className="py-3 px-4">
                      <Button
                        variant="outline"
                        size="sm"
                        className="flex items-center gap-2"
                      >
                        <Download className="w-4 h-4" />
                        Download
                      </Button>
                    </td>
                  </tr>
                ))}
            </tbody>
          </table>
        </div>
      </div>
    );
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-3xl mb-2">Documents</h2>
          <p className="text-gray-600">
            Access your lease agreements and other important documents
          </p>
        </div>
        <Button className="flex items-center gap-2">
          <Upload className="w-4 h-4" />
          Upload Document
        </Button>
      </div>

      <Card className="p-6">
        {tenantDocuments.length === 0 ? (
          <div className="text-center py-8 text-gray-500">
            <FileText className="w-10 h-10 mx-auto mb-3" />
            <p>No documents found for your current property.</p>
            <p className="text-sm mt-1">
              Your lease and inspection reports will appear here once uploaded.
            </p>
          </div>
        ) : (
          <div>
            {renderSection('Lease Documents', leaseDocs)}
            {renderSection('Inspection Reports', inspectionDocs)}
            {renderSection('Insurance Documents', insuranceDocs)}
            {renderSection('Other Documents', otherDocs)}
          </div>
        )}
      </Card>

      {activeLease && (
        <Card className="p-6">
          <h3 className="text-lg mb-4">Lease Summary</h3>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4 text-sm">
            <div>
              <p className="text-gray-500 mb-1">Lease Period</p>
              <p>
                {new Date(activeLease.startDate).toLocaleDateString()} to{' '}
                {new Date(activeLease.endDate).toLocaleDateString()}
              </p>
            </div>
            <div>
              <p className="text-gray-500 mb-1">Monthly Rent</p>
              <p>${activeLease.monthlyRent.toLocaleString()}</p>
            </div>
            <div>
              <p className="text-gray-500 mb-1">Security Deposit</p>
              <p>${activeLease.deposit.toLocaleString()}</p>
            </div>
          </div>
        </Card>
      )}
    </div>
  );
}
