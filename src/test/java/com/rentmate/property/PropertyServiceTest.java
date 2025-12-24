package com.rentmate.property;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rentmate.dto.property.CreatePropertyRequest;
import com.rentmate.dto.property.PropertyDTO;
import com.rentmate.models.Property;
import com.rentmate.models.User;
import com.rentmate.repositories.PropertyImageRepository;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.impl.PropertyServiceImpl;

/**
 * =============================================================================
 * PROPERTY SERVICE UNIT TESTS
 * =============================================================================
 *
 * Tests PropertyServiceImpl business logic with mocked repositories. Verifies
 * CRUD operations, filtering, authorization, and search.
 *
 * Total: 20 tests
 * =============================================================================
 */
@ExtendWith(MockitoExtension.class)
class PropertyServiceTest {

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private PropertyImageRepository propertyImageRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PropertyServiceImpl propertyService;

    private Property testProperty;
    private Property testProperty2;
    private User landlordUser;

    @BeforeEach
    void setUp() {
        // Set up landlord user
        landlordUser = new User();
        landlordUser.setUserId(100L);
        landlordUser.setEmail("landlord@test.com");
        landlordUser.setFirstName("John");
        landlordUser.setLastName("Landlord");

        // Set up test property 1
        testProperty = new Property();
        testProperty.setPropertyId(1L);
        testProperty.setLandlordId(100L);
        testProperty.setPropertyName("Sunset Apartments");
        testProperty.setPropertyType(Property.PropertyType.APARTMENT);
        testProperty.setAddressLine1("123 Sunset Blvd");
        testProperty.setCity("Los Angeles");
        testProperty.setStateProvince("California");
        testProperty.setPostalCode("90001");
        testProperty.setCountry("USA");
        testProperty.setNumberOfBedrooms(2);
        testProperty.setNumberOfBathrooms(new BigDecimal("1.5"));
        testProperty.setMonthlyRent(new BigDecimal("2500.00"));
        testProperty.setAvailabilityStatus(Property.AvailabilityStatus.AVAILABLE);
        testProperty.setIsActive(true);

        // Set up test property 2
        testProperty2 = new Property();
        testProperty2.setPropertyId(2L);
        testProperty2.setLandlordId(100L);
        testProperty2.setPropertyName("Downtown Condo");
        testProperty2.setPropertyType(Property.PropertyType.CONDO);
        testProperty2.setAddressLine1("456 Main St");
        testProperty2.setCity("New York");
        testProperty2.setStateProvince("New York");
        testProperty2.setPostalCode("10001");
        testProperty2.setCountry("USA");
        testProperty2.setNumberOfBedrooms(3);
        testProperty2.setNumberOfBathrooms(new BigDecimal("2.0"));
        testProperty2.setMonthlyRent(new BigDecimal("3500.00"));
        testProperty2.setAvailabilityStatus(Property.AvailabilityStatus.AVAILABLE);
        testProperty2.setIsActive(true);
    }

