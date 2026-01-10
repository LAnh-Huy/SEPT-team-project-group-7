package com.rentmate.dto.admin;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for admin property management.
 * Provides detailed property information for admin view.
 */
public class AdminPropertyDto {

    private Long id;
    private String propertyName;
    private String propertyType;
    private String address;
    private String city;
    private String stateProvince;
    private String postalCode;
    private String country;
    private BigDecimal monthlyRent;
    private BigDecimal securityDeposit;
    private String availabilityStatus;
    private boolean isActive;
    private int bedrooms;
    private double bathrooms;
    private double squareFootage;
    private String primaryImageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Related entity info
    private Long landlordId;
    private String landlordName;
    private String landlordEmail;
    private Long propertyManagerId;
    private String propertyManagerName;
    private Long currentTenantId;
    private String currentTenantName;

    // Statistics
    private int totalMaintenanceRequests;
    private int pendingMaintenanceRequests;
    private BigDecimal totalRevenueCollected;

    public AdminPropertyDto() {
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

    @JsonProperty("isActive")
    public boolean isActive() {
        return isActive;
    }

    @JsonProperty("isActive")
    public void setActive(boolean active) {
        isActive = active;
    }

    public int getBedrooms() {
        return bedrooms;
    }

    public void setBedrooms(int bedrooms) {
        this.bedrooms = bedrooms;
    }

    public double getBathrooms() {
        return bathrooms;
    }

    public void setBathrooms(double bathrooms) {
        this.bathrooms = bathrooms;
    }

    public double getSquareFootage() {
        return squareFootage;
    }

    public void setSquareFootage(double squareFootage) {
        this.squareFootage = squareFootage;
    }

    public String getPrimaryImageUrl() {
        return primaryImageUrl;
    }

    public void setPrimaryImageUrl(String primaryImageUrl) {
        this.primaryImageUrl = primaryImageUrl;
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

    public Long getCurrentTenantId() {
        return currentTenantId;
    }

    public void setCurrentTenantId(Long currentTenantId) {
        this.currentTenantId = currentTenantId;
    }

    public String getCurrentTenantName() {
        return currentTenantName;
    }

    public void setCurrentTenantName(String currentTenantName) {
        this.currentTenantName = currentTenantName;
    }

    public int getTotalMaintenanceRequests() {
        return totalMaintenanceRequests;
    }

    public void setTotalMaintenanceRequests(int totalMaintenanceRequests) {
        this.totalMaintenanceRequests = totalMaintenanceRequests;
    }

    public int getPendingMaintenanceRequests() {
        return pendingMaintenanceRequests;
    }

    public void setPendingMaintenanceRequests(int pendingMaintenanceRequests) {
        this.pendingMaintenanceRequests = pendingMaintenanceRequests;
    }

    public BigDecimal getTotalRevenueCollected() {
        return totalRevenueCollected;
    }

    public void setTotalRevenueCollected(BigDecimal totalRevenueCollected) {
        this.totalRevenueCollected = totalRevenueCollected;
    }
}
