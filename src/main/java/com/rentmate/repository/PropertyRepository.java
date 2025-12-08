package com.rentmate.repository;

import com.rentmate.models.Property;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    List<Property> findByLandlordId(Long landlordId);

    List<Property> findByCity(String city);

    List<Property> findByAvailabilityStatus(Property.AvailabilityStatus status);
}
