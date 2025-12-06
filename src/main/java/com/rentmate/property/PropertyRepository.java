package com.rentmate.property;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface PropertyRepository extends JpaRepository<Property,Long>{

    
}