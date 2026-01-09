package com.rentmate.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rentmate.models.Admin;

/**
 * Repository for Admin entity.
 * Provides database access for admin user operations.
 */
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
    // Admin-specific queries can be added here
}
