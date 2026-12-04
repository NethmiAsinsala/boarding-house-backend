package com.bhms.entity;

import com.bhms.enums.GenderDesignation;
import com.bhms.enums.RoomType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_number", nullable = false, unique = true, length = 20)
    private String roomNumber;

    @Column(nullable = false)
    private int floor;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender_designation", nullable = false, length = 10)
    private GenderDesignation genderDesignation;

    @Enumerated(EnumType.STRING)
    @Column(name = "room_type", nullable = false, length = 20)
    private RoomType roomType;

    @Column(name = "monthly_rent", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyRent;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Room() {
        // JPA requires an empty constructor.
    }

    public Room(
            String roomNumber,
            int floor,
            GenderDesignation genderDesignation,
            RoomType roomType,
            BigDecimal monthlyRent
    ) {
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.genderDesignation = genderDesignation;
        this.roomType = roomType;
        this.monthlyRent = monthlyRent;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public int getFloor() {
        return floor;
    }

    public GenderDesignation getGenderDesignation() {
        return genderDesignation;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void updateDetails(
            String roomNumber,
            int floor,
            GenderDesignation genderDesignation,
            RoomType roomType,
            BigDecimal monthlyRent
    ) {
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.genderDesignation = genderDesignation;
        this.roomType = roomType;
        this.monthlyRent = monthlyRent;
        this.updatedAt = LocalDateTime.now();
    }

    public void changeActiveStatus(boolean active) {
        this.active = active;
        this.updatedAt = LocalDateTime.now();
    }
}
