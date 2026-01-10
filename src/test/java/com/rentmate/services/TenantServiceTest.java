package com.rentmate.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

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

import com.rentmate.models.Tenant;
import com.rentmate.models.User;
import com.rentmate.repositories.TenantRepository;
import com.rentmate.services.impl.TenantServiceImpl;

/**
 * =============================================================================
 * TENANT SERVICE UNIT TESTS
 * =============================================================================
 * 
 * Comprehensive tests for TenantService covering all tenant-related operations.
 * Tests CRUD operations for tenant management.
 * 
 * PBIs Covered:
 * - Tenant registration and management
 * - Tenant profile operations
 * =============================================================================
 */
@ExtendWith(MockitoExtension.class)
class TenantServiceTest {

    @Mock
    private TenantRepository tenantRepository;

    @InjectMocks
    private TenantServiceImpl tenantService;

    private Tenant testTenant;
    private Tenant testTenant2;

    @BeforeEach
    void setUp() {
        // Set up test tenant 1
        testTenant = new Tenant();
        testTenant.setUserId(1L);
        testTenant.setEmail("tenant1@test.com");
        testTenant.setFirstName("John");
        testTenant.setLastName("Doe");
        testTenant.setPhoneNumber("555-0101");
        testTenant.setUserType(User.UserType.TENANT);

        // Set up test tenant 2
        testTenant2 = new Tenant();
        testTenant2.setUserId(2L);
        testTenant2.setEmail("tenant2@test.com");
        testTenant2.setFirstName("Jane");
        testTenant2.setLastName("Smith");
        testTenant2.setPhoneNumber("555-0102");
        testTenant2.setUserType(User.UserType.TENANT);
    }

    // =========================================================================
    // GET ALL TENANTS TESTS
    // =========================================================================
    @Nested
    @DisplayName("GetAllTenants Tests")
    class GetAllTenantsTests {

        @Test
        @DisplayName("Should return all tenants when tenants exist")
        void testGetAllTenants_ReturnsAllTenants() {
            // Arrange
            when(tenantRepository.findAll()).thenReturn(Arrays.asList(testTenant, testTenant2));

            // Act
            List<Tenant> result = tenantService.getAllTenants();

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
            verify(tenantRepository).findAll();
        }

        @Test
        @DisplayName("Should return empty list when no tenants exist")
        void testGetAllTenants_ReturnsEmptyList() {
            // Arrange
            when(tenantRepository.findAll()).thenReturn(Arrays.asList());

            // Act
            List<Tenant> result = tenantService.getAllTenants();

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(tenantRepository).findAll();
        }

        @Test
        @DisplayName("Should return tenants with correct details")
        void testGetAllTenants_CorrectDetails() {
            // Arrange
            when(tenantRepository.findAll()).thenReturn(Arrays.asList(testTenant));

            // Act
            List<Tenant> result = tenantService.getAllTenants();

            // Assert
            assertEquals(1, result.size());
            Tenant returned = result.get(0);
            assertEquals("tenant1@test.com", returned.getEmail());
            assertEquals("John", returned.getFirstName());
            assertEquals("Doe", returned.getLastName());
        }
    }

    // =========================================================================
    // SAVE TENANT TESTS
    // =========================================================================
    @Nested
    @DisplayName("Save Tenant Tests")
    class SaveTenantTests {

        @Test
        @DisplayName("Should save new tenant successfully")
        void testSaveTenant_Success() {
            // Arrange
            when(tenantRepository.save(any(Tenant.class))).thenReturn(testTenant);

            // Act
            Tenant result = tenantService.save(testTenant);

            // Assert
            assertNotNull(result);
            assertEquals("tenant1@test.com", result.getEmail());
            verify(tenantRepository).save(testTenant);
        }

