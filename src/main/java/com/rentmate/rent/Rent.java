package com.rentmate.rent;

import java.time.LocalDate;

import com.rentmate.payment.Payment;
import com.rentmate.property.Property;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
@Table
public class Rent {

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private long Id;

    private int price;
    private Property property;
    private LocalDate dueDate;
    private Payment payment;
}
