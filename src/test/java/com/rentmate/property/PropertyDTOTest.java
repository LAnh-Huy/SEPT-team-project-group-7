package com.rentmate.property;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.rentmate.dto.property.CreatePropertyRequest;
import com.rentmate.dto.property.PropertyDTO;
import com.rentmate.models.Property;

/**
 * =============================================================================
 * PROPERTY DTO UNIT TESTS
 * =============================================================================
 *
 * Tests PropertyDTO and CreatePropertyRequest data transfer objects. Verifies
 * fromEntity conversion, getters/setters, and full address building.
 *
 * Total: 10 tests
 * =============================================================================
 */
class PropertyDTOTest {

    private Property testProperty;

    @BeforeEach
    void setUp() {
        testProperty = new Property();
        testProperty.setPropertyId(1L);
        testProperty.setLandlordId(100L);
        testProperty.setPropertyName("Sunset Apartments");
        testProperty.setPropertyType(Property.PropertyType.APARTMENT);
        testProperty.setAddressLine1("123 Sunset Blvd");
        testProperty.setAddressLine2("Unit 5");
        testProperty.setCity("Los Angeles");
        testProperty.setStateProvince("California");
        testProperty.setPostalCode("90001");
        testProperty.setCountry("USA");
        testProperty.setDescription("Beautiful apartment");
        testProperty.setNumberOfBedrooms(2);
        testProperty.setNumberOfBathrooms(new BigDecimal("1.5"));
        testProperty.setSquareFootage(new BigDecimal("950.00"));
        testProperty.setMonthlyRent(new BigDecimal("2500.00"));
        testProperty.setSecurityDeposit(new BigDecimal("5000.00"));
        testProperty.setAvailabilityStatus(Property.AvailabilityStatus.AVAILABLE);
        testProperty.setAvailableFrom(LocalDate.of(2025, 1, 1));
        testProperty.setIsActive(true);
        testProperty.setPrimaryImageUrl("http://example.com/image.jpg");
    }

    // =========================================================================
    // PropertyDTO.fromEntity TESTS
    // =========================================================================
    @Test
    @DisplayName("fromEntity converts Property to PropertyDTO correctly")
    void testFromEntityConversion() {
        PropertyDTO dto = PropertyDTO.fromEntity(testProperty);

        assertEquals(1L, dto.getPropertyId());
        assertEquals(100L, dto.getLandlordId());
        assertEquals("Sunset Apartments", dto.getPropertyName());
        assertEquals("APARTMENT", dto.getPropertyType());
        assertEquals("Los Angeles", dto.getCity());
        assertEquals("California", dto.getStateProvince());
    }

    @Test
    @DisplayName("fromEntity builds full address with addressLine2")
    void testFromEntityFullAddressWithLine2() {
        PropertyDTO dto = PropertyDTO.fromEntity(testProperty);

        String expectedAddress = "123 Sunset Blvd, Unit 5, Los Angeles, California 90001";
        assertEquals(expectedAddress, dto.getFullAddress());
    }

    @Test
    @DisplayName("fromEntity builds full address without addressLine2")
    void testFromEntityFullAddressWithoutLine2() {
        testProperty.setAddressLine2(null);
        PropertyDTO dto = PropertyDTO.fromEntity(testProperty);

        String expectedAddress = "123 Sunset Blvd, Los Angeles, California 90001";
        assertEquals(expectedAddress, dto.getFullAddress());
    }

    @Test
    @DisplayName("fromEntity handles empty addressLine2")
    void testFromEntityEmptyAddressLine2() {
        testProperty.setAddressLine2("");
        PropertyDTO dto = PropertyDTO.fromEntity(testProperty);

        String expectedAddress = "123 Sunset Blvd, Los Angeles, California 90001";
        assertEquals(expectedAddress, dto.getFullAddress());
    }

    @Test
    @DisplayName("fromEntity converts financial details correctly")
    void testFromEntityFinancialDetails() {
        PropertyDTO dto = PropertyDTO.fromEntity(testProperty);

        assertEquals(new BigDecimal("2500.00"), dto.getMonthlyRent());
        assertEquals(new BigDecimal("5000.00"), dto.getSecurityDeposit());
    }

    @Test
    @DisplayName("fromEntity converts property specifications correctly")
    void testFromEntitySpecifications() {
        PropertyDTO dto = PropertyDTO.fromEntity(testProperty);

        assertEquals(2, dto.getNumberOfBedrooms());
        assertEquals(new BigDecimal("1.5"), dto.getNumberOfBathrooms());
        assertEquals(new BigDecimal("950.00"), dto.getSquareFootage());
        assertEquals("Beautiful apartment", dto.getDescription());
    }

    @Test
    @DisplayName("fromEntity converts status and availability correctly")
    void testFromEntityStatusAndAvailability() {
        PropertyDTO dto = PropertyDTO.fromEntity(testProperty);

        assertEquals("AVAILABLE", dto.getAvailabilityStatus());
        assertEquals(LocalDate.of(2025, 1, 1), dto.getAvailableFrom());
        assertTrue(dto.getIsActive());
    }

    @Test
    @DisplayName("fromEntity handles null propertyType")
    void testFromEntityNullPropertyType() {
        testProperty.setPropertyType(null);
        PropertyDTO dto = PropertyDTO.fromEntity(testProperty);

        assertNull(dto.getPropertyType());
    }

    // =========================================================================
    // CreatePropertyRequest TESTS
    // =========================================================================
    @Test
    @DisplayName("CreatePropertyRequest getters and setters work correctly")
    void testCreatePropertyRequestGettersSetters() {
        CreatePropertyRequest request = new CreatePropertyRequest();
        request.setPropertyName("New Property");
        request.setPropertyType("HOUSE");
        request.setAddressLine1("456 Main St");
        request.setCity("New York");
        request.setStateProvince("NY");
        request.setPostalCode("10001");
        request.setCountry("USA");
        request.setMonthlyRent(new BigDecimal("3000.00"));
        request.setNumberOfBedrooms(3);

        assertEquals("New Property", request.getPropertyName());
        assertEquals("HOUSE", request.getPropertyType());
        assertEquals("456 Main St", request.getAddressLine1());
        assertEquals("New York", request.getCity());
        assertEquals("NY", request.getStateProvince());
        assertEquals("10001", request.getPostalCode());
        assertEquals("USA", request.getCountry());
        assertEquals(new BigDecimal("3000.00"), request.getMonthlyRent());
        assertEquals(3, request.getNumberOfBedrooms());
    }

    @Test
    @DisplayName("CreatePropertyRequest handles optional fields as null")
    void testCreatePropertyRequestOptionalFields() {
        CreatePropertyRequest request = new CreatePropertyRequest();
        // Only set required fields
        request.setPropertyName("Minimal Property");
        request.setPropertyType("APARTMENT");
        request.setAddressLine1("123 Test St");
        request.setCity("Test City");
        request.setStateProvince("TS");
        request.setPostalCode("12345");
        request.setMonthlyRent(new BigDecimal("1000.00"));

        // Optional fields should be null
        assertNull(request.getAddressLine2());
        assertNull(request.getCountry());
        assertNull(request.getLatitude());
        assertNull(request.getLongitude());
        assertNull(request.getDescription());
        assertNull(request.getNumberOfBedrooms());
        assertNull(request.getNumberOfBathrooms());
        assertNull(request.getSquareFootage());
        assertNull(request.getSecurityDeposit());
        assertNull(request.getAvailableFrom());
        assertNull(request.getPrimaryImageUrl());
    }
}
