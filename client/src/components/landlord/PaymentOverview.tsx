import { useState, useEffect } from 'react';
import { DollarSign, TrendingUp, Calendar, CheckCircle, Clock, AlertCircle, Loader2, Eye, Check, X, Image, ChevronLeft, ChevronRight, ZoomIn, FileText, Download, BarChart3, Users, Home, PieChart } from 'lucide-react';
import { Card } from '../ui/card';
import { Badge } from '../ui/badge';
import { Button } from '../ui/button';
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogDescription } from '../ui/dialog';
import { api, PaymentDTO, PaymentSummaryDTO } from '../../lib/api';

// Report data interface
interface ReportData {
  // Revenue
  totalRevenue: number;
  paidRevenue: number;
  pendingRevenue: number;
  overdueRevenue: number;
  thisMonthRevenue: number;
  lastMonthRevenue: number;
  revenueGrowth: number;
  
  // Payments
  totalPayments: number;
  paidPayments: number;
  pendingPayments: number;
  overduePayments: number;
  latePayments: number;
  collectionRate: number;
  
  // Tenants
  totalTenants: number;
  tenantsOnTime: number;
  tenantsLate: number;
  
  // Properties
  totalProperties: number;
  propertiesWithPayments: number;
  
  // Monthly breakdown
  monthlyData: { month: string; amount: number; count: number }[];
  
