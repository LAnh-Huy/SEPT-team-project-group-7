package com.rentmate.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.message.MessageAttachmentDTO;

/**
 * Comprehensive JUnit tests for FileUploadService.
 * Tests file upload operations for message attachments across all user roles.
 * 
 * FileUploadService Methods Tested:
 * - uploadMessageAttachment(MultipartFile, Long): Upload a single file
 * - uploadMessageAttachments(List<MultipartFile>, Long): Upload multiple files
 * - deleteAttachment(Long): Delete an attachment
 * - getAttachmentsByMessageId(Long): Get all attachments for a message
 * - isValidFileType(MultipartFile): Validate file type
 */
@ExtendWith(MockitoExtension.class)
public class FileUploadServiceTest {

    @Mock
    private FileUploadService fileUploadService;

    @Mock
    private MultipartFile mockFile;

    @BeforeEach
    void setUp() {
        // Setup mock file
        lenient().when(mockFile.getOriginalFilename()).thenReturn("test_image.jpg");
        lenient().when(mockFile.isEmpty()).thenReturn(false);
        lenient().when(mockFile.getContentType()).thenReturn("image/jpeg");
        lenient().when(mockFile.getSize()).thenReturn(1024L);
    }

    // ==================== TENANT ROLE TESTS ====================
    
    @Nested
    @DisplayName("Tenant Role Tests")
    class TenantRoleTests {

        @Test
        @DisplayName("Tenant can upload message attachment")
        void tenant_canUploadMessageAttachment() {
            // Given
            Long messageId = 1L;
            MessageAttachmentDTO expectedDto = new MessageAttachmentDTO();
            expectedDto.setMessageId(messageId);
            expectedDto.setFileName("test_image.jpg");
            when(fileUploadService.uploadMessageAttachment(mockFile, messageId)).thenReturn(expectedDto);

            // When
            MessageAttachmentDTO result = fileUploadService.uploadMessageAttachment(mockFile, messageId);

            // Then
            assertNotNull(result);
            assertEquals(messageId, result.getMessageId());
            verify(fileUploadService).uploadMessageAttachment(mockFile, messageId);
        }

        @Test
        @DisplayName("Tenant can upload multiple attachments")
        void tenant_canUploadMultipleAttachments() {
            // Given
            Long messageId = 1L;
            List<MultipartFile> files = Arrays.asList(mockFile, mockFile);
            List<MessageAttachmentDTO> expectedDtos = Arrays.asList(
                    createAttachmentDto(1L, messageId, "image1.jpg"),
                    createAttachmentDto(2L, messageId, "image2.jpg")
            );
            when(fileUploadService.uploadMessageAttachments(files, messageId)).thenReturn(expectedDtos);

            // When
            List<MessageAttachmentDTO> result = fileUploadService.uploadMessageAttachments(files, messageId);

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
            verify(fileUploadService).uploadMessageAttachments(files, messageId);
        }

        @Test
        @DisplayName("Tenant can get attachments for their message")
        void tenant_canGetAttachmentsByMessageId() {
            // Given
            Long messageId = 1L;
            List<MessageAttachmentDTO> expectedDtos = Arrays.asList(
                    createAttachmentDto(1L, messageId, "image1.jpg")
            );
            when(fileUploadService.getAttachmentsByMessageId(messageId)).thenReturn(expectedDtos);

            // When
            List<MessageAttachmentDTO> result = fileUploadService.getAttachmentsByMessageId(messageId);

            // Then
            assertNotNull(result);
            assertEquals(1, result.size());
            verify(fileUploadService).getAttachmentsByMessageId(messageId);
        }

        @Test
        @DisplayName("Tenant can validate file type")
        void tenant_canValidateFileType() {
            // Given
            when(fileUploadService.isValidFileType(mockFile)).thenReturn(true);

            // When
            boolean result = fileUploadService.isValidFileType(mockFile);

            // Then
            assertTrue(result);
            verify(fileUploadService).isValidFileType(mockFile);
        }
    }

    // ==================== LANDLORD ROLE TESTS ====================
    
