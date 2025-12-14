/**
 * =============================================================================
 * FLOATING CHATBOX COMPONENT
 * =============================================================================
 * 
 * A floating chat widget that appears in the bottom-right corner of every page.
 * Allows users to quickly view and send messages without navigating away.
 * 
 * =============================================================================
 */

import { useState, useEffect, useRef } from 'react';
import { MessageSquare, X, Send, ChevronDown, Loader2, Bell } from 'lucide-react';
import { Button } from './ui/button';
import { Input } from './ui/input';
import { api, MessageDTO, ConversationDTO, SendMessageRequest } from '../lib/api';
import { pollingService } from '../lib/websocket';

interface FloatingChatboxProps {
  userEmail: string;
  userName: string;
}

export function FloatingChatbox({ userEmail, userName }: FloatingChatboxProps) {
  const [isOpen, setIsOpen] = useState(false);
  const [conversations, setConversations] = useState<ConversationDTO[]>([]);
  const [selectedPartner, setSelectedPartner] = useState<ConversationDTO | null>(null);
  const [messages, setMessages] = useState<MessageDTO[]>([]);
  const [newMessage, setNewMessage] = useState('');
  const [loading, setLoading] = useState(false);
  const [sending, setSending] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);
  const messagesEndRef = useRef<HTMLDivElement>(null);

  // Scroll to bottom of messages
  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  // Fetch conversations and unread count
  const fetchData = async () => {
    if (!userEmail) return;
    
    try {
      const [convos, unreadData] = await Promise.all([
        api.messages.getConversations(userEmail),
        api.messages.getUnreadCount(userEmail)
      ]);
      setConversations(convos);
      setUnreadCount(unreadData.unreadCount);
    } catch (error) {
      console.error('Failed to fetch chat data:', error);
    }
  };

  // Initial fetch and set up polling
  useEffect(() => {
    if (!userEmail) return;

    fetchData();

    // Set up polling for real-time updates
    const unsubscribe = pollingService.subscribe((data) => {
      if (data.type === 'messages') {
        fetchData();
        // If in a conversation, refresh messages
        if (selectedPartner) {
          fetchMessages(selectedPartner.partnerEmail);
        }
      }
    });

    // Start polling
    pollingService.start(userEmail, async () => {
      const convos = await api.messages.getConversations(userEmail);
      return convos;
    });

    return () => {
      unsubscribe();
      pollingService.stop();
    };
  }, [userEmail]);

  // Fetch messages for a conversation
  const fetchMessages = async (partnerEmail: string) => {
    if (!userEmail) return;
    
    setLoading(true);
    try {
      const msgs = await api.messages.getConversation(userEmail, partnerEmail);
      setMessages(msgs);
      // Mark as read
      await api.messages.markConversationAsRead(userEmail, partnerEmail);
      // Refresh unread count
      const unreadData = await api.messages.getUnreadCount(userEmail);
      setUnreadCount(unreadData.unreadCount);
    } catch (error) {
      console.error('Failed to fetch messages:', error);
    } finally {
      setLoading(false);
    }
  };

  // Handle selecting a conversation
  const handleSelectConversation = (conv: ConversationDTO) => {
    setSelectedPartner(conv);
    fetchMessages(conv.partnerEmail);
  };

  // Handle sending a message
  const handleSend = async () => {
    if (!newMessage.trim() || !selectedPartner) return;

    setSending(true);
    try {
      const request: SendMessageRequest = {
        receiverEmail: selectedPartner.partnerEmail,
        subject: 'Chat',
        messageBody: newMessage
      };
      
      await api.messages.send(userEmail, request);
      setNewMessage('');
      
      // Refresh messages
      await fetchMessages(selectedPartner.partnerEmail);
    } catch (error) {
      console.error('Failed to send message:', error);
    } finally {
      setSending(false);
    }
  };

  // Handle going back to conversation list
  const handleBack = () => {
    setSelectedPartner(null);
    setMessages([]);
    fetchData();
  };

  return (
    <div 
      className="fixed bottom-4 right-4" 
      style={{ zIndex: 9999 }}
    >
      {/* Chat Toggle Button */}
      {!isOpen && (
        <button
          onClick={() => setIsOpen(true)}
          className="w-14 h-14 rounded-full shadow-lg bg-blue-600 hover:bg-blue-700 relative flex items-center justify-center text-white"
          style={{ zIndex: 9999 }}
        >
          <MessageSquare className="w-6 h-6" />
          {unreadCount > 0 && (
            <span className="absolute -top-1 -right-1 bg-red-500 text-white text-xs w-5 h-5 rounded-full flex items-center justify-center">
              {unreadCount > 9 ? '9+' : unreadCount}
            </span>
          )}
        </button>
      )}

      {/* Chat Window */}
      {isOpen && (
        <div 
          className="w-80 sm:w-96 h-[500px] bg-white rounded-lg shadow-2xl flex flex-col border border-gray-200 overflow-hidden"
          style={{ zIndex: 9999 }}
        >
          {/* Header */}
          <div className="bg-blue-600 text-white p-4 flex items-center justify-between">
            <div className="flex items-center gap-2">
              {selectedPartner && (
                <button
                  onClick={handleBack}
                  className="hover:bg-blue-700 p-1 rounded"
                >
                  <ChevronDown className="w-5 h-5 rotate-90" />
                </button>
              )}
              <MessageSquare className="w-5 h-5" />
              <span className="font-semibold">
                {selectedPartner ? selectedPartner.partnerName : 'Messages'}
              </span>
            </div>
            <button
              onClick={() => setIsOpen(false)}
              className="hover:bg-blue-700 p-1 rounded"
            >
              <X className="w-5 h-5" />
            </button>
          </div>

          {/* Content */}
          <div className="flex-1 overflow-y-auto">
            {!selectedPartner ? (
              // Conversation List
              <div className="divide-y">
                {conversations.length === 0 ? (
                  <div className="p-4 text-center text-gray-500">
                    <MessageSquare className="w-8 h-8 mx-auto mb-2 text-gray-400" />
                    <p>No conversations yet</p>
                  </div>
                ) : (
                  conversations.map((conv) => (
                    <button
                      key={conv.partnerEmail}
                      onClick={() => handleSelectConversation(conv)}
                      className="w-full p-3 text-left hover:bg-gray-50 flex items-start gap-3"
                    >
                      <div className="w-10 h-10 bg-blue-100 rounded-full flex items-center justify-center flex-shrink-0">
                        <span className="text-blue-600 font-semibold">
                          {conv.partnerName.charAt(0).toUpperCase()}
                        </span>
                      </div>
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center justify-between">
                          <span className="font-medium truncate">{conv.partnerName}</span>
                          {conv.hasUnread && (
                            <span className="bg-blue-600 text-white text-xs px-1.5 py-0.5 rounded-full">
                              {conv.unreadCount}
                            </span>
                          )}
                        </div>
                        <p className="text-sm text-gray-600 truncate">{conv.lastMessagePreview}</p>
                        <p className="text-xs text-gray-400">
                          {new Date(conv.lastMessageAt).toLocaleDateString()}
                        </p>
                      </div>
                    </button>
                  ))
                )}
              </div>
            ) : (
              // Message Thread
              <div className="p-3 space-y-3">
                {loading ? (
                  <div className="flex justify-center py-8">
                    <Loader2 className="w-6 h-6 animate-spin text-blue-600" />
                  </div>
                ) : messages.length === 0 ? (
                  <div className="text-center text-gray-500 py-8">
                    <p>No messages yet</p>
                    <p className="text-sm">Start the conversation!</p>
                  </div>
                ) : (
                  messages.map((msg) => {
                    const isSent = msg.senderEmail === userEmail;
                    return (
                      <div
                        key={msg.messageId}
                        className={`flex ${isSent ? 'justify-end' : 'justify-start'}`}
                      >
                        <div
                          className={`max-w-[80%] rounded-lg px-3 py-2 ${
                            isSent
                              ? 'bg-blue-600 text-white'
                              : 'bg-gray-100 text-gray-800'
                          }`}
                        >
                          <p className="text-sm">{msg.messageBody}</p>
                          <p
                            className={`text-xs mt-1 ${
                              isSent ? 'text-blue-100' : 'text-gray-500'
                            }`}
                          >
                            {new Date(msg.sentAt).toLocaleTimeString([], {
                              hour: '2-digit',
                              minute: '2-digit'
                            })}
                          </p>
                        </div>
                      </div>
                    );
                  })
                )}
                <div ref={messagesEndRef} />
              </div>
            )}
          </div>

          {/* Message Input (only show when in conversation) */}
          {selectedPartner && (
            <div className="p-3 border-t bg-gray-50">
              <div className="flex gap-2">
                <Input
                  value={newMessage}
                  onChange={(e) => setNewMessage(e.target.value)}
                  placeholder="Type a message..."
                  className="flex-1"
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' && !e.shiftKey) {
                      e.preventDefault();
                      handleSend();
                    }
                  }}
                />
                <Button
                  onClick={handleSend}
                  disabled={sending || !newMessage.trim()}
                  size="icon"
                >
                  {sending ? (
                    <Loader2 className="w-4 h-4 animate-spin" />
                  ) : (
                    <Send className="w-4 h-4" />
                  )}
                </Button>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