  // Top performing properties
  topProperties: { name: string; revenue: number; payments: number }[];
}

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
  const [showPaymentDetailModal, setShowPaymentDetailModal] = useState(false);
  const [markPaidNotes, setMarkPaidNotes] = useState('');
  const [filterStatus, setFilterStatus] = useState<string>('all');
  const [currentImageIndex, setCurrentImageIndex] = useState(0);
  const [expandedImageUrl, setExpandedImageUrl] = useState<string | null>(null);
  
  // Report state
  const [showReportModal, setShowReportModal] = useState(false);
  const [reportData, setReportData] = useState<ReportData | null>(null);
  const [generatingReport, setGeneratingReport] = useState(false);

  // Helper function to get full image URL
  const getImageUrl = (url: string | null | undefined): string => {
    if (!url) return '';
    if (url.startsWith('http://') || url.startsWith('https://')) return url;
    if (url.startsWith('/')) return `http://localhost:8080${url}`;
    return `http://localhost:8080/${url}`;
  };

  // Generate report from payments data
  const generateReport = () => {
    setGeneratingReport(true);
    
    // Get unique tenants
    const uniqueTenants = new Set(payments.map(p => p.tenantId));
    const tenantsWithLatePayments = new Set(
      payments.filter(p => p.paymentStatus === 'LATE' || p.isOverdue).map(p => p.tenantId)
    );
    
    // Get unique properties
    const uniqueProperties = new Set(payments.map(p => p.propertyId));
    
    // Calculate revenues
    const paidPayments = payments.filter(p => p.paymentStatus === 'PAID');
    const pendingPaymentsList = payments.filter(p => p.paymentStatus === 'PENDING');
    const overduePaymentsList = payments.filter(p => p.isOverdue || p.paymentStatus === 'LATE');
    const latePaymentsList = payments.filter(p => p.paymentStatus === 'LATE');
    
    const paidRevenue = paidPayments.reduce((sum, p) => sum + p.paymentAmount, 0);
    const pendingRevenue = pendingPaymentsList.reduce((sum, p) => sum + p.paymentAmount, 0);
    const overdueRevenue = overduePaymentsList.reduce((sum, p) => sum + p.paymentAmount, 0);
    const totalRevenue = paidRevenue + pendingRevenue;
    
    // Calculate monthly data
    const now = new Date();
    const currentMonth = now.getMonth();
    const currentYear = now.getFullYear();
    
    const thisMonthPayments = paidPayments.filter(p => {
      if (!p.paymentDate) return false;
      const date = new Date(p.paymentDate);
      return date.getMonth() === currentMonth && date.getFullYear() === currentYear;
    });
    
    const lastMonth = currentMonth === 0 ? 11 : currentMonth - 1;
    const lastMonthYear = currentMonth === 0 ? currentYear - 1 : currentYear;
    const lastMonthPayments = paidPayments.filter(p => {
      if (!p.paymentDate) return false;
      const date = new Date(p.paymentDate);
      return date.getMonth() === lastMonth && date.getFullYear() === lastMonthYear;
    });
    
    const thisMonthRevenue = thisMonthPayments.reduce((sum, p) => sum + p.paymentAmount, 0);
    const lastMonthRevenue = lastMonthPayments.reduce((sum, p) => sum + p.paymentAmount, 0);
    const revenueGrowth = lastMonthRevenue > 0 
      ? ((thisMonthRevenue - lastMonthRevenue) / lastMonthRevenue) * 100 
      : thisMonthRevenue > 0 ? 100 : 0;
    
    // Collection rate
    const collectionRate = payments.length > 0 
      ? (paidPayments.length / payments.length) * 100 
      : 0;
    
    // Monthly breakdown (last 6 months)
    const monthlyData: { month: string; amount: number; count: number }[] = [];
    for (let i = 5; i >= 0; i--) {
      const monthDate = new Date(currentYear, currentMonth - i, 1);
      const monthName = monthDate.toLocaleDateString('en-US', { month: 'short', year: '2-digit' });
      const monthPayments = paidPayments.filter(p => {
        if (!p.paymentDate) return false;
        const date = new Date(p.paymentDate);
        return date.getMonth() === monthDate.getMonth() && date.getFullYear() === monthDate.getFullYear();
      });
      monthlyData.push({
        month: monthName,
        amount: monthPayments.reduce((sum, p) => sum + p.paymentAmount, 0),
        count: monthPayments.length
      });
    }
    
    // Top properties by revenue
    const propertyRevenue: { [key: string]: { name: string; revenue: number; payments: number } } = {};
    paidPayments.forEach(p => {
      if (!propertyRevenue[p.propertyId]) {
        propertyRevenue[p.propertyId] = { name: p.propertyName, revenue: 0, payments: 0 };
      }
      propertyRevenue[p.propertyId].revenue += p.paymentAmount;
      propertyRevenue[p.propertyId].payments += 1;
    });
    const topProperties = Object.values(propertyRevenue)
      .sort((a, b) => b.revenue - a.revenue)
      .slice(0, 5);
    
    setReportData({
      totalRevenue,
      paidRevenue,
      pendingRevenue,
      overdueRevenue,
      thisMonthRevenue,
      lastMonthRevenue,
      revenueGrowth,
      totalPayments: payments.length,
      paidPayments: paidPayments.length,
      pendingPayments: pendingPaymentsList.length,
      overduePayments: overduePaymentsList.length,
      latePayments: latePaymentsList.length,
      collectionRate,
      totalTenants: uniqueTenants.size,
      tenantsOnTime: uniqueTenants.size - tenantsWithLatePayments.size,
      tenantsLate: tenantsWithLatePayments.size,
      totalProperties: uniqueProperties.size,
      propertiesWithPayments: uniqueProperties.size,
      monthlyData,
      topProperties
    });
    
    setGeneratingReport(false);
    setShowReportModal(true);
  };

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

  // Handle view payment details
  const handleViewPaymentDetails = (payment: PaymentDTO) => {
    setSelectedPayment(payment);
    setCurrentImageIndex(0);
    setShowPaymentDetailModal(true);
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
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-3xl mb-2">Payment Overview</h2>
          <p className="text-gray-600">Track rental payments and income</p>
        </div>
        <Button 
          onClick={generateReport}
          disabled={generatingReport}
          className="flex items-center gap-2"
          style={{ backgroundColor: '#2563eb', color: 'white' }}
        >
          {generatingReport ? (
            <Loader2 className="w-4 h-4 animate-spin" />
          ) : (
            <BarChart3 className="w-4 h-4" />
          )}
          Generate Report
        </Button>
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
                          <Button 
                            variant="outline" 
                            size="sm"
                            onClick={() => handleViewPaymentDetails(payment)}
                          >
                            <Eye className="w-4 h-4 mr-1" />
                            View
                          </Button>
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
      <Dialog open={showMarkPaidModal && !!selectedPayment} onOpenChange={(open) => {
        if (!open) {
          setShowMarkPaidModal(false);
          setSelectedPayment(null);
        }
      }}>
        <DialogContent className="max-w-md">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <div className="w-10 h-10 bg-green-100 rounded-full flex items-center justify-center">
                <Check className="w-5 h-5 text-green-600" />
              </div>
              <div>
                <span className="block">Mark Payment as Paid</span>
                <DialogDescription className="text-sm font-normal">Confirm this payment has been received</DialogDescription>
              </div>
            </DialogTitle>
          </DialogHeader>
          
          {selectedPayment && (
            <div className="space-y-4 mt-2">
              {/* Payment Info Card */}
              <div className="bg-gradient-to-br from-gray-50 to-gray-100 border border-gray-200 rounded-xl p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="font-semibold text-gray-800">{selectedPayment.tenantName}</p>
                    <p className="text-sm text-gray-600">{selectedPayment.propertyName}</p>
                  </div>
                  <div className="text-right">
                    <p className="text-2xl font-bold text-gray-800">${selectedPayment.paymentAmount.toLocaleString()}</p>
                    <p className="text-xs text-gray-500">
                      Due: {new Date(selectedPayment.paymentDueDate).toLocaleDateString()}
                    </p>
                  </div>
                </div>
              </div>

              {/* Notes */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Notes (Optional)
                </label>
                <textarea
                  value={markPaidNotes}
                  onChange={(e) => setMarkPaidNotes(e.target.value)}
                  className="w-full p-2.5 border border-gray-300 rounded-lg bg-white text-gray-800 focus:border-green-500 focus:ring-1 focus:ring-green-200 resize-none"
                  rows={2}
                  placeholder="Add notes about this payment..."
                />
              </div>

              {/* Action Buttons */}
              <div className="flex gap-3 pt-2">
                <Button
                  type="button"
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
                  type="button"
                  className="flex-1"
                  style={{ backgroundColor: '#16a34a', color: 'white' }}
                  onClick={confirmMarkAsPaid}
                  disabled={actionLoading === selectedPayment.paymentId}
                >
                  {actionLoading === selectedPayment.paymentId ? (
                    <>
                      <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                      Processing...
                    </>
                  ) : (
                    <>
                      <CheckCircle className="w-4 h-4 mr-2" />
                      Confirm Paid
                    </>
                  )}
                </Button>
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>

      {/* Payment Detail Modal */}
      <Dialog open={showPaymentDetailModal && !!selectedPayment} onOpenChange={(open) => {
        if (!open) {
          setShowPaymentDetailModal(false);
          setSelectedPayment(null);
        }
      }}>
        <DialogContent className="max-w-md max-h-[85vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <div className="w-10 h-10 bg-blue-100 rounded-full flex items-center justify-center">
                <DollarSign className="w-5 h-5 text-blue-600" />
              </div>
              <div>
                <span className="block">Payment Details</span>
                <DialogDescription className="text-sm font-normal">View payment information</DialogDescription>
              </div>
            </DialogTitle>
          </DialogHeader>
          
          {selectedPayment && (
            <div className="space-y-4 mt-2">
              {/* Status Badge */}
              <div className="flex justify-center">
                {selectedPayment.paymentStatus === 'PAID' ? (
                  <div className="inline-flex items-center gap-2 px-3 py-1.5 bg-green-100 text-green-700 rounded-full text-sm font-medium">
                    <CheckCircle className="w-4 h-4" />
                    Payment Completed
                  </div>
                ) : selectedPayment.isOverdue || selectedPayment.paymentStatus === 'LATE' ? (
                  <div className="inline-flex items-center gap-2 px-3 py-1.5 bg-red-100 text-red-700 rounded-full text-sm font-medium">
                    <AlertCircle className="w-4 h-4" />
                    Overdue ({selectedPayment.daysOverdue} days)
                  </div>
                ) : (
                  <div className="inline-flex items-center gap-2 px-3 py-1.5 bg-orange-100 text-orange-700 rounded-full text-sm font-medium">
                    <Clock className="w-4 h-4" />
                    Pending
                  </div>
                )}
              </div>

              {/* Amount Card */}
              <div className="bg-gradient-to-br from-blue-50 to-blue-100 border border-blue-200 rounded-xl p-4 text-center">
                <p className="text-sm font-medium text-blue-700 mb-1">Payment Amount</p>
                <p className="text-3xl font-bold text-blue-800">${selectedPayment.paymentAmount.toLocaleString()}</p>
              </div>

              {/* Details Grid */}
              <div className="grid grid-cols-2 gap-2">
                <div className="bg-gray-50 rounded-lg p-3">
                  <p className="text-xs text-gray-500 mb-1">Tenant</p>
                  <p className="font-medium text-gray-800 text-sm">{selectedPayment.tenantName}</p>
                  <p className="text-xs text-gray-500 truncate">{selectedPayment.tenantEmail}</p>
                </div>
                <div className="bg-gray-50 rounded-lg p-3">
                  <p className="text-xs text-gray-500 mb-1">Property</p>
                  <p className="font-medium text-gray-800 text-sm">{selectedPayment.propertyName || 'N/A'}</p>
                </div>
                <div className="bg-gray-50 rounded-lg p-3">
                  <p className="text-xs text-gray-500 mb-1">Due Date</p>
                  <p className="font-medium text-gray-800 text-sm">
                    {new Date(selectedPayment.paymentDueDate).toLocaleDateString('en-US', {
                      month: 'short', day: 'numeric', year: 'numeric'
                    })}
                  </p>
                </div>
                <div className="bg-gray-50 rounded-lg p-3">
                  <p className="text-xs text-gray-500 mb-1">Paid Date</p>
                  <p className="font-medium text-gray-800 text-sm">
                    {selectedPayment.paymentDate 
                      ? new Date(selectedPayment.paymentDate).toLocaleDateString('en-US', {
                          month: 'short', day: 'numeric', year: 'numeric'
                        })
                      : 'Not paid yet'}
                  </p>
                </div>
                <div className="bg-gray-50 rounded-lg p-3 col-span-2">
                  <p className="text-xs text-gray-500 mb-1">Payment Method</p>
                  <p className="font-medium text-gray-800 text-sm">
                    {selectedPayment.paymentMethod?.replace('_', ' ') || 'Not specified'}
                  </p>
                </div>
              </div>

              {/* Notes */}
              {selectedPayment.notes && (
                <div className="bg-gray-50 rounded-lg p-3">
                  <p className="text-xs text-gray-500 mb-1">Notes</p>
                  <p className="text-sm text-gray-700">{selectedPayment.notes}</p>
                </div>
              )}

              {/* Proof of Payment Images */}
              <div className="border-t pt-4">
                <div className="flex items-center gap-2 mb-2">
                  <Image className="w-4 h-4 text-gray-600" />
                  <p className="text-sm font-medium text-gray-800">Proof of Payment</p>
                </div>
                
                {selectedPayment.proofOfPaymentUrl ? (
                  <div className="space-y-2">
                    <div 
                      className="relative bg-gray-100 rounded-lg overflow-hidden aspect-video cursor-pointer group"
                      onClick={() => setExpandedImageUrl(getImageUrl(selectedPayment.proofOfPaymentUrl))}
                    >
                      <img 
                        src={getImageUrl(selectedPayment.proofOfPaymentUrl)}
                        alt="Proof of payment"
                        className="w-full h-full object-contain transition-opacity group-hover:opacity-90"
                        onError={(e) => {
                          const target = e.target as HTMLImageElement;
                          target.style.display = 'none';
                          target.parentElement!.innerHTML = '<div class="flex flex-col items-center justify-center h-full text-gray-400"><svg class="w-12 h-12 mb-2" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"></path></svg><span class="text-sm">Image failed to load</span></div>';
                        }}
                      />
                      {/* Zoom overlay */}
                      <div className="absolute inset-0 flex items-center justify-center bg-black/0 group-hover:bg-black/20 transition-colors">
                        <div className="bg-white/90 rounded-full p-2 opacity-0 group-hover:opacity-100 transition-opacity shadow-lg">
                          <ZoomIn className="w-5 h-5 text-gray-700" />
                        </div>
                      </div>
                    </div>
                    <p className="text-xs text-center text-gray-500">Click image to view full size</p>
                  </div>
                ) : (
                  <div className="bg-gray-50 border-2 border-dashed border-gray-200 rounded-lg p-4 text-center">
                    <Image className="w-8 h-8 text-gray-300 mx-auto mb-2" />
                    <p className="text-sm text-gray-500">No proof of payment uploaded</p>
                  </div>
                )}
              </div>

              {/* Action Buttons */}
              <div className="flex gap-3 pt-2">
                <Button
                  type="button"
                  variant="outline"
                  className="flex-1"
                  onClick={() => {
                    setShowPaymentDetailModal(false);
                    setSelectedPayment(null);
                  }}
                >
                  Close
                </Button>
                {selectedPayment.paymentStatus !== 'PAID' && (
                  <Button
                    type="button"
                    className="flex-1 bg-green-600 hover:bg-green-700"
                    onClick={() => {
                      setShowPaymentDetailModal(false);
                      handleMarkAsPaid(selectedPayment);
                    }}
                  >
                    <Check className="w-4 h-4 mr-2" />
                    Mark as Paid
                  </Button>
                )}
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>

      {/* Image Lightbox Modal */}
      <Dialog open={!!expandedImageUrl} onOpenChange={(open) => {
        if (!open) setExpandedImageUrl(null);
      }}>
        <DialogContent className="max-w-4xl max-h-[90vh] p-0 bg-black/95 border-0 [&>button]:text-white [&>button]:hover:bg-white/20">
          <div className="relative w-full h-full flex items-center justify-center p-4">
            {/* Image */}
            {expandedImageUrl && (
              <img 
                src={expandedImageUrl}
                alt="Proof of payment - Full size"
                className="max-w-full max-h-[80vh] object-contain rounded-lg"
                onError={(e) => {
                  const target = e.target as HTMLImageElement;
                  target.src = '';
                  target.alt = 'Image failed to load';
                }}
              />
            )}
          </div>
        </DialogContent>
      </Dialog>

      {/* Payment Report Modal */}
      <Dialog open={showReportModal} onOpenChange={setShowReportModal}>
        <DialogContent 
          className="max-h-[90vh]"
          style={{ 
            maxWidth: '900px', 
            width: '95vw',
            overflowY: 'auto',
            overflowX: 'hidden'
          }}
        >
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2 text-2xl">
              <BarChart3 className="w-6 h-6 text-blue-600" />
              Payment Report
            </DialogTitle>
            <DialogDescription>
              Financial summary and analytics for your properties • Generated on {new Date().toLocaleDateString()}
            </DialogDescription>
          </DialogHeader>

          {reportData && (
            <div className="space-y-6 mt-4" style={{ overflowX: 'hidden' }}>
              {/* Revenue Summary */}
              <div className="bg-gradient-to-r from-blue-50 to-indigo-50 rounded-xl p-6">
                <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
                  <DollarSign className="w-5 h-5 text-blue-600" />
                  Revenue Summary
                </h3>
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '12px' }}>
                  <div style={{ backgroundColor: 'white', borderRadius: '8px', padding: '12px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)', minHeight: '80px', display: 'flex', flexDirection: 'column', justifyContent: 'center' }}>
                    <p style={{ fontSize: '12px', color: '#6b7280', marginBottom: '4px' }}>Total Revenue</p>
                    <p style={{ fontSize: '20px', fontWeight: 'bold', color: '#111827' }}>${reportData.totalRevenue.toLocaleString()}</p>
                  </div>
                  <div style={{ backgroundColor: 'white', borderRadius: '8px', padding: '12px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)', minHeight: '80px', display: 'flex', flexDirection: 'column', justifyContent: 'center' }}>
                    <p style={{ fontSize: '12px', color: '#6b7280', marginBottom: '4px' }}>Collected</p>
                    <p style={{ fontSize: '20px', fontWeight: 'bold', color: '#16a34a' }}>${reportData.paidRevenue.toLocaleString()}</p>
                  </div>
                  <div style={{ backgroundColor: 'white', borderRadius: '8px', padding: '12px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)', minHeight: '80px', display: 'flex', flexDirection: 'column', justifyContent: 'center' }}>
                    <p style={{ fontSize: '12px', color: '#6b7280', marginBottom: '4px' }}>Pending</p>
                    <p style={{ fontSize: '20px', fontWeight: 'bold', color: '#ea580c' }}>${reportData.pendingRevenue.toLocaleString()}</p>
                  </div>
                  <div style={{ backgroundColor: 'white', borderRadius: '8px', padding: '12px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)', minHeight: '80px', display: 'flex', flexDirection: 'column', justifyContent: 'center' }}>
                    <p style={{ fontSize: '12px', color: '#6b7280', marginBottom: '4px' }}>Overdue</p>
                    <p style={{ fontSize: '20px', fontWeight: 'bold', color: '#dc2626' }}>${reportData.overdueRevenue.toLocaleString()}</p>
                  </div>
                </div>
              </div>

              {/* Monthly Performance */}
              <div className="bg-white border rounded-xl p-6">
                <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
                  <TrendingUp className="w-5 h-5 text-green-600" />
                  Monthly Performance
                </h3>
                <div className="grid grid-cols-2 md:grid-cols-3 gap-4 mb-4">
                  <div className="p-4 bg-green-50 rounded-lg">
                    <p className="text-sm text-gray-600">This Month</p>
                    <p className="text-xl font-bold text-green-600">${reportData.thisMonthRevenue.toLocaleString()}</p>
                  </div>
                  <div className="p-4 bg-gray-50 rounded-lg">
                    <p className="text-sm text-gray-600">Last Month</p>
                    <p className="text-xl font-bold text-gray-600">${reportData.lastMonthRevenue.toLocaleString()}</p>
                  </div>
                  <div className={`p-4 rounded-lg ${reportData.revenueGrowth >= 0 ? 'bg-green-50' : 'bg-red-50'}`}>
                    <p className="text-sm text-gray-600">Growth</p>
                    <p className={`text-xl font-bold ${reportData.revenueGrowth >= 0 ? 'text-green-600' : 'text-red-600'}`}>
                      {reportData.revenueGrowth >= 0 ? '+' : ''}{reportData.revenueGrowth.toFixed(1)}%
                    </p>
                  </div>
                </div>
                
                {/* Monthly Chart (simple bar representation) */}
                <div className="mt-4">
                  <p className="text-sm text-gray-500 mb-3">Last 6 Months Revenue</p>
                  <div className="flex items-end gap-2 h-32">
                    {reportData.monthlyData.map((month, index) => {
                      const maxAmount = Math.max(...reportData.monthlyData.map(m => m.amount), 1);
                      const heightPercent = (month.amount / maxAmount) * 100;
                      return (
                        <div key={index} className="flex-1 flex flex-col items-center">
                          <div 
                            className="w-full bg-blue-500 rounded-t-md transition-all hover:bg-blue-600"
                            style={{ height: `${Math.max(heightPercent, 5)}%` }}
                            title={`$${month.amount.toLocaleString()}`}
                          />
                          <p className="text-xs text-gray-500 mt-2">{month.month}</p>
                          <p className="text-xs font-medium">${(month.amount / 1000).toFixed(1)}k</p>
                        </div>
                      );
                    })}
                  </div>
                </div>
              </div>

              {/* Payment Statistics */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div className="bg-white border rounded-xl p-6">
                  <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
                    <PieChart className="w-5 h-5 text-purple-600" />
                    Payment Statistics
                  </h3>
                  <div className="space-y-3">
                    <div className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                      <span className="text-gray-600">Total Payments</span>
                      <span className="font-bold">{reportData.totalPayments}</span>
                    </div>
                    <div className="flex items-center justify-between p-3 bg-green-50 rounded-lg">
                      <span className="text-green-700">Paid</span>
                      <span className="font-bold text-green-700">{reportData.paidPayments}</span>
                    </div>
                    <div className="flex items-center justify-between p-3 bg-orange-50 rounded-lg">
                      <span className="text-orange-700">Pending</span>
                      <span className="font-bold text-orange-700">{reportData.pendingPayments}</span>
                    </div>
                    <div className="flex items-center justify-between p-3 bg-red-50 rounded-lg">
                      <span className="text-red-700">Overdue</span>
                      <span className="font-bold text-red-700">{reportData.overduePayments}</span>
                    </div>
                    <div className="flex items-center justify-between p-3 bg-blue-50 rounded-lg">
                      <span className="text-blue-700">Collection Rate</span>
                      <span className="font-bold text-blue-700">{reportData.collectionRate.toFixed(1)}%</span>
                    </div>
                  </div>
                </div>

                <div className="bg-white border rounded-xl p-6">
                  <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
                    <Users className="w-5 h-5 text-indigo-600" />
                    Tenant Summary
                  </h3>
                  <div className="space-y-3">
                    <div className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                      <span className="text-gray-600">Total Tenants</span>
                      <span className="font-bold">{reportData.totalTenants}</span>
                    </div>
                    <div className="flex items-center justify-between p-3 bg-green-50 rounded-lg">
                      <span className="text-green-700">On-Time Payers</span>
                      <span className="font-bold text-green-700">{reportData.tenantsOnTime}</span>
                    </div>
                    <div className="flex items-center justify-between p-3 bg-red-50 rounded-lg">
                      <span className="text-red-700">Late Payers</span>
                      <span className="font-bold text-red-700">{reportData.tenantsLate}</span>
                    </div>
                    <div className="flex items-center justify-between p-3 bg-indigo-50 rounded-lg mt-4">
                      <span className="text-indigo-700 flex items-center gap-2">
                        <Home className="w-4 h-4" />
                        Properties with Payments
                      </span>
                      <span className="font-bold text-indigo-700">{reportData.propertiesWithPayments}</span>
                    </div>
                  </div>
                </div>
              </div>

              {/* Top Properties */}
              {reportData.topProperties.length > 0 && (
                <div className="bg-white border rounded-xl p-6">
                  <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
                    <Home className="w-5 h-5 text-green-600" />
                    Top Performing Properties
                  </h3>
                  <div className="space-y-3">
                    {reportData.topProperties.map((property, index) => (
                      <div key={index} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors">
                        <div className="flex items-center gap-3">
                          <span className={`w-8 h-8 rounded-full flex items-center justify-center font-bold text-white ${
                            index === 0 ? 'bg-yellow-500' : index === 1 ? 'bg-gray-400' : index === 2 ? 'bg-amber-600' : 'bg-gray-300'
                          }`}>
                            {index + 1}
                          </span>
                          <span className="font-medium">{property.name}</span>
                        </div>
                        <div className="text-right">
                          <p className="font-bold text-green-600">${property.revenue.toLocaleString()}</p>
                          <p className="text-xs text-gray-500">{property.payments} payment(s)</p>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* Action Buttons */}
              <div className="flex justify-end gap-3 pt-4 border-t">
                <Button variant="outline" onClick={() => setShowReportModal(false)}>
                  Close
                </Button>
                <Button 
                  onClick={() => {
                    // Simple print functionality
                    window.print();
                  }}
                  style={{ backgroundColor: '#2563eb', color: 'white' }}
                >
                  <FileText className="w-4 h-4 mr-2" />
                  Print Report
                </Button>
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>
    </div>
  );
}
