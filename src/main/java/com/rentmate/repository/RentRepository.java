package com.rentmate.repository;

import com.rentmate.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentRepository extends JpaRepository<User, Long> { }
