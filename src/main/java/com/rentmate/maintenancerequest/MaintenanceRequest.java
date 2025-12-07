package com.rentmate.maintenancerequest;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
@Table(name = "maintenancerequests")
public class MaintenanceRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Long Id;
}
