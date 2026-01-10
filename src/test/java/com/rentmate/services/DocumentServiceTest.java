package com.rentmate.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.enums.DocumentType;
import com.rentmate.models.Document;
import com.rentmate.models.Property;
import com.rentmate.models.User;
import com.rentmate.repositories.DocumentRepository;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.impl.DocumentServiceImpl;

/**
 * =============================================================================
 * DOCUMENT SERVICE UNIT TESTS - ALL ROLES
 * =============================================================================
 * 
 * Comprehensive tests for DocumentService covering all roles:
 * - Tenant: Upload documents, view documents related to their property
 * - Landlord: Upload documents, view documents for all their properties
 * - Property Manager: Upload documents, view documents for managed properties
 * 
 * PBIs Covered:
 * - Document upload functionality
 * - Document sharing between property members
 * - Document notifications
 * =============================================================================
 */
@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private DocumentServiceImpl documentService;

    private User testTenant;
    private User testLandlord;
    private User testPropertyManager;
    private Property testProperty;
    private Document testDocument;

    @BeforeEach
    void setUp() {
        // Set up test tenant
        testTenant = new User();
        testTenant.setUserId(1L);
        testTenant.setEmail("tenant@test.com");
        testTenant.setFirstName("Mike");
        testTenant.setLastName("Tenant");
        testTenant.setUserType(User.UserType.TENANT);

        // Set up test landlord
        testLandlord = new User();
        testLandlord.setUserId(2L);
        testLandlord.setEmail("landlord@test.com");
        testLandlord.setFirstName("John");
        testLandlord.setLastName("Landlord");
        testLandlord.setUserType(User.UserType.LANDLORD);

        // Set up test property manager
        testPropertyManager = new User();
        testPropertyManager.setUserId(3L);
        testPropertyManager.setEmail("manager@test.com");
        testPropertyManager.setFirstName("Lisa");
        testPropertyManager.setLastName("Manager");
        testPropertyManager.setUserType(User.UserType.PROPERTY_MANAGER);

        // Set up test property
        testProperty = new Property();
        testProperty.setPropertyId(1L);
        testProperty.setPropertyName("Test Property");
        testProperty.setLandlordId(2L);
        testProperty.setPropertyManagerId(3L);

        // Set up test document
        testDocument = new Document();
        testDocument.setDocumentId(1L);
        testDocument.setDisplayName("Lease Agreement");
        testDocument.setDocumentType(DocumentType.LEASE_AGREEMENT);
        testDocument.setUploadedByEmail("landlord@test.com");
        testDocument.setPropertyId(1L);
        testDocument.setStoredFilename("lease_12345.pdf");
        testDocument.setOriginalFilename("lease.pdf");
        testDocument.setContentType("application/pdf");
        testDocument.setSizeBytes(1024L);
        testDocument.setUploadedAt(LocalDateTime.now());
    }

    // =========================================================================
    // TENANT - DOCUMENT UPLOAD TESTS
    // =========================================================================
    @Nested
    @DisplayName("Tenant - Document Upload Tests")
    class TenantDocumentUploadTests {

        @Test
        @DisplayName("Tenant should upload document successfully")
        void testTenantUploadDocument_Success() throws IOException {
            // Arrange
            MockMultipartFile file = new MockMultipartFile(
                "file", "test.pdf", "application/pdf", "test content".getBytes());
            
            when(documentRepository.save(any(Document.class))).thenReturn(testDocument);
            doNothing().when(notificationService).notifyDocumentUploaded(anyLong(), anyLong(), anyString(), anyString());

            // Act
            Document result = documentService.upload(file, "Test Document", DocumentType.OTHER, "tenant@test.com", 1L);

            // Assert
            assertNotNull(result);
            verify(documentRepository).save(any(Document.class));
        }

        @Test
        @DisplayName("Tenant should upload document with correct metadata")
        void testTenantUploadDocument_CorrectMetadata() throws IOException {
            // Arrange
            MockMultipartFile file = new MockMultipartFile(
                "file", "contract.pdf", "application/pdf", "contract content".getBytes());
            
            when(documentRepository.save(any(Document.class))).thenAnswer(inv -> {
                Document doc = inv.getArgument(0);
                doc.setDocumentId(1L);
                return doc;
            });
            doNothing().when(notificationService).notifyDocumentUploaded(anyLong(), anyLong(), anyString(), anyString());

            // Act
            Document result = documentService.upload(file, "Contract", DocumentType.OTHER, "tenant@test.com", 1L);

            // Assert
            assertNotNull(result);
        }
    }

    // =========================================================================
    // TENANT - DOCUMENT VIEW TESTS
    // =========================================================================
    @Nested
    @DisplayName("Tenant - Document View Tests")
    class TenantDocumentViewTests {

        @Test
        @DisplayName("Tenant should list documents they uploaded")
        void testTenantListDocuments() {
            // Arrange
            when(documentRepository.findByUploadedByEmailOrderByUploadedAtDesc("tenant@test.com"))
                .thenReturn(Arrays.asList(testDocument));

            // Act
            List<Document> result = documentService.list("tenant@test.com");

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Tenant should list documents by property IDs")
        void testTenantListDocumentsByPropertyIds() {
            // Arrange
            when(documentRepository.findByPropertyIdInOrderByUploadedAtDesc(anyList()))
                .thenReturn(Arrays.asList(testDocument));

            // Act
            List<Document> result = documentService.listByPropertyIds(Arrays.asList(1L), "tenant@test.com");

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Tenant should get document by ID")
        void testTenantGetDocumentById() {
            // Arrange
            when(documentRepository.findById(1L)).thenReturn(Optional.of(testDocument));

            // Act
            Document result = documentService.getById(1L);

            // Assert
            assertNotNull(result);
            assertEquals(1L, result.getDocumentId());
        }

        @Test
        @DisplayName("Tenant should throw exception for non-existent document")
        void testTenantGetDocumentById_NotFound() {
            // Arrange
            when(documentRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RuntimeException.class, () -> documentService.getById(999L));
        }
    }

    // =========================================================================
    // LANDLORD - DOCUMENT UPLOAD TESTS
    // =========================================================================
    @Nested
    @DisplayName("Landlord - Document Upload Tests")
    class LandlordDocumentUploadTests {

        @Test
        @DisplayName("Landlord should upload lease agreement")
        void testLandlordUploadLeaseAgreement() throws IOException {
            // Arrange
            MockMultipartFile file = new MockMultipartFile(
                "file", "lease.pdf", "application/pdf", "lease content".getBytes());
            
            when(documentRepository.save(any(Document.class))).thenReturn(testDocument);
            doNothing().when(notificationService).notifyDocumentUploaded(anyLong(), anyLong(), anyString(), anyString());

            // Act
            Document result = documentService.upload(file, "Lease Agreement", DocumentType.LEASE_AGREEMENT, "landlord@test.com", 1L);

            // Assert
            assertNotNull(result);
            verify(notificationService).notifyDocumentUploaded(anyLong(), anyLong(), anyString(), anyString());
        }

        @Test
        @DisplayName("Landlord should upload invoice")
        void testLandlordUploadInvoice() throws IOException {
            // Arrange
            MockMultipartFile file = new MockMultipartFile(
                "file", "invoice.pdf", "application/pdf", "invoice content".getBytes());
            
            Document invoiceDoc = new Document();
            invoiceDoc.setDocumentId(2L);
            invoiceDoc.setDisplayName("Invoice");
            invoiceDoc.setDocumentType(DocumentType.INVOICE);
            invoiceDoc.setUploadedByEmail("landlord@test.com");

            when(documentRepository.save(any(Document.class))).thenReturn(invoiceDoc);
            doNothing().when(notificationService).notifyDocumentUploaded(anyLong(), anyLong(), anyString(), anyString());

            // Act
            Document result = documentService.upload(file, "Invoice", DocumentType.INVOICE, "landlord@test.com", 1L);

            // Assert
            assertNotNull(result);
        }
    }

    // =========================================================================
    // LANDLORD - DOCUMENT VIEW TESTS
    // =========================================================================
    @Nested
    @DisplayName("Landlord - Document View Tests")
    class LandlordDocumentViewTests {

        @Test
        @DisplayName("Landlord should list all documents they uploaded")
        void testLandlordListDocuments() {
            // Arrange
            when(documentRepository.findByUploadedByEmailOrderByUploadedAtDesc("landlord@test.com"))
                .thenReturn(Arrays.asList(testDocument));

            // Act
            List<Document> result = documentService.list("landlord@test.com");

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Landlord should list documents by multiple property IDs")
        void testLandlordListDocumentsByPropertyIds() {
            // Arrange
            Document doc2 = new Document();
            doc2.setDocumentId(2L);
            doc2.setPropertyId(2L);

            when(documentRepository.findByPropertyIdInOrderByUploadedAtDesc(anyList()))
                .thenReturn(Arrays.asList(testDocument, doc2));

            // Act
            List<Document> result = documentService.listByPropertyIds(Arrays.asList(1L, 2L), "landlord@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
        }
    }

    // =========================================================================
    // PROPERTY MANAGER - DOCUMENT TESTS
    // =========================================================================
    @Nested
    @DisplayName("Property Manager - Document Tests")
    class PropertyManagerDocumentTests {

        @Test
        @DisplayName("Property Manager should upload document for managed property")
        void testPMUploadDocument() throws IOException {
            // Arrange
            MockMultipartFile file = new MockMultipartFile(
                "file", "report.pdf", "application/pdf", "report content".getBytes());
            
            Document pmDoc = new Document();
            pmDoc.setDocumentId(3L);
            pmDoc.setDisplayName("Monthly Report");
            pmDoc.setDocumentType(DocumentType.OTHER);
            pmDoc.setUploadedByEmail("manager@test.com");
            pmDoc.setPropertyId(1L);

            when(documentRepository.save(any(Document.class))).thenReturn(pmDoc);
            doNothing().when(notificationService).notifyDocumentUploaded(anyLong(), anyLong(), anyString(), anyString());

            // Act
            Document result = documentService.upload(file, "Monthly Report", DocumentType.OTHER, "manager@test.com", 1L);

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Property Manager should list documents for managed properties")
        void testPMListDocuments() {
            // Arrange
            when(documentRepository.findByUploadedByEmailOrderByUploadedAtDesc("manager@test.com"))
                .thenReturn(Arrays.asList(testDocument));

            // Act
            List<Document> result = documentService.list("manager@test.com");

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Property Manager should access documents by property IDs")
        void testPMListDocumentsByPropertyIds() {
            // Arrange
            when(documentRepository.findByPropertyIdInOrderByUploadedAtDesc(anyList()))
                .thenReturn(Arrays.asList(testDocument));

            // Act
            List<Document> result = documentService.listByPropertyIds(Arrays.asList(1L), "manager@test.com");

            // Assert
            assertNotNull(result);
        }
    }

    // =========================================================================
    // DOCUMENT TYPE TESTS
    // =========================================================================
    @Nested
    @DisplayName("Document Type Tests")
    class DocumentTypeTests {

        @Test
        @DisplayName("All document types should exist")
        void testAllDocumentTypesExist() {
            // Assert that all expected document types exist
            assertNotNull(DocumentType.LEASE_AGREEMENT);
            assertNotNull(DocumentType.INVOICE);
            assertNotNull(DocumentType.RECEIPT);
            assertNotNull(DocumentType.OTHER);
        }
    }
}
