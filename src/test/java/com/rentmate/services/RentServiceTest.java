package com.rentmate.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rentmate.models.Landlord;
import com.rentmate.models.Property;
import com.rentmate.models.Rent;
import com.rentmate.models.Tenant;
import com.rentmate.repositories.RentRepository;
import com.rentmate.services.impl.RentServiceImpl;

/**
 * Comprehensive JUnit tests for RentService.
 * Tests CRUD operations for rent payments across all user roles.
 * 
 * Note: RentRepository currently incorrectly extends JpaRepository<User, Long>
 * instead of JpaRepository<Rent, Long>. These tests verify the current behavior
 * (UnsupportedOperationException) and test the Rent entity model.
 * 
 * RentService Methods Tested:
 * - save(Rent): Create a new rent record
 * - getAll(): Get all rent records
 * - getById(Long): Get rent by ID
 * - update(Long, Rent): Update rent record
 * - delete(Long): Delete rent record
 * - getAllUsers(): Get all users
 */
@ExtendWith(MockitoExtension.class)
public class RentServiceTest {

    @Mock
    private RentRepository rentRepository;

    @InjectMocks
    private RentServiceImpl rentService;

    private Tenant testTenant;
    private Landlord testLandlord;
    private Property testProperty;
    private Rent testRent;

    @BeforeEach
    void setUp() {
        // Create test landlord
        testLandlord = new Landlord();
        testLandlord.setUserId(1L);
        testLandlord.setEmail("landlord@test.com");
        testLandlord.setFirstName("Test");
        testLandlord.setLastName("Landlord");

        // Create test tenant
        testTenant = new Tenant();
        testTenant.setUserId(2L);
        testTenant.setEmail("tenant@test.com");
        testTenant.setFirstName("Test");
        testTenant.setLastName("Tenant");

        // Create test property
        testProperty = new Property();
        testProperty.setPropertyId(1L);
        testProperty.setAddressLine1("123 Test St");
        testProperty.setLandlordId(testLandlord.getUserId());

        // Create test rent
        testRent = new Rent();
        testRent.setId(1L);
        testRent.setPrice(1500);
        testRent.setProperty(testProperty);
        testRent.setDueDate(LocalDate.now().plusDays(30));
        testRent.setTenant(testTenant);
        testRent.setLandlord(testLandlord);
    }

    // ==================== TENANT ROLE TESTS ====================
    
    @Nested
    @DisplayName("Tenant Role Tests")
    class TenantRoleTests {

        @Test
        @DisplayName("Tenant rent getAll throws UnsupportedOperationException")
        void tenant_getAllThrowsException() {
            // Service method is not implemented yet
            assertThrows(UnsupportedOperationException.class, () -> {
                rentService.getAll();
            });
        }

        @Test
        @DisplayName("Tenant rent getById throws UnsupportedOperationException")
        void tenant_getByIdThrowsException() {
            // Service method is not implemented yet
            assertThrows(UnsupportedOperationException.class, () -> {
                rentService.getById(1L);
            });
        }

        @Test
        @DisplayName("Tenant rent shows correct due date")
        void tenant_rentShowsCorrectDueDate() {
            // Given
            LocalDate dueDate = LocalDate.now().plusDays(30);
            testRent.setDueDate(dueDate);

            // Then - verify rent object has correct due date
            assertEquals(dueDate, testRent.getDueDate());
        }

        @Test
        @DisplayName("Tenant rent payment recorded correctly")
        void tenant_rentPaymentRecorded() {
            // Given
            testRent.setTimePaid(LocalDateTime.now());
            testRent.setAmountPaid(1500);

            // Then
            assertNotNull(testRent.getTimePaid());
            assertEquals(1500, testRent.getAmountPaid());
        }
        
        @Test
        @DisplayName("Tenant can see their linked landlord")
        void tenant_canSeeLandlord() {
            // Then
            assertEquals(testLandlord, testRent.getLandlord());
            assertEquals("landlord@test.com", testRent.getLandlord().getEmail());
        }
    }

    // ==================== LANDLORD ROLE TESTS ====================
    
    @Nested
    @DisplayName("Landlord Role Tests")
    class LandlordRoleTests {

        @Test
        @DisplayName("Landlord save throws UnsupportedOperationException")
        void landlord_saveThrowsException() {
            // Given
            Rent newRent = new Rent(1500, testProperty, LocalDate.now().plusDays(30), 
                    null, 0, testTenant, testLandlord);

            // Service method is not implemented yet
            assertThrows(UnsupportedOperationException.class, () -> {
                rentService.save(newRent);
            });
        }

        @Test
        @DisplayName("Landlord update throws UnsupportedOperationException")
        void landlord_updateThrowsException() {
            // Service method is not implemented yet
            assertThrows(UnsupportedOperationException.class, () -> {
                rentService.update(1L, testRent);
            });
        }

