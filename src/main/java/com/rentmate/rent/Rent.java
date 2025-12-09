package com.rentmate.rent;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.rentmate.property.Property;
import com.rentmate.user.User;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rent")
@Getter
@Setter
@NoArgsConstructor
public class Rent {

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private long Id;
    private int price;
    @OneToOne
    @JoinColumn(name = "property_id")
    private Property property;
    private LocalDate dueDate;
    private LocalDateTime timePaid;
    private int amountPaid;
    @OneToOne
    private User tenant;
    @OneToOne
    private User landlord;
    public Rent(int price, Property property, LocalDate dueDate, LocalDateTime timePaid, int amountPaid, User tenant,
            User landlord) {
        this.price = price;
        this.property = property;
        this.dueDate = dueDate;
        this.timePaid = timePaid;
        this.amountPaid = amountPaid;
        this.tenant = tenant;
        this.landlord = landlord;
    }

}
