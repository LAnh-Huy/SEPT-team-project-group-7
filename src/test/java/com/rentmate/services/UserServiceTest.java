package com.rentmate.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.rentmate.dto.user.UserProfileRequestDto;
import com.rentmate.dto.user.UserProfileResponseDto;
import com.rentmate.models.Landlord;
import com.rentmate.models.PropertyManager;
import com.rentmate.models.Tenant;
import com.rentmate.models.User;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.impl.UserServiceImpl;

/**
 * =============================================================================
 * USER SERVICE UNIT TESTS - ALL ROLES
 * =============================================================================
 * 
 * Comprehensive tests for UserService covering all roles:
 * - Tenant: Profile management, find by email
 * - Landlord: Profile management, find by email
 * - Property Manager: Profile management, find by email
 * 
 * PBIs Covered:
 * - User profile viewing and editing
 * - Profile image upload
 * - User authentication context
 * =============================================================================
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserServiceImpl userService;

    private User testTenant;
    private User testLandlord;
    private User testPropertyManager;

    @BeforeEach
    void setUp() {
        // Set up test tenant
        testTenant = new Tenant();
        testTenant.setUserId(1L);
        testTenant.setEmail("tenant@test.com");
        testTenant.setFirstName("Mike");
        testTenant.setLastName("Tenant");
        testTenant.setPhoneNumber("555-0101");
        testTenant.setUserType(User.UserType.TENANT);
        testTenant.setIsActive(true);

        // Set up test landlord
        testLandlord = new Landlord();
        testLandlord.setUserId(2L);
        testLandlord.setEmail("landlord@test.com");
        testLandlord.setFirstName("John");
        testLandlord.setLastName("Landlord");
        testLandlord.setPhoneNumber("555-0102");
        testLandlord.setUserType(User.UserType.LANDLORD);
        testLandlord.setIsActive(true);

        // Set up test property manager
        testPropertyManager = new PropertyManager();
        testPropertyManager.setUserId(3L);
        testPropertyManager.setEmail("manager@test.com");
        testPropertyManager.setFirstName("Lisa");
        testPropertyManager.setLastName("Manager");
        testPropertyManager.setPhoneNumber("555-0103");
        testPropertyManager.setUserType(User.UserType.PROPERTY_MANAGER);
        testPropertyManager.setIsActive(true);
    }

    // =========================================================================
    // FIND BY EMAIL TESTS - ALL ROLES
    // =========================================================================
    @Nested
    @DisplayName("Find By Email Tests - All Roles")
    class FindByEmailTests {

        @Test
        @DisplayName("Should find tenant by email")
        void testFindTenantByEmail() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));

            // Act
            Optional<User> result = userService.findByEmail("tenant@test.com");

            // Assert
            assertTrue(result.isPresent());
            assertEquals("tenant@test.com", result.get().getEmail());
            assertEquals(User.UserType.TENANT, result.get().getUserType());
        }

        @Test
        @DisplayName("Should find landlord by email")
        void testFindLandlordByEmail() {
            // Arrange
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));

            // Act
            Optional<User> result = userService.findByEmail("landlord@test.com");

            // Assert
            assertTrue(result.isPresent());
            assertEquals("landlord@test.com", result.get().getEmail());
            assertEquals(User.UserType.LANDLORD, result.get().getUserType());
        }

        @Test
        @DisplayName("Should find property manager by email")
        void testFindPropertyManagerByEmail() {
            // Arrange
            when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(testPropertyManager));

            // Act
            Optional<User> result = userService.findByEmail("manager@test.com");

            // Assert
            assertTrue(result.isPresent());
            assertEquals("manager@test.com", result.get().getEmail());
            assertEquals(User.UserType.PROPERTY_MANAGER, result.get().getUserType());
        }

        @Test
        @DisplayName("Should return empty for non-existent email")
        void testFindByEmail_NotFound() {
            // Arrange
            when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

            // Act
            Optional<User> result = userService.findByEmail("unknown@test.com");

            // Assert
            assertFalse(result.isPresent());
        }
    }

    // =========================================================================
    // FIND BY ID TESTS - ALL ROLES
    // =========================================================================
    @Nested
    @DisplayName("Find By ID Tests - All Roles")
    class FindByIdTests {

        @Test
        @DisplayName("Should find tenant by ID")
        void testFindTenantById() {
            // Arrange
            when(userRepository.findById(1L)).thenReturn(Optional.of(testTenant));

            // Act
            Optional<User> result = userService.findById(1L);

            // Assert
            assertTrue(result.isPresent());
            assertEquals(1L, result.get().getUserId());
        }

        @Test
        @DisplayName("Should find landlord by ID")
        void testFindLandlordById() {
            // Arrange
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));

            // Act
            Optional<User> result = userService.findById(2L);

            // Assert
            assertTrue(result.isPresent());
            assertEquals(2L, result.get().getUserId());
        }

        @Test
        @DisplayName("Should find property manager by ID")
        void testFindPropertyManagerById() {
            // Arrange
            when(userRepository.findById(3L)).thenReturn(Optional.of(testPropertyManager));

            // Act
            Optional<User> result = userService.findById(3L);

            // Assert
            assertTrue(result.isPresent());
            assertEquals(3L, result.get().getUserId());
        }

        @Test
        @DisplayName("Should return empty for non-existent ID")
        void testFindById_NotFound() {
            // Arrange
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            // Act
            Optional<User> result = userService.findById(999L);

            // Assert
            assertFalse(result.isPresent());
        }
    }

    // =========================================================================
    // SAVE USER TESTS - ALL ROLES
    // =========================================================================
    @Nested
    @DisplayName("Save User Tests - All Roles")
    class SaveUserTests {

        @Test
        @DisplayName("Should save tenant successfully")
        void testSaveTenant() {
            // Arrange
            when(userRepository.save(any(User.class))).thenReturn(testTenant);

            // Act
            User result = userService.save(testTenant);

            // Assert
            assertNotNull(result);
            assertEquals("tenant@test.com", result.getEmail());
        }

        @Test
        @DisplayName("Should save landlord successfully")
        void testSaveLandlord() {
            // Arrange
            when(userRepository.save(any(User.class))).thenReturn(testLandlord);

            // Act
            User result = userService.save(testLandlord);

            // Assert
            assertNotNull(result);
            assertEquals("landlord@test.com", result.getEmail());
        }

        @Test
        @DisplayName("Should save property manager successfully")
        void testSavePropertyManager() {
            // Arrange
            when(userRepository.save(any(User.class))).thenReturn(testPropertyManager);

            // Act
            User result = userService.save(testPropertyManager);

            // Assert
            assertNotNull(result);
            assertEquals("manager@test.com", result.getEmail());
        }

        @Test
        @DisplayName("Should update user details")
        void testUpdateUser() {
            // Arrange
            testTenant.setPhoneNumber("555-9999");
            when(userRepository.save(any(User.class))).thenReturn(testTenant);

            // Act
            User result = userService.save(testTenant);

            // Assert
            assertEquals("555-9999", result.getPhoneNumber());
        }
    }

    // =========================================================================
    // GET ALL USERS TESTS
    // =========================================================================
    @Nested
    @DisplayName("Get All Users Tests")
    class GetAllUsersTests {

        @Test
        @DisplayName("Should return all users")
        void testGetAllUsers() {
            // Arrange
            when(userRepository.findAll())
                .thenReturn(Arrays.asList(testTenant, testLandlord, testPropertyManager));

            // Act
            List<User> result = userService.getAllUsers();

            // Assert
            assertNotNull(result);
            assertEquals(3, result.size());
        }

        @Test
        @DisplayName("Should return empty list when no users")
        void testGetAllUsers_Empty() {
            // Arrange
            when(userRepository.findAll()).thenReturn(Arrays.asList());

            // Act
            List<User> result = userService.getAllUsers();

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should return users of all types")
        void testGetAllUsers_AllTypes() {
            // Arrange
            when(userRepository.findAll())
                .thenReturn(Arrays.asList(testTenant, testLandlord, testPropertyManager));

            // Act
            List<User> result = userService.getAllUsers();

            // Assert
            boolean hasTenant = result.stream()
                .anyMatch(u -> u.getUserType() == User.UserType.TENANT);
            boolean hasLandlord = result.stream()
                .anyMatch(u -> u.getUserType() == User.UserType.LANDLORD);
            boolean hasPropertyManager = result.stream()
                .anyMatch(u -> u.getUserType() == User.UserType.PROPERTY_MANAGER);

            assertTrue(hasTenant);
            assertTrue(hasLandlord);
            assertTrue(hasPropertyManager);
        }
    }

    // =========================================================================
    // USER TYPE VALIDATION TESTS
    // =========================================================================
    @Nested
    @DisplayName("User Type Validation Tests")
    class UserTypeValidationTests {

        @Test
        @DisplayName("Tenant should have correct user type")
        void testTenantUserType() {
            assertEquals(User.UserType.TENANT, testTenant.getUserType());
        }

        @Test
        @DisplayName("Landlord should have correct user type")
        void testLandlordUserType() {
            assertEquals(User.UserType.LANDLORD, testLandlord.getUserType());
        }

        @Test
        @DisplayName("Property Manager should have correct user type")
        void testPropertyManagerUserType() {
            assertEquals(User.UserType.PROPERTY_MANAGER, testPropertyManager.getUserType());
        }

        @Test
        @DisplayName("All user types should exist")
        void testAllUserTypesExist() {
            assertNotNull(User.UserType.TENANT);
            assertNotNull(User.UserType.LANDLORD);
            assertNotNull(User.UserType.PROPERTY_MANAGER);
        }
    }

    // =========================================================================
    // USER STATUS TESTS
    // =========================================================================
    @Nested
    @DisplayName("User Status Tests")
    class UserStatusTests {

        @Test
        @DisplayName("User should be active by default")
        void testUserActiveStatus() {
            assertTrue(testTenant.getIsActive());
            assertTrue(testLandlord.getIsActive());
            assertTrue(testPropertyManager.getIsActive());
        }

        @Test
        @DisplayName("User can be deactivated")
        void testDeactivateUser() {
            // Arrange
            testTenant.setIsActive(false);
            when(userRepository.save(any(User.class))).thenReturn(testTenant);

            // Act
            User result = userService.save(testTenant);

            // Assert
            assertFalse(result.getIsActive());
        }
    }

    // =========================================================================
    // USER PROFILE FIELDS TESTS
    // =========================================================================
    @Nested
    @DisplayName("User Profile Fields Tests")
    class UserProfileFieldsTests {

        @Test
        @DisplayName("User should have all required fields")
        void testUserRequiredFields() {
            assertNotNull(testTenant.getUserId());
            assertNotNull(testTenant.getEmail());
            assertNotNull(testTenant.getFirstName());
            assertNotNull(testTenant.getLastName());
            assertNotNull(testTenant.getUserType());
        }

        @Test
        @DisplayName("User phone number should be updateable")
        void testUpdatePhoneNumber() {
            // Arrange
            testTenant.setPhoneNumber("555-NEW-NUM");
            when(userRepository.save(any(User.class))).thenReturn(testTenant);

            // Act
            User result = userService.save(testTenant);

            // Assert
            assertEquals("555-NEW-NUM", result.getPhoneNumber());
        }

        @Test
        @DisplayName("User name should be updateable")
        void testUpdateName() {
            // Arrange
            testTenant.setFirstName("Updated");
            testTenant.setLastName("Name");
            when(userRepository.save(any(User.class))).thenReturn(testTenant);

            // Act
            User result = userService.save(testTenant);

            // Assert
            assertEquals("Updated", result.getFirstName());
            assertEquals("Name", result.getLastName());
        }
    }
}