        @Test
        @DisplayName("Should save tenant with all fields populated")
        void testSaveTenant_AllFieldsPopulated() {
            // Arrange
            testTenant.setPhoneNumber("555-0101");
            when(tenantRepository.save(any(Tenant.class))).thenReturn(testTenant);

            // Act
            Tenant result = tenantService.save(testTenant);

            // Assert
            assertNotNull(result);
            assertEquals("555-0101", result.getPhoneNumber());
            assertEquals("John", result.getFirstName());
        }

        @Test
        @DisplayName("Should return saved tenant with generated ID")
        void testSaveTenant_GeneratesId() {
            // Arrange
            Tenant newTenant = new Tenant();
            newTenant.setEmail("new@test.com");
            newTenant.setFirstName("New");
            newTenant.setLastName("Tenant");
            
            Tenant savedTenant = new Tenant();
            savedTenant.setUserId(100L);
            savedTenant.setEmail("new@test.com");
            savedTenant.setFirstName("New");
            savedTenant.setLastName("Tenant");
            
            when(tenantRepository.save(any(Tenant.class))).thenReturn(savedTenant);

            // Act
            Tenant result = tenantService.save(newTenant);

            // Assert
            assertNotNull(result.getUserId());
            assertEquals(100L, result.getUserId());
        }
    }

    // =========================================================================
    // UPDATE TENANT TESTS
    // =========================================================================
    @Nested
    @DisplayName("Update Tenant Tests")
    class UpdateTenantTests {

        @Test
        @DisplayName("Should update tenant successfully when tenant exists")
        void testUpdateTenant_Success() throws Exception {
            // Arrange
            Tenant updateDetails = new Tenant();
            updateDetails.setFirstName("Updated");
            updateDetails.setLastName("Name");
            updateDetails.setPhoneNumber("555-9999");
            
            when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
            when(tenantRepository.save(any(Tenant.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            Tenant result = tenantService.update(1L, updateDetails);

            // Assert
            assertNotNull(result);
            assertEquals("Updated", result.getFirstName());
            assertEquals("Name", result.getLastName());
            assertEquals("555-9999", result.getPhoneNumber());
        }

        @Test
        @DisplayName("Should throw exception when tenant not found")
        void testUpdateTenant_NotFound() {
            // Arrange
            when(tenantRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(Exception.class, () -> tenantService.update(999L, testTenant));
        }

        @Test
        @DisplayName("Should update only provided fields")
        void testUpdateTenant_PartialUpdate() throws Exception {
            // Arrange
            Tenant updateDetails = new Tenant();
            updateDetails.setPhoneNumber("555-8888");
            // FirstName and LastName not set - should preserve original
            
            when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
            when(tenantRepository.save(any(Tenant.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            Tenant result = tenantService.update(1L, updateDetails);

            // Assert
            assertEquals("555-8888", result.getPhoneNumber());
            // Original values should be preserved
            assertEquals("John", result.getFirstName());
        }

        @Test
        @DisplayName("Should update tenant phone number")
        void testUpdateTenant_UpdatePhone() throws Exception {
            // Arrange
            Tenant updateDetails = new Tenant();
            updateDetails.setPhoneNumber("555-1234");
            
            when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
            when(tenantRepository.save(any(Tenant.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            Tenant result = tenantService.update(1L, updateDetails);

            // Assert
            assertEquals("555-1234", result.getPhoneNumber());
        }
    }

    // =========================================================================
    // TENANT VALIDATION TESTS
    // =========================================================================
    @Nested
    @DisplayName("Tenant Validation Tests")
    class TenantValidationTests {

        @Test
        @DisplayName("Tenant should have correct user type")
        void testTenantUserType() {
            // Assert
            assertEquals(User.UserType.TENANT, testTenant.getUserType());
        }

        @Test
        @DisplayName("Tenant email should be properly set")
        void testTenantEmail() {
            // Assert
            assertEquals("tenant1@test.com", testTenant.getEmail());
        }

        @Test
        @DisplayName("Tenant full name should be retrievable")
        void testTenantFullName() {
            // Assert
            assertEquals("John", testTenant.getFirstName());
            assertEquals("Doe", testTenant.getLastName());
        }
    }
}