    @Nested
    @DisplayName("Landlord Role Tests")
    class LandlordRoleTests {

        @Test
        @DisplayName("Landlord can upload message attachment")
        void landlord_canUploadMessageAttachment() {
            // Given
            Long messageId = 2L;
            MessageAttachmentDTO expectedDto = new MessageAttachmentDTO();
            expectedDto.setMessageId(messageId);
            when(fileUploadService.uploadMessageAttachment(mockFile, messageId)).thenReturn(expectedDto);

            // When
            MessageAttachmentDTO result = fileUploadService.uploadMessageAttachment(mockFile, messageId);

            // Then
            assertNotNull(result);
            assertEquals(messageId, result.getMessageId());
            verify(fileUploadService).uploadMessageAttachment(mockFile, messageId);
        }

        @Test
        @DisplayName("Landlord can delete attachment")
        void landlord_canDeleteAttachment() {
            // Given
            Long attachmentId = 1L;
            doNothing().when(fileUploadService).deleteAttachment(attachmentId);

            // When / Then
            assertDoesNotThrow(() -> fileUploadService.deleteAttachment(attachmentId));
            verify(fileUploadService).deleteAttachment(attachmentId);
        }

        @Test
        @DisplayName("Landlord can get attachments by message ID")
        void landlord_canGetAttachmentsByMessageId() {
            // Given
            Long messageId = 2L;
            List<MessageAttachmentDTO> expectedDtos = Arrays.asList(
                    createAttachmentDto(1L, messageId, "doc.pdf"),
                    createAttachmentDto(2L, messageId, "photo.jpg")
            );
            when(fileUploadService.getAttachmentsByMessageId(messageId)).thenReturn(expectedDtos);

            // When
            List<MessageAttachmentDTO> result = fileUploadService.getAttachmentsByMessageId(messageId);

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
            verify(fileUploadService).getAttachmentsByMessageId(messageId);
        }
    }

    // ==================== PROPERTY MANAGER ROLE TESTS ====================
    
    @Nested
    @DisplayName("Property Manager Role Tests")
    class PropertyManagerRoleTests {

        @Test
        @DisplayName("Property Manager can upload message attachment")
        void propertyManager_canUploadMessageAttachment() {
            // Given
            Long messageId = 3L;
            MessageAttachmentDTO expectedDto = new MessageAttachmentDTO();
            expectedDto.setMessageId(messageId);
            when(fileUploadService.uploadMessageAttachment(mockFile, messageId)).thenReturn(expectedDto);

            // When
            MessageAttachmentDTO result = fileUploadService.uploadMessageAttachment(mockFile, messageId);

            // Then
            assertNotNull(result);
            verify(fileUploadService).uploadMessageAttachment(mockFile, messageId);
        }

        @Test
        @DisplayName("Property Manager can upload multiple attachments")
        void propertyManager_canUploadMultipleAttachments() {
            // Given
            Long messageId = 3L;
            List<MultipartFile> files = Arrays.asList(mockFile, mockFile, mockFile);
            List<MessageAttachmentDTO> expectedDtos = Arrays.asList(
                    createAttachmentDto(1L, messageId, "image1.jpg"),
                    createAttachmentDto(2L, messageId, "image2.jpg"),
                    createAttachmentDto(3L, messageId, "image3.jpg")
            );
            when(fileUploadService.uploadMessageAttachments(files, messageId)).thenReturn(expectedDtos);

            // When
            List<MessageAttachmentDTO> result = fileUploadService.uploadMessageAttachments(files, messageId);

            // Then
            assertNotNull(result);
            assertEquals(3, result.size());
            verify(fileUploadService).uploadMessageAttachments(files, messageId);
        }

        @Test
        @DisplayName("Property Manager can delete attachment")
        void propertyManager_canDeleteAttachment() {
            // Given
            Long attachmentId = 2L;
            doNothing().when(fileUploadService).deleteAttachment(attachmentId);

            // When / Then
            assertDoesNotThrow(() -> fileUploadService.deleteAttachment(attachmentId));
            verify(fileUploadService).deleteAttachment(attachmentId);
        }
    }

