import { DollarSign, TrendingUp, Calendar, CheckCircle, Clock } from 'lucide-react';
import { Card } from '../ui/card';
import { Badge } from '../ui/badge';
import { properties, payments } from '../../lib/mockData';

interface PaymentOverviewProps {
  landlordId: string;
}

export function PaymentOverview({ landlordId }: PaymentOverviewProps) {
  const landlordProperties = properties.filter(p => p.landlordId === landlordId);
  const landlordPayments = payments.filter(p =>
    landlordProperties.some(prop => prop.id === p.propertyId)
  );

  const paidPayments = landlordPayments.filter(p => p.status === 'paid');
  const pendingPayments = landlordPayments.filter(p => p.status === 'pending');
  const overduePayments = landlordPayments.filter(p => p.status === 'overdue');

  const totalCollected = paidPayments.reduce((sum, p) => sum + p.amount, 0);
  const totalPending = pendingPayments.reduce((sum, p) => sum + p.amount, 0);

  // Calculate this month's payments
  const now = new Date();
  const currentMonth = now.getMonth();
  const currentYear = now.getFullYear();

  const thisMonthPayments = paidPayments.filter(p => {
    if (!p.paidDate) return false;
    const paidDate = new Date(p.paidDate);
    return paidDate.getMonth() === currentMonth && paidDate.getFullYear() === currentYear;
  });

  const thisMonthTotal = thisMonthPayments.reduce((sum, p) => sum + p.amount, 0);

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
          <p className="text-2xl">${totalCollected.toLocaleString()}</p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-blue-100 rounded-lg">
              <Calendar className="w-6 h-6 text-blue-600" />
            </div>
          </div>
          <p className="text-sm text-gray-600 mb-1">This Month</p>
          <p className="text-2xl">${thisMonthTotal.toLocaleString()}</p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-orange-100 rounded-lg">
              <Clock className="w-6 h-6 text-orange-600" />
            </div>
          </div>
          <p className="text-sm text-gray-600 mb-1">Pending</p>
          <p className="text-2xl">${totalPending.toLocaleString()}</p>
        </Card>

        <Card className="p-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-red-100 rounded-lg">
              <Clock className="w-6 h-6 text-red-600" />
            </div>
          </div>
          <p className="text-sm text-gray-600 mb-1">Overdue</p>
          <p className="text-2xl text-red-600">{overduePayments.length}</p>
        </Card>
      </div>

      {/* Pending Payments */}
      {pendingPayments.length > 0 && (
        <Card className="p-6">
          <h3 className="text-xl mb-4">Pending Payments</h3>
          <div className="space-y-3">
            {pendingPayments.map(payment => {
              const property = properties.find(p => p.id === payment.propertyId);
              return (
                <div key={payment.id} className="flex items-center justify-between p-4 bg-orange-50 border border-orange-200 rounded-lg">
                  <div>
                    <p className="mb-1">{property?.title}</p>
                    <p className="text-sm text-gray-600">
                      Due: {new Date(payment.dueDate).toLocaleDateString()}
                    </p>
                  </div>
                  <div className="flex items-center gap-4">
                    <p className="text-lg">${payment.amount.toLocaleString()}</p>
                    <Badge variant="secondary">Pending</Badge>
                  </div>
                </div>
              );
            })}
          </div>
        </Card>
      )}

      {/* Payment History */}
      <Card className="p-6">
        <h3 className="text-xl mb-4">Payment History</h3>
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
              </tr>
            </thead>
            <tbody>
              {landlordPayments
                .sort((a, b) => new Date(b.dueDate).getTime() - new Date(a.dueDate).getTime())
                .map(payment => {
                  const property = properties.find(p => p.id === payment.propertyId);
                  return (
                    <tr key={payment.id} className="border-b hover:bg-gray-50">
                      <td className="py-4 px-4">{property?.title}</td>
                      <td className="py-4 px-4">${payment.amount.toLocaleString()}</td>
                      <td className="py-4 px-4">
                        {new Date(payment.dueDate).toLocaleDateString()}
                      </td>
                      <td className="py-4 px-4">
                        {payment.paidDate ? new Date(payment.paidDate).toLocaleDateString() : '-'}
                      </td>
                      <td className="py-4 px-4">{payment.method || '-'}</td>
                      <td className="py-4 px-4">
                        <Badge variant={
                          payment.status === 'paid' ? 'default' :
                          payment.status === 'overdue' ? 'destructive' : 'secondary'
                        }>
                          {payment.status}
                        </Badge>
                      </td>
                    </tr>
                  );
                })}
            </tbody>
          </table>
        </div>
      </Card>

      {/* Monthly Income Chart */}
      <Card className="p-6">
        <h3 className="text-xl mb-4">Monthly Income Overview</h3>
        <div className="space-y-4">
          {['November 2025', 'December 2025', 'January 2026'].map((month, index) => {
            const amount = index === 0 ? 7000 : index === 1 ? 7000 : 3500;
            const percentage = (amount / 10500) * 100;

            return (
              <div key={month}>
                <div className="flex items-center justify-between mb-2">
                  <span className="text-sm">{month}</span>
                  <span className="text-sm">${amount.toLocaleString()}</span>
                </div>
                <div className="w-full bg-gray-200 rounded-full h-2">
                  <div
                    className="bg-green-600 h-2 rounded-full"
                    style={{ width: `${percentage}%` }}
                  />
                </div>
              </div>
            );
          })}
        </div>
      </Card>
    </div>
  );
}
