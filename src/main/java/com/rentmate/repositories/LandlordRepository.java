package com.rentmate.repositories;

import org.springframework.stereotype.Repository;

// Database access layer for Landlord entities.
// This repository extends JpaRepository which provides automatic database operations like:
// - save(), findById(), findAll(), deleteById(), etc.
//
// Currently only uses the standard methods, but custom queries can be added here if needed.
// For example, you could add:
// - List<Landlord> findByCity(String city) to find landlords in a specific location
// - List<Landlord> findWithProperties() to fetch landlords with their property lists
//
// Since Landlords are stored in the users table (single-table inheritance), querying is
// handled through the User entity's discriminator column filtering for user_type='LANDLORD'.
@Repository
public class LandlordRepository {

}