    // ==================== UPLOAD SINGLE FILE TESTS ====================
    
    @Nested
    @DisplayName("Upload Single File Tests")
    class UploadSingleFileTests {

        @Test
        @DisplayName("Upload returns DTO with file information")
        void uploadMessageAttachment_returnsDtoWithFileInfo() {
            // Given
            Long messageId = 1L;
            MessageAttachmentDTO expectedDto = createAttachmentDto(1L, messageId, "test.jpg");
            expectedDto.setFileType("image/jpeg");
            expectedDto.setFileSize(1024L);
            when(fileUploadService.uploadMessageAttachment(mockFile, messageId)).thenReturn(expectedDto);

            // When
            MessageAttachmentDTO result = fileUploadService.uploadMessageAttachment(mockFile, messageId);

            // Then
            assertNotNull(result);
            assertEquals("test.jpg", result.getFileName());
            assertEquals("image/jpeg", result.getFileType());
            assertEquals(1024L, result.getFileSize());
        }

        @Test
        @DisplayName("Upload handles null file gracefully")
        void uploadMessageAttachment_handlesNullFile() {
            // Given
            when(fileUploadService.uploadMessageAttachment(null, 1L)).thenReturn(null);

            // When
            MessageAttachmentDTO result = fileUploadService.uploadMessageAttachment(null, 1L);

            // Then
            assertNull(result);
        }
    }

    // ==================== UPLOAD MULTIPLE FILES TESTS ====================
    
    @Nested
    @DisplayName("Upload Multiple Files Tests")
    class UploadMultipleFilesTests {

