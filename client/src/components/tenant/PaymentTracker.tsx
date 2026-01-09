import { useState, useEffect, useRef } from 'react';
import { DollarSign, Calendar, CheckCircle, Clock, AlertCircle, Download, Upload, Loader2, X, Image } from 'lucide-react';
import { Card } from '../ui/card';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogDescription } from '../ui/dialog';
import { api, PaymentDTO, PaymentSummaryDTO } from '../../lib/api';

interface PaymentTrackerProps {
  userEmail: string;
}

/**
 * Payment Tracker component for tenants.
 * 
 * Implements:
 * - PBI AB1: Tenant view Rent payment (total due, due date, payment history)
 * - PBI AB3: Tenant confirms rent payment
 */
export function PaymentTracker({ userEmail }: PaymentTrackerProps) {
  const [payments, setPayments] = useState<PaymentDTO[]>([]);
  const [summary, setSummary] = useState<PaymentSummaryDTO | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [confirmingPaymentId, setConfirmingPaymentId] = useState<number | null>(null);
  const [showPaymentModal, setShowPaymentModal] = useState(false);
  const [selectedPayment, setSelectedPayment] = useState<PaymentDTO | null>(null);
  const [paymentMethod, setPaymentMethod] = useState('BANK_TRANSFER');
  const [paymentNotes, setPaymentNotes] = useState('');
  const [proofImages, setProofImages] = useState<File[]>([]);
  const [proofPreviews, setProofPreviews] = useState<string[]>([]);
  const proofInputRef = useRef<HTMLInputElement>(null);

  // Fetch payments on mount
  useEffect(() => {
    fetchPayments();
  }, [userEmail]);

  const fetchPayments = async () => {
    try {
      setLoading(true);
      setError(null);
      const [paymentsData, summaryData] = await Promise.all([
        api.payments.getTenantPayments(userEmail),
        api.payments.getTenantSummary(userEmail),
      ]);
      setPayments(paymentsData);
      setSummary(summaryData);
    } catch (err) {
      console.error('Failed to fetch payments:', err);
      setError('Failed to load payment data. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  // Filter payments by status
  const paidPayments = payments.filter(p => p.paymentStatus === 'PAID');
  const pendingPayments = payments.filter(p => p.paymentStatus === 'PENDING');
  const latePayments = payments.filter(p => p.paymentStatus === 'LATE' || p.isOverdue);

  // Handle payment confirmation
  const handlePayNow = (payment: PaymentDTO) => {
    setSelectedPayment(payment);
    setPaymentMethod('BANK_TRANSFER');
    setPaymentNotes('');
    setProofImages([]);
    setProofPreviews([]);
    setShowPaymentModal(true);
  };

  // Handle proof image selection
  const handleProofImageChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files || []);
    const maxImages = 5;
    const remainingSlots = maxImages - proofImages.length;
    const newFiles = files.slice(0, remainingSlots);
    
    if (newFiles.length > 0) {
      const newPreviews = newFiles.map(file => URL.createObjectURL(file));
      setProofImages(prev => [...prev, ...newFiles]);
      setProofPreviews(prev => [...prev, ...newPreviews]);
    }
    
    if (e.target) e.target.value = '';
  };

  // Remove a proof image
  const removeProofImage = (index: number) => {
    URL.revokeObjectURL(proofPreviews[index]);
    setProofImages(prev => prev.filter((_, i) => i !== index));
    setProofPreviews(prev => prev.filter((_, i) => i !== index));
  };

  const confirmPayment = async () => {
    if (!selectedPayment) return;

    // Validate that at least one proof image is uploaded
    if (proofImages.length === 0) {
      alert('Please upload at least one proof of payment image before confirming.');
      return;
    }

    try {
      setConfirmingPaymentId(selectedPayment.paymentId);
      
      // First confirm the payment
      await api.payments.confirmPayment(selectedPayment.paymentId, userEmail, {
        paymentMethod,
        notes: paymentNotes,
      });
      
      // Upload proof of payment image (upload first image as proof)
      if (proofImages.length > 0) {
        try {
          await api.payments.uploadProofOfPayment(selectedPayment.paymentId, userEmail, proofImages[0]);
        } catch (uploadErr) {
          console.error('Failed to upload proof of payment:', uploadErr);
          // Don't fail the whole operation if upload fails
        }
      }
      
      setShowPaymentModal(false);
      setSelectedPayment(null);
      setProofImages([]);
      setProofPreviews([]);
      // Refresh payments
      await fetchPayments();
    } catch (err) {
      console.error('Failed to confirm payment:', err);
      alert('Failed to confirm payment. Please try again.');
    } finally {
      setConfirmingPaymentId(null);
    }
  };

  const getStatusBadge = (payment: PaymentDTO) => {
    if (payment.paymentStatus === 'PAID') {
      return <Badge className="bg-green-100 text-green-700">Paid</Badge>;
    }
    if (payment.paymentStatus === 'LATE' || payment.isOverdue) {
      return <Badge variant="destructive">Overdue ({payment.daysOverdue} days)</Badge>;
    }
    if (payment.paymentStatus === 'PENDING') {
      return <Badge className="bg-orange-100 text-orange-700">Pending</Badge>;
    }
    return <Badge variant="secondary">{payment.paymentStatus}</Badge>;
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <Loader2 className="w-8 h-8 animate-spin text-blue-600" />
        <span className="ml-2 text-gray-600">Loading payments...</span>
      </div>
    );
  }

  if (error) {
    return (
      <div className="text-center py-12">
        <AlertCircle className="w-12 h-12 text-red-500 mx-auto mb-4" />
        <p className="text-red-600">{error}</p>
        <Button onClick={fetchPayments} className="mt-4">Try Again</Button>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-3xl mb-2">Payment Tracker</h2>
        <p className="text-gray-600">Manage your rent payments and transaction history</p>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-green-100 rounded-lg">
              <CheckCircle className="w-6 h-6 text-green-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Total Paid</p>
              <p className="text-2xl">${summary?.totalPaid?.toLocaleString() || 0}</p>
            </div>
          </div>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-orange-100 rounded-lg">
              <Clock className="w-6 h-6 text-orange-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Pending</p>
              <p className="text-2xl">${summary?.totalPending?.toLocaleString() || 0}</p>
            </div>
          </div>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-blue-100 rounded-lg">
              <DollarSign className="w-6 h-6 text-blue-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Payments Made</p>
              <p className="text-2xl">{summary?.paidCount || 0}</p>
            </div>
          </div>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-red-100 rounded-lg">
              <AlertCircle className="w-6 h-6 text-red-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Overdue</p>
              <p className="text-2xl text-red-600">{summary?.overdueCount || 0}</p>
            </div>
          </div>
        </Card>
      </div>

      {/* Upcoming/Pending Payments */}
      {pendingPayments.length > 0 && (
        <Card className="p-6">
          <h3 className="text-xl mb-4 flex items-center gap-2">
            <Clock className="w-5 h-5 text-orange-600" />
            Upcoming Payments
          </h3>
          <div className="space-y-3">
            {pendingPayments.map(payment => (
              <div 
                key={payment.paymentId} 
                className={`flex items-center justify-between p-4 rounded-lg border ${
                  payment.isOverdue 
                    ? 'bg-red-50 border-red-200' 
                    : 'bg-orange-50 border-orange-200'
                }`}
              >
                <div className="flex items-center gap-4">
                  <div className={`p-2 rounded-lg ${payment.isOverdue ? 'bg-red-100' : 'bg-orange-100'}`}>
                    <Calendar className={`w-5 h-5 ${payment.isOverdue ? 'text-red-600' : 'text-orange-600'}`} />
                  </div>
                  <div>
                    <p className="font-medium mb-1">
                      {payment.propertyName || 'Rent Payment'}
                    </p>
                    <p className="text-sm text-gray-600">
                      Due: {new Date(payment.paymentDueDate).toLocaleDateString('en-US', { 
                        month: 'long', 
                        day: 'numeric', 
                        year: 'numeric' 
                      })}
                    </p>
                    {payment.isOverdue && (
                      <p className="text-sm text-red-600 font-medium">
                        {payment.daysOverdue} days overdue
                      </p>
                    )}
                  </div>
                </div>
                <div className="flex items-center gap-4">
                  <p className="text-xl font-semibold">${payment.paymentAmount.toLocaleString()}</p>
                  <Button 
                    onClick={() => handlePayNow(payment)}
                    disabled={confirmingPaymentId === payment.paymentId}
                  >
                    {confirmingPaymentId === payment.paymentId ? (
                      <Loader2 className="w-4 h-4 animate-spin mr-2" />
                    ) : null}
                    Pay Now
                  </Button>
                </div>
              </div>
            ))}
          </div>
        </Card>
      )}

      {/* Late/Overdue Payments Alert */}
      {latePayments.length > 0 && (
        <Card className="p-6 bg-red-50 border-red-200">
          <h3 className="text-xl mb-4 flex items-center gap-2 text-red-700">
            <AlertCircle className="w-5 h-5" />
            Overdue Payments
          </h3>
          <p className="text-red-600 mb-4">
            You have {latePayments.length} overdue payment(s). Please pay as soon as possible to avoid late fees.
          </p>
        </Card>
      )}

      {/* Payment History */}
      <Card className="p-6">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-xl">Payment History</h3>
          <Button variant="outline" size="sm" disabled>
            <Download className="w-4 h-4 mr-2" />
            Export
          </Button>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b">
                <th className="text-left py-3 px-4">Property</th>
                <th className="text-left py-3 px-4">Amount</th>
                <th className="text-left py-3 px-4">Due Date</th>
                <th className="text-left py-3 px-4">Paid Date</th>
                <th className="text-left py-3 px-4">Method</th>
                <th className="text-left py-3 px-4">Status</th>
                <th className="text-left py-3 px-4">Actions</th>
              </tr>
            </thead>
            <tbody>
              {payments.length === 0 ? (
                <tr>
                  <td colSpan={7} className="text-center py-8 text-gray-500">
                    No payment history available
                  </td>
                </tr>
              ) : (
                payments
                  .sort((a, b) => new Date(b.paymentDueDate).getTime() - new Date(a.paymentDueDate).getTime())
                  .map(payment => (
                    <tr key={payment.paymentId} className="border-b hover:bg-gray-50">
                      <td className="py-4 px-4">
                        <div>
                          <p className="font-medium">{payment.propertyName || 'N/A'}</p>
                          <p className="text-sm text-gray-500">{payment.propertyAddress}</p>
                        </div>
                      </td>
                      <td className="py-4 px-4 font-medium">${payment.paymentAmount.toLocaleString()}</td>
                      <td className="py-4 px-4">
                        {new Date(payment.paymentDueDate).toLocaleDateString()}
                      </td>
                      <td className="py-4 px-4">
                        {payment.paymentDate 
                          ? new Date(payment.paymentDate).toLocaleDateString()
                          : '-'
                        }
                      </td>
                      <td className="py-4 px-4">
                        {payment.paymentMethod?.replace('_', ' ') || '-'}
                      </td>
                      <td className="py-4 px-4">
                        {getStatusBadge(payment)}
                      </td>
                      <td className="py-4 px-4">
                        {payment.paymentStatus === 'PAID' && (
                          <Button variant="ghost" size="sm" disabled>
                            View Receipt
                          </Button>
                        )}
                        {payment.paymentStatus === 'PENDING' && (
                          <Button 
                            size="sm"
                            onClick={() => handlePayNow(payment)}
                            disabled={confirmingPaymentId === payment.paymentId}
                          >
                            Pay Now
                          </Button>
                        )}
                      </td>
                    </tr>
                  ))
              )}
            </tbody>
          </table>
        </div>
      </Card>

      {/* Payment Confirmation Modal */}
      <Dialog open={showPaymentModal && !!selectedPayment} onOpenChange={(open) => {
        if (!open) {
          setShowPaymentModal(false);
          setSelectedPayment(null);
          setProofImages([]);
          setProofPreviews([]);
        }
      }}>
        <DialogContent className="max-w-md max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <div className="w-10 h-10 bg-blue-100 rounded-full flex items-center justify-center">
                <DollarSign className="w-5 h-5 text-blue-600" />
              </div>
              <div>
                <span className="block">Confirm Payment</span>
                <DialogDescription className="text-sm font-normal">Submit your payment details</DialogDescription>
              </div>
            </DialogTitle>
          </DialogHeader>
          
          {selectedPayment && (
            <div className="space-y-4 mt-2">
              {/* Amount Due Card */}
              <div className="bg-gradient-to-br from-green-50 to-green-100 border border-green-200 rounded-xl p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm font-medium text-green-700">Amount Due</p>
                    <p className="text-2xl font-bold text-green-800">${selectedPayment.paymentAmount.toLocaleString()}</p>
                  </div>
                  <div className="text-right">
                    <p className="text-sm text-green-600">Due Date</p>
                    <p className="font-medium text-green-800">
                      {new Date(selectedPayment.paymentDueDate).toLocaleDateString('en-US', {
                        month: 'short',
                        day: 'numeric',
                        year: 'numeric'
                      })}
                    </p>
                  </div>
                </div>
                {selectedPayment.propertyName && (
                  <p className="text-sm text-green-600 mt-2 pt-2 border-t border-green-200">
                    Property: {selectedPayment.propertyName}
                  </p>
                )}
              </div>

              {/* Payment Method */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Payment Method *
                </label>
                <select
                  value={paymentMethod}
                  onChange={(e) => setPaymentMethod(e.target.value)}
                  className="w-full p-2.5 border border-gray-300 rounded-lg bg-white text-gray-800 focus:border-blue-500 focus:ring-1 focus:ring-blue-200"
                >
                  <option value="BANK_TRANSFER">🏦 Bank Transfer</option>
                  <option value="CREDIT_CARD">💳 Credit Card</option>
                  <option value="CASH">💵 Cash</option>
                  <option value="CHECK">📝 Check</option>
                  <option value="OTHER">📋 Other</option>
                </select>
              </div>

              {/* Proof of Payment Upload */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2 flex items-center gap-2">
                  <Image className="w-4 h-4" />
                  Proof of Payment * <span className="text-red-500 text-xs">(Required)</span>
                </label>
                <div className="border-2 border-dashed border-gray-300 rounded-lg p-3 bg-gray-50">
                  <input
                    ref={proofInputRef}
                    type="file"
                    accept="image/jpeg,image/png,image/gif,image/webp"
                    multiple
                    onChange={handleProofImageChange}
                    className="hidden"
                  />
                  
                  {proofPreviews.length > 0 ? (
                    <div className="space-y-2">
                      <div className="grid grid-cols-3 gap-2">
                        {proofPreviews.map((preview, index) => (
                          <div key={index} className="relative group">
                            <img 
                              src={preview} 
                              alt={`Proof ${index + 1}`}
                              className="w-full h-16 object-cover rounded-lg border border-gray-200"
                            />
                            <button
                              type="button"
                              onClick={() => removeProofImage(index)}
                              className="absolute -top-1 -right-1 bg-red-500 text-white rounded-full p-0.5 opacity-0 group-hover:opacity-100 transition-opacity shadow"
                            >
                              <X className="w-3 h-3" />
                            </button>
                          </div>
                        ))}
                      </div>
                      <p className="text-xs text-gray-500 text-center">{proofImages.length}/5 images</p>
                      {proofImages.length < 5 && (
                        <Button 
                          type="button"
                          variant="outline"
                          size="sm"
                          onClick={() => proofInputRef.current?.click()}
                          className="w-full"
                        >
                          <Upload className="w-4 h-4 mr-2" />
                          Add More
                        </Button>
                      )}
                    </div>
                  ) : (
                    <div 
                      className="flex flex-col items-center justify-center py-4 cursor-pointer hover:bg-gray-100 rounded-lg transition-colors"
                      onClick={() => proofInputRef.current?.click()}
                    >
                      <div className="w-10 h-10 bg-blue-100 rounded-full flex items-center justify-center mb-2">
                        <Upload className="w-5 h-5 text-blue-600" />
                      </div>
                      <p className="text-sm text-gray-600">Click to upload proof</p>
                      <p className="text-xs text-gray-400">Screenshots, receipts (max 5)</p>
                    </div>
                  )}
                </div>
                {proofImages.length === 0 && (
                  <p className="text-xs text-red-500 mt-1 flex items-center gap-1">
                    <AlertCircle className="w-3 h-3" />
                    Upload at least one proof of payment
                  </p>
                )}
              </div>

              {/* Notes */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Notes (Optional)
                </label>
                <textarea
                  value={paymentNotes}
                  onChange={(e) => setPaymentNotes(e.target.value)}
                  className="w-full p-2.5 border border-gray-300 rounded-lg bg-white text-gray-800 focus:border-blue-500 focus:ring-1 focus:ring-blue-200 resize-none"
                  rows={2}
                  placeholder="Additional notes..."
                />
              </div>

              {/* Action Buttons */}
              <div className="flex gap-3 pt-2">
                <Button
                  type="button"
                  variant="outline"
                  className="flex-1"
                  onClick={() => {
                    setShowPaymentModal(false);
                    setSelectedPayment(null);
                    setProofImages([]);
                    setProofPreviews([]);
                  }}
                >
                  Cancel
                </Button>
                <button
                  type="button"
                  style={{
                    flex: 1,
                    padding: '8px 16px',
                    borderRadius: '6px',
                    fontWeight: 500,
                    color: '#ffffff',
                    backgroundColor: proofImages.length === 0 || confirmingPaymentId === selectedPayment.paymentId ? '#9ca3af' : '#16a34a',
                    cursor: proofImages.length === 0 || confirmingPaymentId === selectedPayment.paymentId ? 'not-allowed' : 'pointer',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    gap: '8px',
                    border: 'none',
                  }}
                  onClick={confirmPayment}
                  disabled={proofImages.length === 0 || confirmingPaymentId === selectedPayment.paymentId}
                >
                  {confirmingPaymentId === selectedPayment.paymentId ? (
                    <>
                      <Loader2 className="w-4 h-4 animate-spin" style={{ color: '#ffffff' }} />
                      <span style={{ color: '#ffffff' }}>Processing...</span>
                    </>
                  ) : (
                    <>
                      <CheckCircle className="w-4 h-4" style={{ color: '#ffffff' }} />
                      <span style={{ color: '#ffffff' }}>Confirm Payment</span>
                    </>
                  )}
                </button>
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>
    </div>
  );
}
