package com.rentmate.dto.property;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.rentmate.models.Property;

// Data Transfer Object for returning property data to the frontend.
// This is what the API sends back when fetching property listings - it's the JSON format.
//
// Why use a DTO instead of returning the Property entity directly:
// - Include landlord name and email (from the User relationship)
// - Build a formatted fullAddress string
// - Include the list of property images
// - Format availability status as string instead of enum
// - Hide database-specific fields we don't want to expose
//
// How properties are converted:
// 1. PropertyRepository fetches Property entities from database
// 2. PropertyService calls PropertyDTO.fromEntity(property) to convert
// 3. Controller returns PropertyDTO list to frontend as JSON
//
// Contains:
// - Property details: name, type, address, description
// - Physical specs: bedrooms, bathrooms, square footage
// - Pricing: monthly rent, security deposit
// - Landlord info: ID, name, email
// - Images: list of PropertyImageDTO objects
// - Status: availability (AVAILABLE/RENTED/UNLISTED), isActive flag
// - Timestamps: when created and last updated
//
// The fromEntity() method handles the conversion and includes helper logic like
// building the fullAddress string from individual address fields.
//
// Related files:
// - Property.java (database entity)
// - PropertyService.java (uses this DTO)
// - PropertyController.java (returns this to frontend)
public class PropertyDTO {

    private Long propertyId;
    private Long landlordId;
    private String landlordName;
    private String landlordEmail;
    private Long propertyManagerId;
    private String propertyManagerName;
    private String propertyManagerEmail;
    private String propertyName;
    private String propertyType;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String stateProvince;
    private String postalCode;
    private String country;
    private String fullAddress;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String description;
    private Integer numberOfBedrooms;
    private BigDecimal numberOfBathrooms;
    private BigDecimal squareFootage;
    private BigDecimal monthlyRent;
    private BigDecimal securityDeposit;
    private String availabilityStatus;
    private LocalDate availableFrom;
    private Boolean isActive;
    private String primaryImageUrl;
    private List<PropertyImageDTO> images = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PropertyDTO() {
    }

    // Convert a Property entity from the database into a PropertyDTO for the API response
    public static PropertyDTO fromEntity(Property property) {
        PropertyDTO dto = new PropertyDTO();
        dto.setPropertyId(property.getPropertyId());
        dto.setLandlordId(property.getLandlordId());
        dto.setPropertyManagerId(property.getPropertyManagerId());
        dto.setPropertyName(property.getPropertyName());
        dto.setPropertyType(property.getPropertyType() != null ? property.getPropertyType().name() : null);
        dto.setAddressLine1(property.getAddressLine1());
        dto.setAddressLine2(property.getAddressLine2());
        dto.setCity(property.getCity());
        dto.setStateProvince(property.getStateProvince());
        dto.setPostalCode(property.getPostalCode());
        dto.setCountry(property.getCountry());
        dto.setFullAddress(buildFullAddress(property));
        dto.setLatitude(property.getLatitude());
        dto.setLongitude(property.getLongitude());
        dto.setDescription(property.getDescription());
        dto.setNumberOfBedrooms(property.getNumberOfBedrooms());
        dto.setNumberOfBathrooms(property.getNumberOfBathrooms());
        dto.setSquareFootage(property.getSquareFootage());
        dto.setMonthlyRent(property.getMonthlyRent());
        dto.setSecurityDeposit(property.getSecurityDeposit());
        dto.setAvailabilityStatus(property.getAvailabilityStatus() != null ? property.getAvailabilityStatus().name() : null);
        dto.setAvailableFrom(property.getAvailableFrom());
        dto.setIsActive(property.getIsActive());
        dto.setPrimaryImageUrl(property.getPrimaryImageUrl());
        dto.setCreatedAt(property.getCreatedAt());
        dto.setUpdatedAt(property.getUpdatedAt());
        return dto;
    }

    private static String buildFullAddress(Property property) {
        StringBuilder sb = new StringBuilder();
        sb.append(property.getAddressLine1());
        if (property.getAddressLine2() != null && !property.getAddressLine2().isEmpty()) {
            sb.append(", ").append(property.getAddressLine2());
        }
        sb.append(", ").append(property.getCity());
        sb.append(", ").append(property.getStateProvince());
        sb.append(" ").append(property.getPostalCode());
        return sb.toString();
    }

    // Getters and Setters
    public Long getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }

    public Long getLandlordId() {
        return landlordId;
    }

    public void setLandlordId(Long landlordId) {
        this.landlordId = landlordId;
    }

    public String getLandlordName() {
        return landlordName;
    }

    public void setLandlordName(String landlordName) {
        this.landlordName = landlordName;
    }

    public String getLandlordEmail() {
        return landlordEmail;
    }

    public void setLandlordEmail(String landlordEmail) {
        this.landlordEmail = landlordEmail;
    }

    public Long getPropertyManagerId() {
        return propertyManagerId;
    }

    public void setPropertyManagerId(Long propertyManagerId) {
        this.propertyManagerId = propertyManagerId;
    }

    public String getPropertyManagerName() {
        return propertyManagerName;
    }

    public void setPropertyManagerName(String propertyManagerName) {
        this.propertyManagerName = propertyManagerName;
    }

    public String getPropertyManagerEmail() {
        return propertyManagerEmail;
    }

    public void setPropertyManagerEmail(String propertyManagerEmail) {
        this.propertyManagerEmail = propertyManagerEmail;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }

    public String getPropertyType() {
        return propertyType;
    }

    public void setPropertyType(String propertyType) {
        this.propertyType = propertyType;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getStateProvince() {
        return stateProvince;
    }

    public void setStateProvince(String stateProvince) {
        this.stateProvince = stateProvince;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getFullAddress() {
        return fullAddress;
    }

    public void setFullAddress(String fullAddress) {
        this.fullAddress = fullAddress;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getNumberOfBedrooms() {
        return numberOfBedrooms;
    }

    public void setNumberOfBedrooms(Integer numberOfBedrooms) {
        this.numberOfBedrooms = numberOfBedrooms;
    }

    public BigDecimal getNumberOfBathrooms() {
        return numberOfBathrooms;
    }

    public void setNumberOfBathrooms(BigDecimal numberOfBathrooms) {
        this.numberOfBathrooms = numberOfBathrooms;
    }

    public BigDecimal getSquareFootage() {
        return squareFootage;
    }

    public void setSquareFootage(BigDecimal squareFootage) {
        this.squareFootage = squareFootage;
    }

    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(BigDecimal monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    public BigDecimal getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(BigDecimal securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public LocalDate getAvailableFrom() {
        return availableFrom;
    }

    public void setAvailableFrom(LocalDate availableFrom) {
        this.availableFrom = availableFrom;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getPrimaryImageUrl() {
        return primaryImageUrl;
    }

    public void setPrimaryImageUrl(String primaryImageUrl) {
        this.primaryImageUrl = primaryImageUrl;
    }

    public List<PropertyImageDTO> getImages() {
        return images;
    }

    public void setImages(List<PropertyImageDTO> images) {
        this.images = images;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
