package com.rentmate.dto.rent;

// Data Transfer Object for rent payment data.
// Currently empty - rent operations may be using the Rent entity directly.
//
// Typically, a RentDto would contain fields like:
// - rentId: unique identifier
// - propertyId/Name: which property this rent is for
// - tenantId/Name: who owes the rent
// - landlordId/Name: who receives the payment
// - amount: rent amount
// - dueDate: when payment is expected
// - paidDate: when it was actually paid (null if unpaid)
// - status: PENDING, PAID, OVERDUE
//
// This should be implemented to:
// - Hide sensitive entity fields from API responses
// - Include computed fields like "daysPastDue"
// - Format data nicely for the frontend
//
// Related files:
// - Rent.java (entity model)
// - RentService.java (should convert Rent to RentDto)
// - RentController.java (should return RentDto to frontend)
public class RentDto {

}
