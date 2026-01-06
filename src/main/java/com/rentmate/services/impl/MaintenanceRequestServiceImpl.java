package com.rentmate.services.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rentmate.enums.*;
import com.rentmate.services.MaintenanceRequestService;
import com.rentmate.dto.maintenance.*;
import com.rentmate.models.Property;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.models.User;
import com.rentmate.repositories.UserRepository;
import com.rentmate.models.MaintenanceRequest;
import com.rentmate.repositories.MaintenanceRequestRepository;

@Service
@Transactional
public class MaintenanceRequestServiceImpl implements MaintenanceRequestService {
    
    @Autowired
    private MaintenanceRequestRepository maintenanceRequestRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PropertyRepository propertyRepository;
    
    @Override
    public MaintenanceRequestDTO createRequest(String tenantEmail, CreateMaintenanceRequestDTO request) {
        User tenant = userRepository.findByEmail(tenantEmail)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));
        
        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new RuntimeException("Property not found"));
        
        // Get landlord from property
        User landlord = userRepository.findById(property.getLandlordId())
                .orElseThrow(() -> new RuntimeException("Landlord not found"));
        
        MaintenanceRequest maintenanceRequest = new MaintenanceRequest();
        maintenanceRequest.setTenant(tenant);
        maintenanceRequest.setProperty(property);
        maintenanceRequest.setLandlord(landlord);
        maintenanceRequest.setTitle(request.getTitle());
        maintenanceRequest.setDescription(request.getDescription());
        maintenanceRequest.setStatus(ProgressStatus.SUBMITTED);
        
        // Set priority
        if (request.getPriority() != null) {
            try {
                maintenanceRequest.setPriority(AttentionLevel.valueOf(request.getPriority().toUpperCase()));
            } catch (IllegalArgumentException e) {
                maintenanceRequest.setPriority(AttentionLevel.MEDIUM);
            }
        }
        
        // Set category
        if (request.getCategory() != null) {
            try {
                maintenanceRequest.setCategory(MaintenanceCategory.valueOf(request.getCategory().toUpperCase()));
            } catch (IllegalArgumentException e) {
                maintenanceRequest.setCategory(MaintenanceCategory.OTHER);
            }
        }
        
        MaintenanceRequest saved = maintenanceRequestRepository.save(maintenanceRequest);
        return MaintenanceRequestDTO.fromEntity(saved);
    }
    
    @Override
    public MaintenanceRequestDTO getRequestById(Long requestId) {
        MaintenanceRequest request = maintenanceRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Maintenance request not found"));
        return MaintenanceRequestDTO.fromEntity(request);
    }
    
    @Override
    public List<MaintenanceRequestDTO> getRequestsByTenantEmail(String email) {
        User tenant = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));
        
        return maintenanceRequestRepository.findByTenantUserIdOrderByCreatedAtDesc(tenant.getUserId())
                .stream()
                .map(MaintenanceRequestDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<MaintenanceRequestDTO> getRequestsByLandlordEmail(String email) {
        User landlord = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Landlord not found"));
        
        return maintenanceRequestRepository.findByLandlordUserIdOrderByCreatedAtDesc(landlord.getUserId())
                .stream()
                .map(MaintenanceRequestDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<MaintenanceRequestDTO> getRequestsByPropertyId(Long propertyId) {
        return maintenanceRequestRepository.findByPropertyPropertyIdOrderByCreatedAtDesc(propertyId)
                .stream()
                .map(MaintenanceRequestDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<MaintenanceRequestDTO> getAllRequests() {
        return maintenanceRequestRepository.findAllOrderByPriorityAndDate()
                .stream()
                .map(MaintenanceRequestDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public MaintenanceRequestDTO updateRequestStatus(Long requestId, String userEmail, UpdateMaintenanceStatusDTO update) {
        MaintenanceRequest request = maintenanceRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Maintenance request not found"));
        
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Verify user is landlord or property manager
        boolean isLandlord = request.getLandlord().getUserId().equals(user.getUserId());
        boolean isPropertyManager = user.getUserType() == User.UserType.PROPERTY_MANAGER;
        
        if (!isLandlord && !isPropertyManager) {
            throw new RuntimeException("Not authorized to update this request");
        }
        
        // Update status
        if (update.getStatus() != null) {
            ProgressStatus newStatus = ProgressStatus.valueOf(update.getStatus().toUpperCase());
            request.setStatus(newStatus);
            
            // Set timestamps based on status
            if (newStatus == ProgressStatus.IN_PROGRESS && request.getStartedDate() == null) {
                request.setStartedDate(LocalDateTime.now());
            } else if (newStatus == ProgressStatus.COMPLETED) {
                request.setCompletedDate(LocalDateTime.now());
            }
        }
        
        // Assign to user if provided
        if (update.getAssignedToId() != null) {
            User assignee = userRepository.findById(update.getAssignedToId())
                    .orElseThrow(() -> new RuntimeException("Assigned user not found"));
            request.setAssignedTo(assignee);
        }
        
        // Add notes if provided
        if (update.getNotes() != null && !update.getNotes().isEmpty()) {
            String existingNotes = request.getNotes() != null ? request.getNotes() + "\n" : "";
            request.setNotes(existingNotes + "[" + LocalDateTime.now() + "] " + update.getNotes());
        }
        
        MaintenanceRequest saved = maintenanceRequestRepository.save(request);
        return MaintenanceRequestDTO.fromEntity(saved);
    }
    
    @Override
    public MaintenanceRequestDTO assignRequest(Long requestId, String userEmail, Long assignToUserId) {
        UpdateMaintenanceStatusDTO update = new UpdateMaintenanceStatusDTO();
        update.setAssignedToId(assignToUserId);
        update.setStatus("IN_PROGRESS");
        return updateRequestStatus(requestId, userEmail, update);
    }
    
    @Override
    public MaintenanceRequestDTO addNotes(Long requestId, String userEmail, String notes) {
        UpdateMaintenanceStatusDTO update = new UpdateMaintenanceStatusDTO();
        update.setNotes(notes);
        return updateRequestStatus(requestId, userEmail, update);
    }
    
    @Override
    public MaintenanceRequestDTO cancelRequest(Long requestId, String userEmail) {
        UpdateMaintenanceStatusDTO update = new UpdateMaintenanceStatusDTO();
        update.setStatus("CANCELLED");
        return updateRequestStatus(requestId, userEmail, update);
    }
    
    @Override
    public long countPendingForLandlord(String email) {
        User landlord = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Landlord not found"));
        return maintenanceRequestRepository.countPendingByLandlordId(landlord.getUserId());
    }
    
    @Override
    public List<MaintenanceRequestDTO> getHighPriorityForLandlord(String email) {
        User landlord = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Landlord not found"));
        
        return maintenanceRequestRepository.findHighPriorityByLandlordId(landlord.getUserId())
                .stream()
                .map(MaintenanceRequestDTO::fromEntity)
                .collect(Collectors.toList());
    }
}
