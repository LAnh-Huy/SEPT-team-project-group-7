package com.rentmate.services.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rentmate.dto.property.CreatePropertyRequest;
import com.rentmate.dto.property.PropertyDTO;
import com.rentmate.dto.property.PropertyImageDTO;
import com.rentmate.models.Property;
import com.rentmate.repositories.PropertyImageRepository;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.PropertyService;

@Service
public class PropertyServiceImpl implements PropertyService {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private PropertyImageRepository propertyImageRepository;

    @Autowired
    private UserRepository userRepository;

    private PropertyDTO toPropertyDTOWithImages(Property property) {
        PropertyDTO dto = PropertyDTO.fromEntity(property);
        List<PropertyImageDTO> images = propertyImageRepository.findByPropertyId(property.getPropertyId())
                .stream()
                .map(PropertyImageDTO::fromEntity)
                .collect(Collectors.toList());
        dto.setImages(images);

        // Fetch and set landlord email
        if (property.getLandlordId() != null) {
            userRepository.findById(property.getLandlordId())
                    .ifPresent(landlord -> dto.setLandlordEmail(landlord.getEmail()));
        }

        // Fetch and set property manager information
        if (property.getPropertyManagerId() != null) {
            userRepository.findById(property.getPropertyManagerId())
                    .ifPresent(manager -> {
                        dto.setPropertyManagerName(manager.getFirstName() + " " + manager.getLastName());
                        dto.setPropertyManagerEmail(manager.getEmail());
                    });
        }

        return dto;
    }

    @Override
    public List<PropertyDTO> getAllProperties() {
        return propertyRepository.findAll().stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .map(this::toPropertyDTOWithImages)
                .collect(Collectors.toList());
    }

    @Override
    public List<PropertyDTO> getAvailableProperties() {
        return propertyRepository.findByAvailabilityStatus(Property.AvailabilityStatus.AVAILABLE).stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .map(this::toPropertyDTOWithImages)
                .collect(Collectors.toList());
    }

