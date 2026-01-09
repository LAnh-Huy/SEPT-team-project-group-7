package com.rentmate.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.document.DocumentDTO;
import com.rentmate.enums.DocumentType;
import com.rentmate.models.Document;
import com.rentmate.models.Property;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.services.DocumentService;

/**
 * Comprehensive JUnit tests for DocumentController.
 * Tests all document endpoints across all user roles.
 */
@ExtendWith(MockitoExtension.class)
public class DocumentControllerTest {

    @Mock
    private DocumentService documentService;

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private MultipartFile mockFile;

    private DocumentController controller;

    private Document testDocument;
    private Property testProperty;

    @BeforeEach
    void setUp() {
        controller = new DocumentController(documentService, propertyRepository);

        // Setup test property
        testProperty = new Property();
        testProperty.setPropertyId(1L);
        testProperty.setPropertyName("Test Property");

        // Setup test document
        testDocument = new Document();
        testDocument.setDocumentId(1L);
        testDocument.setDisplayName("Test Document");
        testDocument.setDocumentType(DocumentType.LEASE_AGREEMENT);
        testDocument.setStoredFilename("stored_file.pdf");
        testDocument.setOriginalFilename("original.pdf");
        testDocument.setContentType("application/pdf");
        testDocument.setPropertyId(1L);

        // Setup mock file
        lenient().when(mockFile.getOriginalFilename()).thenReturn("test.pdf");
        lenient().when(mockFile.getContentType()).thenReturn("application/pdf");
        lenient().when(mockFile.getSize()).thenReturn(1024L);
    }

    // ==================== TENANT ROLE TESTS ====================
    
    @Nested
    @DisplayName("Tenant Role Tests")
    class TenantRoleTests {

        @Test
        @DisplayName("Tenant can list their documents")
        void tenant_canListDocuments() {
            // Given
            String email = "tenant@test.com";
            List<Document> documents = Arrays.asList(testDocument);
            when(documentService.list(email)).thenReturn(documents);
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));

