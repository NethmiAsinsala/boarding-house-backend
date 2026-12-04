package com.bhms.entity;

import com.bhms.enums.UtilityType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "utility_readings",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_utility_reading_room_type_month",
                columnNames = {"room_id", "utility_type", "billing_month"}
        )
)
public class UtilityReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Enumerated(EnumType.STRING)
    @Column(name = "utility_type", nullable = false, length = 20)
    private UtilityType utilityType;

    @Column(name = "billing_month", nullable = false, length = 7)
    private String billingMonth;

    @Column(name = "previous_reading", nullable = false, precision = 14, scale = 3)
    private BigDecimal previousReading;

    @Column(name = "current_reading", nullable = false, precision = 14, scale = 3)
    private BigDecimal currentReading;

    @Column(name = "units_consumed", nullable = false, precision = 14, scale = 3)
    private BigDecimal unitsConsumed;

    @Column(name = "recorded_by_username", nullable = false, length = 50)
    private String recordedByUsername;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    protected UtilityReading() {
        // JPA requires an empty constructor.
    }

    public UtilityReading(
            Room room,
            UtilityType utilityType,
            String billingMonth,
            BigDecimal previousReading,
            BigDecimal currentReading,
            String recordedByUsername
    ) {
        this.room = room;
        this.utilityType = utilityType;
        this.billingMonth = billingMonth;
        this.previousReading = previousReading;
        this.currentReading = currentReading;
        this.unitsConsumed = currentReading.subtract(previousReading);
        this.recordedByUsername = recordedByUsername;
        this.recordedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public UtilityType getUtilityType() {
        return utilityType;
    }

    public String getBillingMonth() {
        return billingMonth;
    }

    public BigDecimal getPreviousReading() {
        return previousReading;
    }

    public BigDecimal getCurrentReading() {
        return currentReading;
    }

    public BigDecimal getUnitsConsumed() {
        return unitsConsumed;
    }

    public String getRecordedByUsername() {
        return recordedByUsername;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}