        @Test
        @DisplayName("Landlord delete throws UnsupportedOperationException")
        void landlord_deleteThrowsException() {
            // Service method is not implemented yet
            assertThrows(UnsupportedOperationException.class, () -> {
                rentService.delete(1L);
            });
        }

        @Test
        @DisplayName("Landlord receives correct rent amount")
        void landlord_receivesCorrectRentAmount() {
            // Given
            testRent.setAmountPaid(1500);

            // Then
            assertEquals(testLandlord, testRent.getLandlord());
            assertEquals(1500, testRent.getAmountPaid());
        }
        
        @Test
        @DisplayName("Landlord can see tenant information in rent")
        void landlord_canSeeTenantInRent() {
            // Then
            assertEquals(testTenant, testRent.getTenant());
            assertEquals("tenant@test.com", testRent.getTenant().getEmail());
        }
    }

    // ==================== PROPERTY MANAGER ROLE TESTS ====================
    
    @Nested
    @DisplayName("Property Manager Role Tests")
    class PropertyManagerRoleTests {

        @Test
        @DisplayName("Property Manager getAllUsers throws UnsupportedOperationException")
        void propertyManager_getAllUsersThrowsException() {
            // Service method is not implemented yet
            assertThrows(UnsupportedOperationException.class, () -> {
                rentService.getAllUsers();
            });
        }
        
        @Test
        @DisplayName("Property Manager can view property details in rent")
        void propertyManager_canViewPropertyInRent() {
            // Then
            assertEquals(testProperty, testRent.getProperty());
            assertEquals(1L, testRent.getProperty().getPropertyId());
        }
    }

    // ==================== RENT ENTITY TESTS ====================
    
    @Nested
    @DisplayName("Rent Entity Tests")
    class RentEntityTests {

        @Test
        @DisplayName("Rent constructor sets all fields correctly")
        void rentConstructor_setsAllFields() {
            // Given
            LocalDate dueDate = LocalDate.now().plusDays(30);
            LocalDateTime timePaid = LocalDateTime.now();
            
            // When
            Rent rent = new Rent(1500, testProperty, dueDate, timePaid, 1500, testTenant, testLandlord);

            // Then
            assertEquals(1500, rent.getPrice());
            assertEquals(testProperty, rent.getProperty());
            assertEquals(dueDate, rent.getDueDate());
            assertEquals(timePaid, rent.getTimePaid());
            assertEquals(1500, rent.getAmountPaid());
            assertEquals(testTenant, rent.getTenant());
            assertEquals(testLandlord, rent.getLandlord());
        }

        @Test
        @DisplayName("Rent setters work correctly")
        void rentSetters_workCorrectly() {
            // Given
            Rent rent = new Rent();
            LocalDate dueDate = LocalDate.now().plusDays(15);
            LocalDateTime timePaid = LocalDateTime.now();

            // When
            rent.setPrice(2000);
            rent.setProperty(testProperty);
            rent.setDueDate(dueDate);
            rent.setTimePaid(timePaid);
            rent.setAmountPaid(2000);
            rent.setTenant(testTenant);
            rent.setLandlord(testLandlord);

            // Then
            assertEquals(2000, rent.getPrice());
            assertEquals(testProperty, rent.getProperty());
            assertEquals(dueDate, rent.getDueDate());
            assertEquals(timePaid, rent.getTimePaid());
            assertEquals(2000, rent.getAmountPaid());
            assertEquals(testTenant, rent.getTenant());
            assertEquals(testLandlord, rent.getLandlord());
        }

        @Test
        @DisplayName("Rent with null timePaid indicates unpaid")
        void rent_nullTimePaidIndicatesUnpaid() {
            // Given
            Rent rent = new Rent();
            rent.setPrice(1500);
            rent.setDueDate(LocalDate.now().plusDays(30));
            rent.setTimePaid(null);
            rent.setAmountPaid(0);

            // Then
            assertNull(rent.getTimePaid());
            assertEquals(0, rent.getAmountPaid());
        }

        @Test
        @DisplayName("Rent partial payment recorded correctly")
        void rent_partialPaymentRecorded() {
            // Given
            testRent.setPrice(1500);
            testRent.setAmountPaid(1000);
            testRent.setTimePaid(LocalDateTime.now());

            // Then - partial payment (amount paid < price)
            assertTrue(testRent.getAmountPaid() < testRent.getPrice());
            assertNotNull(testRent.getTimePaid());
        }

        @Test
        @DisplayName("Rent overdue detection")
        void rent_overdueDetection() {
            // Given - rent due yesterday and not paid
            testRent.setDueDate(LocalDate.now().minusDays(1));
            testRent.setTimePaid(null);

            // Then - past due and not paid
            assertTrue(testRent.getDueDate().isBefore(LocalDate.now()));
            assertNull(testRent.getTimePaid());
        }
        
