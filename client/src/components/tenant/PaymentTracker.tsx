import { useState } from 'react';
import { DollarSign, Calendar, CheckCircle, Clock, AlertCircle, Download } from 'lucide-react';
import { Card } from '../ui/card';
import { Button } from '../ui/button';
import { Badge } from '../ui/badge';
import { mockPayments } from '../../lib/mockData';

interface PaymentTrackerProps {
  tenantId: string;
}

export function PaymentTracker({ tenantId }: PaymentTrackerProps) {
  const tenantPayments = mockPayments.filter(p => p.tenantId === tenantId);
  
  const paidPayments = tenantPayments.filter(p => p.status === 'paid');
  const pendingPayments = tenantPayments.filter(p => p.status === 'pending');
  const overduePayments = tenantPayments.filter(p => p.status === 'overdue');

  const totalPaid = paidPayments.reduce((sum, p) => sum + p.amount, 0);
  const totalPending = pendingPayments.reduce((sum, p) => sum + p.amount, 0);

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-3xl mb-2">Payment Tracker</h2>
        <p className="text-gray-600">Manage your rent payments and transaction history</p>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-green-100 rounded-lg">
              <CheckCircle className="w-6 h-6 text-green-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Total Paid</p>
              <p className="text-2xl">${totalPaid.toLocaleString()}</p>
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
              <p className="text-2xl">${totalPending.toLocaleString()}</p>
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
              <p className="text-2xl">{paidPayments.length}</p>
            </div>
          </div>
        </Card>
      </div>

      {/* Upcoming Payments */}
      {pendingPayments.length > 0 && (
        <Card className="p-6">
          <h3 className="text-xl mb-4">Upcoming Payments</h3>
          <div className="space-y-3">
            {pendingPayments.map(payment => (
              <div key={payment.id} className="flex items-center justify-between p-4 bg-orange-50 border border-orange-200 rounded-lg">
                <div className="flex items-center gap-4">
                  <div className="p-2 bg-orange-100 rounded-lg">
                    <Calendar className="w-5 h-5 text-orange-600" />
                  </div>
                  <div>
                    <p className="mb-1">Rent Payment</p>
                    <p className="text-sm text-gray-600">
                      Due: {new Date(payment.dueDate).toLocaleDateString('en-US', { 
                        month: 'long', 
                        day: 'numeric', 
                        year: 'numeric' 
                      })}
                    </p>
                  </div>
                </div>
                <div className="flex items-center gap-4">
                  <p className="text-xl">${payment.amount.toLocaleString()}</p>
                  <Button>Pay Now</Button>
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
          <Button variant="outline" size="sm">
            <Download className="w-4 h-4 mr-2" />
            Export
          </Button>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b">
                <th className="text-left py-3 px-4">Date</th>
                <th className="text-left py-3 px-4">Amount</th>
                <th className="text-left py-3 px-4">Method</th>
                <th className="text-left py-3 px-4">Status</th>
                <th className="text-left py-3 px-4">Due Date</th>
                <th className="text-left py-3 px-4">Actions</th>
              </tr>
            </thead>
            <tbody>
              {tenantPayments
                .sort((a, b) => new Date(b.dueDate).getTime() - new Date(a.dueDate).getTime())
                .map(payment => (
                  <tr key={payment.id} className="border-b hover:bg-gray-50">
                    <td className="py-4 px-4">
                      {payment.paidDate 
                        ? new Date(payment.paidDate).toLocaleDateString()
                        : '-'
                      }
                    </td>
                    <td className="py-4 px-4">${payment.amount.toLocaleString()}</td>
                    <td className="py-4 px-4">{payment.method || '-'}</td>
                    <td className="py-4 px-4">
                      <Badge variant={
                        payment.status === 'paid' ? 'default' :
                        payment.status === 'overdue' ? 'destructive' : 'secondary'
                      }>
                        {payment.status}
                      </Badge>
                    </td>
                    <td className="py-4 px-4">
                      {new Date(payment.dueDate).toLocaleDateString()}
                    </td>
                    <td className="py-4 px-4">
                      <Button variant="ghost" size="sm">
                        View Receipt
                      </Button>
                    </td>
                  </tr>
                ))}
            </tbody>
          </table>
        </div>

        {tenantPayments.length === 0 && (
          <div className="text-center py-8 text-gray-500">
            No payment history available
          </div>
        )}
      </Card>
    </div>
  );
}