    // =========================================================================
    // GET ALL PROPERTIES TESTS
    // =========================================================================
    @Test
    @DisplayName("getAllProperties returns only active properties")
    void testGetAllPropertiesReturnsOnlyActive() {
        Property inactiveProperty = new Property();
        inactiveProperty.setPropertyId(3L);
        inactiveProperty.setIsActive(false);

        when(propertyRepository.findAll()).thenReturn(Arrays.asList(testProperty, testProperty2, inactiveProperty));
        when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
        when(userRepository.findById(any())).thenReturn(Optional.of(landlordUser));

        List<PropertyDTO> result = propertyService.getAllProperties();

        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getAllProperties returns empty list when no properties exist")
    void testGetAllPropertiesEmpty() {
        when(propertyRepository.findAll()).thenReturn(Collections.emptyList());

        List<PropertyDTO> result = propertyService.getAllProperties();

        assertTrue(result.isEmpty());
    }

    // =========================================================================
    // GET AVAILABLE PROPERTIES TESTS
    // =========================================================================
    @Test
    @DisplayName("getAvailableProperties returns only available and active properties")
    void testGetAvailableProperties() {
        Property rentedProperty = new Property();
        rentedProperty.setPropertyId(3L);
        rentedProperty.setAvailabilityStatus(Property.AvailabilityStatus.RENTED);
        rentedProperty.setIsActive(true);

        when(propertyRepository.findByAvailabilityStatus(Property.AvailabilityStatus.AVAILABLE))
                .thenReturn(Arrays.asList(testProperty, testProperty2));
        when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
        when(userRepository.findById(any())).thenReturn(Optional.of(landlordUser));

        List<PropertyDTO> result = propertyService.getAvailableProperties();

        assertEquals(2, result.size());
    }

    // =========================================================================
    // GET PROPERTY BY ID TESTS
    // =========================================================================
    @Test
    @DisplayName("getPropertyById returns property when found")
    void testGetPropertyByIdFound() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
        when(propertyImageRepository.findByPropertyId(1L)).thenReturn(Collections.emptyList());
        when(userRepository.findById(100L)).thenReturn(Optional.of(landlordUser));

        PropertyDTO result = propertyService.getPropertyById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getPropertyId());
        assertEquals("Sunset Apartments", result.getPropertyName());
    }

    @Test
    @DisplayName("getPropertyById throws exception when not found")
    void testGetPropertyByIdNotFound() {
        when(propertyRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> propertyService.getPropertyById(999L));
    }

    // =========================================================================
    // GET PROPERTIES BY LANDLORD TESTS
    // =========================================================================
    @Test
    @DisplayName("getPropertiesByLandlordId returns all landlord properties including inactive")
    void testGetPropertiesByLandlordId() {
        Property inactiveProperty = new Property();
        inactiveProperty.setPropertyId(3L);
        inactiveProperty.setLandlordId(100L);
        inactiveProperty.setIsActive(false);

        when(propertyRepository.findByLandlordId(100L))
                .thenReturn(Arrays.asList(testProperty, testProperty2, inactiveProperty));
        when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
        when(userRepository.findById(any())).thenReturn(Optional.of(landlordUser));

        List<PropertyDTO> result = propertyService.getPropertiesByLandlordId(100L);

        assertEquals(3, result.size()); // Includes inactive property
    }

    @Test
    @DisplayName("getPropertiesByLandlordId returns empty for landlord with no properties")
    void testGetPropertiesByLandlordIdEmpty() {
        when(propertyRepository.findByLandlordId(999L)).thenReturn(Collections.emptyList());

        List<PropertyDTO> result = propertyService.getPropertiesByLandlordId(999L);

        assertTrue(result.isEmpty());
    }

    // =========================================================================
    // CREATE PROPERTY TESTS
    // =========================================================================
    @Test
    @DisplayName("createProperty saves and returns new property")
    void testCreateProperty() {
        CreatePropertyRequest request = new CreatePropertyRequest();
        request.setPropertyName("New Property");
        request.setPropertyType("APARTMENT");
        request.setAddressLine1("789 Test St");
        request.setCity("Chicago");
        request.setStateProvince("Illinois");
        request.setPostalCode("60601");
        request.setMonthlyRent(new BigDecimal("1800.00"));

        when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> {
            Property saved = invocation.getArgument(0);
            saved.setPropertyId(10L);
            return saved;
        });
        when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
        when(userRepository.findById(any())).thenReturn(Optional.of(landlordUser));

        PropertyDTO result = propertyService.createProperty(100L, request);

        assertNotNull(result);
        assertEquals("New Property", result.getPropertyName());
        assertEquals("APARTMENT", result.getPropertyType());
        verify(propertyRepository).save(any(Property.class));
    }

    @Test
    @DisplayName("createProperty sets default country to USA")
    void testCreatePropertyDefaultCountry() {
        CreatePropertyRequest request = new CreatePropertyRequest();
        request.setPropertyName("New Property");
        request.setPropertyType("HOUSE");
        request.setAddressLine1("Test St");
        request.setCity("Test City");
        request.setStateProvince("Test State");
        request.setPostalCode("12345");
        request.setMonthlyRent(new BigDecimal("1000.00"));
        // Country is null

        when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> {
            Property saved = invocation.getArgument(0);
            saved.setPropertyId(10L);
            assertEquals("USA", saved.getCountry());
            return saved;
        });
        when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
        when(userRepository.findById(any())).thenReturn(Optional.of(landlordUser));

        propertyService.createProperty(100L, request);

        verify(propertyRepository).save(any(Property.class));
    }

    // =========================================================================
    // UPDATE PROPERTY TESTS
    // =========================================================================
    @Test
    @DisplayName("updateProperty updates property when landlord is owner")
    void testUpdatePropertyByOwner() {
        CreatePropertyRequest request = new CreatePropertyRequest();
        request.setPropertyName("Updated Name");
        request.setMonthlyRent(new BigDecimal("2800.00"));

        when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
        when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
        when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
        when(userRepository.findById(any())).thenReturn(Optional.of(landlordUser));

        PropertyDTO result = propertyService.updateProperty(1L, 100L, request, false);

        assertNotNull(result);
        verify(propertyRepository).save(any(Property.class));
    }

    @Test
    @DisplayName("updateProperty throws exception when non-owner landlord tries to update")
    void testUpdatePropertyUnauthorized() {
        CreatePropertyRequest request = new CreatePropertyRequest();

        when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));

        assertThrows(RuntimeException.class,
                () -> propertyService.updateProperty(1L, 200L, request, false)); // Different landlord ID
    }

    @Test
    @DisplayName("updateProperty allows property manager to update any property")
    void testUpdatePropertyByPropertyManager() {
        CreatePropertyRequest request = new CreatePropertyRequest();
        request.setPropertyName("Manager Updated");

        when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
        when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);
        when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
        when(userRepository.findById(any())).thenReturn(Optional.of(landlordUser));

        // Property manager (isPropertyManager=true) can update even with different userId
        PropertyDTO result = propertyService.updateProperty(1L, 999L, request, true);

        assertNotNull(result);
        verify(propertyRepository).save(any(Property.class));
    }

    // =========================================================================
    // DELETE PROPERTY TESTS
    // =========================================================================
    @Test
    @DisplayName("deleteProperty soft-deletes by setting isActive to false")
    void testDeletePropertySoftDelete() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
        when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> {
            Property saved = invocation.getArgument(0);
            assertFalse(saved.getIsActive()); // Verify soft delete
            return saved;
        });

        propertyService.deleteProperty(1L, 100L, false);

        verify(propertyRepository).save(any(Property.class));
    }

    @Test
    @DisplayName("deleteProperty throws exception when non-owner tries to delete")
    void testDeletePropertyUnauthorized() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));

        assertThrows(RuntimeException.class,
                () -> propertyService.deleteProperty(1L, 200L, false)); // Different user ID
    }

    @Test
    @DisplayName("deleteProperty allows property manager to delete any property")
    void testDeletePropertyByPropertyManager() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
        when(propertyRepository.save(any(Property.class))).thenReturn(testProperty);

        // Should not throw even with different userId
        assertDoesNotThrow(() -> propertyService.deleteProperty(1L, 999L, true));

        verify(propertyRepository).save(any(Property.class));
    }

    // =========================================================================
    // UPDATE STATUS TESTS
    // =========================================================================
    @Test
    @DisplayName("updatePropertyStatus changes availability status")
    void testUpdatePropertyStatus() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
        when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> {
            Property saved = invocation.getArgument(0);
            assertEquals(Property.AvailabilityStatus.RENTED, saved.getAvailabilityStatus());
            return saved;
        });
        when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
        when(userRepository.findById(any())).thenReturn(Optional.of(landlordUser));

        PropertyDTO result = propertyService.updatePropertyStatus(1L, "RENTED");

        assertNotNull(result);
        verify(propertyRepository).save(any(Property.class));
    }

    @Test
    @DisplayName("updatePropertyActiveStatus toggles active status")
    void testUpdatePropertyActiveStatus() {
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
        when(propertyRepository.save(any(Property.class))).thenAnswer(invocation -> {
            Property saved = invocation.getArgument(0);
            assertFalse(saved.getIsActive());
            return saved;
        });
        when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
        when(userRepository.findById(any())).thenReturn(Optional.of(landlordUser));

        PropertyDTO result = propertyService.updatePropertyActiveStatus(1L, 100L, false, false);

        assertNotNull(result);
        verify(propertyRepository).save(any(Property.class));
    }

    // =========================================================================
    // SEARCH PROPERTIES TESTS
    // =========================================================================
    @Test
    @DisplayName("searchProperties filters by city")
    void testSearchPropertiesByCity() {
        when(propertyRepository.findAll()).thenReturn(Arrays.asList(testProperty, testProperty2));
        when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
        when(userRepository.findById(any())).thenReturn(Optional.of(landlordUser));

        List<PropertyDTO> result = propertyService.searchProperties("Los Angeles", null, null, null);

        assertEquals(1, result.size());
        assertEquals("Sunset Apartments", result.get(0).getPropertyName());
    }

    @Test
    @DisplayName("searchProperties filters by property type")
    void testSearchPropertiesByType() {
        when(propertyRepository.findAll()).thenReturn(Arrays.asList(testProperty, testProperty2));
        when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
        when(userRepository.findById(any())).thenReturn(Optional.of(landlordUser));

        List<PropertyDTO> result = propertyService.searchProperties(null, "CONDO", null, null);

        assertEquals(1, result.size());
        assertEquals("Downtown Condo", result.get(0).getPropertyName());
    }

    @Test
    @DisplayName("searchProperties filters by bedroom range")
    void testSearchPropertiesByBedrooms() {
        when(propertyRepository.findAll()).thenReturn(Arrays.asList(testProperty, testProperty2));
        when(propertyImageRepository.findByPropertyId(any())).thenReturn(Collections.emptyList());
        when(userRepository.findById(any())).thenReturn(Optional.of(landlordUser));

        List<PropertyDTO> result = propertyService.searchProperties(null, null, 3, 4);

        assertEquals(1, result.size());
        assertEquals("Downtown Condo", result.get(0).getPropertyName());
    }
}
