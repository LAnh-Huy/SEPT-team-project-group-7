package com.rentmate.dto.property;

import java.math.BigDecimal;
import java.time.LocalDate;

// Data Transfer Object for creating or updating a property listing.
// This is the JSON format the frontend sends when landlords create/edit properties.
//
// How property creation works:
// 1. Landlord fills out "Create Property Listing" form
// 2. Frontend sends POST /api/properties with this JSON structure
// 3. Backend receives it as a CreatePropertyRequest object
// 4. PropertyService validates data and creates a Property entity
// 5. Property is saved to database
// 6. Landlord can then upload images (separate API call)
//
// Property details included:
// - Basic info: name, type (APARTMENT, HOUSE, CONDO, etc.)
// - Address: full address with coordinates for map display
// - Description: text about the property
// - Physical details: bedrooms, bathrooms, square footage
// - Pricing: monthly rent and security deposit
// - Availability: when it's available for move-in
// - Primary image: initial photo URL (usually added after creation)
//
// This same DTO is used for both creating new properties and updating existing ones.
// The difference is:
// - POST /api/properties (create) - no property ID in URL
// - PUT /api/properties/{id} (update) - includes property ID
//
// Related files:
// - PropertyController.java (POST/PUT /api/properties endpoints)
// - PropertyService.java (processes this request)
// - Property.java (database entity created from this)
public class CreatePropertyRequest {

    private String propertyName;
    private String propertyType;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String stateProvince;
    private String postalCode;
    private String country;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String description;
    private Integer numberOfBedrooms;
    private BigDecimal numberOfBathrooms;
    private BigDecimal squareFootage;
    private BigDecimal monthlyRent;
    private BigDecimal securityDeposit;
    private LocalDate availableFrom;
    private String primaryImageUrl;

    public CreatePropertyRequest() {
    }

    // Getters and Setters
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

    public LocalDate getAvailableFrom() {
        return availableFrom;
    }

    public void setAvailableFrom(LocalDate availableFrom) {
        this.availableFrom = availableFrom;
    }

    public String getPrimaryImageUrl() {
        return primaryImageUrl;
    }

    public void setPrimaryImageUrl(String primaryImageUrl) {
        this.primaryImageUrl = primaryImageUrl;
    }
}
