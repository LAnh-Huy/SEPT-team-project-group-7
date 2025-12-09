import { useState } from 'react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Button } from './ui/button';
import { Input } from './ui/input';
import { Label } from './ui/label';
import { Textarea } from './ui/textarea';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from './ui/dialog';
import { Badge } from './ui/badge';
import { Plus, Send, Mail, MailOpen } from 'lucide-react';
import { mockMessages } from '../lib/mockData';

interface MessagingCenterProps {
  userId: string;
  userRole: 'tenant' | 'landlord' | 'property-manager';
}

export function MessagingCenter({ userId, userRole }: MessagingCenterProps) {
  const [showNewMessage, setShowNewMessage] = useState(false);
  const [selectedMessage, setSelectedMessage] = useState<string | null>(null);
  const [newMessage, setNewMessage] = useState({
    to: '',
    subject: '',
    content: ''
  });

  const handleSendMessage = () => {
    // In real app, this would send to backend
    console.log('Sending message:', newMessage);
    setShowNewMessage(false);
    setNewMessage({ to: '', subject: '', content: '' });
  };

  const unreadCount = mockMessages.filter(m => !m.read && m.receiverId === userId).length;

  return (
    <div className="space-y-6">
      {/* Summary */}
      <div className="grid gap-6 md:grid-cols-3">
        <Card>
          <CardHeader>
            <CardTitle>Unread Messages</CardTitle>
            <CardDescription>New conversations</CardDescription>
          </CardHeader>
          <CardContent>
            <p className="text-3xl text-blue-600">{unreadCount}</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Total Messages</CardTitle>
            <CardDescription>All time</CardDescription>
          </CardHeader>
          <CardContent>
            <p className="text-3xl">{mockMessages.length}</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Quick Actions</CardTitle>
            <CardDescription>Common tasks</CardDescription>
          </CardHeader>
          <CardContent>
            <Dialog open={showNewMessage} onOpenChange={setShowNewMessage}>
              <DialogTrigger asChild>
                <Button className="w-full">
                  <Plus className="w-4 h-4 mr-2" />
                  New Message
                </Button>
              </DialogTrigger>
              <DialogContent>
                <DialogHeader>
                  <DialogTitle>New Message</DialogTitle>
                  <DialogDescription>Send a message to another user</DialogDescription>
                </DialogHeader>
                <div className="grid gap-4 py-4">
                  <div className="grid gap-2">
                    <Label htmlFor="to">To</Label>
                    <Input
                      id="to"
                      value={newMessage.to}
                      onChange={(e) => setNewMessage({ ...newMessage, to: e.target.value })}
                      placeholder="Recipient name or email"
                    />
                  </div>
                  <div className="grid gap-2">
                    <Label htmlFor="subject">Subject</Label>
                    <Input
                      id="subject"
                      value={newMessage.subject}
                      onChange={(e) => setNewMessage({ ...newMessage, subject: e.target.value })}
                      placeholder="Message subject"
                    />
                  </div>
                  <div className="grid gap-2">
                    <Label htmlFor="content">Message</Label>
                    <Textarea
                      id="content"
                      value={newMessage.content}
                      onChange={(e) => setNewMessage({ ...newMessage, content: e.target.value })}
                      placeholder="Type your message here..."
                      rows={6}
                    />
                  </div>
                </div>
                <div className="flex justify-end gap-3">
                  <Button variant="outline" onClick={() => setShowNewMessage(false)}>Cancel</Button>
                  <Button onClick={handleSendMessage}>
                    <Send className="w-4 h-4 mr-2" />
                    Send
                  </Button>
                </div>
              </DialogContent>
            </Dialog>
          </CardContent>
        </Card>
      </div>

      {/* Messages List */}
      <Card>
        <CardHeader>
          <CardTitle>Messages</CardTitle>
          <CardDescription>Your conversations</CardDescription>
        </CardHeader>
        <CardContent>
          <div className="space-y-2">
            {mockMessages.map((message) => (
              <div
                key={message.id}
                className={`p-4 border rounded-lg cursor-pointer transition-colors ${
                  selectedMessage === message.id ? 'bg-blue-50 border-blue-200' : 'hover:bg-gray-50'
                } ${!message.read && message.receiverId === userId ? 'border-l-4 border-l-blue-500' : ''}`}
                onClick={() => setSelectedMessage(selectedMessage === message.id ? null : message.id)}
              >
                <div className="flex items-start justify-between mb-2">
                  <div className="flex items-center gap-3">
                    {!message.read && message.receiverId === userId ? (
                      <Mail className="w-5 h-5 text-blue-600" />
                    ) : (
                      <MailOpen className="w-5 h-5 text-gray-400" />
                    )}
                    <div>
                      <div className="flex items-center gap-2">
                        <span className="text-sm">
                          {message.senderId === userId ? `To: ${message.receiverName}` : `From: ${message.senderName}`}
                        </span>
                        {!message.read && message.receiverId === userId && (
                          <Badge variant="default" className="text-xs">New</Badge>
                        )}
                      </div>
                      <p className="text-xs text-gray-600">{new Date(message.timestamp).toLocaleString()}</p>
                    </div>
                  </div>
                </div>
                <h3 className="text-sm mb-1">{message.subject}</h3>
                {selectedMessage === message.id && (
                  <div className="mt-3 pt-3 border-t">
                    <p className="text-sm text-gray-700">{message.content}</p>
                    <div className="flex gap-2 mt-4">
                      <Button size="sm">Reply</Button>
                      <Button size="sm" variant="outline">Forward</Button>
                    </div>
                  </div>
                )}
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
