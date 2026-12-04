package com.bhms.entity;

import com.bhms.enums.RateStatus;
import com.bhms.enums.RateType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "rate_settings")
public class RateSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "rate_type", nullable = false, length = 50)
    private RateType rateType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RateStatus status;

    @Column(name = "requested_by_username", nullable = false, length = 50)
    private String requestedByUsername;

    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;

    @Column(name = "reviewed_by_username", length = 50)
    private String reviewedByUsername;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "rejection_reason", length = 300)
    private String rejectionReason;

    protected RateSetting() {
        // JPA requires an empty constructor.
    }

    public RateSetting(
            RateType rateType,
            BigDecimal amount,
            LocalDate effectiveFrom,
            String requestedByUsername
    ) {
        this.rateType = rateType;
        this.amount = amount;
        this.effectiveFrom = effectiveFrom;
        this.status = RateStatus.PENDING_APPROVAL;
        this.requestedByUsername = requestedByUsername;
        this.requestedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public RateType getRateType() {
        return rateType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public RateStatus getStatus() {
        return status;
    }

    public String getRequestedByUsername() {
        return requestedByUsername;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public String getReviewedByUsername() {
        return reviewedByUsername;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void approve(String reviewerUsername) {
        this.status = RateStatus.APPROVED;
        this.reviewedByUsername = reviewerUsername;
        this.reviewedAt = LocalDateTime.now();
        this.rejectionReason = null;
    }

    public void reject(String reviewerUsername, String rejectionReason) {
        this.status = RateStatus.REJECTED;
        this.reviewedByUsername = reviewerUsername;
        this.reviewedAt = LocalDateTime.now();
        this.rejectionReason = rejectionReason;
    }
}
