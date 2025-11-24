import { useState } from 'react';
import { Send, MessageSquare } from 'lucide-react';
import { Card } from '../ui/card';
import { Button } from '../ui/button';
import { Textarea } from '../ui/textarea';
import { mockMessages } from '../../lib/mockData';

interface MessagesProps {
  userId: string;
  userName: string;
}

export function Messages({ userId, userName }: MessagesProps) {
  const [newMessage, setNewMessage] = useState('');
  
  // Get all messages for this user
  const userMessages = mockMessages.filter(
    m => m.senderId === userId || m.receiverId === userId
  ).sort((a, b) => new Date(a.timestamp).getTime() - new Date(b.timestamp).getTime());

  const handleSend = () => {
    if (newMessage.trim()) {
      // In a real app, this would send to backend
      console.log('Sending message:', newMessage);
      setNewMessage('');
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-3xl mb-2">Messages</h2>
        <p className="text-gray-600">Communicate with your landlord and property manager</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Conversations List */}
        <Card className="p-4 lg:col-span-1">
          <h3 className="text-lg mb-4">Conversations</h3>
          <div className="space-y-2">
            <button className="w-full p-3 text-left hover:bg-gray-50 rounded-lg border border-blue-200 bg-blue-50">
              <p className="mb-1">Sarah Landlord</p>
              <p className="text-sm text-gray-600 truncate">They should arrive between...</p>
            </button>
            <button className="w-full p-3 text-left hover:bg-gray-50 rounded-lg">
              <p className="mb-1">Mike Manager</p>
              <p className="text-sm text-gray-600 truncate">Maintenance scheduled</p>
            </button>
          </div>
        </Card>

        {/* Message Thread */}
        <Card className="p-6 lg:col-span-2 flex flex-col" style={{ height: '600px' }}>
          <div className="border-b pb-4 mb-4">
            <h3 className="text-lg">Sarah Landlord</h3>
            <p className="text-sm text-gray-600">Landlord</p>
          </div>

          {/* Messages */}
          <div className="flex-1 overflow-y-auto space-y-4 mb-4">
            {userMessages.length > 0 ? (
              userMessages.map(message => {
                const isSent = message.senderId === userId;
                return (
                  <div key={message.id} className={`flex ${isSent ? 'justify-end' : 'justify-start'}`}>
                    <div className={`max-w-[70%] ${isSent ? 'bg-blue-600 text-white' : 'bg-gray-100'} rounded-lg p-3`}>
                      {!isSent && (
                        <p className="text-sm mb-1">{message.senderName}</p>
                      )}
                      <p className="text-sm">{message.content}</p>
                      <p className={`text-xs mt-1 ${isSent ? 'text-blue-100' : 'text-gray-500'}`}>
                        {new Date(message.timestamp).toLocaleTimeString([], { 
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
              <Button onClick={handleSend} className="self-end">
                <Send className="w-4 h-4" />
              </Button>
            </div>
            <p className="text-xs text-gray-500 mt-2">Press Enter to send, Shift+Enter for new line</p>
          </div>
        </Card>
      </div>
    </div>
  );
}
