import { useState, useEffect } from 'react';
import { DollarSign, Calendar, CheckCircle, Clock, AlertCircle, Download, Upload, Loader2 } from 'lucide-react';
import { Card } from '../ui/card';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';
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
    setShowPaymentModal(true);
  };

  const confirmPayment = async () => {
    if (!selectedPayment) return;

    try {
      setConfirmingPaymentId(selectedPayment.paymentId);
      await api.payments.confirmPayment(selectedPayment.paymentId, userEmail, {
        paymentMethod,
        notes: paymentNotes,
      });
      setShowPaymentModal(false);
      setSelectedPayment(null);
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
      {showPaymentModal && selectedPayment && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-md mx-4">
            <h3 className="text-xl font-semibold mb-4">Confirm Payment</h3>
            
            <div className="mb-4 p-4 bg-gray-50 rounded-lg">
              <p className="text-sm text-gray-600">Amount Due</p>
              <p className="text-2xl font-bold">${selectedPayment.paymentAmount.toLocaleString()}</p>
              <p className="text-sm text-gray-500 mt-1">
                Due: {new Date(selectedPayment.paymentDueDate).toLocaleDateString()}
              </p>
            </div>

            <div className="mb-4">
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Payment Method
              </label>
              <select
                value={paymentMethod}
                onChange={(e) => setPaymentMethod(e.target.value)}
                className="w-full p-2 border rounded-lg"
              >
                <option value="BANK_TRANSFER">Bank Transfer</option>
                <option value="CREDIT_CARD">Credit Card</option>
                <option value="CASH">Cash</option>
                <option value="CHECK">Check</option>
                <option value="OTHER">Other</option>
              </select>
            </div>

            <div className="mb-4">
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Notes (Optional)
              </label>
              <textarea
                value={paymentNotes}
                onChange={(e) => setPaymentNotes(e.target.value)}
                className="w-full p-2 border rounded-lg"
                rows={3}
                placeholder="Add any notes about this payment..."
              />
            </div>

            <div className="flex gap-3">
              <Button
                variant="outline"
                className="flex-1"
                onClick={() => {
                  setShowPaymentModal(false);
                  setSelectedPayment(null);
                }}
              >
                Cancel
              </Button>
              <Button
                className="flex-1"
                onClick={confirmPayment}
                disabled={confirmingPaymentId === selectedPayment.paymentId}
              >
                {confirmingPaymentId === selectedPayment.paymentId ? (
                  <Loader2 className="w-4 h-4 animate-spin mr-2" />
                ) : null}
                Confirm Payment
              </Button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
