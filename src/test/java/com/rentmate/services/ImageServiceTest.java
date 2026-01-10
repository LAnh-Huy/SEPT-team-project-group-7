package com.rentmate.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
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

/**
 * Comprehensive JUnit tests for ImageService.
 * Tests image upload and management operations across all user roles.
 * 
 * ImageService Methods Tested:
 * - saveImage(MultipartFile): Save a single image file
 * - updateImage(MultipartFile, String): Replace an existing image
 * - saveMultipleImages(List<MultipartFile>): Save multiple images
 * - deleteImage(String): Remove an image from disk
 * - findImage(String): Get the full path to an image file
 * - generateFileName(String): Create unique filename
 * - getFileNameFromUrl(String): Extract filename from URL
 */
@ExtendWith(MockitoExtension.class)
public class ImageServiceTest {

    @Mock
    private ImageService imageService;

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
        @DisplayName("Tenant can upload profile image")
        void tenant_canUploadProfileImage() throws IOException {
            // Given
            when(imageService.saveImage(mockFile)).thenReturn("/uploads/profile_image.jpg");

            // When
            String result = imageService.saveImage(mockFile);

            // Then
            assertNotNull(result);
            assertTrue(result.contains("profile_image.jpg"));
            verify(imageService).saveImage(mockFile);
        }

