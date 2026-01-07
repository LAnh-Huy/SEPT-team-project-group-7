import { useState, useEffect } from 'react';
import { DollarSign, TrendingUp, Calendar, CheckCircle, Clock, AlertCircle, Loader2, Eye, Check } from 'lucide-react';
import { Card } from '../ui/card';
import { Badge } from '../ui/badge';
import { Button } from '../ui/button';
import { api, PaymentDTO, PaymentSummaryDTO } from '../../lib/api';

interface PaymentOverviewProps {
  userEmail: string;
}

/**
 * Payment Overview component for landlords.
 * 
 * Implements:
 * - PBI AB5: Landlord marks rent as paid
 * - PBI AB9: Landlord get alerts for late payments
 * - PBI AB10: Landlord view Proof of Payment
 * - PBI AB11: Landlord view all payment
 */
export function PaymentOverview({ userEmail }: PaymentOverviewProps) {
  const [payments, setPayments] = useState<PaymentDTO[]>([]);
  const [summary, setSummary] = useState<PaymentSummaryDTO | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [actionLoading, setActionLoading] = useState<number | null>(null);
  const [selectedPayment, setSelectedPayment] = useState<PaymentDTO | null>(null);
  const [showMarkPaidModal, setShowMarkPaidModal] = useState(false);
  const [markPaidNotes, setMarkPaidNotes] = useState('');
  const [filterStatus, setFilterStatus] = useState<string>('all');

  // Fetch payments on mount
  useEffect(() => {
    fetchPayments();
  }, [userEmail]);

  const fetchPayments = async () => {
    try {
      setLoading(true);
      setError(null);
      const [paymentsData, summaryData] = await Promise.all([
        api.payments.getLandlordPayments(userEmail),
        api.payments.getLandlordSummary(userEmail),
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
  const filteredPayments = filterStatus === 'all' 
    ? payments 
    : payments.filter(p => {
        if (filterStatus === 'overdue') return p.isOverdue || p.paymentStatus === 'LATE';
        return p.paymentStatus === filterStatus;
      });

  const paidPayments = payments.filter(p => p.paymentStatus === 'PAID');
  const pendingPayments = payments.filter(p => p.paymentStatus === 'PENDING');
  const overduePayments = payments.filter(p => p.isOverdue || p.paymentStatus === 'LATE');

  // Handle mark as paid
  const handleMarkAsPaid = (payment: PaymentDTO) => {
    setSelectedPayment(payment);
    setMarkPaidNotes('');
    setShowMarkPaidModal(true);
  };

  const confirmMarkAsPaid = async () => {
    if (!selectedPayment) return;

    try {
      setActionLoading(selectedPayment.paymentId);
      await api.payments.markAsPaid(selectedPayment.paymentId, userEmail, markPaidNotes);
      setShowMarkPaidModal(false);
      setSelectedPayment(null);
      // Refresh payments
      await fetchPayments();
    } catch (err) {
      console.error('Failed to mark payment as paid:', err);
      alert('Failed to mark payment as paid. Please try again.');
    } finally {
      setActionLoading(null);
    }
  };

  const handleMarkAsLate = async (paymentId: number) => {
    try {
      setActionLoading(paymentId);
      await api.payments.markAsLate(paymentId, userEmail);
      await fetchPayments();
    } catch (err) {
      console.error('Failed to mark payment as late:', err);
      alert('Failed to mark payment as late. Please try again.');
    } finally {
      setActionLoading(null);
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
        <h2 className="text-3xl mb-2">Payment Overview</h2>
        <p className="text-gray-600">Track rental payments and income</p>
      </div>

      {/* Payment Stats */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-green-100 rounded-lg">
              <DollarSign className="w-6 h-6 text-green-600" />
            </div>
            <TrendingUp className="w-5 h-5 text-green-600" />
          </div>
          <p className="text-sm text-gray-600 mb-1">Total Collected</p>
          <p className="text-2xl">${summary?.totalPaid?.toLocaleString() || 0}</p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-blue-100 rounded-lg">
              <Calendar className="w-6 h-6 text-blue-600" />
            </div>
          </div>
          <p className="text-sm text-gray-600 mb-1">This Month</p>
          <p className="text-2xl">${summary?.thisMonthAmount?.toLocaleString() || 0}</p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-orange-100 rounded-lg">
              <Clock className="w-6 h-6 text-orange-600" />
            </div>
          </div>
          <p className="text-sm text-gray-600 mb-1">Pending</p>
          <p className="text-2xl">${summary?.totalPending?.toLocaleString() || 0}</p>
          <p className="text-xs text-gray-500 mt-1">{summary?.pendingCount || 0} payment(s)</p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-red-100 rounded-lg">
              <AlertCircle className="w-6 h-6 text-red-600" />
            </div>
          </div>
          <p className="text-sm text-gray-600 mb-1">Overdue</p>
          <p className="text-2xl text-red-600">{summary?.overdueCount || 0}</p>
          {(summary?.lateCount || 0) > 0 && (
            <p className="text-xs text-red-500 mt-1">{summary?.lateCount} late (3+ days)</p>
          )}
        </Card>
      </div>

      {/* Overdue Payments Alert */}
      {overduePayments.length > 0 && (
        <Card className="p-6 bg-red-50 border-red-200">
          <h3 className="text-xl mb-4 flex items-center gap-2 text-red-700">
            <AlertCircle className="w-5 h-5" />
            Overdue Payments - Action Required
          </h3>
          <div className="space-y-3">
            {overduePayments.slice(0, 3).map(payment => (
              <div key={payment.paymentId} className="flex items-center justify-between p-3 bg-white rounded-lg border border-red-200">
                <div>
                  <p className="font-medium">{payment.tenantName}</p>
                  <p className="text-sm text-gray-600">{payment.propertyName}</p>
                  <p className="text-sm text-red-600">{payment.daysOverdue} days overdue</p>
                </div>
                <div className="flex items-center gap-3">
                  <p className="text-lg font-semibold">${payment.paymentAmount.toLocaleString()}</p>
                  <Button 
                    size="sm" 
                    onClick={() => handleMarkAsPaid(payment)}
                    disabled={actionLoading === payment.paymentId}
                  >
                    {actionLoading === payment.paymentId ? (
                      <Loader2 className="w-4 h-4 animate-spin" />
                    ) : (
                      <Check className="w-4 h-4 mr-1" />
                    )}
                    Mark Paid
                  </Button>
                </div>
              </div>
            ))}
            {overduePayments.length > 3 && (
              <p className="text-sm text-red-600 text-center">
                +{overduePayments.length - 3} more overdue payments
              </p>
            )}
          </div>
        </Card>
      )}

      {/* Pending Payments */}
      {pendingPayments.length > 0 && (
        <Card className="p-6">
          <h3 className="text-xl mb-4 flex items-center gap-2">
            <Clock className="w-5 h-5 text-orange-600" />
            Pending Payments
          </h3>
          <div className="space-y-3">
            {pendingPayments.filter(p => !p.isOverdue).slice(0, 5).map(payment => (
              <div key={payment.paymentId} className="flex items-center justify-between p-4 bg-orange-50 border border-orange-200 rounded-lg">
                <div>
                  <p className="font-medium">{payment.tenantName}</p>
                  <p className="text-sm text-gray-600">{payment.propertyName}</p>
                  <p className="text-sm text-gray-600">
                    Due: {new Date(payment.paymentDueDate).toLocaleDateString()}
                  </p>
                </div>
                <div className="flex items-center gap-4">
                  <p className="text-lg font-semibold">${payment.paymentAmount.toLocaleString()}</p>
                  <Badge variant="secondary">Pending</Badge>
                  <Button 
                    size="sm" 
                    variant="outline"
                    onClick={() => handleMarkAsPaid(payment)}
                    disabled={actionLoading === payment.paymentId}
                  >
                    Mark Paid
                  </Button>
                </div>
              </div>
            ))}
          </div>
        </Card>
      )}

      {/* Payment History */}
      <Card className="p-6">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-xl">Payment History</h3>
          <div className="flex gap-2">
            <select
              value={filterStatus}
              onChange={(e) => setFilterStatus(e.target.value)}
              className="px-3 py-1 border rounded-lg text-sm"
            >
              <option value="all">All Payments</option>
              <option value="PAID">Paid</option>
              <option value="PENDING">Pending</option>
              <option value="overdue">Overdue</option>
              <option value="LATE">Late</option>
            </select>
          </div>
        </div>
        
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b">
                <th className="text-left py-3 px-4">Tenant</th>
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
              {filteredPayments.length === 0 ? (
                <tr>
                  <td colSpan={8} className="text-center py-8 text-gray-500">
                    No payments found
                  </td>
                </tr>
              ) : (
                filteredPayments
                  .sort((a, b) => new Date(b.paymentDueDate).getTime() - new Date(a.paymentDueDate).getTime())
                  .map(payment => (
                    <tr key={payment.paymentId} className="border-b hover:bg-gray-50">
                      <td className="py-4 px-4">
                        <div>
                          <p className="font-medium">{payment.tenantName}</p>
                          <p className="text-sm text-gray-500">{payment.tenantEmail}</p>
                        </div>
                      </td>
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
                        <div className="flex gap-2">
                          {payment.paymentStatus !== 'PAID' && (
                            <Button 
                              size="sm" 
                              onClick={() => handleMarkAsPaid(payment)}
                              disabled={actionLoading === payment.paymentId}
                            >
                              {actionLoading === payment.paymentId ? (
                                <Loader2 className="w-4 h-4 animate-spin" />
                              ) : (
                                'Mark Paid'
                              )}
                            </Button>
                          )}
                          {payment.proofOfPaymentUrl && (
                            <Button variant="outline" size="sm">
                              <Eye className="w-4 h-4 mr-1" />
                              Proof
                            </Button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))
              )}
            </tbody>
          </table>
        </div>
      </Card>

      {/* Mark as Paid Modal */}
      {showMarkPaidModal && selectedPayment && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-md mx-4">
            <h3 className="text-xl font-semibold mb-4">Mark Payment as Paid</h3>
            
            <div className="mb-4 p-4 bg-gray-50 rounded-lg">
              <p className="font-medium">{selectedPayment.tenantName}</p>
              <p className="text-sm text-gray-600">{selectedPayment.propertyName}</p>
              <p className="text-2xl font-bold mt-2">${selectedPayment.paymentAmount.toLocaleString()}</p>
              <p className="text-sm text-gray-500">
                Due: {new Date(selectedPayment.paymentDueDate).toLocaleDateString()}
              </p>
            </div>

            <div className="mb-4">
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Notes (Optional)
              </label>
              <textarea
                value={markPaidNotes}
                onChange={(e) => setMarkPaidNotes(e.target.value)}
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
                  setShowMarkPaidModal(false);
                  setSelectedPayment(null);
                }}
              >
                Cancel
              </Button>
              <Button
                className="flex-1"
                onClick={confirmMarkAsPaid}
                disabled={actionLoading === selectedPayment.paymentId}
              >
                {actionLoading === selectedPayment.paymentId ? (
                  <Loader2 className="w-4 h-4 animate-spin mr-2" />
                ) : (
                  <Check className="w-4 h-4 mr-2" />
                )}
                Confirm Paid
              </Button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
