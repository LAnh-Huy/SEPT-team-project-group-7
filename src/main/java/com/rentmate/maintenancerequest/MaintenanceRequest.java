package com.rentmate.maintenancerequest;

import java.time.LocalDate;

import com.rentmate.property.Property;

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
    private String title;
    private String description;
    private LocalDate creationDate;
    private Property property;
    private ProgressStatus progressStatus;
    private AttentionLevel attentionLevel;
}
