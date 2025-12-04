package com.rentmate.property;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * =============================================================================
 * PROPERTY ENTITY UNIT TESTS
 * =============================================================================
 * 
 * Tests Property entity creation, properties, enums, and basic behavior.
 * These are pure unit tests with no database or Spring context.
 * 
 * Total: 12 tests
 * =============================================================================
 */
class PropertyTest {

    private Property property;

    @BeforeEach
    void setUp() {
        property = new Property();
        property.setPropertyId(1L);
        property.setLandlordId(100L);
        property.setPropertyName("Sunset Apartments Unit 5");
        property.setPropertyType(Property.PropertyType.APARTMENT);
        property.setAddressLine1("123 Sunset Blvd");
        property.setAddressLine2("Unit 5");
        property.setCity("Los Angeles");
        property.setStateProvince("California");
        property.setPostalCode("90001");
        property.setCountry("USA");
        property.setDescription("Beautiful 2BR apartment with ocean view");
        property.setNumberOfBedrooms(2);
        property.setNumberOfBathrooms(new BigDecimal("1.5"));
        property.setSquareFootage(new BigDecimal("950.00"));
        property.setMonthlyRent(new BigDecimal("2500.00"));
        property.setSecurityDeposit(new BigDecimal("5000.00"));
        property.setAvailabilityStatus(Property.AvailabilityStatus.AVAILABLE);
        property.setAvailableFrom(LocalDate.of(2025, 1, 1));
        property.setIsActive(true);
    }

    @Test
    @DisplayName("Property is created with correct basic properties")
    void testPropertyCreation() {
        assertEquals(1L, property.getPropertyId());
        assertEquals(100L, property.getLandlordId());
        assertEquals("Sunset Apartments Unit 5", property.getPropertyName());
        assertEquals(Property.PropertyType.APARTMENT, property.getPropertyType());
    }

    @Test
    @DisplayName("Property address fields are set correctly")
    void testPropertyAddress() {
        assertEquals("123 Sunset Blvd", property.getAddressLine1());
        assertEquals("Unit 5", property.getAddressLine2());
        assertEquals("Los Angeles", property.getCity());
        assertEquals("California", property.getStateProvince());
        assertEquals("90001", property.getPostalCode());
        assertEquals("USA", property.getCountry());
    }

    @Test
    @DisplayName("Property specifications are set correctly")
    void testPropertySpecifications() {
        assertEquals(2, property.getNumberOfBedrooms());
        assertEquals(new BigDecimal("1.5"), property.getNumberOfBathrooms());
        assertEquals(new BigDecimal("950.00"), property.getSquareFootage());
        assertEquals("Beautiful 2BR apartment with ocean view", property.getDescription());
    }

    @Test
    @DisplayName("Property financial details are set correctly")
    void testPropertyFinancialDetails() {
        assertEquals(new BigDecimal("2500.00"), property.getMonthlyRent());
        assertEquals(new BigDecimal("5000.00"), property.getSecurityDeposit());
    }

    @Test
    @DisplayName("Default availability status is AVAILABLE")
    void testDefaultAvailabilityStatus() {
        Property newProperty = new Property();
        assertEquals(Property.AvailabilityStatus.AVAILABLE, newProperty.getAvailabilityStatus());
    }

    @Test
    @DisplayName("Default isActive is true")
    void testDefaultIsActive() {
        Property newProperty = new Property();
        assertTrue(newProperty.getIsActive());
    }

    @Test
    @DisplayName("Availability status can be changed to RENTED")
    void testChangeToRentedStatus() {
        property.setAvailabilityStatus(Property.AvailabilityStatus.RENTED);
        assertEquals(Property.AvailabilityStatus.RENTED, property.getAvailabilityStatus());
    }

    @Test
    @DisplayName("Availability status can be changed to PENDING")
    void testChangeToPendingStatus() {
        property.setAvailabilityStatus(Property.AvailabilityStatus.PENDING);
        assertEquals(Property.AvailabilityStatus.PENDING, property.getAvailabilityStatus());
    }

