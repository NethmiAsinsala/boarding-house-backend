package com.bhms.entity;

import com.bhms.entity.TenantProfile;
import com.bhms.enums.ApplicationStatus;
import com.bhms.enums.RoomType;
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
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "accommodation_applications")
public class AccommodationApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_profile_id", nullable = false)
    private TenantProfile tenantProfile;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_room_type", nullable = false, length = 20)
    private RoomType preferredRoomType;

    @Column(name = "preferred_floor")
    private Integer preferredFloor;

    @Column(name = "intended_check_in_date", nullable = false)
    private LocalDate intendedCheckInDate;

    @Column(length = 500)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status;

    @Column(name = "review_note", length = 500)
    private String reviewNote;

    @Column(name = "reviewed_by_username", length = 50)
    private String reviewedByUsername;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected AccommodationApplication() {
        // JPA requires an empty constructor.
    }

    public AccommodationApplication(
            TenantProfile tenantProfile,
            RoomType preferredRoomType,
            Integer preferredFloor,
            LocalDate intendedCheckInDate,
            String notes
    ) {
        this.tenantProfile = tenantProfile;
        this.preferredRoomType = preferredRoomType;
        this.preferredFloor = preferredFloor;
        this.intendedCheckInDate = intendedCheckInDate;
        this.notes = notes;
        this.status = ApplicationStatus.SUBMITTED;
        this.submittedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public TenantProfile getTenantProfile() {
        return tenantProfile;
    }

    public RoomType getPreferredRoomType() {
        return preferredRoomType;
    }

    public Integer getPreferredFloor() {
        return preferredFloor;
    }

    public LocalDate getIntendedCheckInDate() {
        return intendedCheckInDate;
    }

    public String getNotes() {
        return notes;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public String getReviewNote() {
        return reviewNote;
    }

    public String getReviewedByUsername() {
        return reviewedByUsername;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void recordDecision(
            ApplicationStatus decision,
            String reviewNote,
            String reviewedByUsername
    ) {
        this.status = decision;
        this.reviewNote = reviewNote;
        this.reviewedByUsername = reviewedByUsername;
        this.reviewedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void markAllocated() {
        this.status = ApplicationStatus.ALLOCATED;
        this.updatedAt = LocalDateTime.now();
    }
}