        @Test
        @DisplayName("Rent no-arg constructor creates empty object")
        void rentNoArgConstructor_createsEmptyObject() {
            // When
            Rent rent = new Rent();

            // Then
            assertNull(rent.getProperty());
            assertNull(rent.getTenant());
            assertNull(rent.getLandlord());
            assertNull(rent.getDueDate());
            assertNull(rent.getTimePaid());
            assertEquals(0, rent.getPrice());
            assertEquals(0, rent.getAmountPaid());
        }
    }

    // ==================== EDGE CASE TESTS ====================
    
    @Nested
    @DisplayName("Edge Cases")
    class EdgeCaseTests {

        @Test
        @DisplayName("Zero rent amount allowed")
        void zeroRentAmount_allowed() {
            // Given
            Rent rent = new Rent();
            rent.setPrice(0);

            // Then
            assertEquals(0, rent.getPrice());
        }

        @Test
        @DisplayName("Rent with same tenant and landlord user")
        void rent_sameTenantAndLandlord() {
            // This is technically possible but unusual
            Rent rent = new Rent();
            rent.setTenant(testLandlord); // Landlord as tenant
            rent.setLandlord(testLandlord);

            assertEquals(rent.getTenant(), rent.getLandlord());
        }

        @Test
        @DisplayName("Rent without property association")
        void rent_withoutPropertyAssociation() {
            // Given
            Rent rent = new Rent();
            rent.setPrice(1500);
            rent.setTenant(testTenant);
            rent.setLandlord(testLandlord);
            rent.setProperty(null);

            // Then
            assertNull(rent.getProperty());
        }

        @Test
        @DisplayName("Future due date is valid")
        void rent_futureDueDateValid() {
            // Given
            LocalDate futureDate = LocalDate.now().plusMonths(12);
            testRent.setDueDate(futureDate);

            // Then
            assertTrue(testRent.getDueDate().isAfter(LocalDate.now()));
        }
        
        @Test
        @DisplayName("Past due date is valid")
        void rent_pastDueDateValid() {
            // Given
            LocalDate pastDate = LocalDate.now().minusMonths(6);
            testRent.setDueDate(pastDate);

            // Then
            assertTrue(testRent.getDueDate().isBefore(LocalDate.now()));
        }
        
        @Test
        @DisplayName("Negative price is allowed by model")
        void rent_negativePriceAllowed() {
            // Given - model doesn't prevent negative prices (validation should be in service)
            Rent rent = new Rent();
            rent.setPrice(-100);

            // Then
            assertEquals(-100, rent.getPrice());
        }
        
        @Test
        @DisplayName("Amount paid can exceed price")
        void rent_amountPaidExceedsPrice() {
            // Given - overpayment scenario
            testRent.setPrice(1500);
            testRent.setAmountPaid(2000);

            // Then
            assertTrue(testRent.getAmountPaid() > testRent.getPrice());
        }
    }
    
    // ==================== SERVICE METHOD BEHAVIOR TESTS ====================
    
    @Nested
    @DisplayName("Service Method Behavior")
    class ServiceMethodBehaviorTests {
        
        @Test
        @DisplayName("Save method exists and throws UnsupportedOperationException")
        void saveMethod_throwsUnsupportedOperationException() {
            Rent rent = new Rent();
            assertThrows(UnsupportedOperationException.class, () -> rentService.save(rent));
        }
        
        @Test
        @DisplayName("GetAll method exists and throws UnsupportedOperationException")
        void getAllMethod_throwsUnsupportedOperationException() {
            assertThrows(UnsupportedOperationException.class, () -> rentService.getAll());
        }
        
        @Test
        @DisplayName("GetById method exists and throws UnsupportedOperationException")
        void getByIdMethod_throwsUnsupportedOperationException() {
            assertThrows(UnsupportedOperationException.class, () -> rentService.getById(1L));
        }
        
        @Test
        @DisplayName("Update method exists and throws UnsupportedOperationException")
        void updateMethod_throwsUnsupportedOperationException() {
            Rent rent = new Rent();
            assertThrows(UnsupportedOperationException.class, () -> rentService.update(1L, rent));
        }
        
        @Test
        @DisplayName("Delete method exists and throws UnsupportedOperationException")
        void deleteMethod_throwsUnsupportedOperationException() {
            assertThrows(UnsupportedOperationException.class, () -> rentService.delete(1L));
        }
        
        @Test
        @DisplayName("GetAllUsers method exists and throws UnsupportedOperationException")
        void getAllUsersMethod_throwsUnsupportedOperationException() {
            assertThrows(UnsupportedOperationException.class, () -> rentService.getAllUsers());
        }
    }
}