    @Test
    @DisplayName("Availability status can be changed to MAINTENANCE")
    void testChangeToMaintenanceStatus() {
        property.setAvailabilityStatus(Property.AvailabilityStatus.MAINTENANCE);
        assertEquals(Property.AvailabilityStatus.MAINTENANCE, property.getAvailabilityStatus());
    }

    @Test
    @DisplayName("All property types are valid enum values")
    void testPropertyTypeEnum() {
        Property.PropertyType[] types = Property.PropertyType.values();
        assertEquals(7, types.length);
        assertNotNull(Property.PropertyType.APARTMENT);
        assertNotNull(Property.PropertyType.HOUSE);
        assertNotNull(Property.PropertyType.CONDO);
        assertNotNull(Property.PropertyType.STUDIO);
        assertNotNull(Property.PropertyType.TOWNHOUSE);
        assertNotNull(Property.PropertyType.DUPLEX);
        assertNotNull(Property.PropertyType.OTHER);
    }

    @Test
    @DisplayName("All availability statuses are valid enum values")
    void testAvailabilityStatusEnum() {
        Property.AvailabilityStatus[] statuses = Property.AvailabilityStatus.values();
        assertEquals(5, statuses.length);
        assertNotNull(Property.AvailabilityStatus.AVAILABLE);
        assertNotNull(Property.AvailabilityStatus.RENTED);
        assertNotNull(Property.AvailabilityStatus.PENDING);
        assertNotNull(Property.AvailabilityStatus.MAINTENANCE);
        assertNotNull(Property.AvailabilityStatus.UNAVAILABLE);
    }

    @Test
    @DisplayName("Property latitude and longitude can be set")
    void testPropertyGeoLocation() {
        property.setLatitude(new BigDecimal("34.05223420"));
        property.setLongitude(new BigDecimal("-118.24368490"));
        
        assertEquals(new BigDecimal("34.05223420"), property.getLatitude());
        assertEquals(new BigDecimal("-118.24368490"), property.getLongitude());
    }

    @Test
    @DisplayName("Property can be soft-deleted by setting isActive to false")
    void testSoftDelete() {
        assertTrue(property.getIsActive());
        property.setIsActive(false);
        assertFalse(property.getIsActive());
    }

    @Test
    @DisplayName("Property created with full constructor has all fields")
    void testFullConstructor() {
        LocalDateTime now = LocalDateTime.now();
        Property fullProperty = new Property(
            1L,                                         // propertyId
            100L,                                       // landlordId
            "Test Property",                            // propertyName
            Property.PropertyType.HOUSE,                // propertyType
            "456 Main St",                              // addressLine1
            null,                                       // addressLine2
            "New York",                                 // city
            "NY",                                       // stateProvince
            "10001",                                    // postalCode
            "USA",                                      // country
            new BigDecimal("40.71278000"),              // latitude
            new BigDecimal("-74.00594000"),             // longitude
            "Spacious house",                           // description
            4,                                          // numberOfBedrooms
            new BigDecimal("2.5"),                      // numberOfBathrooms
            new BigDecimal("2000.00"),                  // squareFootage
            new BigDecimal("3500.00"),                  // monthlyRent
            new BigDecimal("7000.00"),                  // securityDeposit
            Property.AvailabilityStatus.AVAILABLE,      // availabilityStatus
            LocalDate.of(2025, 2, 1),                   // availableFrom
            true,                                       // isActive
            now,                                        // createdAt
            now                                         // updatedAt
        );
        
        assertEquals(1L, fullProperty.getPropertyId());
        assertEquals(100L, fullProperty.getLandlordId());
        assertEquals("Test Property", fullProperty.getPropertyName());
        assertEquals(Property.PropertyType.HOUSE, fullProperty.getPropertyType());
        assertEquals("456 Main St", fullProperty.getAddressLine1());
        assertEquals("New York", fullProperty.getCity());
        assertEquals(4, fullProperty.getNumberOfBedrooms());
        assertEquals(new BigDecimal("3500.00"), fullProperty.getMonthlyRent());
    }
}
