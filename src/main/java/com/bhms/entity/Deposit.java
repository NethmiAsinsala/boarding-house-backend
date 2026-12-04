package com.bhms.entity;

import com.bhms.enums.DepositStatus;
import com.bhms.enums.PaymentMethod;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "deposits")
public class Deposit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "check_in_id", nullable = false, unique = true)
    private CheckIn checkIn;

    @Column(name = "deposit_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal depositAmount;

    @Column(name = "first_rent_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal firstRentAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    @Column(name = "payment_reference", length = 100)
    private String paymentReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DepositStatus status;

    @Column(name = "collected_by_username", nullable = false, length = 50)
    private String collectedByUsername;

    @Column(name = "collected_at", nullable = false)
    private LocalDateTime collectedAt;

    protected Deposit() {
        // JPA requires an empty constructor.
    }

    public Deposit(
            CheckIn checkIn,
            BigDecimal depositAmount,
            BigDecimal firstRentAmount,
            PaymentMethod paymentMethod,
            String paymentReference,
            String collectedByUsername
    ) {
        this.checkIn = checkIn;
        this.depositAmount = depositAmount;
        this.firstRentAmount = firstRentAmount;
        this.paymentMethod = paymentMethod;
        this.paymentReference = paymentReference;
        this.status = DepositStatus.HELD;
        this.collectedByUsername = collectedByUsername;
        this.collectedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public CheckIn getCheckIn() {
        return checkIn;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public BigDecimal getFirstRentAmount() {
        return firstRentAmount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public DepositStatus getStatus() {
        return status;
    }

    public String getCollectedByUsername() {
        return collectedByUsername;
    }

    public LocalDateTime getCollectedAt() {
        return collectedAt;
    }
}
