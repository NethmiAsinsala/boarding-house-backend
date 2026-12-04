package com.bhms.entity;

import com.bhms.enums.AllocationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "room_allocations")
public class RoomAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private AccommodationApplication application;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bed_id", nullable = false)
    private Bed bed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AllocationStatus status;

    @Column(name = "confirmed_by_username", nullable = false, length = 50)
    private String confirmedByUsername;

    @Column(name = "reserved_at", nullable = false)
    private LocalDateTime reservedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected RoomAllocation() {
        // JPA requires an empty constructor.
    }

    public RoomAllocation(
            AccommodationApplication application,
            Bed bed,
            String confirmedByUsername
    ) {
        this.application = application;
        this.bed = bed;
        this.status = AllocationStatus.RESERVED;
        this.confirmedByUsername = confirmedByUsername;
        this.reservedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public AccommodationApplication getApplication() {
        return application;
    }

    public Bed getBed() {
        return bed;
    }

    public AllocationStatus getStatus() {
        return status;
    }

    public String getConfirmedByUsername() {
        return confirmedByUsername;
    }

    public LocalDateTime getReservedAt() {
        return reservedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void markCheckedIn() {
        this.status = AllocationStatus.CHECKED_IN;
        this.updatedAt = LocalDateTime.now();
    }
}
