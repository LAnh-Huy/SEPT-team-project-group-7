import { useState, useEffect, useCallback } from 'react';
import { Send, MessageSquare, Loader2 } from 'lucide-react';
import { Card } from '../ui/card';
import { Button } from '../ui/button';
import { Textarea } from '../ui/textarea';
import { api, MessageDTO, ConversationDTO, SendMessageRequest } from '../../lib/api';

interface MessagesProps {
  userEmail: string;
  userName: string;
}

const POLL_INTERVAL = 5000; // 5 seconds

export function Messages({ userEmail, userName }: MessagesProps) {
  const [newMessage, setNewMessage] = useState('');
  const [conversations, setConversations] = useState<ConversationDTO[]>([]);
  const [selectedPartnerEmail, setSelectedPartnerEmail] = useState<string | null>(null);
  const [messages, setMessages] = useState<MessageDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [loadingMessages, setLoadingMessages] = useState(false);
  const [sending, setSending] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Fetch conversations (memoized for polling)
  const fetchConversations = useCallback(async (showLoading = false) => {
    if (!userEmail) return;
    
    if (showLoading) setLoading(true);
    try {
      const data = await api.messages.getConversations(userEmail);
      setConversations(data);
      // Select the first conversation by default
      if (data.length > 0 && !selectedPartnerEmail) {
        setSelectedPartnerEmail(data[0].partnerEmail);
      }
    } catch (err) {
      console.error('Failed to fetch conversations:', err);
      if (showLoading) setError('Failed to load conversations.');
    } finally {
      if (showLoading) setLoading(false);
    }
  }, [userEmail, selectedPartnerEmail]);

  // Fetch messages for selected conversation (memoized for polling)
  const fetchMessages = useCallback(async (showLoading = false) => {
    if (!selectedPartnerEmail || !userEmail) return;
    
    if (showLoading) setLoadingMessages(true);
    try {
      const data = await api.messages.getConversation(userEmail, selectedPartnerEmail);
      setMessages(data);
    } catch (err) {
      console.error('Failed to fetch messages:', err);
    } finally {
      if (showLoading) setLoadingMessages(false);
    }
  }, [selectedPartnerEmail, userEmail]);

  // Initial fetch
  useEffect(() => {
    fetchConversations(true);
  }, [userEmail]);

  // Fetch messages when conversation selected
  useEffect(() => {
    if (selectedPartnerEmail) {
      setLoadingMessages(true);
      fetchMessages(true).then(() => {
        // Mark as read
        api.messages.markConversationAsRead(userEmail, selectedPartnerEmail);
      });
    }
  }, [selectedPartnerEmail]);

  // Set up polling for real-time updates
  useEffect(() => {
    const pollInterval = setInterval(() => {
      fetchConversations(false);
      if (selectedPartnerEmail) {
        fetchMessages(false);
      }
    }, POLL_INTERVAL);

    return () => clearInterval(pollInterval);
  }, [fetchConversations, fetchMessages, selectedPartnerEmail]);

  const handleSend = async () => {
    if (!newMessage.trim() || !selectedPartnerEmail) return;
    
    setSending(true);
    try {
      const request: SendMessageRequest = {
        receiverEmail: selectedPartnerEmail,
        subject: 'Message',
        messageBody: newMessage
      };
      
      await api.messages.send(userEmail, request);
      setNewMessage('');
      
      // Refresh messages
      const data = await api.messages.getConversation(userEmail, selectedPartnerEmail);
      setMessages(data);
    } catch (err) {
      console.error('Failed to send message:', err);
      setError('Failed to send message.');
    } finally {
      setSending(false);
    }
  };

  const selectedPartner = conversations.find(c => c.partnerEmail === selectedPartnerEmail);

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-3xl mb-2">Messages</h2>
        <p className="text-gray-600">Communicate with your landlord and property manager</p>
      </div>

      {error && (
        <div className="bg-red-50 text-red-600 p-4 rounded-lg">
          {error}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Conversations List */}
        <Card className="p-4 lg:col-span-1">
          <h3 className="text-lg mb-4">Conversations</h3>
          {loading ? (
            <div className="flex justify-center py-8">
              <Loader2 className="w-6 h-6 animate-spin text-blue-600" />
            </div>
          ) : conversations.length === 0 ? (
            <p className="text-gray-500 text-center py-4">No conversations yet</p>
          ) : (
            <div className="space-y-2">
              {conversations.map(conv => (
                <button
                  key={conv.partnerEmail}
                  onClick={() => setSelectedPartnerEmail(conv.partnerEmail)}
                  className={`w-full p-3 text-left hover:bg-gray-50 rounded-lg ${
                    selectedPartnerEmail === conv.partnerEmail 
                      ? 'border border-blue-200 bg-blue-50' 
                      : ''
                  }`}
                >
                  <div className="flex justify-between items-center">
                    <p className="mb-1">{conv.partnerName}</p>
                    {conv.hasUnread && (
                      <span className="bg-blue-600 text-white text-xs px-2 py-1 rounded-full">
                        {conv.unreadCount}
                      </span>
                    )}
                  </div>
                  <p className="text-sm text-gray-600 truncate">{conv.lastMessagePreview}</p>
                  <p className="text-xs text-gray-400 mt-1">
                    {new Date(conv.lastMessageAt).toLocaleDateString()}
                  </p>
                </button>
              ))}
            </div>
          )}
        </Card>

        {/* Message Thread */}
        <Card className="p-6 lg:col-span-2 flex flex-col" style={{ height: '600px' }}>
          {selectedPartner ? (
            <>
              <div className="border-b pb-4 mb-4">
                <h3 className="text-lg">{selectedPartner.partnerName}</h3>
                <p className="text-sm text-gray-600">{selectedPartner.partnerType}</p>
              </div>

              {/* Messages */}
              <div className="flex-1 overflow-y-auto space-y-4 mb-4">
                {loadingMessages ? (
                  <div className="flex justify-center py-8">
                    <Loader2 className="w-6 h-6 animate-spin text-blue-600" />
                  </div>
                ) : messages.length > 0 ? (
                  messages.map(message => {
                    const isSent = message.senderEmail === userEmail;
                    return (
                      <div key={message.messageId} className={`flex ${isSent ? 'justify-end' : 'justify-start'}`}>
                        <div className={`max-w-[70%] ${isSent ? 'bg-blue-600 text-white' : 'bg-gray-100'} rounded-lg p-3`}>
                          {!isSent && (
                            <p className="text-sm mb-1">{message.senderName}</p>
                          )}
                          <p className="text-sm">{message.messageBody}</p>
                          <p className={`text-xs mt-1 ${isSent ? 'text-blue-100' : 'text-gray-500'}`}>
                            {new Date(message.sentAt).toLocaleTimeString([], { 
                              hour: '2-digit', 
                              minute: '2-digit' 
                            })}
                          </p>
                        </div>
                      </div>
                    );
                  })
                ) : (
                  <div className="flex items-center justify-center h-full text-gray-500">
                    <div className="text-center">
                      <MessageSquare className="w-12 h-12 mx-auto mb-3 text-gray-400" />
                      <p>No messages yet</p>
                      <p className="text-sm mt-1">Start a conversation below</p>
                    </div>
                  </div>
                )}
              </div>

              {/* Message Input */}
              <div className="border-t pt-4">
                <div className="flex gap-2">
                  <Textarea
                    value={newMessage}
                    onChange={(e) => setNewMessage(e.target.value)}
                    placeholder="Type your message..."
                    rows={3}
                    onKeyDown={(e) => {
                      if (e.key === 'Enter' && !e.shiftKey) {
                        e.preventDefault();
                        handleSend();
                      }
                    }}
                  />
                  <Button onClick={handleSend} className="self-end" disabled={sending}>
                    {sending ? <Loader2 className="w-4 h-4 animate-spin" /> : <Send className="w-4 h-4" />}
                  </Button>
                </div>
                <p className="text-xs text-gray-500 mt-2">Press Enter to send, Shift+Enter for new line</p>
              </div>
            </>
          ) : (
            <div className="flex items-center justify-center h-full text-gray-500">
              <div className="text-center">
                <MessageSquare className="w-12 h-12 mx-auto mb-3 text-gray-400" />
                <p>Select a conversation to start messaging</p>
              </div>
            </div>
          )}
        </Card>
      </div>
    </div>
  );
}
