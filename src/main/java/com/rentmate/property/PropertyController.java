package com.rentmate.property;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rentmate.property.dto.CreatePropertyRequest;
import com.rentmate.property.dto.PropertyDTO;
import com.rentmate.user.User;
import com.rentmate.user.UserRepository;

@RestController
@RequestMapping(value = "/api/properties")
public class PropertyController {
    @Autowired
    private PropertyService propertyService;
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/available")
    public ResponseEntity<List<PropertyDTO>> getAvailableProperties() {
        // Returns properties visible to tenants (active available + inactive not-rented)
        return ResponseEntity.ok(propertyService.getVisiblePropertiesForTenants());
    }

    @GetMapping("/all")
    public ResponseEntity<List<PropertyDTO>> getAllProperties() {
        return ResponseEntity.ok(propertyService.getAllProperties());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyDTO> getPropertyById(@PathVariable Long id) {
        try {
            PropertyDTO property = propertyService.getPropertyById(id);
            return ResponseEntity.ok(property);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/landlord/{landlordId}")
    public ResponseEntity<List<PropertyDTO>> getPropertiesByLandlordId(@PathVariable Long landlordId) {
        return ResponseEntity.ok(propertyService.getPropertiesByLandlordId(landlordId));
    }

    @GetMapping("/my-properties")
    public ResponseEntity<List<PropertyDTO>> getMyProperties(@RequestHeader("X-User-Email") String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(propertyService.getPropertiesByLandlordId(user.getUserId()));
    }

    @PostMapping
    public ResponseEntity<PropertyDTO> createProperty(
            @RequestHeader("X-User-Email") String email,
            @RequestBody CreatePropertyRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        PropertyDTO created = propertyService.createProperty(user.getUserId(), request);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PropertyDTO> updateProperty(
            @PathVariable Long id,
            @RequestHeader("X-User-Email") String email,
            @RequestBody CreatePropertyRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean isPropertyManager = user.getUserType() == User.UserType.PROPERTY_MANAGER;
        try {
            PropertyDTO updated = propertyService.updateProperty(id, user.getUserId(), request, isPropertyManager);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProperty(
            @PathVariable Long id,
            @RequestHeader("X-User-Email") String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean isPropertyManager = user.getUserType() == User.UserType.PROPERTY_MANAGER;
        try {
            propertyService.deleteProperty(id, user.getUserId(), isPropertyManager);
            return ResponseEntity.ok(Map.of("message", "Property deleted successfully", "propertyId", id.toString()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PropertyDTO> updatePropertyStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate) {
        try {
            String status = statusUpdate.get("status");
            PropertyDTO updated = propertyService.updatePropertyStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{id}/active")
    public ResponseEntity<PropertyDTO> updatePropertyActiveStatus(
            @PathVariable Long id,
            @RequestHeader("X-User-Email") String email,
            @RequestBody Map<String, Boolean> activeUpdate) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean isPropertyManager = user.getUserType() == User.UserType.PROPERTY_MANAGER;
        try {
            Boolean isActive = activeUpdate.get("isActive");
            PropertyDTO updated = propertyService.updatePropertyActiveStatus(id, user.getUserId(), isActive, isPropertyManager);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<PropertyDTO>> searchProperties(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) Integer minBedrooms,
            @RequestParam(required = false) Integer maxBedrooms) {
        return ResponseEntity.ok(propertyService.searchProperties(city, propertyType, minBedrooms, maxBedrooms));
    }
}
