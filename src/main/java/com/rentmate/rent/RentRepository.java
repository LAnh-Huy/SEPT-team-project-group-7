package com.rentmate.rent;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rentmate.user.User;

public interface RentRepository extends JpaRepository<User, Long> { }
