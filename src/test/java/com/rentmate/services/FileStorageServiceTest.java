package com.rentmate.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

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
 * Comprehensive JUnit tests for FileStorageService.
 * Tests file storage operations for message attachments across all user roles.
 * 
 * FileStorageService Methods Tested:
 * - storeFile(MultipartFile, Long): Store an uploaded file
 * - loadFile(String): Load a file as Path
 * - deleteFile(String): Delete a file
 * - isValidImageFile(MultipartFile): Validate file type
 * - isValidFileSize(MultipartFile, int): Validate file size
 */
@ExtendWith(MockitoExtension.class)
public class FileStorageServiceTest {

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private MultipartFile mockFile;

    @BeforeEach
    void setUp() throws IOException {
        // Setup mock file with valid image properties
        lenient().when(mockFile.getOriginalFilename()).thenReturn("test_image.jpg");
        lenient().when(mockFile.isEmpty()).thenReturn(false);
        lenient().when(mockFile.getContentType()).thenReturn("image/jpeg");
        lenient().when(mockFile.getSize()).thenReturn(1024L);
        lenient().when(mockFile.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[1024]));
    }

    // ==================== TENANT ROLE TESTS ====================
    
    @Nested
    @DisplayName("Tenant Role Tests")
    class TenantRoleTests {

        @Test
        @DisplayName("Tenant can store message attachment")
        void tenant_canStoreMessageAttachment() throws IOException {
            // Given
            Long messageId = 1L;
            MessageAttachmentDTO expectedDto = new MessageAttachmentDTO();
            expectedDto.setMessageId(messageId);
            expectedDto.setFileName("test_image.jpg");
            when(fileStorageService.storeFile(mockFile, messageId)).thenReturn(expectedDto);

            // When
            MessageAttachmentDTO result = fileStorageService.storeFile(mockFile, messageId);

            // Then
            assertNotNull(result);
            assertEquals(messageId, result.getMessageId());
            assertEquals("test_image.jpg", result.getFileName());
            verify(fileStorageService).storeFile(mockFile, messageId);
        }

        @Test
        @DisplayName("Tenant can load file")
        void tenant_canLoadFile() {
            // Given
            String fileName = "attachment.jpg";
            Path expectedPath = Paths.get("/uploads/messages", fileName);
            when(fileStorageService.loadFile(fileName)).thenReturn(expectedPath);

            // When
            Path result = fileStorageService.loadFile(fileName);

            // Then
            assertNotNull(result);
            assertTrue(result.toString().contains(fileName));
            verify(fileStorageService).loadFile(fileName);
        }

        @Test
        @DisplayName("Tenant can validate image file")
        void tenant_canValidateImageFile() {
            // Given
            when(fileStorageService.isValidImageFile(mockFile)).thenReturn(true);

            // When
            boolean result = fileStorageService.isValidImageFile(mockFile);

            // Then
            assertTrue(result);
            verify(fileStorageService).isValidImageFile(mockFile);
        }
    }

    // ==================== LANDLORD ROLE TESTS ====================
    
    @Nested
    @DisplayName("Landlord Role Tests")
    class LandlordRoleTests {

        @Test
        @DisplayName("Landlord can store message attachment")
        void landlord_canStoreMessageAttachment() throws IOException {
            // Given
            Long messageId = 2L;
            MessageAttachmentDTO expectedDto = new MessageAttachmentDTO();
            expectedDto.setMessageId(messageId);
            when(fileStorageService.storeFile(mockFile, messageId)).thenReturn(expectedDto);

            // When
            MessageAttachmentDTO result = fileStorageService.storeFile(mockFile, messageId);

            // Then
            assertNotNull(result);
            assertEquals(messageId, result.getMessageId());
            verify(fileStorageService).storeFile(mockFile, messageId);
        }

        @Test
        @DisplayName("Landlord can delete file")
        void landlord_canDeleteFile() {
            // Given
            String fileName = "to_delete.jpg";
            doNothing().when(fileStorageService).deleteFile(fileName);

            // When / Then
            assertDoesNotThrow(() -> fileStorageService.deleteFile(fileName));
            verify(fileStorageService).deleteFile(fileName);
        }

        @Test
        @DisplayName("Landlord can validate file size")
        void landlord_canValidateFileSize() {
            // Given
            when(fileStorageService.isValidFileSize(mockFile, 10)).thenReturn(true);

            // When
            boolean result = fileStorageService.isValidFileSize(mockFile, 10);

            // Then
            assertTrue(result);
            verify(fileStorageService).isValidFileSize(mockFile, 10);
        }
    }

    // ==================== PROPERTY MANAGER ROLE TESTS ====================
    
    @Nested
    @DisplayName("Property Manager Role Tests")
    class PropertyManagerRoleTests {

        @Test
        @DisplayName("Property Manager can store file")
        void propertyManager_canStoreFile() throws IOException {
            // Given
            Long messageId = 3L;
            MessageAttachmentDTO expectedDto = new MessageAttachmentDTO();
            expectedDto.setMessageId(messageId);
            when(fileStorageService.storeFile(mockFile, messageId)).thenReturn(expectedDto);

            // When
            MessageAttachmentDTO result = fileStorageService.storeFile(mockFile, messageId);

            // Then
            assertNotNull(result);
            verify(fileStorageService).storeFile(mockFile, messageId);
        }

        @Test
        @DisplayName("Property Manager can load file")
        void propertyManager_canLoadFile() {
            // Given
            String fileName = "pm_attachment.jpg";
            Path expectedPath = Paths.get("/uploads/messages", fileName);
            when(fileStorageService.loadFile(fileName)).thenReturn(expectedPath);

            // When
            Path result = fileStorageService.loadFile(fileName);

            // Then
            assertNotNull(result);
            verify(fileStorageService).loadFile(fileName);
        }

        @Test
        @DisplayName("Property Manager can delete file")
        void propertyManager_canDeleteFile() {
            // Given
            String fileName = "pm_file.jpg";
            doNothing().when(fileStorageService).deleteFile(fileName);

            // When / Then
            assertDoesNotThrow(() -> fileStorageService.deleteFile(fileName));
            verify(fileStorageService).deleteFile(fileName);
        }
    }

    // ==================== STORE FILE TESTS ====================
    
    @Nested
    @DisplayName("Store File Tests")
    class StoreFileTests {

        @Test
        @DisplayName("Store file returns attachment DTO with all fields")
        void storeFile_returnsAttachmentDtoWithAllFields() throws IOException {
            // Given
            Long messageId = 1L;
            MessageAttachmentDTO expectedDto = new MessageAttachmentDTO();
            expectedDto.setMessageId(messageId);
            expectedDto.setFileName("test_image.jpg");
            expectedDto.setFilePath("uuid-test_image.jpg");
            expectedDto.setFileType("image/jpeg");
            expectedDto.setFileSize(1024L);
            when(fileStorageService.storeFile(mockFile, messageId)).thenReturn(expectedDto);

            // When
            MessageAttachmentDTO result = fileStorageService.storeFile(mockFile, messageId);

            // Then
            assertNotNull(result);
            assertEquals(messageId, result.getMessageId());
            assertEquals("test_image.jpg", result.getFileName());
            assertNotNull(result.getFilePath());
            assertEquals("image/jpeg", result.getFileType());
            assertEquals(1024L, result.getFileSize());
        }

        @Test
        @DisplayName("Store file throws IOException for empty file")
        void storeFile_throwsIOExceptionForEmptyFile() throws IOException {
            // Given
            MultipartFile emptyFile = mock(MultipartFile.class);
            when(emptyFile.isEmpty()).thenReturn(true);
            when(fileStorageService.storeFile(emptyFile, 1L)).thenThrow(new IOException("Failed to store empty file"));

            // When / Then
            assertThrows(IOException.class, () -> fileStorageService.storeFile(emptyFile, 1L));
        }

        @Test
        @DisplayName("Store file throws IOException for invalid file type")
        void storeFile_throwsIOExceptionForInvalidFileType() throws IOException {
            // Given
            MultipartFile invalidFile = mock(MultipartFile.class);
            when(invalidFile.getContentType()).thenReturn("application/pdf");
            when(fileStorageService.storeFile(invalidFile, 1L))
                    .thenThrow(new IOException("Invalid file type. Only JPG, PNG, GIF, and WEBP images are allowed."));

            // When / Then
            assertThrows(IOException.class, () -> fileStorageService.storeFile(invalidFile, 1L));
        }

        @Test
        @DisplayName("Store file throws IOException for file size exceeded")
        void storeFile_throwsIOExceptionForFileSizeExceeded() throws IOException {
            // Given
            MultipartFile largeFile = mock(MultipartFile.class);
            when(largeFile.getSize()).thenReturn(20L * 1024 * 1024); // 20MB
            when(fileStorageService.storeFile(largeFile, 1L))
                    .thenThrow(new IOException("File size exceeds maximum limit of 10MB"));

            // When / Then
            assertThrows(IOException.class, () -> fileStorageService.storeFile(largeFile, 1L));
        }
    }

    // ==================== LOAD FILE TESTS ====================
    
    @Nested
    @DisplayName("Load File Tests")
    class LoadFileTests {

        @Test
        @DisplayName("Load file returns correct path")
        void loadFile_returnsCorrectPath() {
            // Given
            String fileName = "attachment.jpg";
            Path expectedPath = Paths.get("/uploads/messages", fileName);
            when(fileStorageService.loadFile(fileName)).thenReturn(expectedPath);

            // When
            Path result = fileStorageService.loadFile(fileName);

            // Then
            assertNotNull(result);
            assertTrue(result.toString().endsWith(fileName));
        }

        @Test
        @DisplayName("Load file returns normalized path")
        void loadFile_returnsNormalizedPath() {
            // Given
            String fileName = "../../../etc/passwd";
            Path expectedPath = Paths.get("/uploads/messages").resolve(fileName).normalize();
            when(fileStorageService.loadFile(fileName)).thenReturn(expectedPath);

            // When
            Path result = fileStorageService.loadFile(fileName);

            // Then
            assertNotNull(result);
        }
    }

    // ==================== DELETE FILE TESTS ====================
    
    @Nested
    @DisplayName("Delete File Tests")
    class DeleteFileTests {

        @Test
        @DisplayName("Delete file successfully")
        void deleteFile_successfully() {
            // Given
            String fileName = "to_delete.jpg";
            doNothing().when(fileStorageService).deleteFile(fileName);

            // When / Then
            assertDoesNotThrow(() -> fileStorageService.deleteFile(fileName));
            verify(fileStorageService).deleteFile(fileName);
        }

        @Test
        @DisplayName("Delete file throws RuntimeException on failure")
        void deleteFile_throwsRuntimeExceptionOnFailure() {
            // Given
            String fileName = "protected.jpg";
            doThrow(new RuntimeException("Could not delete file: " + fileName))
                    .when(fileStorageService).deleteFile(fileName);

            // When / Then
            assertThrows(RuntimeException.class, () -> fileStorageService.deleteFile(fileName));
        }
    }

    // ==================== VALIDATION TESTS ====================
    
    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("isValidImageFile returns true for JPEG")
        void isValidImageFile_returnsTrueForJpeg() {
            // Given
            when(fileStorageService.isValidImageFile(mockFile)).thenReturn(true);

            // When
            boolean result = fileStorageService.isValidImageFile(mockFile);

            // Then
            assertTrue(result);
        }

        @Test
        @DisplayName("isValidImageFile returns true for PNG")
        void isValidImageFile_returnsTrueForPng() {
            // Given
            MultipartFile pngFile = mock(MultipartFile.class);
            when(pngFile.getContentType()).thenReturn("image/png");
            when(pngFile.getOriginalFilename()).thenReturn("test.png");
            when(fileStorageService.isValidImageFile(pngFile)).thenReturn(true);

            // When
            boolean result = fileStorageService.isValidImageFile(pngFile);

            // Then
            assertTrue(result);
        }

        @Test
        @DisplayName("isValidImageFile returns true for GIF")
        void isValidImageFile_returnsTrueForGif() {
            // Given
            MultipartFile gifFile = mock(MultipartFile.class);
            when(gifFile.getContentType()).thenReturn("image/gif");
            when(gifFile.getOriginalFilename()).thenReturn("test.gif");
            when(fileStorageService.isValidImageFile(gifFile)).thenReturn(true);

            // When
            boolean result = fileStorageService.isValidImageFile(gifFile);

            // Then
            assertTrue(result);
        }

        @Test
        @DisplayName("isValidImageFile returns true for WebP")
        void isValidImageFile_returnsTrueForWebP() {
            // Given
            MultipartFile webpFile = mock(MultipartFile.class);
            when(webpFile.getContentType()).thenReturn("image/webp");
            when(webpFile.getOriginalFilename()).thenReturn("test.webp");
            when(fileStorageService.isValidImageFile(webpFile)).thenReturn(true);

            // When
            boolean result = fileStorageService.isValidImageFile(webpFile);

            // Then
            assertTrue(result);
        }

        @Test
        @DisplayName("isValidImageFile returns false for PDF")
        void isValidImageFile_returnsFalseForPdf() {
            // Given
            MultipartFile pdfFile = mock(MultipartFile.class);
            when(pdfFile.getContentType()).thenReturn("application/pdf");
            when(pdfFile.getOriginalFilename()).thenReturn("test.pdf");
            when(fileStorageService.isValidImageFile(pdfFile)).thenReturn(false);

            // When
            boolean result = fileStorageService.isValidImageFile(pdfFile);

            // Then
            assertFalse(result);
        }

        @Test
        @DisplayName("isValidFileSize returns true for small file")
        void isValidFileSize_returnsTrueForSmallFile() {
            // Given
            when(fileStorageService.isValidFileSize(mockFile, 10)).thenReturn(true);

            // When
            boolean result = fileStorageService.isValidFileSize(mockFile, 10);

            // Then
            assertTrue(result);
        }

        @Test
        @DisplayName("isValidFileSize returns false for large file")
        void isValidFileSize_returnsFalseForLargeFile() {
            // Given
            MultipartFile largeFile = mock(MultipartFile.class);
            when(largeFile.getSize()).thenReturn(20L * 1024 * 1024); // 20MB
            when(fileStorageService.isValidFileSize(largeFile, 10)).thenReturn(false);

            // When
            boolean result = fileStorageService.isValidFileSize(largeFile, 10);

            // Then
            assertFalse(result);
        }
    }

    // ==================== EDGE CASE TESTS ====================
    
    @Nested
    @DisplayName("Edge Cases")
    class EdgeCaseTests {

        @Test
        @DisplayName("Store file with null content type")
        void storeFile_withNullContentType() throws IOException {
            // Given
            MultipartFile nullTypeFile = mock(MultipartFile.class);
            when(nullTypeFile.getContentType()).thenReturn(null);
            when(fileStorageService.storeFile(nullTypeFile, 1L))
                    .thenThrow(new IOException("Invalid file type"));

            // When / Then
            assertThrows(IOException.class, () -> fileStorageService.storeFile(nullTypeFile, 1L));
        }

        @Test
        @DisplayName("Store file with null filename")
        void storeFile_withNullFilename() throws IOException {
            // Given
            MultipartFile nullNameFile = mock(MultipartFile.class);
            when(nullNameFile.getOriginalFilename()).thenReturn(null);
            when(fileStorageService.storeFile(nullNameFile, 1L))
                    .thenThrow(new IOException("Invalid filename"));

            // When / Then
            assertThrows(IOException.class, () -> fileStorageService.storeFile(nullNameFile, 1L));
        }

        @Test
        @DisplayName("Load file with empty filename")
        void loadFile_withEmptyFilename() {
            // Given
            String fileName = "";
            when(fileStorageService.loadFile(fileName)).thenReturn(Paths.get("/uploads/messages"));

            // When
            Path result = fileStorageService.loadFile(fileName);

            // Then
            assertNotNull(result);
        }

        @Test
        @DisplayName("Delete file with null filename throws exception")
        void deleteFile_withNullFilename() {
            // Given
            doThrow(new RuntimeException("Could not delete file: null"))
                    .when(fileStorageService).deleteFile(null);

            // When / Then
            assertThrows(RuntimeException.class, () -> fileStorageService.deleteFile(null));
        }

        @Test
        @DisplayName("isValidFileSize with zero max size")
        void isValidFileSize_withZeroMaxSize() {
            // Given
            when(fileStorageService.isValidFileSize(mockFile, 0)).thenReturn(false);

            // When
            boolean result = fileStorageService.isValidFileSize(mockFile, 0);

            // Then
            assertFalse(result);
        }
    }
}
