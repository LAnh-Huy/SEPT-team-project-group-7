package com.rentmate.auth;

import com.rentmate.temp.TempAuthController.LoginRequest;
import com.rentmate.temp.TempAuthController.RegisterRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Authentication DTOs (LoginRequest and RegisterRequest).
 * Tests getter/setter methods and data integrity.
 */
class AuthDTOTest {

    // =========================================================================
    // LOGIN REQUEST DTO TESTS
    // =========================================================================

    @Test
    @DisplayName("LoginRequest - Create with all fields")
    void testLoginRequestCreation() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("password123");
        request.setRole("TENANT");

        assertEquals("test@example.com", request.getEmail());
        assertEquals("password123", request.getPassword());
        assertEquals("TENANT", request.getRole());
    }

    @Test
    @DisplayName("LoginRequest - Email getter and setter")
    void testLoginRequestEmail() {
        LoginRequest request = new LoginRequest();
        assertNull(request.getEmail());
        
        request.setEmail("user@domain.com");
        assertEquals("user@domain.com", request.getEmail());
    }

    @Test
    @DisplayName("LoginRequest - Password getter and setter")
    void testLoginRequestPassword() {
        LoginRequest request = new LoginRequest();
        assertNull(request.getPassword());
        
        request.setPassword("securePass123!");
        assertEquals("securePass123!", request.getPassword());
    }

    @Test
    @DisplayName("LoginRequest - Role is optional")
    void testLoginRequestRoleOptional() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("password");
        
        // Role can be null
        assertNull(request.getRole());
        
        // Role can be set
        request.setRole("LANDLORD");
        assertEquals("LANDLORD", request.getRole());
    }

    @Test
    @DisplayName("LoginRequest - Empty strings allowed")
    void testLoginRequestEmptyStrings() {
        LoginRequest request = new LoginRequest();
        request.setEmail("");
        request.setPassword("");
        request.setRole("");

        assertEquals("", request.getEmail());
        assertEquals("", request.getPassword());
        assertEquals("", request.getRole());
    }

    // =========================================================================
    // REGISTER REQUEST DTO TESTS
    // =========================================================================

    @Test
    @DisplayName("RegisterRequest - Create with all fields")
    void testRegisterRequestCreation() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("newuser@example.com");
        request.setPassword("newPassword123");
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setPhoneNumber("123-456-7890");
        request.setRole("TENANT");

        assertEquals("newuser@example.com", request.getEmail());
        assertEquals("newPassword123", request.getPassword());
        assertEquals("John", request.getFirstName());
        assertEquals("Doe", request.getLastName());
        assertEquals("123-456-7890", request.getPhoneNumber());
        assertEquals("TENANT", request.getRole());
    }

    @Test
    @DisplayName("RegisterRequest - Email getter and setter")
    void testRegisterRequestEmail() {
        RegisterRequest request = new RegisterRequest();
        assertNull(request.getEmail());
        
        request.setEmail("register@test.com");
        assertEquals("register@test.com", request.getEmail());
    }

    @Test
    @DisplayName("RegisterRequest - Password getter and setter")
    void testRegisterRequestPassword() {
        RegisterRequest request = new RegisterRequest();
        assertNull(request.getPassword());
        
        request.setPassword("MySecurePassword!");
        assertEquals("MySecurePassword!", request.getPassword());
    }

    @Test
    @DisplayName("RegisterRequest - FirstName getter and setter")
    void testRegisterRequestFirstName() {
        RegisterRequest request = new RegisterRequest();
        assertNull(request.getFirstName());
        
        request.setFirstName("Jane");
        assertEquals("Jane", request.getFirstName());
    }

    @Test
    @DisplayName("RegisterRequest - LastName getter and setter")
    void testRegisterRequestLastName() {
        RegisterRequest request = new RegisterRequest();
        assertNull(request.getLastName());
        
        request.setLastName("Smith");
        assertEquals("Smith", request.getLastName());
    }

    @Test
    @DisplayName("RegisterRequest - PhoneNumber getter and setter")
    void testRegisterRequestPhoneNumber() {
        RegisterRequest request = new RegisterRequest();
        assertNull(request.getPhoneNumber());
        
        request.setPhoneNumber("+1-555-123-4567");
        assertEquals("+1-555-123-4567", request.getPhoneNumber());
    }

    @Test
    @DisplayName("RegisterRequest - Role getter and setter")
    void testRegisterRequestRole() {
        RegisterRequest request = new RegisterRequest();
        assertNull(request.getRole());
        
        request.setRole("PROPERTY_MANAGER");
        assertEquals("PROPERTY_MANAGER", request.getRole());
    }

    @Test
    @DisplayName("RegisterRequest - Phone number is optional")
    void testRegisterRequestPhoneOptional() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@example.com");
        request.setPassword("password");
        request.setFirstName("Test");
        request.setLastName("User");
        request.setRole("TENANT");
        
        // Phone number can be null
        assertNull(request.getPhoneNumber());
    }

    @Test
    @DisplayName("RegisterRequest - All different role formats")
    void testRegisterRequestRoleFormats() {
        RegisterRequest request = new RegisterRequest();
        
        String[] validRoles = {"TENANT", "LANDLORD", "PROPERTY_MANAGER", 
                               "tenant", "landlord", "property-manager"};
        
        for (String role : validRoles) {
            request.setRole(role);
            assertEquals(role, request.getRole());
        }
    }

    @Test
    @DisplayName("RegisterRequest - Unicode characters in names")
    void testRegisterRequestUnicodeNames() {
        RegisterRequest request = new RegisterRequest();
        request.setFirstName("José");
        request.setLastName("García-López");
        
        assertEquals("José", request.getFirstName());
        assertEquals("García-López", request.getLastName());
    }

    @Test
    @DisplayName("RegisterRequest - International phone formats")
    void testRegisterRequestInternationalPhone() {
        RegisterRequest request = new RegisterRequest();
        
        String[] phoneFormats = {
            "+1-555-123-4567",
            "+44 20 7946 0958",
            "+81-3-1234-5678",
            "(555) 123-4567",
            "555.123.4567"
        };
        
        for (String phone : phoneFormats) {
            request.setPhoneNumber(phone);
            assertEquals(phone, request.getPhoneNumber());
        }
    }
}
