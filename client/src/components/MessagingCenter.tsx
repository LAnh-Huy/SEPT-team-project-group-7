import { useState, useEffect, useCallback } from 'react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Button } from './ui/button';
import { Input } from './ui/input';
import { Label } from './ui/label';
import { Textarea } from './ui/textarea';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from './ui/dialog';
import { Badge } from './ui/badge';
import { Plus, Send, Mail, MailOpen, Loader2, RefreshCw, ChevronDown, ChevronUp } from 'lucide-react';
import { api, MessageDTO, ConversationDTO, SendMessageRequest } from '../lib/api';

interface MessagingCenterProps {
  userEmail: string;
  userRole: 'tenant' | 'landlord' | 'property-manager';
}

const POLL_INTERVAL = 5000; // 5 seconds
const MESSAGES_PER_PAGE = 10;

export function MessagingCenter({ userEmail, userRole }: MessagingCenterProps) {
  const [showNewMessage, setShowNewMessage] = useState(false);
  const [selectedMessage, setSelectedMessage] = useState<number | null>(null);
  const [messages, setMessages] = useState<MessageDTO[]>([]);
  const [conversations, setConversations] = useState<ConversationDTO[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [loading, setLoading] = useState(true);
  const [sending, setSending] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [visibleCount, setVisibleCount] = useState(MESSAGES_PER_PAGE);
  const [newMessage, setNewMessage] = useState({
    receiverEmail: '',
    subject: '',
    content: ''
  });

  // Fetch messages function (memoized for polling)
  const fetchData = useCallback(async (showLoading = false) => {
    if (!userEmail) return;
    
    if (showLoading) setLoading(true);
    setError(null);
    try {
      const [allMessages, unreadData] = await Promise.all([
        api.messages.getAll(userEmail),
        api.messages.getUnreadCount(userEmail)
      ]);
      setMessages(allMessages);
      setUnreadCount(unreadData.unreadCount);
    } catch (err: any) {
      console.error('Failed to fetch messages:', err);
      let errorMsg = 'Failed to load messages. Please try again.';
      if (err && err.message && err.message.includes('User not found')) {
        errorMsg = `No user found for email: ${userEmail}. Please check your login or contact support.`;
      }
      if (showLoading) setError(errorMsg);
    } finally {
      if (showLoading) setLoading(false);
    }
  }, [userEmail]);

  // Initial fetch and set up polling for real-time updates
  useEffect(() => {
    fetchData(true);

    // Set up polling interval
    const pollInterval = setInterval(() => {
      fetchData(false);
    }, POLL_INTERVAL);

    return () => clearInterval(pollInterval);
  }, [fetchData]);

  const handleSendMessage = async () => {
    if (!newMessage.receiverEmail || !newMessage.subject || !newMessage.content) {
      return;
    }

    setSending(true);
    try {
      const request: SendMessageRequest = {
        receiverEmail: newMessage.receiverEmail,
        subject: newMessage.subject,
        messageBody: newMessage.content
      };
      
      await api.messages.send(userEmail, request);
      
      // Refresh messages
      const updatedMessages = await api.messages.getAll(userEmail);
      setMessages(updatedMessages);
      
      setShowNewMessage(false);
      setNewMessage({ receiverEmail: '', subject: '', content: '' });
    } catch (err) {
      console.error('Failed to send message:', err);
      setError('Failed to send message. Please try again.');
    } finally {
      setSending(false);
    }
  };

  const handleMarkAsRead = async (messageId: number) => {
    try {
      await api.messages.markAsRead(messageId, userEmail);
      // Update local state
      setMessages(prev => prev.map(m => 
        m.messageId === messageId ? { ...m, isRead: true } : m
      ));
      const unreadData = await api.messages.getUnreadCount(userEmail);
      setUnreadCount(unreadData.unreadCount);
    } catch (err) {
      console.error('Failed to mark as read:', err);
    }
  };

  const handleSelectMessage = async (messageId: number) => {
    if (selectedMessage === messageId) {
      setSelectedMessage(null);
    } else {
      setSelectedMessage(messageId);
      // Mark as read if this is a received unread message
      const message = messages.find(m => m.messageId === messageId);
      if (message && !message.isRead && message.receiverEmail === userEmail) {
        await handleMarkAsRead(messageId);
      }
    }
  };

  return (
    <div className="space-y-6">
      {error && (
        <div className="bg-red-50 text-red-600 p-4 rounded-lg">
          {error}
        </div>
      )}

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
            <p className="text-3xl">{messages.length}</p>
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
                    <Label htmlFor="receiverEmail">Recipient Email</Label>
                    <Input
                      id="receiverEmail"
                      type="email"
                      value={newMessage.receiverEmail}
                      onChange={(e) => setNewMessage({ ...newMessage, receiverEmail: e.target.value })}
                      placeholder="Enter recipient email address"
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
                  <Button onClick={handleSendMessage} disabled={sending}>
                    {sending ? (
                      <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                    ) : (
                      <Send className="w-4 h-4 mr-2" />
                    )}
                    {sending ? 'Sending...' : 'Send'}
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
          {loading ? (
            <div className="flex items-center justify-center py-8">
              <Loader2 className="w-8 h-8 animate-spin text-blue-600" />
            </div>
          ) : messages.length === 0 ? (
            <div className="text-center py-8 text-gray-500">
              No messages yet. Start a conversation by clicking "New Message".
            </div>
          ) : (
            <>
              <div className="space-y-2">
                {messages.slice(0, visibleCount).map((message) => (
                  <div
                    key={message.messageId}
                    className={`p-4 border rounded-lg cursor-pointer transition-colors ${
                      selectedMessage === message.messageId ? 'bg-blue-50 border-blue-200' : 'hover:bg-gray-50'
                    } ${!message.isRead && message.receiverEmail === userEmail ? 'border-l-4 border-l-blue-500' : ''}`}
                    onClick={() => handleSelectMessage(message.messageId)}
                  >
                    <div className="flex items-start justify-between mb-2">
                      <div className="flex items-center gap-3">
                        {!message.isRead && message.receiverEmail === userEmail ? (
                          <Mail className="w-5 h-5 text-blue-600" />
                        ) : (
                          <MailOpen className="w-5 h-5 text-gray-400" />
                        )}
                        <div>
                          <div className="flex items-center gap-2">
                            <span className="text-sm">
                              {message.senderEmail === userEmail ? `To: ${message.receiverName}` : `From: ${message.senderName}`}
                            </span>
                            {!message.isRead && message.receiverEmail === userEmail && (
                              <Badge variant="default" className="text-xs">New</Badge>
                            )}
                          </div>
                          <p className="text-xs text-gray-600">{new Date(message.sentAt).toLocaleString()}</p>
                        </div>
                      </div>
                    </div>
                    <h3 className="text-sm mb-1">{message.subject}</h3>
                    {selectedMessage === message.messageId && (
                      <div className="mt-3 pt-3 border-t">
                        <p className="text-sm text-gray-700">{message.messageBody}</p>
                        <div className="flex gap-2 mt-4">
                          <Button 
                            size="sm" 
                            onClick={(e) => {
                              e.stopPropagation();
                              setNewMessage({
                                receiverEmail: message.senderEmail,
                                subject: `Re: ${message.subject}`,
                                content: ''
                              });
                              setShowNewMessage(true);
                            }}
                          >
                            Reply
                          </Button>
                        </div>
                      </div>
                    )}
                  </div>
                ))}
              </div>

              {/* Lazy Loading Controls */}
              {messages.length > MESSAGES_PER_PAGE && (
                <div className="flex justify-center gap-4 mt-6">
                  {visibleCount < messages.length && (
                    <Button 
                      variant="outline" 
                      onClick={() => setVisibleCount(prev => Math.min(prev + MESSAGES_PER_PAGE, messages.length))}
                    >
                      <ChevronDown className="w-4 h-4 mr-2" />
                      View More ({messages.length - visibleCount} remaining)
                    </Button>
                  )}
                  {visibleCount > MESSAGES_PER_PAGE && (
                    <Button 
                      variant="outline" 
                      onClick={() => setVisibleCount(MESSAGES_PER_PAGE)}
                    >
                      <ChevronUp className="w-4 h-4 mr-2" />
                      Show Less
                    </Button>
                  )}
                </div>
              )}
            </>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
