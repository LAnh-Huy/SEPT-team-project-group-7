package com.rentmate.services.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rentmate.dto.property.AssignTenantRequest;
import com.rentmate.dto.property.CreatePropertyRequest;
import com.rentmate.dto.property.PropertyDTO;
import com.rentmate.dto.property.PropertyImageDTO;
import com.rentmate.models.LeaseAgreement;
import com.rentmate.models.Payment;
import com.rentmate.models.Property;
import com.rentmate.models.Notification;
import com.rentmate.models.User;
import com.rentmate.repositories.LeaseAgreementRepository;
import com.rentmate.repositories.PaymentRepository;
import com.rentmate.repositories.PropertyImageRepository;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.repositories.NotificationRepository;
import com.rentmate.services.PropertyService;

@Service
public class PropertyServiceImpl implements PropertyService {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private PropertyImageRepository propertyImageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private LeaseAgreementRepository leaseAgreementRepository;

    @Autowired
    private PaymentRepository paymentRepository;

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
        
        // Send notification to the property manager when they are assigned
        if (managerId != null) {
            userRepository.findById(managerId).ifPresent(manager -> {
                userRepository.findById(landlordId).ifPresent(landlord -> {
                    String title = "New Property Assignment";
                    String message = String.format(
                        "You have been assigned to manage the property '%s' at %s by %s %s.",
                        property.getPropertyName(),
                        property.getAddressLine1() + ", " + property.getCity(),
                        landlord.getFirstName(),
                        landlord.getLastName()
                    );
                    Notification notification = new Notification(
                        manager,
                        Notification.NotificationType.PROPERTY_ASSIGNED,
                        title,
                        message,
                        propertyId,
                        "PROPERTY"
                    );
                    notificationRepository.save(notification);
                });
            });
        }
        