    @Override
    public PropertyDTO getPropertyById(Long id) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + id));
        return toPropertyDTOWithImages(property);
    }

    @Override
    public List<PropertyDTO> getPropertiesByLandlordId(Long landlordId) {
        // Landlords should see ALL their properties including inactive ones
        return propertyRepository.findByLandlordId(landlordId).stream()
                .map(this::toPropertyDTOWithImages)
                .collect(Collectors.toList());
    }

    @Override
    public PropertyDTO createProperty(Long landlordId, CreatePropertyRequest request) {
        Property property = new Property();
        property.setLandlordId(landlordId);
        property.setPropertyName(request.getPropertyName());
        property.setPropertyType(Property.PropertyType.valueOf(request.getPropertyType().toUpperCase()));
        property.setAddressLine1(request.getAddressLine1());
        property.setAddressLine2(request.getAddressLine2());
        property.setCity(request.getCity());
        property.setStateProvince(request.getStateProvince());
        property.setPostalCode(request.getPostalCode());
        property.setCountry(request.getCountry() != null ? request.getCountry() : "USA");
        property.setLatitude(request.getLatitude());
        property.setLongitude(request.getLongitude());
        property.setDescription(request.getDescription());
        property.setNumberOfBedrooms(request.getNumberOfBedrooms());
        property.setNumberOfBathrooms(request.getNumberOfBathrooms());
        property.setSquareFootage(request.getSquareFootage());
        property.setMonthlyRent(request.getMonthlyRent());
        property.setSecurityDeposit(request.getSecurityDeposit());
        property.setAvailabilityStatus(Property.AvailabilityStatus.AVAILABLE);
        property.setAvailableFrom(request.getAvailableFrom());
        property.setIsActive(true);
        property.setPrimaryImageUrl(request.getPrimaryImageUrl());

        Property saved = propertyRepository.save(property);
        return toPropertyDTOWithImages(saved);
    }

    @Override
    public PropertyDTO updateProperty(Long id, Long userId, CreatePropertyRequest request, boolean isPropertyManager) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + id));

        // Landlords can only update their own properties
        // Property managers can update any property
        if (!isPropertyManager && !property.getLandlordId().equals(userId)) {
            throw new RuntimeException("Unauthorized to update this property");
        }

        if (request.getPropertyName() != null) {
            property.setPropertyName(request.getPropertyName());
        }
        if (request.getPropertyType() != null) {
            property.setPropertyType(Property.PropertyType.valueOf(request.getPropertyType().toUpperCase()));
        }
        if (request.getAddressLine1() != null) {
            property.setAddressLine1(request.getAddressLine1());
        }
        if (request.getAddressLine2() != null) {
            property.setAddressLine2(request.getAddressLine2());
        }
        if (request.getCity() != null) {
            property.setCity(request.getCity());
        }
        if (request.getStateProvince() != null) {
            property.setStateProvince(request.getStateProvince());
        }
        if (request.getPostalCode() != null) {
            property.setPostalCode(request.getPostalCode());
        }
        if (request.getCountry() != null) {
            property.setCountry(request.getCountry());
        }
        if (request.getLatitude() != null) {
            property.setLatitude(request.getLatitude());
        }
        if (request.getLongitude() != null) {
            property.setLongitude(request.getLongitude());
        }
        if (request.getDescription() != null) {
            property.setDescription(request.getDescription());
        }
        if (request.getNumberOfBedrooms() != null) {
            property.setNumberOfBedrooms(request.getNumberOfBedrooms());
        }
        if (request.getNumberOfBathrooms() != null) {
            property.setNumberOfBathrooms(request.getNumberOfBathrooms());
        }
        if (request.getSquareFootage() != null) {
            property.setSquareFootage(request.getSquareFootage());
        }
        if (request.getMonthlyRent() != null) {
            property.setMonthlyRent(request.getMonthlyRent());
        }
        if (request.getSecurityDeposit() != null) {
            property.setSecurityDeposit(request.getSecurityDeposit());
        }
        if (request.getAvailableFrom() != null) {
            property.setAvailableFrom(request.getAvailableFrom());
        }
        if (request.getPrimaryImageUrl() != null) {
            property.setPrimaryImageUrl(request.getPrimaryImageUrl());
        }

        Property saved = propertyRepository.save(property);
        return toPropertyDTOWithImages(saved);
    }

    @Override
    public void deleteProperty(Long id, Long userId, boolean isPropertyManager) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + id));

        // Landlords can only delete their own properties
        // Property managers can delete any property
        if (!isPropertyManager && !property.getLandlordId().equals(userId)) {
            throw new RuntimeException("Unauthorized to delete this property");
        }

        // Soft delete - set isActive to false
        property.setIsActive(false);
        propertyRepository.save(property);
    }

    @Override
    public PropertyDTO updatePropertyStatus(Long id, String status) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + id));

        property.setAvailabilityStatus(Property.AvailabilityStatus.valueOf(status.toUpperCase()));
        Property saved = propertyRepository.save(property);
        return toPropertyDTOWithImages(saved);
    }

    @Override
    public PropertyDTO updatePropertyActiveStatus(Long id, Long userId, Boolean isActive, boolean isPropertyManager) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + id));

        // Landlords can only update their own properties
        // Property managers can update any property
        if (!isPropertyManager && !property.getLandlordId().equals(userId)) {
            throw new RuntimeException("Unauthorized to update this property");
        }

        property.setIsActive(isActive);
        Property saved = propertyRepository.save(property);
        return toPropertyDTOWithImages(saved);
    }

    @Override
    public List<PropertyDTO> getVisiblePropertiesForTenants() {
        // Return properties that are either:
        // 1. Active and Available
        // 2. Inactive but not yet rented (so tenants can see them dimmed)
        return propertyRepository.findAll().stream()
                .filter(p -> {
                    // Always show active available properties
                    if (Boolean.TRUE.equals(p.getIsActive())
                            && p.getAvailabilityStatus() == Property.AvailabilityStatus.AVAILABLE) {
                        return true;
                    }
                    // Also show inactive properties that are not rented (dimmed)
                    if (!Boolean.TRUE.equals(p.getIsActive())
                            && p.getAvailabilityStatus() != Property.AvailabilityStatus.RENTED) {
                        return true;
                    }
                    return false;
                })
                .map(this::toPropertyDTOWithImages)
                .collect(Collectors.toList());
    }

    @Override
    public List<PropertyDTO> searchProperties(String city, String propertyType, Integer minBedrooms, Integer maxBedrooms) {
        List<Property> properties = propertyRepository.findAll().stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .filter(p -> p.getAvailabilityStatus() == Property.AvailabilityStatus.AVAILABLE)
                .filter(p -> city == null || p.getCity().toLowerCase().contains(city.toLowerCase()))
                .filter(p -> propertyType == null || p.getPropertyType().name().equalsIgnoreCase(propertyType))
                .filter(p -> minBedrooms == null || p.getNumberOfBedrooms() >= minBedrooms)
                .filter(p -> maxBedrooms == null || p.getNumberOfBedrooms() <= maxBedrooms)
                .collect(Collectors.toList());

        return properties.stream()
                .map(this::toPropertyDTOWithImages)
                .collect(Collectors.toList());
    }

    @Override
    public PropertyDTO assignPropertyManager(Long propertyId, Long landlordId, Long managerId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + propertyId));

        // Only the landlord who owns the property can assign a manager
        if (!property.getLandlordId().equals(landlordId)) {
            throw new RuntimeException("Only the property owner can assign a manager");
        }

        // Verify the manager exists and has PROPERTY_MANAGER role
        if (managerId != null) {
            userRepository.findById(managerId)
                    .filter(user -> user.getUserType() == com.rentmate.models.User.UserType.PROPERTY_MANAGER)
                    .orElseThrow(() -> new RuntimeException("Manager not found or invalid user type"));
        }

        property.setPropertyManagerId(managerId);
        Property saved = propertyRepository.save(property);
        return toPropertyDTOWithImages(saved);
    }

    @Override
    public List<PropertyDTO> getPropertiesByManagerId(Long managerId) {
        return propertyRepository.findAll().stream()
                .filter(p -> managerId.equals(p.getPropertyManagerId()))
                .map(this::toPropertyDTOWithImages)
                .collect(Collectors.toList());
    }
}