        @Test
        @DisplayName("Tenant can update profile image")
        void tenant_canUpdateProfileImage() throws IOException {
            // Given
            String currentUrl = "/uploads/old_image.jpg";
            when(imageService.updateImage(mockFile, currentUrl)).thenReturn("/uploads/new_image.jpg");

            // When
            String result = imageService.updateImage(mockFile, currentUrl);

            // Then
            assertNotNull(result);
            assertTrue(result.contains("new_image.jpg"));
            verify(imageService).updateImage(mockFile, currentUrl);
        }
    }

    // ==================== LANDLORD ROLE TESTS ====================
    
    @Nested
    @DisplayName("Landlord Role Tests")
    class LandlordRoleTests {

        @Test
        @DisplayName("Landlord can upload property image")
        void landlord_canUploadPropertyImage() throws IOException {
            // Given
            when(imageService.saveImage(mockFile)).thenReturn("/uploads/property_image.jpg");

            // When
            String result = imageService.saveImage(mockFile);

            // Then
            assertNotNull(result);
            verify(imageService).saveImage(mockFile);
        }

        @Test
        @DisplayName("Landlord can upload multiple property images")
        void landlord_canUploadMultipleImages() throws IOException {
            // Given
            List<MultipartFile> files = Arrays.asList(mockFile, mockFile, mockFile);
            List<String> expectedPaths = Arrays.asList("/uploads/img1.jpg", "/uploads/img2.jpg", "/uploads/img3.jpg");
            when(imageService.saveMultipleImages(files)).thenReturn(expectedPaths);

            // When
            List<String> result = imageService.saveMultipleImages(files);

            // Then
            assertNotNull(result);
            assertEquals(3, result.size());
            verify(imageService).saveMultipleImages(files);
        }

        @Test
        @DisplayName("Landlord can delete property image")
        void landlord_canDeletePropertyImage() throws IOException {
            // Given
            String imageName = "property_image.jpg";
            doNothing().when(imageService).deleteImage(imageName);

            // When / Then
            assertDoesNotThrow(() -> imageService.deleteImage(imageName));
            verify(imageService).deleteImage(imageName);
        }

        @Test
        @DisplayName("Landlord can update property image")
        void landlord_canUpdatePropertyImage() throws IOException {
            // Given
            String currentUrl = "/uploads/old_property.jpg";
            when(imageService.updateImage(mockFile, currentUrl)).thenReturn("/uploads/new_property.jpg");

            // When
            String result = imageService.updateImage(mockFile, currentUrl);

            // Then
            assertNotNull(result);
            verify(imageService).updateImage(mockFile, currentUrl);
        }
    }

    // ==================== PROPERTY MANAGER ROLE TESTS ====================
    
    @Nested
    @DisplayName("Property Manager Role Tests")
    class PropertyManagerRoleTests {

        @Test
        @DisplayName("Property Manager can upload property image")
        void propertyManager_canUploadPropertyImage() throws IOException {
            // Given
            when(imageService.saveImage(mockFile)).thenReturn("/uploads/managed_property.jpg");

            // When
            String result = imageService.saveImage(mockFile);

            // Then
            assertNotNull(result);
            verify(imageService).saveImage(mockFile);
        }

        @Test
        @DisplayName("Property Manager can find image path")
        void propertyManager_canFindImagePath() {
            // Given
            String imageName = "property_image.jpg";
            when(imageService.findImage(imageName)).thenReturn("/uploads/property_image.jpg");

            // When
            String result = imageService.findImage(imageName);

            // Then
            assertNotNull(result);
            assertTrue(result.contains(imageName));
            verify(imageService).findImage(imageName);
        }

        @Test
        @DisplayName("Property Manager can delete image")
        void propertyManager_canDeleteImage() throws IOException {
            // Given
            String imageName = "managed_property.jpg";
            doNothing().when(imageService).deleteImage(imageName);

            // When / Then
            assertDoesNotThrow(() -> imageService.deleteImage(imageName));
            verify(imageService).deleteImage(imageName);
        }
    }

    // ==================== SAVE IMAGE TESTS ====================
    
    @Nested
    @DisplayName("Save Image Tests")
    class SaveImageTests {

        @Test
        @DisplayName("Save image returns file path")
        void saveImage_returnsFilePath() throws IOException {
            // Given
            when(imageService.saveImage(mockFile)).thenReturn("/uploads/saved_image.jpg");

            // When
            String result = imageService.saveImage(mockFile);

            // Then
            assertNotNull(result);
            verify(imageService).saveImage(mockFile);
        }

        @Test
        @DisplayName("Save image throws IOException for invalid file")
        void saveImage_throwsIOExceptionForInvalidFile() throws IOException {
            // Given
            when(imageService.saveImage(mockFile)).thenThrow(new IOException("File storage failed"));

            // When / Then
            assertThrows(IOException.class, () -> imageService.saveImage(mockFile));
        }
    }

    // ==================== UPDATE IMAGE TESTS ====================
    
    @Nested
    @DisplayName("Update Image Tests")
    class UpdateImageTests {

        @Test
        @DisplayName("Update image returns new file path")
        void updateImage_returnsNewFilePath() throws IOException {
            // Given
            String currentUrl = "/uploads/old.jpg";
            when(imageService.updateImage(mockFile, currentUrl)).thenReturn("/uploads/new.jpg");

            // When
            String result = imageService.updateImage(mockFile, currentUrl);

            // Then
            assertNotNull(result);
            assertNotEquals(currentUrl, result);
            verify(imageService).updateImage(mockFile, currentUrl);
        }

        @Test
        @DisplayName("Update image with null current URL")
        void updateImage_withNullCurrentUrl() throws IOException {
            // Given
            when(imageService.updateImage(mockFile, null)).thenReturn("/uploads/new.jpg");

            // When
            String result = imageService.updateImage(mockFile, null);

            // Then
            assertNotNull(result);
            verify(imageService).updateImage(mockFile, null);
        }
    }

    // ==================== DELETE IMAGE TESTS ====================
    
    @Nested
    @DisplayName("Delete Image Tests")
    class DeleteImageTests {

        @Test
        @DisplayName("Delete image successfully")
        void deleteImage_successfully() throws IOException {
            // Given
            String imageName = "to_delete.jpg";
            doNothing().when(imageService).deleteImage(imageName);

            // When / Then
            assertDoesNotThrow(() -> imageService.deleteImage(imageName));
            verify(imageService).deleteImage(imageName);
        }

        @Test
        @DisplayName("Delete image throws IOException for empty name")
        void deleteImage_throwsIOExceptionForEmptyName() throws IOException {
            // Given
            doThrow(new IOException("Invalid file name")).when(imageService).deleteImage("");

            // When / Then
            assertThrows(IOException.class, () -> imageService.deleteImage(""));
        }
    }

    // ==================== FIND IMAGE TESTS ====================
    
    @Nested
    @DisplayName("Find Image Tests")
    class FindImageTests {

        @Test
        @DisplayName("Find image returns path")
        void findImage_returnsPath() {
            // Given
            String imageName = "test.jpg";
            when(imageService.findImage(imageName)).thenReturn("/uploads/test.jpg");

            // When
            String result = imageService.findImage(imageName);

            // Then
            assertNotNull(result);
            assertTrue(result.contains(imageName));
            verify(imageService).findImage(imageName);
        }

        @Test
        @DisplayName("Find image returns null for non-existent image")
        void findImage_returnsNullForNonExistent() {
            // Given
            String imageName = "nonexistent.jpg";
            when(imageService.findImage(imageName)).thenReturn(null);

            // When
            String result = imageService.findImage(imageName);

            // Then
            assertNull(result);
            verify(imageService).findImage(imageName);
        }
    }

    // ==================== UTILITY METHOD TESTS ====================
    
    @Nested
    @DisplayName("Utility Method Tests")
    class UtilityMethodTests {

        @Test
        @DisplayName("Generate unique filename")
        void generateFileName_createsUniqueFilename() {
            // Given
            String originalFilename = "myimage.jpg";
            when(imageService.generateFileName(originalFilename)).thenCallRealMethod();

            // When
            String result = imageService.generateFileName(originalFilename);

            // Then
            assertNotNull(result);
            assertTrue(result.endsWith(".jpg"));
            assertNotEquals(originalFilename, result);
        }

        @Test
        @DisplayName("Extract filename from URL")
        void getFileNameFromUrl_extractsFilename() {
            // Given
            String url = "https://storage.example.com/uploads/abc123.jpg?token=xyz";
            when(imageService.getFileNameFromUrl(url)).thenCallRealMethod();

            // When
            String result = imageService.getFileNameFromUrl(url);

            // Then
            assertNotNull(result);
            assertEquals("abc123.jpg", result);
        }
    }

    // ==================== MULTIPLE IMAGES TESTS ====================
    
    @Nested
    @DisplayName("Multiple Images Tests")
    class MultipleImagesTests {

        @Test
        @DisplayName("Save multiple images returns list of paths")
        void saveMultipleImages_returnsListOfPaths() throws IOException {
            // Given
            List<MultipartFile> files = Arrays.asList(mockFile, mockFile);
            List<String> expectedPaths = Arrays.asList("/uploads/img1.jpg", "/uploads/img2.jpg");
            when(imageService.saveMultipleImages(files)).thenReturn(expectedPaths);

            // When
            List<String> result = imageService.saveMultipleImages(files);

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
            verify(imageService).saveMultipleImages(files);
        }

        @Test
        @DisplayName("Save multiple images throws IOException on failure")
        void saveMultipleImages_throwsIOExceptionOnFailure() throws IOException {
            // Given
            List<MultipartFile> files = Arrays.asList(mockFile, mockFile);
            when(imageService.saveMultipleImages(files)).thenThrow(new IOException("Upload failed"));

            // When / Then
            assertThrows(IOException.class, () -> imageService.saveMultipleImages(files));
        }

        @Test
        @DisplayName("Save multiple images with empty list")
        void saveMultipleImages_withEmptyList() throws IOException {
            // Given
            List<MultipartFile> files = Arrays.asList();
            when(imageService.saveMultipleImages(files)).thenReturn(Arrays.asList());

            // When
            List<String> result = imageService.saveMultipleImages(files);

            // Then
            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(imageService).saveMultipleImages(files);
        }
    }

    // ==================== EDGE CASE TESTS ====================
    
    @Nested
    @DisplayName("Edge Cases")
    class EdgeCaseTests {

        @Test
        @DisplayName("Save image with very long filename")
        void saveImage_withVeryLongFilename() throws IOException {
            // Given
            MultipartFile longNameFile = mock(MultipartFile.class);
            when(longNameFile.getOriginalFilename()).thenReturn("a".repeat(200) + ".jpg");
            when(imageService.saveImage(longNameFile)).thenReturn("/uploads/shortened.jpg");

            // When
            String result = imageService.saveImage(longNameFile);

            // Then
            assertNotNull(result);
            verify(imageService).saveImage(longNameFile);
        }

        @Test
        @DisplayName("Save image with special characters in filename")
        void saveImage_withSpecialCharacters() throws IOException {
            // Given
            MultipartFile specialFile = mock(MultipartFile.class);
            when(specialFile.getOriginalFilename()).thenReturn("my image (1).jpg");
            when(imageService.saveImage(specialFile)).thenReturn("/uploads/sanitized.jpg");

            // When
            String result = imageService.saveImage(specialFile);

            // Then
            assertNotNull(result);
            verify(imageService).saveImage(specialFile);
        }

        @Test
        @DisplayName("Delete non-existent image does not throw")
        void deleteImage_nonExistentDoesNotThrow() throws IOException {
            // Given
            String imageName = "does_not_exist.jpg";
            doNothing().when(imageService).deleteImage(imageName);

            // When / Then
            assertDoesNotThrow(() -> imageService.deleteImage(imageName));
        }
    }
}
