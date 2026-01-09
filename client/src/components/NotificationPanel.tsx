import React, { useState, useEffect, useCallback, useRef } from 'react';
import { Bell, Check, CheckCheck, Trash2, Wrench, MessageSquare, CreditCard, FileText, AlertCircle, Loader2, X } from 'lucide-react';
import { api, NotificationDTO } from '../lib/api';
import { Button } from './ui/button';
import { Badge } from './ui/badge';

interface NotificationPanelProps {
  userEmail: string;
  className?: string;
}

/**
 * NotificationPanel Component
 * 
 * A dropdown panel that shows user notifications.
 * Features:
 * - Shows unread count badge on bell icon
 * - Categorizes notifications by type with icons
 * - Allows marking individual or all as read
 * - Allows deleting notifications
 * - Auto-refreshes periodically
 */
export function NotificationPanel({ userEmail, className }: NotificationPanelProps) {
  const [notifications, setNotifications] = useState<NotificationDTO[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [isLoading, setIsLoading] = useState(false);
  const [isOpen, setIsOpen] = useState(false);
  const panelRef = useRef<HTMLDivElement>(null);
  const buttonRef = useRef<HTMLButtonElement>(null);

  // Fetch notifications
  const fetchNotifications = useCallback(async () => {
    if (!userEmail) return;
    
    try {
      setIsLoading(true);
      const data = await api.notifications.getRecent(userEmail, 20);
      setNotifications(data);
      
      const countData = await api.notifications.getUnreadCount(userEmail);
      setUnreadCount(countData.count);
    } catch (error) {
      console.error('Failed to fetch notifications:', error);
    } finally {
      setIsLoading(false);
    }
  }, [userEmail]);

  // Fetch on mount
  useEffect(() => {
    if (userEmail) {
      fetchNotifications();
    }
  }, [userEmail, fetchNotifications]);

  // Refresh when panel opens
  useEffect(() => {
    if (isOpen) {
      fetchNotifications();
    }
  }, [isOpen, fetchNotifications]);

  // Auto-refresh every 30 seconds
  useEffect(() => {
    const interval = setInterval(() => {
      if (userEmail) {
        api.notifications.getUnreadCount(userEmail)
          .then(data => setUnreadCount(data.count))
          .catch(err => console.error('Failed to fetch unread count:', err));
      }
    }, 30000);
    return () => clearInterval(interval);
  }, [userEmail]);

  // Close panel when clicking outside
  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (panelRef.current && !panelRef.current.contains(event.target as Node) &&
          buttonRef.current && !buttonRef.current.contains(event.target as Node)) {
        setIsOpen(false);
      }
    };

    if (isOpen) {
      document.addEventListener('mousedown', handleClickOutside);
    }
    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, [isOpen]);

  // Get panel position - calculate on each render when open
  const getPanelStyle = useCallback(() => {
    if (!buttonRef.current) return { top: 50, right: 16 };
    
    const rect = buttonRef.current.getBoundingClientRect();
    const panelWidth = 320;
    const padding = 16;
    
    // Position panel so its right edge aligns with the button's right edge, shifted left a bit
    let rightPos = window.innerWidth - rect.right - 20; // Shifted 20px to the left
    
    // Make sure panel doesn't go off the left side of the screen
    if (rect.right - panelWidth < padding) {
      rightPos = window.innerWidth - panelWidth - padding;
    }
    
    // Make sure panel doesn't go off the right side
    if (rightPos < padding) {
      rightPos = padding;
    }
    
    return {
      top: rect.bottom + 16, // Increased from 8 to 16 for more space below
      right: rightPos,
      width: panelWidth
    };
  }, []);

  // Mark single notification as read
  const handleMarkAsRead = async (notificationId: number, e: React.MouseEvent) => {
    e.stopPropagation();
    try {
      await api.notifications.markAsRead(notificationId, userEmail);
      setNotifications(prev =>
        prev.map(n =>
          n.notificationId === notificationId
            ? { ...n, isRead: true, readAt: new Date().toISOString() }
            : n
        )
      );
      setUnreadCount(prev => Math.max(0, prev - 1));
    } catch (error) {
      console.error('Failed to mark notification as read:', error);
    }
  };

  // Mark all as read
  const handleMarkAllAsRead = async () => {
    try {
      await api.notifications.markAllAsRead(userEmail);
      setNotifications(prev => prev.map(n => ({ ...n, isRead: true })));
      setUnreadCount(0);
    } catch (error) {
      console.error('Failed to mark all as read:', error);
    }
  };

  // Delete notification
  const handleDelete = async (notificationId: number, e: React.MouseEvent) => {
    e.preventDefault();
    e.stopPropagation();
    try {
      await api.notifications.delete(notificationId, userEmail);
      // Update local state immediately
      setNotifications(prev => {
        const deleted = prev.find(n => n.notificationId === notificationId);
        if (deleted && !deleted.isRead) {
          setUnreadCount(count => Math.max(0, count - 1));
        }
        return prev.filter(n => n.notificationId !== notificationId);
      });
    } catch (error) {
      console.error('Failed to delete notification:', error);
    }
  };

  // Get icon for notification type
  const getNotificationIcon = (type: string) => {
    switch (type) {
      case 'MAINTENANCE_UPDATE':
      case 'MAINTENANCE_REMINDER':
        return <Wrench className="h-4 w-4 text-orange-500" />;
      case 'MESSAGE':
        return <MessageSquare className="h-4 w-4 text-blue-500" />;
      case 'PAYMENT_REMINDER':
      case 'PAYMENT_RECEIVED':
      case 'PAYMENT_DUE':
        return <CreditCard className="h-4 w-4 text-green-500" />;
      case 'LEASE_UPDATE':
      case 'LEASE_EXPIRING':
        return <FileText className="h-4 w-4 text-purple-500" />;
      default:
        return <AlertCircle className="h-4 w-4 text-gray-500" />;
    }
  };

  // Format relative time
  const formatRelativeTime = (dateString: string) => {
    const date = new Date(dateString);
    const now = new Date();
    const diff = now.getTime() - date.getTime();
    
    const minutes = Math.floor(diff / 60000);
    const hours = Math.floor(diff / 3600000);
    const days = Math.floor(diff / 86400000);
    
    if (minutes < 1) return 'Just now';
    if (minutes < 60) return `${minutes}m ago`;
    if (hours < 24) return `${hours}h ago`;
    if (days < 7) return `${days}d ago`;
    return date.toLocaleDateString();
  };

  return (
    <div className={`relative inline-flex ${className || ''}`}>
      {/* Bell Button */}
      <Button
        ref={buttonRef}
        variant="ghost"
        size="icon"
        className="relative h-7 w-7 p-0"
        onClick={() => setIsOpen(!isOpen)}
      >
        <Bell className="h-5 w-5" />
      </Button>
      {unreadCount > 0 && (
        <span 
          className="absolute -top-1.5 -right-1.5 h-4 w-4 flex items-center justify-center text-[9px] font-bold rounded-full pointer-events-none"
          style={{ backgroundColor: '#dc2626', color: 'white' }}
        >
          {unreadCount > 9 ? '9+' : unreadCount}
        </span>
      )}

      {/* Dropdown Panel - Absolute position relative to button */}
      {isOpen && (
          <div 
            ref={panelRef}
            className="absolute top-full right-0 mt-2 bg-white rounded-lg shadow-xl border z-50 overflow-hidden"
            style={{ 
              width: '320px',
              minWidth: '320px'
            }}
          >
          {/* Header - with close button */}
          <div className="flex items-center justify-between px-4 py-2 border-b bg-gray-50 w-full">
            <span className="text-xs text-gray-500">{notifications.length} notifications</span>
            <div className="flex items-center gap-1">
              {unreadCount > 0 && (
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={handleMarkAllAsRead}
                  className="text-xs text-blue-600 hover:text-blue-700 h-6 px-2"
                >
                  <CheckCheck className="h-3 w-3 mr-1" />
                  Mark all read
                </Button>
              )}
              <button
                onClick={() => setIsOpen(false)}
                className="p-1 rounded hover:bg-gray-200 text-gray-500 hover:text-gray-700 transition-colors"
                title="Close"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
          </div>
          
          {/* Notification List - Fixed height to show ~3 items */}
          <div className="max-h-[280px] overflow-y-auto w-full">
            {isLoading && notifications.length === 0 ? (
              <div className="flex items-center justify-center py-8 text-gray-500 w-full">
                <Loader2 className="h-5 w-5 animate-spin mr-2" />
                <span className="text-sm">Loading...</span>
              </div>
            ) : notifications.length === 0 ? (
              <div className="flex flex-col items-center justify-center py-8 text-gray-500 w-full">
                <Bell className="h-8 w-8 mb-2 opacity-20" />
                <p className="text-sm">No notifications</p>
              </div>
            ) : (
              <div className="divide-y">
                {notifications.map((notification) => (
                  <div
                    key={notification.notificationId}
                    className={`px-4 py-3 hover:bg-gray-50 transition-colors ${
                      !notification.isRead ? 'bg-blue-50/50 border-l-2 border-l-blue-500' : ''
                    }`}
                  >
                    <div className="flex gap-3">
                      {/* Icon */}
                      <div className="flex-shrink-0 mt-0.5">
                        {getNotificationIcon(notification.notificationType)}
                      </div>
                      
                      {/* Content */}
                      <div className="flex-1 min-w-0">
                        <div className="flex items-start justify-between gap-2">
                          <p className={`text-sm leading-tight ${!notification.isRead ? 'font-medium text-gray-900' : 'text-gray-700'}`}>
                            {notification.title}
                          </p>
                          <div className="flex items-center gap-1 flex-shrink-0">
                            <span className="text-xs text-gray-400">
                              {formatRelativeTime(notification.createdAt)}
                            </span>
                            {/* Delete button - smaller icon */}
                            <button
                              onClick={async (e) => {
                                e.preventDefault();
                                e.stopPropagation();
                                // Optimistically remove from UI first
                                const wasUnread = !notification.isRead;
                                setNotifications(prev => prev.filter(n => n.notificationId !== notification.notificationId));
                                if (wasUnread) {
                                  setUnreadCount(prev => Math.max(0, prev - 1));
                                }
                                // Then delete from server
                                try {
                                  await api.notifications.delete(notification.notificationId, userEmail);
                                } catch (error) {
                                  console.error('Failed to delete notification:', error);
                                  // Optionally: refetch on error to restore state
                                  fetchNotifications();
                                }
                              }}
                              className="p-0.5 rounded hover:bg-red-100 text-gray-400 hover:text-red-500 transition-colors"
                              title="Delete"
                            >
                              <Trash2 className="h-3 w-3" />
                            </button>
                          </div>
                        </div>
                        <p className="text-xs text-gray-500 mt-0.5 line-clamp-2">
                          {notification.message}
                        </p>
                        
                        {/* Mark as read - only show if unread */}
                        {!notification.isRead && (
                          <button
                            onClick={(e) => handleMarkAsRead(notification.notificationId, e)}
                            className="text-xs text-blue-600 hover:text-blue-700 mt-1 flex items-center gap-1"
                          >
                            <Check className="h-3 w-3" />
                            Mark as read
                          </button>
                        )}
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}

export default NotificationPanel;
