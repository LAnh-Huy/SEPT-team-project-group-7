# Image Upload & Notification Implementation Guide

## ✅ Backend Implementation (COMPLETED)

### Database Schema
- ✅ Added `message_attachments` table
- ✅ Added `message_notifications` table  
- ✅ Updated `messages` table with `has_attachment` column

### Entities & Repositories
- ✅ `MessageAttachment.java` - File attachment entity
- ✅ `MessageNotification.java` - Notification entity
- ✅ `MessageAttachmentRepository.java`
- ✅ `MessageNotificationRepository.java`

### Services
- ✅ `FileStorageService.java` - Interface for file operations
- ✅ `FileStorageServiceImpl.java` - Implementation with:
  - Image validation (JPG, PNG, GIF, WEBP)
  - File size validation (10MB limit)
  - Secure file storage
- ✅ `NotificationService.java` - Notification management
- ✅ `NotificationServiceImpl.java` - Creates notifications on new messages

### Controllers
- ✅ Updated `MessageController.java` with endpoints:
  - `POST /api/messages/{messageId}/upload` - Upload image
  - `GET /api/messages/attachments/{fileName}` - Download/view image
  - `GET /api/messages/{messageId}/attachments` - Get all attachments

### Configuration
- ✅ Updated `application.properties` with file upload settings

## 🔄 Frontend Implementation (TO DO)

### Update Components

#### 1. MessagingCenter.tsx - Add Image Upload
```typescript
// Add state for file upload
const [selectedFile, setSelectedFile] = useState<File | null>(null);
const [uploading, setUploading] = useState(false);

// File input handler
const handleFileSelect = (e: React.ChangeEvent<HTMLInputElement>) => {
  const file = e.target.files?.[0];
  if (!file) return;
  
  // Validate file type
  if (!['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)) {
    alert('Only JPG, PNG, GIF, and WEBP images are allowed');
    return;
  }
  
  // Validate file size (10MB)
  if (file.size > 10 * 1024 * 1024) {
    alert('File size must be less than 10MB');
    return;
  }
  
  setSelectedFile(file);
};

// Upload handler
const handleUploadImage = async (messageId: number) => {
  if (!selectedFile) return;
  
  setUploading(true);
  try {
    await api.messages.uploadImage(messageId, selectedFile, userEmail);
    alert('Image uploaded successfully');
    setSelectedFile(null);
    // Refresh messages to show attachment
    fetchData(true);
  } catch (error) {
    console.error('Upload failed:', error);
    alert('Failed to upload image');
  } finally {
    setUploading(false);
  }
};

// Add to JSX in new message dialog:
<div className="grid gap-2">
  <Label htmlFor="imageUpload">Attach Image (Optional)</Label>
  <Input
    id="imageUpload"
    type="file"
    accept="image/jpeg,image/jpg,image/png,image/gif,image/webp"
    onChange={handleFileSelect}
  />
  {selectedFile && (
    <p className="text-sm text-gray-600">
      Selected: {selectedFile.name} ({(selectedFile.size / 1024).toFixed(2)} KB)
    </p>
  )}
</div>

// Display attachments in message view:
{message.attachments && message.attachments.length > 0 && (
  <div className="mt-3 pt-3 border-t">
    <h4 className="text-sm font-semibold mb-2">Attachments:</h4>
    <div className="flex flex-wrap gap-2">
      {message.attachments.map((attachment) => (
        <img
          key={attachment.attachmentId}
          src={api.messages.getAttachmentUrl(attachment.filePath)}
          alt={attachment.fileName}
          className="w-32 h-32 object-cover rounded border cursor-pointer hover:opacity-80"
          onClick={() => window.open(api.messages.getAttachmentUrl(attachment.filePath), '_blank')}
        />
      ))}
    </div>
  </div>
)}
```

#### 2. FloatingChatbox.tsx - Similar Updates
Apply the same file upload logic to FloatingChatbox component.

#### 3. Create Notification Component
```typescript
// components/NotificationBadge.tsx
import { useEffect, useState } from 'react';
import { Bell } from 'lucide-react';
import { api } from '../lib/api';

interface NotificationBadgeProps {
  userEmail: string;
}

export function NotificationBadge({ userEmail }: NotificationBadgeProps) {
  const [unreadCount, setUnreadCount] = useState(0);
  
  useEffect(() => {
    const fetchUnread = async () => {
      try {
        const data = await api.messages.getUnreadCount(userEmail);
        setUnreadCount(data.unreadCount);
      } catch (error) {
        console.error('Failed to fetch unread count:', error);
      }
    };
    
    fetchUnread();
    
    // Poll every 30 seconds
    const interval = setInterval(fetchUnread, 30000);
    return () => clearInterval(interval);
  }, [userEmail]);
  
  return (
    <div className="relative">
      <Bell className="w-6 h-6" />
      {unreadCount > 0 && (
        <span className="absolute -top-2 -right-2 bg-red-500 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center">
          {unreadCount > 9 ? '9+' : unreadCount}
        </span>
      )}
    </div>
  );
}
```

#### 4. Add to Navigation/Header
```typescript
import { NotificationBadge } from './NotificationBadge';

// In your navigation component:
<NotificationBadge userEmail={userEmail} />
```

## 📋 Testing Checklist

### Image Upload Tests
- [ ] Upload valid JPG file - should succeed
- [ ] Upload valid PNG file - should succeed  
- [ ] Upload invalid .exe file - should show error
- [ ] Upload file >10MB - should show error
- [ ] Image displays correctly in chat
- [ ] Image stored in uploads/messages directory
- [ ] Multiple images can be attached to one message

### Notification Tests
- [ ] New message creates notification
- [ ] Notification count updates in real-time
- [ ] Opening message marks notification as read
- [ ] Notification badge shows correct count
- [ ] Notifications work for all user types (tenant, landlord, property manager)

## 🚀 Deployment Steps

1. **Restart Backend**
   ```bash
   cd d:\GitHub\team-project-group-7
   mvn clean install
   mvn spring-boot:run
   ```

2. **Create Upload Directory**
   ```bash
   mkdir uploads\messages
   ```

3. **Restart Frontend**
   ```bash
   cd client
   npm install
   npm run dev
   ```

4. **Run Database Migrations**
   The schema changes will be applied automatically when the backend starts.

## 🔧 Configuration Files Modified

- `schema.sql` - Database tables
- `application.properties` - File upload config
- `api.ts` - Frontend API methods
- `MessageController.java` - New endpoints
- `MessageServiceImpl.java` - Attachment methods
- Multiple new entity, repository, and service files

## 📝 API Endpoints Added

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/messages/{messageId}/upload` | Upload image to message |
| GET | `/api/messages/attachments/{fileName}` | View/download image |
| GET | `/api/messages/{messageId}/attachments` | Get all attachments for message |

## ⚠️ Important Notes

1. **File Security**: Files are stored with UUID filenames to prevent conflicts
2. **Validation**: Both frontend and backend validate file types and sizes
3. **Cleanup**: When messages are deleted, attachments are CASCADE deleted
4. **Performance**: Images are served directly by Spring Boot (consider CDN for production)
5. **Storage**: Default uploads to `uploads/messages` directory (configurable)

## 🎯 Next Steps for Complete Implementation

1. Update MessagingCenter.tsx with file upload UI
2. Update FloatingChatbox.tsx with file upload UI  
3. Create NotificationBadge component
4. Add notification badge to all dashboard headers
5. Write unit tests for file upload service
6. Write integration tests for upload endpoints
7. Test all acceptance criteria