        return toPropertyDTOWithImages(saved);
    }

    @Override
    public List<PropertyDTO> getPropertiesByManagerId(Long managerId) {
        return propertyRepository.findAll().stream()
                .filter(p -> managerId.equals(p.getPropertyManagerId()))
                .map(this::toPropertyDTOWithImages)
                .collect(Collectors.toList());
    }

    @Override
    public PropertyDTO assignTenant(Long propertyId, Long landlordId, AssignTenantRequest request) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + propertyId));

        // Only the landlord who owns the property can assign a tenant
        if (!property.getLandlordId().equals(landlordId)) {
            throw new RuntimeException("Only the property owner can assign a tenant");
        }

        // Check if property already has an active lease
        leaseAgreementRepository.findByPropertyPropertyIdAndLeaseStatus(propertyId, LeaseAgreement.LeaseStatus.ACTIVE)
                .ifPresent(lease -> {
                    throw new RuntimeException("Property already has an active tenant. Remove the current tenant first.");
                });

        // Find the tenant by email
        User tenant = userRepository.findByEmail(request.getTenantEmail())
                .orElseThrow(() -> new RuntimeException("Tenant not found with email: " + request.getTenantEmail()));

        // Verify the user is a tenant
        if (tenant.getUserType() != User.UserType.TENANT) {
            throw new RuntimeException("The user is not a tenant");
        }

        // Get the landlord
        User landlord = userRepository.findById(landlordId)
                .orElseThrow(() -> new RuntimeException("Landlord not found"));

        // Create lease agreement
        LeaseAgreement lease = new LeaseAgreement();
        lease.setProperty(property);
        lease.setTenant(tenant);
        lease.setLandlord(landlord);
        lease.setStartDate(request.getStartDate() != null ? request.getStartDate() : LocalDate.now());
        lease.setEndDate(request.getEndDate() != null ? request.getEndDate() : lease.getStartDate().plusYears(1));
        lease.setMonthlyRent(request.getMonthlyRent() != null ? request.getMonthlyRent() : property.getMonthlyRent());
        lease.setSecurityDeposit(request.getSecurityDeposit() != null ? request.getSecurityDeposit() : 
                (property.getSecurityDeposit() != null ? property.getSecurityDeposit() : BigDecimal.ZERO));
        lease.setPaymentDueDay(request.getPaymentDueDay() != null ? request.getPaymentDueDay() : 1);
        lease.setLeaseStatus(LeaseAgreement.LeaseStatus.ACTIVE);

        LeaseAgreement savedLease = leaseAgreementRepository.save(lease);

        // Create payment records for each month of the lease
        LocalDate leaseStart = savedLease.getStartDate();
        LocalDate leaseEnd = savedLease.getEndDate();
        int dueDay = savedLease.getPaymentDueDay();
        
        // Calculate the number of months in the lease
        LocalDate currentMonth = leaseStart.withDayOfMonth(1);
        LocalDate endMonth = leaseEnd.withDayOfMonth(1);
        
        while (!currentMonth.isAfter(endMonth)) {
            Payment payment = new Payment();
            payment.setLease(savedLease);
            payment.setTenant(tenant);
            payment.setLandlord(landlord);
            payment.setPaymentAmount(savedLease.getMonthlyRent());
            
            // Calculate due date for this month's payment
            int actualDueDay = Math.min(dueDay, currentMonth.lengthOfMonth());
            LocalDate dueDate = currentMonth.withDayOfMonth(actualDueDay);
            
            // If the due date is before the lease start date, adjust to lease start
            if (dueDate.isBefore(leaseStart)) {
                dueDate = leaseStart;
            }
            
            // If the due date is after the lease end date, skip this payment
            if (dueDate.isAfter(leaseEnd)) {
                currentMonth = currentMonth.plusMonths(1);
                continue;
            }
            
            payment.setPaymentDueDate(dueDate);
            payment.setPaymentStatus(Payment.PaymentStatus.PENDING);
            
            paymentRepository.save(payment);
            
            currentMonth = currentMonth.plusMonths(1);
        }

        // Update property status to RENTED
        property.setAvailabilityStatus(Property.AvailabilityStatus.RENTED);
        Property saved = propertyRepository.save(property);

        // Send notification to the tenant
        String title = "You've been assigned to a property!";
        String message = String.format(
            "Congratulations! You have been assigned to rent '%s' at %s. Your lease starts on %s and rent of $%s is due on day %d of each month.",
            property.getPropertyName(),
            property.getAddressLine1() + ", " + property.getCity(),
            savedLease.getStartDate().toString(),
            savedLease.getMonthlyRent().toString(),
            savedLease.getPaymentDueDay()
        );
        Notification notification = new Notification(
            tenant,
            Notification.NotificationType.LEASE_STARTED,
            title,
            message,
            propertyId,
            "PROPERTY"
        );
        notificationRepository.save(notification);

        return toPropertyDTOWithImages(saved);
    }

    @Override
    @Transactional
    public PropertyDTO removeTenant(Long propertyId, Long landlordId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + propertyId));

        // Only the landlord who owns the property can remove a tenant
        if (!property.getLandlordId().equals(landlordId)) {
            throw new RuntimeException("Only the property owner can remove a tenant");
        }

        // Find the active lease
        LeaseAgreement lease = leaseAgreementRepository.findByPropertyPropertyIdAndLeaseStatus(propertyId, LeaseAgreement.LeaseStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("No active lease found for this property"));

        // Delete all pending payments for this lease (payments that haven't been paid yet)
        paymentRepository.deleteByLeaseIdAndStatus(lease.getLeaseId(), Payment.PaymentStatus.PENDING);

        // Terminate the lease
        lease.setLeaseStatus(LeaseAgreement.LeaseStatus.TERMINATED);
        leaseAgreementRepository.save(lease);

        // Update property status to AVAILABLE
        property.setAvailabilityStatus(Property.AvailabilityStatus.AVAILABLE);
        Property saved = propertyRepository.save(property);

        // Notify the tenant
        String title = "Lease Terminated";
        String message = String.format(
            "Your lease for '%s' at %s has been terminated by the landlord.",
            property.getPropertyName(),
            property.getAddressLine1() + ", " + property.getCity()
        );
        Notification notification = new Notification(
            lease.getTenant(),
            Notification.NotificationType.LEASE_TERMINATED,
            title,
            message,
            propertyId,
            "PROPERTY"
        );
        notificationRepository.save(notification);

        return toPropertyDTOWithImages(saved);
    }
}
