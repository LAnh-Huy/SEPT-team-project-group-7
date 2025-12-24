package com.rentmate.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.rentmate.dto.rent.RentDto;
import com.rentmate.models.Rent;
import com.rentmate.models.User;

// Service interface for rent payment business logic.
// Implements the standard CRUD operations plus user retrieval.
//
// How rent tracking works:
// 1. Lease agreement is created for a tenant and property
// 2. System generates Rent records for each month with due dates
// 3. Tenant sees upcoming payments in their dashboard (getAll)
// 4. When they pay, timePaid and amountPaid are recorded (update)
// 5. Landlord sees payment history (getAll filtered by landlordId)
//
// Implements CrudServiceInterface:
// - save: Create a new rent record
// - getAll: Fetch all rent records (filtered by user role)
// - getById: Get one rent record
// - update: Record a payment or modify rent details
// - delete: Remove a rent record
//
// Additional methods:
// - getAllUsers: Get all users (unclear why this is in RentService - might be misplaced)
//
// This service helps track:
// - Payment schedules (due dates)
// - Payment history (when paid, how much)
// - Outstanding balances (where timePaid is null)
// - Late payments (dueDate < today and timePaid is null)
//
// Related files:
// - RentController.java (API endpoints)
// - RentServiceImpl.java (implementation)
// - Rent.java (entity model)
// - RentRepository.java (database queries)
@Service
public interface RentService extends CrudServiceInterface<Rent, RentDto, Long> {

    // Get all users - unclear why this is in RentService
    // This might be used for dropdowns when creating rent records
    List<User> getAllUsers();
}
