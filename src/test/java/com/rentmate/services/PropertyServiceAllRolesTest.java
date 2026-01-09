package com.rentmate.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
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

import com.rentmate.dto.property.AssignTenantRequest;
import com.rentmate.dto.property.CreatePropertyRequest;
import com.rentmate.dto.property.PropertyDTO;
import com.rentmate.models.Property;
import com.rentmate.models.User;
import com.rentmate.repositories.LeaseAgreementRepository;
import com.rentmate.repositories.PropertyImageRepository;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.impl.PropertyServiceImpl;

/**
 * =============================================================================
 * PROPERTY SERVICE UNIT TESTS - ALL ROLES
 * =============================================================================
 * 
 * Comprehensive tests for PropertyService covering all roles:
 * - Tenant: Search properties, view property details
 * - Landlord: Create, update, delete properties, assign managers/tenants
 * - Property Manager: View managed properties, update property details
 * 
 * PBIs Covered:
 * - P1: Landlord creates property listing
 * - P2: Landlord edits property details
 * - P3: Landlord deletes property
 * - P4: Tenant searches for properties
 * - P5: Property manager views managed properties
 * =============================================================================
 */
@ExtendWith(MockitoExtension.class)
class PropertyServiceAllRolesTest {

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private PropertyImageRepository propertyImageRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private LeaseAgreementRepository leaseAgreementRepository;

    @InjectMocks
    private PropertyServiceImpl propertyService;

    private User testTenant;
    private User testLandlord;
    private User testPropertyManager;
    private Property testProperty;
    private Property testProperty2;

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

        // Set up test property 1
        testProperty = new Property();
        testProperty.setPropertyId(1L);
        testProperty.setLandlordId(2L);
        testProperty.setPropertyName("Sunset Apartments");
        testProperty.setPropertyType(Property.PropertyType.APARTMENT);
        testProperty.setAddressLine1("123 Sunset Blvd");
        testProperty.setCity("Los Angeles");
        testProperty.setStateProvince("California");
        testProperty.setCountry("USA");
        testProperty.setNumberOfBedrooms(2);
        testProperty.setNumberOfBathrooms(new BigDecimal("1.5"));
        testProperty.setMonthlyRent(new BigDecimal("2500.00"));
        testProperty.setAvailabilityStatus(Property.AvailabilityStatus.AVAILABLE);
        testProperty.setIsActive(true);

