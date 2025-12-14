import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Button } from './ui/button';
import { Badge } from './ui/badge';
import { CreditCard, Download, CheckCircle, Clock, AlertCircle } from 'lucide-react';
import { Payment } from '../lib/mockData';

interface PaymentHistoryProps {
  payments: Payment[];
  userRole: 'tenant' | 'landlord';
}

export function PaymentHistory({ payments, userRole }: PaymentHistoryProps) {
  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'paid':
        return <CheckCircle className="w-4 h-4 text-green-600" />;
      case 'pending':
        return <Clock className="w-4 h-4 text-yellow-600" />;
      case 'overdue':
        return <AlertCircle className="w-4 h-4 text-red-600" />;
      default:
        return null;
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'paid':
        return 'bg-green-100 text-green-700';
      case 'pending':
        return 'bg-yellow-100 text-yellow-700';
      case 'overdue':
        return 'bg-red-100 text-red-700';
      default:
        return 'bg-gray-100 text-gray-700';
    }
  };

  const totalPaid = payments.filter(p => p.status === 'paid').reduce((sum, p) => sum + p.amount, 0);
  const totalPending = payments.filter(p => p.status === 'pending').reduce((sum, p) => sum + p.amount, 0);

  return (
    <div className="space-y-6">
      {/* Summary Cards */}
      <div className="grid gap-6 md:grid-cols-3">
        <Card>
          <CardHeader>
            <CardTitle>Total Paid</CardTitle>
            <CardDescription>All time</CardDescription>
          </CardHeader>
          <CardContent>
            <p className="text-3xl text-green-600">${totalPaid.toLocaleString()}</p>
            <p className="text-sm text-gray-600 mt-2">{payments.filter(p => p.status === 'paid').length} payments</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Pending Payments</CardTitle>
            <CardDescription>Due soon</CardDescription>
          </CardHeader>
          <CardContent>
            <p className="text-3xl text-yellow-600">${totalPending.toLocaleString()}</p>
            <p className="text-sm text-gray-600 mt-2">{payments.filter(p => p.status === 'pending').length} upcoming</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Next Payment</CardTitle>
            <CardDescription>Upcoming due date</CardDescription>
          </CardHeader>
          <CardContent>
            {payments.find(p => p.status === 'pending') ? (
              <>
                <p className="text-3xl">${payments.find(p => p.status === 'pending')?.amount}</p>
                <p className="text-sm text-gray-600 mt-2">
                  Due: {new Date(payments.find(p => p.status === 'pending')!.dueDate).toLocaleDateString()}
                </p>
              </>
            ) : (
              <p className="text-sm text-gray-600">No upcoming payments</p>
            )}
          </CardContent>
        </Card>
      </div>

      {/* Payment History Table */}
      <Card>
        <CardHeader className="flex flex-row items-center justify-between">
          <div>
            <CardTitle>Payment History</CardTitle>
            <CardDescription>Track all {userRole === 'tenant' ? 'your' : 'received'} payments</CardDescription>
          </div>
          <Button variant="outline">
            <Download className="w-4 h-4 mr-2" />
            Export
          </Button>
        </CardHeader>
        <CardContent>
          <div className="space-y-3">
            {payments.map((payment) => (
              <div key={payment.id} className="flex items-center justify-between p-4 border rounded-lg hover:bg-gray-50">
                <div className="flex items-center gap-4">
                  <div className={`w-10 h-10 rounded-full flex items-center justify-center ${
                    payment.status === 'paid' ? 'bg-green-100' :
                    payment.status === 'pending' ? 'bg-yellow-100' :
                    'bg-red-100'
                  }`}>
                    <CreditCard className={`w-5 h-5 ${
                      payment.status === 'paid' ? 'text-green-600' :
                      payment.status === 'pending' ? 'text-yellow-600' :
                      'text-red-600'
                    }`} />
                  </div>
                  <div>
                    <div className="flex items-center gap-2 mb-1">
                      <p className="text-sm">Rent Payment</p>
                      {getStatusIcon(payment.status)}
                    </div>
                    <div className="flex items-center gap-4 text-xs text-gray-600">
                      <span>Due: {new Date(payment.dueDate).toLocaleDateString()}</span>
                      {payment.paidDate && (
                        <span>Paid: {new Date(payment.paidDate).toLocaleDateString()}</span>
                      )}
                      {payment.method && (
                        <span>Method: {payment.method}</span>
                      )}
                    </div>
                  </div>
                </div>
                <div className="flex items-center gap-4">
                  <div className="text-right">
                    <p className="text-lg">${payment.amount.toLocaleString()}</p>
                    <Badge className={getStatusColor(payment.status)}>
                      {payment.status}
                    </Badge>
                  </div>
                  {payment.status === 'pending' && userRole === 'tenant' && (
                    <Button size="sm">Pay Now</Button>
                  )}
                  {payment.status === 'paid' && (
                    <Button variant="outline" size="sm">
                      <Download className="w-4 h-4" />
                    </Button>
                  )}
                </div>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
