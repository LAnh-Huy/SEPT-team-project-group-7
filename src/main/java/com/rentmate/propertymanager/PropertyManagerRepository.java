package com.rentmate.propertymanager;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PropertyManagerRepository extends JpaRepository<PropertyManager,Long>{
    
}