        // Set up test property 2
        testProperty2 = new Property();
        testProperty2.setPropertyId(2L);
        testProperty2.setLandlordId(2L);
        testProperty2.setPropertyName("Downtown Condo");
        testProperty2.setPropertyType(Property.PropertyType.CONDO);
        testProperty2.setCity("New York");
        testProperty2.setMonthlyRent(new BigDecimal("3500.00"));
        testProperty2.setAvailabilityStatus(Property.AvailabilityStatus.AVAILABLE);
        testProperty2.setIsActive(true);
    }

    // =========================================================================
    // TENANT - SEARCH PROPERTIES TESTS (PBI P4)
    // =========================================================================
    @Nested
    @DisplayName("Tenant - Search Properties Tests (PBI P4)")
    class TenantSearchPropertiesTests {

        @Test
        @DisplayName("Tenant should see all available properties")
        void testGetAvailableProperties() {
            // Arrange
            when(propertyRepository.findByAvailabilityStatus(Property.AvailabilityStatus.AVAILABLE))
                .thenReturn(Arrays.asList(testProperty, testProperty2));
            when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
            when(userRepository.findById(any())).thenReturn(Optional.of(testLandlord));

            // Act
            List<PropertyDTO> result = propertyService.getAvailableProperties();

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("Tenant should see visible properties only")
        void testGetVisiblePropertiesForTenants() {
            // Arrange
            when(propertyRepository.findByAvailabilityStatus(Property.AvailabilityStatus.AVAILABLE))
                .thenReturn(Arrays.asList(testProperty));
            when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
            when(userRepository.findById(any())).thenReturn(Optional.of(testLandlord));

            // Act
            List<PropertyDTO> result = propertyService.getVisiblePropertiesForTenants();

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Tenant should search properties by city")
        void testSearchPropertiesByCity() {
            // Arrange
            when(propertyRepository.findByCity("Los Angeles"))
                .thenReturn(Arrays.asList(testProperty));
            when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
            when(userRepository.findById(any())).thenReturn(Optional.of(testLandlord));

            // Act
            List<PropertyDTO> result = propertyService.searchProperties("Los Angeles", null, null, null);

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Tenant should search properties by type")
        void testSearchPropertiesByType() {
            // Arrange - use findAll for more flexible searching
            when(propertyRepository.findAll())
                .thenReturn(Arrays.asList(testProperty));
            when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
            when(userRepository.findById(any())).thenReturn(Optional.of(testLandlord));

            // Act
            List<PropertyDTO> result = propertyService.searchProperties(null, "APARTMENT", null, null);

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Tenant should search properties by bedrooms")
        void testSearchPropertiesByBedrooms() {
            // Arrange
            when(propertyRepository.findAll())
                .thenReturn(Arrays.asList(testProperty));
            when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
            when(userRepository.findById(any())).thenReturn(Optional.of(testLandlord));

            // Act
            List<PropertyDTO> result = propertyService.searchProperties(null, null, 2, 3);

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Tenant should get property by ID")
        void testGetPropertyById() {
            // Arrange
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(propertyImageRepository.findByPropertyId(1L)).thenReturn(Collections.emptyList());
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));

            // Act
            PropertyDTO result = propertyService.getPropertyById(1L);

            // Assert
            assertNotNull(result);
            assertEquals("Sunset Apartments", result.getPropertyName());
        }

        @Test
        @DisplayName("Tenant should get exception for non-existent property")
        void testGetPropertyById_NotFound() {
            // Arrange
            when(propertyRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(Exception.class, () -> propertyService.getPropertyById(999L));
        }
    }

    // =========================================================================
    // LANDLORD - CREATE PROPERTY TESTS (PBI P1)
    // =========================================================================
    @Nested
    @DisplayName("Landlord - Create Property Tests (PBI P1)")
    class LandlordCreatePropertyTests {

        @Test
        @DisplayName("Landlord should create property successfully")
        void testCreateProperty() {
            // Arrange
            CreatePropertyRequest request = new CreatePropertyRequest();
            request.setPropertyName("New Property");
            request.setPropertyType("APARTMENT");
            request.setAddressLine1("456 New St");
            request.setCity("San Francisco");
            request.setMonthlyRent(new BigDecimal("3000.00"));

            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
            when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));

            // Act
            PropertyDTO result = propertyService.createProperty(2L, request);

            // Assert
            assertNotNull(result);
            verify(propertyRepository).save(any(Property.class));
        }

        @Test
        @DisplayName("Landlord should create property with all fields")
        void testCreatePropertyWithAllFields() {
            // Arrange
            CreatePropertyRequest request = new CreatePropertyRequest();
            request.setPropertyName("Luxury Condo");
            request.setPropertyType("CONDO");
            request.setAddressLine1("789 Luxury Ave");
            request.setAddressLine2("Suite 100");
            request.setCity("Miami");
            request.setStateProvince("Florida");
            request.setPostalCode("33101");
            request.setCountry("USA");
            request.setNumberOfBedrooms(3);
            request.setNumberOfBathrooms(new BigDecimal("2.5"));
            request.setSquareFootage(new BigDecimal("2000"));
            request.setMonthlyRent(new BigDecimal("5000.00"));
            request.setDescription("Luxury waterfront condo");

            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
            when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));

            // Act
            PropertyDTO result = propertyService.createProperty(2L, request);

            // Assert
            assertNotNull(result);
        }
    }

    // =========================================================================
    // LANDLORD - UPDATE PROPERTY TESTS (PBI P2)
    // =========================================================================
    @Nested
    @DisplayName("Landlord - Update Property Tests (PBI P2)")
    class LandlordUpdatePropertyTests {

        @Test
        @DisplayName("Landlord should update property successfully")
        void testUpdateProperty() {
            // Arrange
            CreatePropertyRequest request = new CreatePropertyRequest();
            request.setPropertyName("Updated Name");
            request.setMonthlyRent(new BigDecimal("2800.00"));

            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
            when(propertyImageRepository.findByPropertyId(1L)).thenReturn(Collections.emptyList());
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));

            // Act
            PropertyDTO result = propertyService.updateProperty(1L, 2L, request, false);

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Landlord should update property status")
        void testUpdatePropertyStatus() {
            // Arrange
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(propertyRepository.save(any(Property.class))).thenAnswer(inv -> {
                Property p = inv.getArgument(0);
                p.setAvailabilityStatus(Property.AvailabilityStatus.RENTED);
                return p;
            });
            when(propertyImageRepository.findByPropertyId(1L)).thenReturn(Collections.emptyList());
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));

            // Act
            PropertyDTO result = propertyService.updatePropertyStatus(1L, "RENTED");

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Landlord should toggle property active status")
        void testUpdatePropertyActiveStatus() {
            // Arrange
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
            when(propertyImageRepository.findByPropertyId(1L)).thenReturn(Collections.emptyList());
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));

            // Act
            PropertyDTO result = propertyService.updatePropertyActiveStatus(1L, 2L, false, false);

            // Assert
            assertNotNull(result);
        }
    }

    // =========================================================================
    // LANDLORD - DELETE PROPERTY TESTS (PBI P3)
    // =========================================================================
    @Nested
    @DisplayName("Landlord - Delete Property Tests (PBI P3)")
    class LandlordDeletePropertyTests {

        @Test
        @DisplayName("Landlord should delete property successfully")
        void testDeleteProperty() {
            // Arrange
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            doNothing().when(propertyRepository).delete(any(Property.class));

            // Act & Assert
            assertDoesNotThrow(() -> propertyService.deleteProperty(1L, 2L, false));
            verify(propertyRepository).delete(any(Property.class));
        }

        @Test
        @DisplayName("Landlord should not delete other's property")
        void testDeleteProperty_NotOwner() {
            // Arrange
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));

            // Act & Assert
            assertThrows(Exception.class, () -> propertyService.deleteProperty(1L, 99L, false));
        }
    }

    // =========================================================================
    // LANDLORD - GET PROPERTIES TESTS
    // =========================================================================
    @Nested
    @DisplayName("Landlord - Get Properties Tests")
    class LandlordGetPropertiesTests {

        @Test
        @DisplayName("Landlord should get all their properties")
        void testGetPropertiesByLandlordId() {
            // Arrange
            when(propertyRepository.findByLandlordId(2L))
                .thenReturn(Arrays.asList(testProperty, testProperty2));
            when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));

            // Act
            List<PropertyDTO> result = propertyService.getPropertiesByLandlordId(2L);

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("Landlord should get all properties (admin view)")
        void testGetAllProperties() {
            // Arrange
            when(propertyRepository.findAll())
                .thenReturn(Arrays.asList(testProperty, testProperty2));
            when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
            when(userRepository.findById(any())).thenReturn(Optional.of(testLandlord));

            // Act
            List<PropertyDTO> result = propertyService.getAllProperties();

            // Assert
            assertNotNull(result);
        }
    }

    // =========================================================================
    // LANDLORD - ASSIGN PROPERTY MANAGER TESTS
    // =========================================================================
    @Nested
    @DisplayName("Landlord - Assign Property Manager Tests")
    class LandlordAssignManagerTests {

        @Test
        @DisplayName("Landlord should assign property manager")
        void testAssignPropertyManager() {
            // Arrange
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(userRepository.findById(3L)).thenReturn(Optional.of(testPropertyManager));
            when(propertyRepository.save(any(Property.class))).thenAnswer(inv -> {
                Property p = inv.getArgument(0);
                p.setPropertyManagerId(3L);
                return p;
            });
            when(propertyImageRepository.findByPropertyId(1L)).thenReturn(Collections.emptyList());
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));

            // Act
            PropertyDTO result = propertyService.assignPropertyManager(1L, 2L, 3L);

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Landlord should remove property manager")
        void testRemovePropertyManager() {
            // Arrange
            testProperty.setPropertyManagerId(3L);
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
            when(propertyImageRepository.findByPropertyId(1L)).thenReturn(Collections.emptyList());
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));

            // Act
            PropertyDTO result = propertyService.assignPropertyManager(1L, 2L, null);

            // Assert
            assertNotNull(result);
        }
    }

    // =========================================================================
    // LANDLORD - ASSIGN TENANT TESTS
    // =========================================================================
    @Nested
    @DisplayName("Landlord - Assign Tenant Tests")
    class LandlordAssignTenantTests {

        @Test
        @DisplayName("Landlord should assign tenant to property")
        void testAssignTenant() {
            // Arrange
            AssignTenantRequest request = new AssignTenantRequest();
            request.setTenantEmail("tenant@test.com");
            request.setStartDate(java.time.LocalDate.now());
            request.setEndDate(java.time.LocalDate.now().plusYears(1));
            request.setMonthlyRent(new BigDecimal("2500.00"));

            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
            when(leaseAgreementRepository.save(any())).thenReturn(null);
            when(propertyImageRepository.findByPropertyId(1L)).thenReturn(Collections.emptyList());

            // Act
            PropertyDTO result = propertyService.assignTenant(1L, 2L, request);

            // Assert
            assertNotNull(result);
        }
    }

    // =========================================================================
    // PROPERTY MANAGER - VIEW MANAGED PROPERTIES TESTS (PBI P5)
    // =========================================================================
    @Nested
    @DisplayName("Property Manager - View Managed Properties Tests (PBI P5)")
    class PropertyManagerViewPropertiesTests {

        @Test
        @DisplayName("Property Manager should view managed properties")
        void testGetPropertiesByManagerId() {
            // Arrange
            testProperty.setPropertyManagerId(3L);
            when(propertyRepository.findAll())
                .thenReturn(Arrays.asList(testProperty));
            when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
            when(userRepository.findById(any())).thenReturn(Optional.of(testLandlord));

            // Act
            List<PropertyDTO> result = propertyService.getPropertiesByManagerId(3L);

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Property Manager should see empty list when no managed properties")
        void testGetPropertiesByManagerId_Empty() {
            // Arrange
            when(propertyRepository.findAll())
                .thenReturn(Collections.emptyList());

            // Act
            List<PropertyDTO> result = propertyService.getPropertiesByManagerId(3L);

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    // =========================================================================
    // PROPERTY MANAGER - UPDATE PROPERTY TESTS
    // =========================================================================
    @Nested
    @DisplayName("Property Manager - Update Property Tests")
    class PropertyManagerUpdatePropertyTests {

        @Test
        @DisplayName("Property Manager should update managed property")
        void testPropertyManagerUpdateProperty() {
            // Arrange
            testProperty.setPropertyManagerId(3L);
            CreatePropertyRequest request = new CreatePropertyRequest();
            request.setPropertyName("PM Updated Name");

            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
            when(propertyImageRepository.findByPropertyId(1L)).thenReturn(Collections.emptyList());
            when(userRepository.findById(any())).thenReturn(Optional.of(testLandlord));

            // Act
            PropertyDTO result = propertyService.updateProperty(1L, 3L, request, true);

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Property Manager should toggle property active status")
        void testPropertyManagerToggleActiveStatus() {
            // Arrange
            testProperty.setPropertyManagerId(3L);
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
            when(propertyImageRepository.findByPropertyId(1L)).thenReturn(Collections.emptyList());
            when(userRepository.findById(any())).thenReturn(Optional.of(testLandlord));

            // Act
            PropertyDTO result = propertyService.updatePropertyActiveStatus(1L, 3L, false, true);

            // Assert
            assertNotNull(result);
        }
    }

    // =========================================================================
    // PROPERTY STATUS TESTS
    // =========================================================================
    @Nested
    @DisplayName("Property Status Tests")
    class PropertyStatusTests {

        @Test
        @DisplayName("All property statuses should exist")
        void testAllPropertyStatusesExist() {
            assertNotNull(Property.AvailabilityStatus.AVAILABLE);
            assertNotNull(Property.AvailabilityStatus.RENTED);
            assertNotNull(Property.AvailabilityStatus.PENDING);
            assertNotNull(Property.AvailabilityStatus.MAINTENANCE);
            assertNotNull(Property.AvailabilityStatus.UNAVAILABLE);
        }

        @Test
        @DisplayName("All property types should exist")
        void testAllPropertyTypesExist() {
            assertNotNull(Property.PropertyType.APARTMENT);
            assertNotNull(Property.PropertyType.HOUSE);
            assertNotNull(Property.PropertyType.CONDO);
            assertNotNull(Property.PropertyType.STUDIO);
            assertNotNull(Property.PropertyType.TOWNHOUSE);
        }
    }
}