            // When
            ResponseEntity<List<DocumentDTO>> response = controller.list(email, null);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(1, response.getBody().size());
            verify(documentService).list(email);
        }

        @Test
        @DisplayName("Tenant can download document")
        void tenant_canDownloadDocument() {
            // Given
            Resource resource = new ByteArrayResource("test content".getBytes());
            when(documentService.getById(1L)).thenReturn(testDocument);
            when(documentService.loadAsResource(1L)).thenReturn(resource);

            // When
            ResponseEntity<Resource> response = controller.download(1L);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            verify(documentService).loadAsResource(1L);
        }

        @Test
        @DisplayName("Tenant can preview document")
        void tenant_canPreviewDocument() {
            // Given
            Resource resource = new ByteArrayResource("test content".getBytes());
            when(documentService.getById(1L)).thenReturn(testDocument);
            when(documentService.loadAsResource(1L)).thenReturn(resource);

            // When
            ResponseEntity<Resource> response = controller.preview(1L);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
        }
    }

    // ==================== LANDLORD ROLE TESTS ====================
    
    @Nested
    @DisplayName("Landlord Role Tests")
    class LandlordRoleTests {

        @Test
        @DisplayName("Landlord can upload document")
        void landlord_canUploadDocument() throws IOException {
            // Given
            String email = "landlord@test.com";
            when(documentService.upload(any(MultipartFile.class), anyString(), any(DocumentType.class), 
                    anyString(), anyLong())).thenReturn(testDocument);
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));

            // When
            ResponseEntity<?> response = controller.upload(mockFile, "Test Doc", 
                    DocumentType.LEASE_AGREEMENT, 1L, email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(documentService).upload(any(MultipartFile.class), anyString(), 
                    any(DocumentType.class), anyString(), anyLong());
        }

        @Test
        @DisplayName("Landlord can list documents for property")
        void landlord_canListDocumentsForProperty() {
            // Given
            String email = "landlord@test.com";
            List<Long> propertyIds = Arrays.asList(1L);
            List<Document> documents = Arrays.asList(testDocument);
            when(documentService.listByPropertyIds(propertyIds, email)).thenReturn(documents);
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));

            // When
            ResponseEntity<List<DocumentDTO>> response = controller.list(email, propertyIds);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(documentService).listByPropertyIds(propertyIds, email);
        }

        @Test
        @DisplayName("Landlord can download document")
        void landlord_canDownloadDocument() {
            // Given
            Resource resource = new ByteArrayResource("test content".getBytes());
            when(documentService.getById(1L)).thenReturn(testDocument);
            when(documentService.loadAsResource(1L)).thenReturn(resource);

            // When
            ResponseEntity<Resource> response = controller.download(1L);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getHeaders().containsKey("Content-Disposition"));
        }
    }

    // ==================== PROPERTY MANAGER ROLE TESTS ====================
    
    @Nested
    @DisplayName("Property Manager Role Tests")
    class PropertyManagerRoleTests {

        @Test
        @DisplayName("Property Manager can upload document")
        void propertyManager_canUploadDocument() throws IOException {
            // Given
            String email = "pm@test.com";
            when(documentService.upload(any(MultipartFile.class), anyString(), any(DocumentType.class), 
                    anyString(), anyLong())).thenReturn(testDocument);
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));

            // When
            ResponseEntity<?> response = controller.upload(mockFile, "PM Document", 
                    DocumentType.RECEIPT, 1L, email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }

        @Test
        @DisplayName("Property Manager can list documents")
        void propertyManager_canListDocuments() {
            // Given
            String email = "pm@test.com";
            List<Document> documents = Arrays.asList(testDocument);
            when(documentService.list(email)).thenReturn(documents);
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));

            // When
            ResponseEntity<List<DocumentDTO>> response = controller.list(email, null);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
        }
    }

    // ==================== UPLOAD TESTS ====================
    
    @Nested
    @DisplayName("Upload Tests")
    class UploadTests {

        @Test
        @DisplayName("Upload document successfully")
        void uploadDocument_successfully() throws IOException {
            // Given
            String email = "user@test.com";
            when(documentService.upload(any(MultipartFile.class), anyString(), any(DocumentType.class), 
                    anyString(), isNull())).thenReturn(testDocument);

            // When
            ResponseEntity<?> response = controller.upload(mockFile, "Test Doc", 
                    DocumentType.LEASE_AGREEMENT, null, email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }

        @Test
        @DisplayName("Upload document with property ID")
        void uploadDocument_withPropertyId() throws IOException {
            // Given
            String email = "user@test.com";
            when(documentService.upload(any(MultipartFile.class), anyString(), any(DocumentType.class), 
                    anyString(), eq(1L))).thenReturn(testDocument);
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));

            // When
            ResponseEntity<?> response = controller.upload(mockFile, "Test Doc", 
                    DocumentType.LEASE_AGREEMENT, 1L, email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }

        @Test
        @DisplayName("Upload document throws IOException returns error")
        void uploadDocument_ioExceptionReturnsError() throws IOException {
            // Given
            String email = "user@test.com";
            when(documentService.upload(any(MultipartFile.class), anyString(), any(DocumentType.class), 
                    anyString(), isNull())).thenThrow(new IOException("Upload failed"));

            // When
            ResponseEntity<?> response = controller.upload(mockFile, "Test Doc", 
                    DocumentType.LEASE_AGREEMENT, null, email);

            // Then
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        }

        @Test
        @DisplayName("Upload document with invalid argument returns error")
        void uploadDocument_invalidArgumentReturnsError() throws IOException {
            // Given
            String email = "user@test.com";
            when(documentService.upload(any(MultipartFile.class), anyString(), any(DocumentType.class), 
                    anyString(), isNull())).thenThrow(new IllegalArgumentException("Invalid document"));

            // When
            ResponseEntity<?> response = controller.upload(mockFile, "Test Doc", 
                    DocumentType.LEASE_AGREEMENT, null, email);

            // Then
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        }
    }

    // ==================== LIST TESTS ====================
    
    @Nested
    @DisplayName("List Tests")
    class ListTests {

        @Test
        @DisplayName("List documents returns list")
        void listDocuments_returnsList() {
            // Given
            String email = "user@test.com";
            List<Document> documents = Arrays.asList(testDocument);
            when(documentService.list(email)).thenReturn(documents);
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));

            // When
            ResponseEntity<List<DocumentDTO>> response = controller.list(email, null);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().size());
        }

        @Test
        @DisplayName("List documents returns empty list")
        void listDocuments_returnsEmptyList() {
            // Given
            String email = "user@test.com";
            when(documentService.list(email)).thenReturn(Arrays.asList());

            // When
            ResponseEntity<List<DocumentDTO>> response = controller.list(email, null);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody().isEmpty());
        }

        @Test
        @DisplayName("List documents by property IDs")
        void listDocuments_byPropertyIds() {
            // Given
            String email = "user@test.com";
            List<Long> propertyIds = Arrays.asList(1L, 2L);
            List<Document> documents = Arrays.asList(testDocument);
            when(documentService.listByPropertyIds(propertyIds, email)).thenReturn(documents);
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));

            // When
            ResponseEntity<List<DocumentDTO>> response = controller.list(email, propertyIds);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(documentService).listByPropertyIds(propertyIds, email);
        }
    }

    // ==================== DOWNLOAD TESTS ====================
    
    @Nested
    @DisplayName("Download Tests")
    class DownloadTests {

        @Test
        @DisplayName("Download document returns resource")
        void downloadDocument_returnsResource() {
            // Given
            Resource resource = new ByteArrayResource("test content".getBytes());
            when(documentService.getById(1L)).thenReturn(testDocument);
            when(documentService.loadAsResource(1L)).thenReturn(resource);

            // When
            ResponseEntity<Resource> response = controller.download(1L);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("Download document sets correct content type")
        void downloadDocument_setsCorrectContentType() {
            // Given
            Resource resource = new ByteArrayResource("test content".getBytes());
            when(documentService.getById(1L)).thenReturn(testDocument);
            when(documentService.loadAsResource(1L)).thenReturn(resource);

            // When
            ResponseEntity<Resource> response = controller.download(1L);

            // Then
            assertEquals("application/pdf", response.getHeaders().getContentType().toString());
        }

        @Test
        @DisplayName("Download document sets attachment disposition")
        void downloadDocument_setsAttachmentDisposition() {
            // Given
            Resource resource = new ByteArrayResource("test content".getBytes());
            when(documentService.getById(1L)).thenReturn(testDocument);
            when(documentService.loadAsResource(1L)).thenReturn(resource);

            // When
            ResponseEntity<Resource> response = controller.download(1L);

            // Then
            assertTrue(response.getHeaders().getFirst("Content-Disposition").contains("attachment"));
        }
    }

    // ==================== PREVIEW TESTS ====================
    
    @Nested
    @DisplayName("Preview Tests")
    class PreviewTests {

        @Test
        @DisplayName("Preview document returns resource")
        void previewDocument_returnsResource() {
            // Given
            Resource resource = new ByteArrayResource("test content".getBytes());
            when(documentService.getById(1L)).thenReturn(testDocument);
            when(documentService.loadAsResource(1L)).thenReturn(resource);

            // When
            ResponseEntity<Resource> response = controller.preview(1L);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("Preview document sets inline disposition")
        void previewDocument_setsInlineDisposition() {
            // Given
            Resource resource = new ByteArrayResource("test content".getBytes());
            when(documentService.getById(1L)).thenReturn(testDocument);
            when(documentService.loadAsResource(1L)).thenReturn(resource);

            // When
            ResponseEntity<Resource> response = controller.preview(1L);

            // Then
            assertTrue(response.getHeaders().getFirst("Content-Disposition").contains("inline"));
        }
    }

    // ==================== EDGE CASE TESTS ====================
    
    @Nested
    @DisplayName("Edge Cases")
    class EdgeCaseTests {

        @Test
        @DisplayName("Download with null content type uses default")
        void downloadDocument_nullContentTypeUsesDefault() {
            // Given
            testDocument.setContentType(null);
            Resource resource = new ByteArrayResource("test content".getBytes());
            when(documentService.getById(1L)).thenReturn(testDocument);
            when(documentService.loadAsResource(1L)).thenReturn(resource);

            // When
            ResponseEntity<Resource> response = controller.download(1L);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("application/octet-stream", response.getHeaders().getContentType().toString());
        }

        @Test
        @DisplayName("Document without property ID")
        void listDocuments_withoutPropertyId() {
            // Given
            String email = "user@test.com";
            testDocument.setPropertyId(null);
            List<Document> documents = Arrays.asList(testDocument);
            when(documentService.list(email)).thenReturn(documents);

            // When
            ResponseEntity<List<DocumentDTO>> response = controller.list(email, null);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(propertyRepository, never()).findById(anyLong());
        }
    }
}
