package com.rentmate.property;

import java.util.List;

import com.rentmate.property.dto.CreatePropertyRequest;
import com.rentmate.property.dto.PropertyDTO;

public interface PropertyService {
    List<PropertyDTO> getAllProperties();
    List<PropertyDTO> getAvailableProperties();
    List<PropertyDTO> getVisiblePropertiesForTenants();
    PropertyDTO getPropertyById(Long id);
    List<PropertyDTO> getPropertiesByLandlordId(Long landlordId);
    PropertyDTO createProperty(Long landlordId, CreatePropertyRequest request);
    PropertyDTO updateProperty(Long id, Long userId, CreatePropertyRequest request, boolean isPropertyManager);
    void deleteProperty(Long id, Long userId, boolean isPropertyManager);
    PropertyDTO updatePropertyStatus(Long id, String status);
    PropertyDTO updatePropertyActiveStatus(Long id, Long userId, Boolean isActive, boolean isPropertyManager);
    List<PropertyDTO> searchProperties(String city, String propertyType, Integer minBedrooms, Integer maxBedrooms);
}
