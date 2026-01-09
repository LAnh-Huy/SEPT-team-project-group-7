package com.rentmate.services.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rentmate.dto.admin.*;
import com.rentmate.enums.AttentionLevel;
import com.rentmate.enums.ProgressStatus;
import com.rentmate.models.*;
import com.rentmate.models.LeaseAgreement.LeaseStatus;
import com.rentmate.models.Payment.PaymentStatus;
import com.rentmate.models.Property.AvailabilityStatus;
import com.rentmate.models.User.UserType;
import com.rentmate.repositories.*;
import com.rentmate.services.AdminService;

/**
 * Implementation of AdminService.
 * Provides comprehensive admin functionality for the RentMate platform.
 */
@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private LeaseAgreementRepository leaseRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private MaintenanceRequestRepository maintenanceRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // ========== DASHBOARD & ANALYTICS ==========

    @Override
    public AdminDashboardStatsDto getDashboardStats() {
        AdminDashboardStatsDto stats = new AdminDashboardStatsDto();

        // User statistics
        List<User> allUsers = userRepository.findAll();
        stats.setTotalUsers(allUsers.size());
        stats.setTotalTenants(allUsers.stream().filter(u -> u.getUserType() == UserType.TENANT).count());
        stats.setTotalLandlords(allUsers.stream().filter(u -> u.getUserType() == UserType.LANDLORD).count());
        stats.setTotalPropertyManagers(allUsers.stream().filter(u -> u.getUserType() == UserType.PROPERTY_MANAGER).count());
        stats.setTotalAdmins(allUsers.stream().filter(u -> u.getUserType() == UserType.ADMIN).count());
        stats.setActiveUsers(allUsers.stream().filter(u -> Boolean.TRUE.equals(u.getIsActive())).count());
        stats.setInactiveUsers(allUsers.stream().filter(u -> !Boolean.TRUE.equals(u.getIsActive())).count());

        // Property statistics
        List<Property> allProperties = propertyRepository.findAll();
        stats.setTotalProperties(allProperties.size());
        stats.setAvailableProperties(allProperties.stream()
                .filter(p -> p.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE).count());
        stats.setRentedProperties(allProperties.stream()
                .filter(p -> p.getAvailabilityStatus() == AvailabilityStatus.RENTED).count());
        stats.setMaintenanceProperties(allProperties.stream()
                .filter(p -> p.getAvailabilityStatus() == AvailabilityStatus.MAINTENANCE).count());
        stats.setUnavailableProperties(allProperties.stream()
                .filter(p -> p.getAvailabilityStatus() == AvailabilityStatus.UNAVAILABLE).count());

        // Lease statistics
        List<LeaseAgreement> allLeases = leaseRepository.findAll();
        stats.setTotalLeases(allLeases.size());
        stats.setActiveLeases(allLeases.stream()
                .filter(l -> l.getLeaseStatus() == LeaseStatus.ACTIVE).count());
        stats.setPendingLeases(allLeases.stream()
                .filter(l -> l.getLeaseStatus() == LeaseStatus.PENDING).count());
        stats.setExpiredLeases(allLeases.stream()
                .filter(l -> l.getLeaseStatus() == LeaseStatus.EXPIRED).count());

        // Payment statistics
        List<Payment> allPayments = paymentRepository.findAll();
        stats.setTotalPayments(allPayments.size());
        stats.setPaidPayments(allPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.PAID).count());
        stats.setPendingPayments(allPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.PENDING).count());
        stats.setLatePayments(allPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.LATE).count());

        BigDecimal totalRevenue = allPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.PAID)
                .map(Payment::getPaymentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.setTotalRevenue(totalRevenue);

        BigDecimal pendingRevenue = allPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.PENDING || p.getPaymentStatus() == PaymentStatus.LATE)
                .map(Payment::getPaymentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.setPendingRevenue(pendingRevenue);

        // Maintenance statistics
        List<MaintenanceRequest> allMaintenance = maintenanceRepository.findAll();
        stats.setTotalMaintenanceRequests(allMaintenance.size());
        stats.setSubmittedRequests(allMaintenance.stream()
                .filter(m -> m.getStatus() == ProgressStatus.SUBMITTED).count());
        stats.setInProgressRequests(allMaintenance.stream()
                .filter(m -> m.getStatus() == ProgressStatus.IN_PROGRESS).count());
        stats.setCompletedRequests(allMaintenance.stream()
                .filter(m -> m.getStatus() == ProgressStatus.COMPLETED).count());
        stats.setUrgentRequests(allMaintenance.stream()
                .filter(m -> m.getPriority() == AttentionLevel.URGENT && m.getStatus() != ProgressStatus.COMPLETED)
                .count());

        // System health metrics (simplified calculation)
        double healthScore = 100.0;
        if (stats.getLatePayments() > 0) {
            healthScore -= Math.min(stats.getLatePayments() * 2, 20);
        }
        if (stats.getUrgentRequests() > 0) {
            healthScore -= Math.min(stats.getUrgentRequests() * 3, 15);
        }
        stats.setSystemHealthScore(Math.max(0, healthScore));

        // Growth calculations (simplified - would need historical data in real scenario)
        stats.setUserGrowthPercentage(12.5);
        stats.setRevenueGrowthPercentage(8.3);

        return stats;
    }

    @Override
    public List<MonthlyRevenueDto> getRevenueAnalytics(int months) {
        List<MonthlyRevenueDto> analytics = new ArrayList<>();
        LocalDate now = LocalDate.now();

        for (int i = months - 1; i >= 0; i--) {
            LocalDate monthStart = now.minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);

            Month month = monthStart.getMonth();
            MonthlyRevenueDto dto = new MonthlyRevenueDto(
                    monthStart.getYear(),
                    month.getValue(),
                    month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
            );

            // Get payments for this month
            List<Payment> monthPayments = paymentRepository.findAll().stream()
                    .filter(p -> {
                        LocalDate dueDate = p.getPaymentDueDate();
                        return dueDate != null && !dueDate.isBefore(monthStart) && !dueDate.isAfter(monthEnd);
                    })
                    .collect(Collectors.toList());

            dto.setPaymentCount(monthPayments.size());
            dto.setPaidCount(monthPayments.stream().filter(p -> p.getPaymentStatus() == PaymentStatus.PAID).count());
            dto.setPendingCount(monthPayments.stream().filter(p -> p.getPaymentStatus() == PaymentStatus.PENDING).count());
            dto.setLateCount(monthPayments.stream().filter(p -> p.getPaymentStatus() == PaymentStatus.LATE).count());

            BigDecimal totalRev = monthPayments.stream()
                    .map(Payment::getPaymentAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            dto.setTotalRevenue(totalRev);

            BigDecimal collectedRev = monthPayments.stream()
                    .filter(p -> p.getPaymentStatus() == PaymentStatus.PAID)
                    .map(Payment::getPaymentAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            dto.setCollectedRevenue(collectedRev);

            BigDecimal pendingRev = monthPayments.stream()
                    .filter(p -> p.getPaymentStatus() == PaymentStatus.PENDING || p.getPaymentStatus() == PaymentStatus.LATE)
                    .map(Payment::getPaymentAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            dto.setPendingRevenue(pendingRev);

            analytics.add(dto);
        }

        return analytics;
    }

    @Override
    public List<MonthlyUserGrowthDto> getUserGrowthAnalytics(int months) {
        List<MonthlyUserGrowthDto> analytics = new ArrayList<>();
        LocalDate now = LocalDate.now();
        List<User> allUsers = userRepository.findAll();

        for (int i = months - 1; i >= 0; i--) {
            LocalDate monthStart = now.minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);
            LocalDateTime monthStartDt = monthStart.atStartOfDay();
            LocalDateTime monthEndDt = monthEnd.atTime(23, 59, 59);

            Month month = monthStart.getMonth();
            MonthlyUserGrowthDto dto = new MonthlyUserGrowthDto(
                    monthStart.getYear(),
                    month.getValue(),
                    month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
            );

            // Count users created in this month
            long newUsers = allUsers.stream()
                    .filter(u -> u.getCreatedAt() != null &&
                            !u.getCreatedAt().isBefore(monthStartDt) &&
                            !u.getCreatedAt().isAfter(monthEndDt))
                    .count();
            dto.setNewUsers(newUsers);

            long newTenants = allUsers.stream()
                    .filter(u -> u.getUserType() == UserType.TENANT &&
                            u.getCreatedAt() != null &&
                            !u.getCreatedAt().isBefore(monthStartDt) &&
                            !u.getCreatedAt().isAfter(monthEndDt))
                    .count();
            dto.setNewTenants(newTenants);

            long newLandlords = allUsers.stream()
                    .filter(u -> u.getUserType() == UserType.LANDLORD &&
                            u.getCreatedAt() != null &&
                            !u.getCreatedAt().isBefore(monthStartDt) &&
                            !u.getCreatedAt().isAfter(monthEndDt))
                    .count();
            dto.setNewLandlords(newLandlords);

            long newPMs = allUsers.stream()
                    .filter(u -> u.getUserType() == UserType.PROPERTY_MANAGER &&
                            u.getCreatedAt() != null &&
                            !u.getCreatedAt().isBefore(monthStartDt) &&
                            !u.getCreatedAt().isAfter(monthEndDt))
                    .count();
            dto.setNewPropertyManagers(newPMs);

            // Total users at end of month
            long totalAtEnd = allUsers.stream()
                    .filter(u -> u.getCreatedAt() != null && !u.getCreatedAt().isAfter(monthEndDt))
                    .count();
            dto.setTotalUsersAtEndOfMonth(totalAtEnd);

            analytics.add(dto);
        }

        return analytics;
    }

    // ========== USER MANAGEMENT ==========

    @Override
    public List<AdminUserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToAdminUserDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdminUserDto> getUsersByRole(String role) {
        UserType userType;
        try {
            userType = UserType.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: " + role);
        }

        return userRepository.findByUserType(userType).stream()
                .map(this::mapToAdminUserDto)
                .collect(Collectors.toList());
    }

    @Override
    public AdminUserDto getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        return mapToAdminUserDto(user);
    }

    @Override
    @Transactional
    public AdminUserDto createUser(CreateUserRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists: " + request.getEmail());
        }

        UserType userType;
        try {
            userType = UserType.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: " + request.getRole());
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());
        User newUser;

        switch (userType) {
            case TENANT:
                newUser = new Tenant(
                        null, request.getEmail(), hashedPassword,
                        request.getFirstName(), request.getLastName(),
                        request.getPhoneNumber(), null, request.isActive(), null, null
                );
                break;
            case LANDLORD:
                newUser = new Landlord(
                        null, request.getEmail(), hashedPassword,
                        request.getFirstName(), request.getLastName(),
                        request.getPhoneNumber(), null, request.isActive(), null, null
                );
                break;
            case PROPERTY_MANAGER:
                newUser = new PropertyManager(
                        null, request.getEmail(), hashedPassword,
                        request.getFirstName(), request.getLastName(),
                        request.getPhoneNumber(), null, request.isActive(), null, null
                );
                break;
            case ADMIN:
                newUser = new Admin(
                        request.getEmail(), hashedPassword,
                        request.getFirstName(), request.getLastName(),
                        request.getPhoneNumber()
                );
                newUser.setIsActive(request.isActive());
                break;
            default:
                throw new IllegalArgumentException("Unsupported user type: " + userType);
        }

        User savedUser = userRepository.save(newUser);
        return mapToAdminUserDto(savedUser);
    }

    @Override
    @Transactional
    public AdminUserDto updateUser(Long userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getIsActive() != null) {
            user.setIsActive(request.getIsActive());
        }
        if (request.getRole() != null) {
            try {
                UserType newType = UserType.valueOf(request.getRole().toUpperCase());
                user.setUserType(newType);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid role: " + request.getRole());
            }
        }
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        User savedUser = userRepository.save(user);
        return mapToAdminUserDto(savedUser);
    }

    @Override
    @Transactional
    public void deactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        user.setIsActive(false);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public AdminUserDto reactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        user.setIsActive(true);
        User savedUser = userRepository.save(user);
        return mapToAdminUserDto(savedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found with ID: " + userId);
        }
        userRepository.deleteById(userId);
    }

    @Override
    @Transactional
    public void resetUserPassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // ========== PROPERTY MANAGEMENT ==========

    @Override
    public List<AdminPropertyDto> getAllProperties() {
        return propertyRepository.findAll().stream()
                .map(this::mapToAdminPropertyDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdminPropertyDto> getPropertiesByStatus(String status) {
        AvailabilityStatus availStatus;
        try {
            availStatus = AvailabilityStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }

        return propertyRepository.findByAvailabilityStatus(availStatus).stream()
                .map(this::mapToAdminPropertyDto)
                .collect(Collectors.toList());
    }

    @Override
    public AdminPropertyDto getPropertyById(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found with ID: " + propertyId));
        return mapToAdminPropertyDto(property);
    }

    @Override
    @Transactional
    public AdminPropertyDto updatePropertyStatus(Long propertyId, String status) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found with ID: " + propertyId));

        AvailabilityStatus availStatus;
        try {
            availStatus = AvailabilityStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }

        property.setAvailabilityStatus(availStatus);
        Property savedProperty = propertyRepository.save(property);
        return mapToAdminPropertyDto(savedProperty);
    }

    @Override
    @Transactional
    public AdminPropertyDto togglePropertyActive(Long propertyId, boolean isActive) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found with ID: " + propertyId));
        property.setIsActive(isActive);
        Property savedProperty = propertyRepository.save(property);
        return mapToAdminPropertyDto(savedProperty);
    }

    @Override
    @Transactional
    public AdminPropertyDto reassignPropertyLandlord(Long propertyId, Long newLandlordId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found with ID: " + propertyId));

        User newLandlord = userRepository.findById(newLandlordId)
                .orElseThrow(() -> new RuntimeException("Landlord not found with ID: " + newLandlordId));

        if (newLandlord.getUserType() != UserType.LANDLORD) {
            throw new IllegalArgumentException("User is not a landlord");
        }

        property.setLandlordId(newLandlordId);
        Property savedProperty = propertyRepository.save(property);
        return mapToAdminPropertyDto(savedProperty);
    }

    // ========== PAYMENT MANAGEMENT ==========

    @Override
    public List<AdminPaymentDto> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::mapToAdminPaymentDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdminPaymentDto> getPaymentsByStatus(String status) {
        PaymentStatus paymentStatus;
        try {
            paymentStatus = PaymentStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }

        return paymentRepository.findAll().stream()
                .filter(p -> p.getPaymentStatus() == paymentStatus)
                .map(this::mapToAdminPaymentDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdminPaymentDto> getOverduePayments() {
        LocalDate today = LocalDate.now();
        return paymentRepository.findAll().stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.PENDING &&
                        p.getPaymentDueDate() != null &&
                        p.getPaymentDueDate().isBefore(today))
                .map(this::mapToAdminPaymentDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AdminPaymentDto updatePaymentStatus(Long paymentId, String status, String notes) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with ID: " + paymentId));

        PaymentStatus paymentStatus;
        try {
            paymentStatus = PaymentStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }

        payment.setPaymentStatus(paymentStatus);
        if (notes != null && !notes.isEmpty()) {
            String existingNotes = payment.getNotes() != null ? payment.getNotes() + "\n" : "";
            payment.setNotes(existingNotes + "[Admin] " + notes);
        }
        if (paymentStatus == PaymentStatus.PAID && payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDate.now());
        }

        Payment savedPayment = paymentRepository.save(payment);
        return mapToAdminPaymentDto(savedPayment);
    }

    // ========== MAINTENANCE MANAGEMENT ==========

    @Override
    public List<AdminMaintenanceDto> getAllMaintenanceRequests() {
        return maintenanceRepository.findAll().stream()
                .map(this::mapToAdminMaintenanceDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdminMaintenanceDto> getMaintenanceByStatus(String status) {
        ProgressStatus progressStatus;
        try {
            progressStatus = ProgressStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }

        return maintenanceRepository.findByStatusOrderByCreatedAtDesc(progressStatus).stream()
                .map(this::mapToAdminMaintenanceDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdminMaintenanceDto> getUrgentMaintenanceRequests() {
        return maintenanceRepository.findAll().stream()
                .filter(m -> m.getPriority() == AttentionLevel.URGENT &&
                        m.getStatus() != ProgressStatus.COMPLETED &&
                        m.getStatus() != ProgressStatus.CANCELLED)
                .map(this::mapToAdminMaintenanceDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AdminMaintenanceDto updateMaintenanceStatus(Long requestId, String status, String notes) {
        MaintenanceRequest request = maintenanceRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Maintenance request not found with ID: " + requestId));

        ProgressStatus progressStatus;
        try {
            progressStatus = ProgressStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }

        request.setStatus(progressStatus);

        // Update timestamps based on status
        if (progressStatus == ProgressStatus.IN_PROGRESS && request.getStartedDate() == null) {
            request.setStartedDate(LocalDateTime.now());
        } else if (progressStatus == ProgressStatus.COMPLETED && request.getCompletedDate() == null) {
            request.setCompletedDate(LocalDateTime.now());
        }

        if (notes != null && !notes.isEmpty()) {
            String existingNotes = request.getNotes() != null ? request.getNotes() + "\n" : "";
            request.setNotes(existingNotes + "[Admin] " + notes);
        }

        MaintenanceRequest savedRequest = maintenanceRepository.save(request);
        return mapToAdminMaintenanceDto(savedRequest);
    }

    @Override
    @Transactional
    public AdminMaintenanceDto reassignMaintenanceRequest(Long requestId, Long assignToUserId) {
        MaintenanceRequest request = maintenanceRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Maintenance request not found with ID: " + requestId));

        if (assignToUserId != null) {
            User assignee = userRepository.findById(assignToUserId)
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + assignToUserId));
            request.setAssignedTo(assignee);
        } else {
            request.setAssignedTo(null);
        }

        MaintenanceRequest savedRequest = maintenanceRepository.save(request);
        return mapToAdminMaintenanceDto(savedRequest);
    }

    // ========== SYSTEM OPERATIONS ==========

    @Override
    public SystemHealthDto getSystemHealth() {
        SystemHealthDto health = new SystemHealthDto();

        List<User> allUsers = userRepository.findAll();
        health.setTotalUsers(allUsers.size());
        health.setActiveUsers(allUsers.stream().filter(u -> Boolean.TRUE.equals(u.getIsActive())).count());
        health.setUserActivityRate(health.getTotalUsers() > 0 ?
                (double) health.getActiveUsers() / health.getTotalUsers() : 0);

        List<Payment> allPayments = paymentRepository.findAll();
        health.setPendingPayments(allPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.PENDING).count());

        LocalDate today = LocalDate.now();
        health.setOverduePayments(allPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.PENDING &&
                        p.getPaymentDueDate() != null &&
                        p.getPaymentDueDate().isBefore(today))
                .count());

        long paidPayments = allPayments.stream().filter(p -> p.getPaymentStatus() == PaymentStatus.PAID).count();
        health.setPaymentSuccessRate(allPayments.size() > 0 ?
                (double) paidPayments / allPayments.size() : 0);

        List<MaintenanceRequest> allMaintenance = maintenanceRepository.findAll();
        health.setUrgentMaintenanceRequests(allMaintenance.stream()
                .filter(m -> m.getPriority() == AttentionLevel.URGENT &&
                        m.getStatus() != ProgressStatus.COMPLETED &&
                        m.getStatus() != ProgressStatus.CANCELLED)
                .count());
        health.setUnassignedMaintenanceRequests(allMaintenance.stream()
                .filter(m -> m.getAssignedTo() == null &&
                        m.getStatus() != ProgressStatus.COMPLETED &&
                        m.getStatus() != ProgressStatus.CANCELLED)
                .count());

        long completedMaintenance = allMaintenance.stream()
                .filter(m -> m.getStatus() == ProgressStatus.COMPLETED).count();
        health.setMaintenanceResolutionRate(allMaintenance.size() > 0 ?
                (double) completedMaintenance / allMaintenance.size() : 0);

        health.calculateHealthScore();
        return health;
    }

    @Override
    public List<ActivityLogDto> getActivityLogs(int limit) {
        // For now, return simulated activity logs
        // In a real implementation, this would query an activity_logs table
        List<ActivityLogDto> logs = new ArrayList<>();

        // Create sample logs based on recent data
        List<User> recentUsers = userRepository.findAll().stream()
                .filter(u -> u.getCreatedAt() != null)
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(limit / 3)
                .collect(Collectors.toList());

        for (User user : recentUsers) {
            ActivityLogDto log = new ActivityLogDto(
                    "USER_CREATED",
                    "User",
                    user.getUserId(),
                    "New " + user.getUserType().toString().toLowerCase() + " registered: " + user.getEmail(),
                    null
            );
            log.setTimestamp(user.getCreatedAt());
            logs.add(log);
        }

        // Add some payment activities
        List<Payment> recentPayments = paymentRepository.findAll().stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.PAID && p.getPaymentDate() != null)
                .sorted((a, b) -> b.getPaymentDate().compareTo(a.getPaymentDate()))
                .limit(limit / 3)
                .collect(Collectors.toList());

        for (Payment payment : recentPayments) {
            ActivityLogDto log = new ActivityLogDto(
                    "PAYMENT_RECEIVED",
                    "Payment",
                    payment.getPaymentId(),
                    "Payment of $" + payment.getPaymentAmount() + " received",
                    payment.getTenant() != null ? payment.getTenant().getUserId() : null
            );
            log.setTimestamp(payment.getPaymentDate().atStartOfDay());
            if (payment.getTenant() != null) {
                log.setPerformedByUserName(payment.getTenant().getFirstName() + " " + payment.getTenant().getLastName());
                log.setPerformedByUserEmail(payment.getTenant().getEmail());
            }
            logs.add(log);
        }

        // Sort by timestamp and limit
        return logs.stream()
                .sorted((a, b) -> {
                    if (a.getTimestamp() == null && b.getTimestamp() == null) return 0;
                    if (a.getTimestamp() == null) return 1;
                    if (b.getTimestamp() == null) return -1;
                    return b.getTimestamp().compareTo(a.getTimestamp());
                })
                .limit(limit)
                .collect(Collectors.toList());
    }

    // ========== HELPER METHODS ==========

    private AdminUserDto mapToAdminUserDto(User user) {
        AdminUserDto dto = new AdminUserDto(
                user.getUserId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getUserType().toString(),
                user.getProfileImageUrl(),
                Boolean.TRUE.equals(user.getIsActive()),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );

        // Add property count for landlords
        if (user.getUserType() == UserType.LANDLORD) {
            long propertyCount = propertyRepository.findByLandlordId(user.getUserId()).size();
            dto.setPropertyCount((int) propertyCount);
        }

        // Add lease count for tenants
        if (user.getUserType() == UserType.TENANT) {
            long leaseCount = leaseRepository.findByTenantUserIdOrderByStartDateDesc(user.getUserId()).size();
            dto.setLeaseCount((int) leaseCount);
        }

        return dto;
    }

    private AdminPropertyDto mapToAdminPropertyDto(Property property) {
        AdminPropertyDto dto = new AdminPropertyDto();
        dto.setId(property.getPropertyId());
        dto.setPropertyName(property.getPropertyName());
        dto.setPropertyType(property.getPropertyType() != null ? property.getPropertyType().toString() : null);
        dto.setAddress(property.getAddressLine1());
        dto.setCity(property.getCity());
        dto.setStateProvince(property.getStateProvince());
        dto.setPostalCode(property.getPostalCode());
        dto.setCountry(property.getCountry());
        dto.setMonthlyRent(property.getMonthlyRent());
        dto.setSecurityDeposit(property.getSecurityDeposit());
        dto.setAvailabilityStatus(property.getAvailabilityStatus() != null ?
                property.getAvailabilityStatus().toString() : null);
        dto.setActive(Boolean.TRUE.equals(property.getIsActive()));
        dto.setBedrooms(property.getNumberOfBedrooms() != null ? property.getNumberOfBedrooms() : 0);
        dto.setBathrooms(property.getNumberOfBathrooms() != null ? property.getNumberOfBathrooms().doubleValue() : 0);
        dto.setSquareFootage(property.getSquareFootage() != null ? property.getSquareFootage().doubleValue() : 0);
        dto.setPrimaryImageUrl(property.getPrimaryImageUrl());
        dto.setCreatedAt(property.getCreatedAt());
        dto.setUpdatedAt(property.getUpdatedAt());

        // Landlord info
        dto.setLandlordId(property.getLandlordId());
        Optional<User> landlord = userRepository.findById(property.getLandlordId());
        if (landlord.isPresent()) {
            User l = landlord.get();
            dto.setLandlordName(l.getFirstName() + " " + l.getLastName());
            dto.setLandlordEmail(l.getEmail());
        }

        // Property manager info
        if (property.getPropertyManagerId() != null) {
            dto.setPropertyManagerId(property.getPropertyManagerId());
            Optional<User> pm = userRepository.findById(property.getPropertyManagerId());
            pm.ifPresent(m -> dto.setPropertyManagerName(m.getFirstName() + " " + m.getLastName()));
        }

        // Current tenant (from active lease)
        Optional<LeaseAgreement> activeLease = leaseRepository.findByPropertyPropertyIdAndLeaseStatus(
                property.getPropertyId(), LeaseStatus.ACTIVE);
        if (activeLease.isPresent()) {
            User tenant = activeLease.get().getTenant();
            dto.setCurrentTenantId(tenant.getUserId());
            dto.setCurrentTenantName(tenant.getFirstName() + " " + tenant.getLastName());
        }

        // Maintenance stats
        List<MaintenanceRequest> maintenanceRequests = maintenanceRepository
                .findByPropertyPropertyIdOrderByCreatedAtDesc(property.getPropertyId());
        dto.setTotalMaintenanceRequests(maintenanceRequests.size());
        dto.setPendingMaintenanceRequests((int) maintenanceRequests.stream()
                .filter(m -> m.getStatus() == ProgressStatus.SUBMITTED || m.getStatus() == ProgressStatus.IN_PROGRESS)
                .count());

        return dto;
    }

    private AdminPaymentDto mapToAdminPaymentDto(Payment payment) {
        AdminPaymentDto dto = new AdminPaymentDto();
        dto.setId(payment.getPaymentId());
        dto.setAmount(payment.getPaymentAmount());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setDueDate(payment.getPaymentDueDate());
        dto.setPaymentMethod(payment.getPaymentMethod() != null ? payment.getPaymentMethod().toString() : null);
        dto.setStatus(payment.getPaymentStatus() != null ? payment.getPaymentStatus().toString() : null);
        dto.setTransactionReference(payment.getTransactionReference());
        dto.setNotes(payment.getNotes());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());

        // Tenant info
        if (payment.getTenant() != null) {
            User tenant = payment.getTenant();
            dto.setTenantId(tenant.getUserId());
            dto.setTenantName(tenant.getFirstName() + " " + tenant.getLastName());
            dto.setTenantEmail(tenant.getEmail());
        }

        // Landlord info
        if (payment.getLandlord() != null) {
            User landlord = payment.getLandlord();
            dto.setLandlordId(landlord.getUserId());
            dto.setLandlordName(landlord.getFirstName() + " " + landlord.getLastName());
            dto.setLandlordEmail(landlord.getEmail());
        }

        // Lease/Property info
        if (payment.getLease() != null) {
            dto.setLeaseId(payment.getLease().getLeaseId());
            if (payment.getLease().getProperty() != null) {
                dto.setPropertyId(payment.getLease().getProperty().getPropertyId());
                dto.setPropertyName(payment.getLease().getProperty().getPropertyName());
            }
        }

        // Calculate overdue status
        if (payment.getPaymentDueDate() != null && payment.getPaymentStatus() == PaymentStatus.PENDING) {
            LocalDate today = LocalDate.now();
            if (payment.getPaymentDueDate().isBefore(today)) {
                dto.setLate(true);
                dto.setDaysOverdue(ChronoUnit.DAYS.between(payment.getPaymentDueDate(), today));
            }
        }

        return dto;
    }

    private AdminMaintenanceDto mapToAdminMaintenanceDto(MaintenanceRequest request) {
        AdminMaintenanceDto dto = new AdminMaintenanceDto();
        dto.setId(request.getRequestId());
        dto.setTitle(request.getTitle());
        dto.setDescription(request.getDescription());
        dto.setPriority(request.getPriority() != null ? request.getPriority().toString() : null);
        dto.setCategory(request.getCategory() != null ? request.getCategory().toString() : null);
        dto.setStatus(request.getStatus() != null ? request.getStatus().toString() : null);
        dto.setSubmittedDate(request.getSubmittedDate());
        dto.setStartedDate(request.getStartedDate());
        dto.setCompletedDate(request.getCompletedDate());
        // Note: estimatedCost and actualCost not in model, set to null
        dto.setEstimatedCost(null);
        dto.setActualCost(null);
        dto.setNotes(request.getNotes());
        dto.setCreatedAt(request.getCreatedAt());
        dto.setUpdatedAt(request.getUpdatedAt());

        // Property info
        if (request.getProperty() != null) {
            Property property = request.getProperty();
            dto.setPropertyId(property.getPropertyId());
            dto.setPropertyName(property.getPropertyName());
            dto.setPropertyAddress(property.getAddressLine1() + ", " + property.getCity());
        }

        // Tenant info
        if (request.getTenant() != null) {
            User tenant = request.getTenant();
            dto.setTenantId(tenant.getUserId());
            dto.setTenantName(tenant.getFirstName() + " " + tenant.getLastName());
            dto.setTenantEmail(tenant.getEmail());
        }

        // Landlord info
        if (request.getLandlord() != null) {
            User landlord = request.getLandlord();
            dto.setLandlordId(landlord.getUserId());
            dto.setLandlordName(landlord.getFirstName() + " " + landlord.getLastName());
        }

        // Assigned user info
        if (request.getAssignedTo() != null) {
            User assignee = request.getAssignedTo();
            dto.setAssignedToId(assignee.getUserId());
            dto.setAssignedToName(assignee.getFirstName() + " " + assignee.getLastName());
        }

        // Calculate days since submission
        if (request.getSubmittedDate() != null) {
            dto.setDaysSinceSubmission(ChronoUnit.DAYS.between(request.getSubmittedDate(), LocalDateTime.now()));
        }

        // Check if overdue (open for more than 7 days with priority HIGH or URGENT)
        if (request.getStatus() != ProgressStatus.COMPLETED &&
                request.getStatus() != ProgressStatus.CANCELLED &&
                (request.getPriority() == AttentionLevel.HIGH || request.getPriority() == AttentionLevel.URGENT)) {
            dto.setOverdue(dto.getDaysSinceSubmission() > 7);
        }

        return dto;
    }
}
