package com.rentmate.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Database model for rent payments.
// Tracks when rent is due and when it's paid for each property-tenant relationship.
//
// How rent payments work:
// 1. Lease agreement is created with monthly rent amount
// 2. System generates Rent records for each month
// 3. Tenant sees upcoming due dates in their dashboard
// 4. When they pay, timePaid and amountPaid are recorded
// 5. Landlord sees payment history and outstanding amounts
//
// Key fields:
// - property: which property the rent is for
// - tenant: who owes the rent
// - landlord: who receives the payment
// - price: monthly rent amount
// - dueDate: when payment is expected
// - timePaid: timestamp of actual payment
// - amountPaid: actual amount paid (might differ from price if partial payment)
//
// This model helps track:
// - Payment history
// - Late payments
// - Outstanding balances
// - Payment trends
//
// Related files:
// - RentController.java (API endpoints)
// - RentService.java (business logic)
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
