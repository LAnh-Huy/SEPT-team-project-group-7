package com.rentmate.payment;

import java.time.LocalDateTime;

import com.rentmate.property.Property;
import com.rentmate.rent.Rent;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Long Id;
    private int amount;
    private LocalDateTime timePaid;
    private Property property;
    private Rent rent;
}