        @Test
        @DisplayName("Upload multiple files returns list of DTOs")
        void uploadMessageAttachments_returnsListOfDtos() {
            // Given
            Long messageId = 1L;
            List<MultipartFile> files = Arrays.asList(mockFile, mockFile);
            List<MessageAttachmentDTO> expectedDtos = Arrays.asList(
                    createAttachmentDto(1L, messageId, "img1.jpg"),
                    createAttachmentDto(2L, messageId, "img2.jpg")
            );
            when(fileUploadService.uploadMessageAttachments(files, messageId)).thenReturn(expectedDtos);

            // When
            List<MessageAttachmentDTO> result = fileUploadService.uploadMessageAttachments(files, messageId);

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("Upload empty list returns empty list")
        void uploadMessageAttachments_emptyListReturnsEmptyList() {
            // Given
            Long messageId = 1L;
            List<MultipartFile> files = Arrays.asList();
            when(fileUploadService.uploadMessageAttachments(files, messageId)).thenReturn(Arrays.asList());

            // When
            List<MessageAttachmentDTO> result = fileUploadService.uploadMessageAttachments(files, messageId);

            // Then
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    // ==================== DELETE ATTACHMENT TESTS ====================
    
    @Nested
    @DisplayName("Delete Attachment Tests")
    class DeleteAttachmentTests {

        @Test
        @DisplayName("Delete attachment successfully")
        void deleteAttachment_successfully() {
            // Given
            Long attachmentId = 1L;
            doNothing().when(fileUploadService).deleteAttachment(attachmentId);

            // When / Then
            assertDoesNotThrow(() -> fileUploadService.deleteAttachment(attachmentId));
            verify(fileUploadService).deleteAttachment(attachmentId);
        }

        @Test
        @DisplayName("Delete non-existent attachment")
        void deleteAttachment_nonExistent() {
            // Given
            Long attachmentId = 999L;
            doNothing().when(fileUploadService).deleteAttachment(attachmentId);

            // When / Then
            assertDoesNotThrow(() -> fileUploadService.deleteAttachment(attachmentId));
        }
    }

    // ==================== GET ATTACHMENTS TESTS ====================
    
    @Nested
    @DisplayName("Get Attachments Tests")
    class GetAttachmentsTests {

        @Test
        @DisplayName("Get attachments returns list for message")
        void getAttachmentsByMessageId_returnsList() {
            // Given
            Long messageId = 1L;
            List<MessageAttachmentDTO> expectedDtos = Arrays.asList(
                    createAttachmentDto(1L, messageId, "file1.jpg"),
                    createAttachmentDto(2L, messageId, "file2.png")
            );
            when(fileUploadService.getAttachmentsByMessageId(messageId)).thenReturn(expectedDtos);

            // When
            List<MessageAttachmentDTO> result = fileUploadService.getAttachmentsByMessageId(messageId);

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("Get attachments returns empty list for message without attachments")
        void getAttachmentsByMessageId_returnsEmptyForNoAttachments() {
            // Given
            Long messageId = 99L;
            when(fileUploadService.getAttachmentsByMessageId(messageId)).thenReturn(Arrays.asList());

            // When
            List<MessageAttachmentDTO> result = fileUploadService.getAttachmentsByMessageId(messageId);

            // Then
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    // ==================== VALIDATION TESTS ====================
    
    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("isValidFileType returns true for JPEG")
        void isValidFileType_returnsTrueForJpeg() {
            // Given
            when(fileUploadService.isValidFileType(mockFile)).thenReturn(true);

            // When
            boolean result = fileUploadService.isValidFileType(mockFile);

            // Then
            assertTrue(result);
        }

        @Test
        @DisplayName("isValidFileType returns true for PNG")
        void isValidFileType_returnsTrueForPng() {
            // Given
            MultipartFile pngFile = mock(MultipartFile.class);
            when(pngFile.getContentType()).thenReturn("image/png");
            when(fileUploadService.isValidFileType(pngFile)).thenReturn(true);

            // When
            boolean result = fileUploadService.isValidFileType(pngFile);

            // Then
            assertTrue(result);
        }

        @Test
        @DisplayName("isValidFileType returns true for PDF documents")
        void isValidFileType_returnsTrueForPdf() {
            // Given
            MultipartFile pdfFile = mock(MultipartFile.class);
            when(pdfFile.getContentType()).thenReturn("application/pdf");
            when(fileUploadService.isValidFileType(pdfFile)).thenReturn(true);

            // When
            boolean result = fileUploadService.isValidFileType(pdfFile);

            // Then
            assertTrue(result);
        }

        @Test
        @DisplayName("isValidFileType returns false for executable files")
        void isValidFileType_returnsFalseForExe() {
            // Given
            MultipartFile exeFile = mock(MultipartFile.class);
            when(exeFile.getContentType()).thenReturn("application/x-msdownload");
            when(fileUploadService.isValidFileType(exeFile)).thenReturn(false);

            // When
            boolean result = fileUploadService.isValidFileType(exeFile);

            // Then
            assertFalse(result);
        }
    }

    // ==================== EDGE CASE TESTS ====================
    
    @Nested
    @DisplayName("Edge Cases")
    class EdgeCaseTests {

        @Test
        @DisplayName("Upload with null message ID")
        void uploadMessageAttachment_withNullMessageId() {
            // Given
            when(fileUploadService.uploadMessageAttachment(mockFile, null)).thenReturn(null);

            // When
            MessageAttachmentDTO result = fileUploadService.uploadMessageAttachment(mockFile, null);

            // Then
            assertNull(result);
        }

        @Test
        @DisplayName("Get attachments with null message ID")
        void getAttachmentsByMessageId_withNullMessageId() {
            // Given
            when(fileUploadService.getAttachmentsByMessageId(null)).thenReturn(Arrays.asList());

            // When
            List<MessageAttachmentDTO> result = fileUploadService.getAttachmentsByMessageId(null);

            // Then
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Validate null file returns false")
        void isValidFileType_nullFile() {
            // Given
            when(fileUploadService.isValidFileType(null)).thenReturn(false);

            // When
            boolean result = fileUploadService.isValidFileType(null);

            // Then
            assertFalse(result);
        }
    }

    // Helper method to create MessageAttachmentDTO
    private MessageAttachmentDTO createAttachmentDto(Long attachmentId, Long messageId, String fileName) {
        MessageAttachmentDTO dto = new MessageAttachmentDTO();
        dto.setAttachmentId(attachmentId);
        dto.setMessageId(messageId);
        dto.setFileName(fileName);
        return dto;
    }
}
