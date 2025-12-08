package com.rentmate.maintenancerequest;

import java.time.LocalDate;

import com.rentmate.property.Property;
import com.rentmate.user.User;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "maintenancerequests")
@Getter
@Setter
@NoArgsConstructor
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

    @OneToOne
    private User tenant;
    @OneToOne
    private User propertyManager;
    @OneToOne
    private User landlord;
}
