package com.rentmate.property;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentmate.dto.property.CreatePropertyRequest;
import com.rentmate.dto.property.PropertyDTO;
import com.rentmate.models.User;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.PropertyService;

/**
 * =============================================================================
 * PROPERTY CONTROLLER INTEGRATION TESTS
 * =============================================================================
 *
 * Tests PropertyController REST endpoints using MockMvc. Verifies HTTP methods,
 * status codes, request/response handling.
 *
 * Total: 18 tests
 * =============================================================================
 */
@SpringBootTest
@AutoConfigureMockMvc
class PropertyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PropertyService propertyService;

    @MockBean
    private UserRepository userRepository;

    private PropertyDTO testPropertyDTO;
    private PropertyDTO testPropertyDTO2;
    private User landlordUser;
    private User propertyManagerUser;

    @BeforeEach
    void setUp() {
        // Set up landlord user
        landlordUser = new User();
        landlordUser.setUserId(100L);
        landlordUser.setEmail("landlord@test.com");
        landlordUser.setUserType(User.UserType.LANDLORD);

        // Set up property manager user
        propertyManagerUser = new User();
        propertyManagerUser.setUserId(200L);
        propertyManagerUser.setEmail("manager@test.com");
        propertyManagerUser.setUserType(User.UserType.PROPERTY_MANAGER);

        // Set up test property DTO 1
        testPropertyDTO = new PropertyDTO();
        testPropertyDTO.setPropertyId(1L);
        testPropertyDTO.setLandlordId(100L);
        testPropertyDTO.setPropertyName("Sunset Apartments");
        testPropertyDTO.setPropertyType("APARTMENT");
        testPropertyDTO.setAddressLine1("123 Sunset Blvd");
        testPropertyDTO.setCity("Los Angeles");
        testPropertyDTO.setStateProvince("California");
        testPropertyDTO.setPostalCode("90001");
        testPropertyDTO.setCountry("USA");
        testPropertyDTO.setNumberOfBedrooms(2);
        testPropertyDTO.setMonthlyRent(new BigDecimal("2500.00"));
        testPropertyDTO.setAvailabilityStatus("AVAILABLE");
        testPropertyDTO.setIsActive(true);

        // Set up test property DTO 2
        testPropertyDTO2 = new PropertyDTO();
        testPropertyDTO2.setPropertyId(2L);
        testPropertyDTO2.setLandlordId(100L);
        testPropertyDTO2.setPropertyName("Downtown Condo");
        testPropertyDTO2.setPropertyType("CONDO");
        testPropertyDTO2.setCity("New York");
    }

    // =========================================================================
    // GET AVAILABLE PROPERTIES TESTS
    // =========================================================================
    @Test
    @WithMockUser
    @DisplayName("GET /api/properties/available returns list of available properties")
    void testGetAvailableProperties() throws Exception {
        when(propertyService.getVisiblePropertiesForTenants())
                .thenReturn(Arrays.asList(testPropertyDTO, testPropertyDTO2));

        mockMvc.perform(get("/api/properties/available"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].propertyName").value("Sunset Apartments"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/properties/available returns empty list when no properties")
    void testGetAvailablePropertiesEmpty() throws Exception {
        when(propertyService.getVisiblePropertiesForTenants()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/properties/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // =========================================================================
    // GET ALL PROPERTIES TESTS
    // =========================================================================
    @Test
    @WithMockUser
    @DisplayName("GET /api/properties/all returns all active properties")
    void testGetAllProperties() throws Exception {
        when(propertyService.getAllProperties())
                .thenReturn(Arrays.asList(testPropertyDTO, testPropertyDTO2));

        mockMvc.perform(get("/api/properties/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // =========================================================================
    // GET PROPERTY BY ID TESTS
    // =========================================================================
    @Test
    @WithMockUser
    @DisplayName("GET /api/properties/{id} returns property when found")
    void testGetPropertyByIdFound() throws Exception {
        when(propertyService.getPropertyById(1L)).thenReturn(testPropertyDTO);

        mockMvc.perform(get("/api/properties/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propertyId").value(1))
                .andExpect(jsonPath("$.propertyName").value("Sunset Apartments"))
                .andExpect(jsonPath("$.city").value("Los Angeles"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/properties/{id} returns 404 when not found")
    void testGetPropertyByIdNotFound() throws Exception {
        when(propertyService.getPropertyById(999L))
                .thenThrow(new RuntimeException("Property not found"));

        mockMvc.perform(get("/api/properties/999"))
                .andExpect(status().isNotFound());
    }

    // =========================================================================
    // GET PROPERTIES BY LANDLORD TESTS
    // =========================================================================
    @Test
    @WithMockUser
    @DisplayName("GET /api/properties/landlord/{id} returns landlord's properties")
    void testGetPropertiesByLandlordId() throws Exception {
        when(propertyService.getPropertiesByLandlordId(100L))
                .thenReturn(Arrays.asList(testPropertyDTO, testPropertyDTO2));

        mockMvc.perform(get("/api/properties/landlord/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/properties/my-properties returns current user's properties")
    void testGetMyProperties() throws Exception {
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlordUser));
        when(propertyService.getPropertiesByLandlordId(100L))
                .thenReturn(Arrays.asList(testPropertyDTO));

        mockMvc.perform(get("/api/properties/my-properties")
                .header("X-User-Email", "landlord@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    // =========================================================================
    // CREATE PROPERTY TESTS
    // =========================================================================
    @Test
    @WithMockUser
    @DisplayName("POST /api/properties creates new property")
    void testCreateProperty() throws Exception {
        CreatePropertyRequest request = new CreatePropertyRequest();
        request.setPropertyName("New Property");
        request.setPropertyType("APARTMENT");
        request.setAddressLine1("789 New St");
        request.setCity("Chicago");
        request.setStateProvince("Illinois");
        request.setPostalCode("60601");
        request.setMonthlyRent(new BigDecimal("1800.00"));

        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlordUser));
        when(propertyService.createProperty(anyLong(), any(CreatePropertyRequest.class)))
                .thenReturn(testPropertyDTO);

        mockMvc.perform(post("/api/properties")
                .header("X-User-Email", "landlord@test.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propertyName").value("Sunset Apartments"));
    }

    // =========================================================================
    // UPDATE PROPERTY TESTS
    // =========================================================================
    @Test
    @WithMockUser
    @DisplayName("PUT /api/properties/{id} updates property")
    void testUpdateProperty() throws Exception {
        CreatePropertyRequest request = new CreatePropertyRequest();
        request.setPropertyName("Updated Property");

        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlordUser));
        when(propertyService.updateProperty(anyLong(), anyLong(), any(), anyBoolean()))
                .thenReturn(testPropertyDTO);

        mockMvc.perform(put("/api/properties/1")
                .header("X-User-Email", "landlord@test.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    @DisplayName("PUT /api/properties/{id} returns 400 on error")
    void testUpdatePropertyError() throws Exception {
        CreatePropertyRequest request = new CreatePropertyRequest();

        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlordUser));
        when(propertyService.updateProperty(anyLong(), anyLong(), any(), anyBoolean()))
                .thenThrow(new RuntimeException("Unauthorized"));

        mockMvc.perform(put("/api/properties/1")
                .header("X-User-Email", "landlord@test.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // =========================================================================
    // DELETE PROPERTY TESTS
    // =========================================================================
    @Test
    @WithMockUser
    @DisplayName("DELETE /api/properties/{id} deletes property")
    void testDeleteProperty() throws Exception {
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlordUser));
        doNothing().when(propertyService).deleteProperty(anyLong(), anyLong(), anyBoolean());

        mockMvc.perform(delete("/api/properties/1")
                .header("X-User-Email", "landlord@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Property deleted successfully"));
    }

    @Test
    @WithMockUser
    @DisplayName("DELETE /api/properties/{id} returns 400 on unauthorized")
    void testDeletePropertyUnauthorized() throws Exception {
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlordUser));
        doThrow(new RuntimeException("Unauthorized")).when(propertyService)
                .deleteProperty(anyLong(), anyLong(), anyBoolean());

        mockMvc.perform(delete("/api/properties/1")
                .header("X-User-Email", "landlord@test.com"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    // =========================================================================
    // UPDATE STATUS TESTS
    // =========================================================================
    @Test
    @WithMockUser
    @DisplayName("PATCH /api/properties/{id}/status updates availability status")
    void testUpdatePropertyStatus() throws Exception {
        when(propertyService.updatePropertyStatus(1L, "RENTED")).thenReturn(testPropertyDTO);

        mockMvc.perform(patch("/api/properties/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"RENTED\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    @DisplayName("PATCH /api/properties/{id}/active updates active status")
    void testUpdatePropertyActiveStatus() throws Exception {
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlordUser));
        when(propertyService.updatePropertyActiveStatus(anyLong(), anyLong(), anyBoolean(), anyBoolean()))
                .thenReturn(testPropertyDTO);

        mockMvc.perform(patch("/api/properties/1/active")
                .header("X-User-Email", "landlord@test.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"isActive\":false}"))
                .andExpect(status().isOk());
    }

    // =========================================================================
    // SEARCH PROPERTIES TESTS
    // =========================================================================
    @Test
    @WithMockUser
    @DisplayName("GET /api/properties/search with city filter")
    void testSearchPropertiesByCity() throws Exception {
        when(propertyService.searchProperties("Los Angeles", null, null, null))
                .thenReturn(Arrays.asList(testPropertyDTO));

        mockMvc.perform(get("/api/properties/search")
                .param("city", "Los Angeles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].city").value("Los Angeles"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/properties/search with multiple filters")
    void testSearchPropertiesMultipleFilters() throws Exception {
        when(propertyService.searchProperties("Los Angeles", "APARTMENT", 2, 3))
                .thenReturn(Arrays.asList(testPropertyDTO));

        mockMvc.perform(get("/api/properties/search")
                .param("city", "Los Angeles")
                .param("propertyType", "APARTMENT")
                .param("minBedrooms", "2")
                .param("maxBedrooms", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/properties/search returns empty when no matches")
    void testSearchPropertiesNoMatches() throws Exception {
        when(propertyService.searchProperties("NonExistentCity", null, null, null))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/properties/search")
                .param("city", "NonExistentCity"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
