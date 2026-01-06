import { useState, useEffect, useCallback, useRef } from 'react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from './ui/card';
import { Button } from './ui/button';
import { Input } from './ui/input';
import { Label } from './ui/label';
import { Textarea } from './ui/textarea';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from './ui/dialog';
import { Badge } from './ui/badge';
import { Plus, Send, Mail, MailOpen, Loader2, RefreshCw, ChevronDown, ChevronUp, Paperclip, X, FileText, Image as ImageIcon, Download, Eye, ZoomIn, ZoomOut, Trash2 } from 'lucide-react';
import { api, MessageDTO, ConversationDTO, SendMessageRequest, MessageAttachmentDTO, API_BASE_URL } from '../lib/api';

interface MessagingCenterProps {
  userEmail: string;
  userRole: 'tenant' | 'landlord' | 'property-manager';
}

const POLL_INTERVAL = 5000; // 5 seconds
const MESSAGES_PER_PAGE = 10;

// Preview modal state type
interface PreviewState {
  isOpen: boolean;
  attachment: MessageAttachmentDTO | null;
  zoom: number;
}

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
  const [selectedFiles, setSelectedFiles] = useState<File[]>([]);
  const fileInputRef = useRef<HTMLInputElement>(null);
  
  // Preview modal state
  const [preview, setPreview] = useState<PreviewState>({
    isOpen: false,
    attachment: null,
    zoom: 100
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
      // Use the new endpoint that supports attachments
      await api.messages.sendWithAttachments(
        userEmail,
        newMessage.receiverEmail,
        newMessage.subject,
        newMessage.content,
        selectedFiles.length > 0 ? selectedFiles : undefined
      );
      
      // Refresh messages
      const updatedMessages = await api.messages.getAll(userEmail);
      setMessages(updatedMessages);
      
      setShowNewMessage(false);
      setNewMessage({ receiverEmail: '', subject: '', content: '' });
      setSelectedFiles([]);
    } catch (err) {
      console.error('Failed to send message:', err);
      setError('Failed to send message. Please try again.');
    } finally {
      setSending(false);
    }
  };

  const handleFileSelect = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = e.target.files;
    if (files) {
      const fileArray = Array.from(files);
      // Validate file size (max 10MB each)
      const validFiles = fileArray.filter(file => file.size <= 10 * 1024 * 1024);
      if (validFiles.length !== fileArray.length) {
        setError('Some files exceeded 10MB limit and were not added.');
      }
      setSelectedFiles(prev => [...prev, ...validFiles]);
    }
    // Reset input so same file can be selected again
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
    }
  };

  const removeFile = (index: number) => {
    setSelectedFiles(prev => prev.filter((_, i) => i !== index));
  };

  const formatFileSize = (bytes: number): string => {
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
  };

  const isImageFile = (file: File | MessageAttachmentDTO): boolean => {
    if ('type' in file && typeof file.type === 'string') {
      return file.type.startsWith('image/');
    }
    if ('fileType' in file) {
      return file.fileType?.startsWith('image/') || false;
    }
    if ('isImage' in file) {
      return file.isImage;
    }
    return false;
  };

  // Check if file is a PDF (can be previewed in iframe)
  const isPdfFile = (attachment: MessageAttachmentDTO): boolean => {
    return attachment.fileType === 'application/pdf';
  };

  // Check if file can be previewed (images and PDFs)
  const canPreview = (attachment: MessageAttachmentDTO): boolean => {
    return isImageFile(attachment) || isPdfFile(attachment);
  };

  // Open preview modal
  const openPreview = (attachment: MessageAttachmentDTO) => {
    setPreview({
      isOpen: true,
      attachment,
      zoom: 100
    });
  };

  // Close preview modal
  const closePreview = () => {
    setPreview({
      isOpen: false,
      attachment: null,
      zoom: 100
    });
  };

  // Zoom controls for image preview
  const handleZoomIn = () => {
    setPreview(prev => ({ ...prev, zoom: Math.min(prev.zoom + 25, 200) }));
  };

  const handleZoomOut = () => {
    setPreview(prev => ({ ...prev, zoom: Math.max(prev.zoom - 25, 50) }));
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
                  
                  {/* File Attachments Section */}
                  <div className="grid gap-2">
                    <Label>Attachments</Label>
                    <div className="flex items-center gap-2">
                      <input
                        ref={fileInputRef}
                        type="file"
                        multiple
                        accept="image/*,.pdf,.doc,.docx,.xls,.xlsx,.txt,.csv"
                        onChange={handleFileSelect}
                        className="hidden"
                        id="file-upload"
                      />
                      <Button
                        type="button"
                        variant="outline"
                        size="sm"
                        onClick={() => fileInputRef.current?.click()}
                      >
                        <Paperclip className="w-4 h-4 mr-2" />
                        Add Files
                      </Button>
                      <span className="text-xs text-gray-500">
                        Images & documents (max 10MB each)
                      </span>
                    </div>
                    
                    {/* Selected Files Preview */}
                    {selectedFiles.length > 0 && (
                      <div className="mt-2 space-y-2">
                        {selectedFiles.map((file, index) => (
                          <div
                            key={index}
                            className="flex items-center justify-between p-2 bg-gray-50 rounded-lg"
                          >
                            <div className="flex items-center gap-2">
                              {isImageFile(file) ? (
                                <ImageIcon className="w-4 h-4 text-blue-500" />
                              ) : (
                                <FileText className="w-4 h-4 text-gray-500" />
                              )}
                              <span className="text-sm truncate max-w-[200px]">{file.name}</span>
                              <span className="text-xs text-gray-400">
                                ({formatFileSize(file.size)})
                              </span>
                            </div>
                            <Button
                              type="button"
                              variant="ghost"
                              size="sm"
                              onClick={() => removeFile(index)}
                            >
                              <X className="w-4 h-4" />
                            </Button>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                </div>
                <div className="flex justify-end gap-3">
                  <Button variant="outline" onClick={() => {
                    setShowNewMessage(false);
                    setSelectedFiles([]);
                  }}>Cancel</Button>
                  <Button onClick={handleSendMessage} disabled={sending}>
                    {sending ? (
                      <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                    ) : (
                      <Send className="w-4 h-4 mr-2" />
                    )}
                    {sending ? 'Sending...' : 'Send'}
                    {selectedFiles.length > 0 && ` (${selectedFiles.length} files)`}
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
                    {/* Show attachment indicator */}
                    {message.attachments && message.attachments.length > 0 && (
                      <div className="flex items-center gap-1 text-xs text-gray-500 mt-1">
                        <Paperclip className="w-3 h-3" />
                        <span>{message.attachments.length} attachment{message.attachments.length > 1 ? 's' : ''}</span>
                      </div>
                    )}
                    {selectedMessage === message.messageId && (
                      <div className="mt-3 pt-3 border-t">
                        <p className="text-sm text-gray-700 whitespace-pre-wrap">{message.messageBody}</p>
                        
                        {/* Display Attachments - Inline Preview by Default */}
                        {message.attachments && message.attachments.length > 0 && (
                          <div className="mt-4">
                            <h4 className="text-sm font-medium mb-2">Attachments:</h4>
                            <div className="space-y-3">
                              {message.attachments.map((attachment) => (
                                <div
                                  key={attachment.attachmentId}
                                  className="border rounded-lg p-3 bg-gray-50"
                                >
                                  {/* Image Preview - Show Inline by Default */}
                                  {(attachment.isImage || /\.(jpg|jpeg|png|gif|webp|bmp)$/i.test(attachment.fileName)) ? (
                                    <div className="space-y-2">
                                      <img
                                        src={`${API_BASE_URL}${attachment.filePath}`}
                                        alt={attachment.fileName}
                                        className="max-w-full max-h-96 rounded cursor-pointer hover:opacity-90 transition-opacity"
                                        onClick={(e) => {
                                          e.stopPropagation();
                                          openPreview(attachment);
                                        }}
                                      />
                                      <div className="flex items-center justify-between">
                                        <p className="text-xs text-gray-500">{attachment.fileName} ({formatFileSize(attachment.fileSize)})</p>
                                        <div className="flex items-center gap-2">
                                          <button
                                            className="flex items-center gap-1 text-xs text-green-600 hover:text-green-800"
                                            onClick={(e) => {
                                              e.stopPropagation();
                                              openPreview(attachment);
                                            }}
                                          >
                                            <ZoomIn className="w-3 h-3" />
                                            Expand
                                          </button>
                                          <a
                                            href={`${API_BASE_URL}${attachment.filePath}`}
                                            download={attachment.fileName}
                                            className="flex items-center gap-1 text-xs text-blue-600 hover:text-blue-800"
                                            onClick={(e) => e.stopPropagation()}
                                          >
                                            <Download className="w-3 h-3" />
                                            Download
                                          </a>
                                        </div>
                                      </div>
                                    </div>
                                  ) : isPdfFile(attachment) ? (
                                    /* PDF - Show as file with download */
                                    <div className="flex items-center gap-3">
                                      <FileText className="w-10 h-10 text-red-500 flex-shrink-0" />
                                      <div className="flex-1 min-w-0">
                                        <p className="text-sm font-medium truncate">{attachment.fileName}</p>
                                        <p className="text-xs text-gray-400">{formatFileSize(attachment.fileSize)}</p>
                                      </div>
                                      <a
                                        href={`${API_BASE_URL}${attachment.filePath}`}
                                        download={attachment.fileName}
                                        className="flex items-center gap-1 px-3 py-1.5 bg-blue-600 text-white text-xs rounded hover:bg-blue-700"
                                        onClick={(e) => e.stopPropagation()}
                                      >
                                        <Download className="w-3 h-3" />
                                        Download
                                      </a>
                                    </div>
                                  ) : (
                                    /* Other Files - Download Only */
                                    <div className="flex items-center gap-3">
                                      <FileText className="w-10 h-10 text-gray-400 flex-shrink-0" />
                                      <div className="flex-1 min-w-0">
                                        <p className="text-sm font-medium truncate">{attachment.fileName}</p>
                                        <p className="text-xs text-gray-400">{formatFileSize(attachment.fileSize)}</p>
                                      </div>
                                      <a
                                        href={`${API_BASE_URL}${attachment.filePath}`}
                                        download={attachment.fileName}
                                        className="flex items-center gap-1 px-3 py-1.5 bg-blue-600 text-white text-xs rounded hover:bg-blue-700"
                                        onClick={(e) => e.stopPropagation()}
                                      >
                                        <Download className="w-3 h-3" />
                                        Download
                                      </a>
                                    </div>
                                  )}
                                </div>
                              ))}
                            </div>
                          </div>
                        )}
                        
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
                              setSelectedFiles([]);
                              setShowNewMessage(true);
                            }}
                          >
                            Reply
                          </Button>
                          <Button 
                            size="sm" 
                            variant="destructive"
                            onClick={async (e) => {
                              e.stopPropagation();
                              if (confirm('Are you sure you want to delete this message? This action cannot be undone.')) {
                                try {
                                  await api.messages.delete(message.messageId, userEmail);
                                  // Remove message from local state
                                  setMessages(prev => prev.filter(m => m.messageId !== message.messageId));
                                  setSelectedMessage(null);
                                } catch (error) {
                                  console.error('Failed to delete message:', error);
                                  alert('Failed to delete message. Please try again.');
                                }
                              }
                            }}
                          >
                            <Trash2 className="w-4 h-4 mr-1" />
                            Delete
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

      {/* Attachment Preview Modal */}
      <Dialog open={preview.isOpen} onOpenChange={(open) => !open && closePreview()}>
        <DialogContent className="max-w-4xl max-h-[90vh] overflow-hidden flex flex-col">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              {preview.attachment?.isImage ? (
                <ImageIcon className="w-5 h-5" />
              ) : (
                <FileText className="w-5 h-5" />
              )}
              {preview.attachment?.fileName}
            </DialogTitle>
            <DialogDescription>
              {preview.attachment && formatFileSize(preview.attachment.fileSize)}
            </DialogDescription>
          </DialogHeader>
          
          <div className="flex-1 overflow-auto min-h-0">
            {preview.attachment && (
              <>
                {/* Image Preview */}
                {preview.attachment.isImage && (
                  <div className="flex flex-col items-center">
                    {/* Zoom Controls */}
                    <div className="flex items-center gap-2 mb-4 sticky top-0 bg-white py-2 z-10">
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={handleZoomOut}
                        disabled={preview.zoom <= 50}
                      >
                        <ZoomOut className="w-4 h-4" />
                      </Button>
                      <span className="text-sm font-medium w-16 text-center">{preview.zoom}%</span>
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={handleZoomIn}
                        disabled={preview.zoom >= 200}
                      >
                        <ZoomIn className="w-4 h-4" />
                      </Button>
                    </div>
                    <div className="overflow-auto max-h-[60vh]">
                      <img
                        src={`${API_BASE_URL}${preview.attachment.filePath}`}
                        alt={preview.attachment.fileName}
                        style={{ 
                          width: `${preview.zoom}%`,
                          maxWidth: 'none'
                        }}
                        className="transition-all duration-200"
                      />
                    </div>
                  </div>
                )}

                {/* PDF Preview */}
                {isPdfFile(preview.attachment) && (
                  <iframe
                    src={`${API_BASE_URL}${preview.attachment.filePath}`}
                    className="w-full h-[70vh] border-0 rounded"
                    title={preview.attachment.fileName}
                  />
                )}

                {/* Other document types - show message */}
                {!preview.attachment.isImage && !isPdfFile(preview.attachment) && (
                  <div className="flex flex-col items-center justify-center py-12 text-gray-500">
                    <FileText className="w-16 h-16 mb-4" />
                    <p className="text-lg font-medium">Preview not available</p>
                    <p className="text-sm">This file type cannot be previewed. Please download to view.</p>
                  </div>
                )}
              </>
            )}
          </div>

          {/* Action buttons */}
          <div className="flex justify-end gap-2 pt-4 border-t">
            <Button variant="outline" onClick={closePreview}>
              Close
            </Button>
            {preview.attachment && (
              <a
                href={`${API_BASE_URL}${preview.attachment.filePath}`}
                download={preview.attachment.fileName}
              >
                <Button>
                  <Download className="w-4 h-4 mr-2" />
                  Download
                </Button>
              </a>
            )}
          </div>
        </DialogContent>
      </Dialog>
    </div>
  );
}
