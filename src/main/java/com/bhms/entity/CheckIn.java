package com.bhms.entity;

import com.bhms.enums.CheckInStatus;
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

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "check_ins")
public class CheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "allocation_id", nullable = false, unique = true)
    private RoomAllocation allocation;

    @Column(name = "check_in_date", nullable = false)
    private LocalDate checkInDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CheckInStatus status;

    @Column(name = "recorded_by_username", nullable = false, length = 50)
    private String recordedByUsername;

    @Column(name = "activated_at")
    private LocalDateTime activatedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected CheckIn() {
        // JPA requires an empty constructor.
    }

    public CheckIn(
            RoomAllocation allocation,
            LocalDate checkInDate,
            String recordedByUsername
    ) {
        this.allocation = allocation;
        this.checkInDate = checkInDate;
        this.status = CheckInStatus.PENDING_PAYMENT;
        this.recordedByUsername = recordedByUsername;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public RoomAllocation getAllocation() {
        return allocation;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public CheckInStatus getStatus() {
        return status;
    }

    public String getRecordedByUsername() {
        return recordedByUsername;
    }

    public LocalDateTime getActivatedAt() {
        return activatedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void activate() {
        this.status = CheckInStatus.ACTIVE;
        this.activatedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}
