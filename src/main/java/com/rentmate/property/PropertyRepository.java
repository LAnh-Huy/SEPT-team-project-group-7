package com.rentmate.property;

import org.springframework.stereotype.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface PropertyRepository extends JpaRepository<Property,Long>{
    List<Property> findByLandlordId(Long landlordId);

    List<Property> findByCity(String city);

    List<Property> findByAvailabilityStatus(Property.AvailabilityStatus status);
    
}