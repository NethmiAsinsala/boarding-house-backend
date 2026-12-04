package com.bhms.dto;

import com.bhms.entity.RateSetting;
import com.bhms.enums.RateStatus;
import com.bhms.enums.RateType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RateResponse(
        Long id,
        RateType rateType,
        BigDecimal amount,
        LocalDate effectiveFrom,
        RateStatus status,
        String requestedByUsername,
        LocalDateTime requestedAt,
        String reviewedByUsername,
        LocalDateTime reviewedAt,
        String rejectionReason
) {
    public static RateResponse from(RateSetting rate) {
        return new RateResponse(
                rate.getId(), rate.getRateType(), rate.getAmount(), rate.getEffectiveFrom(),
                rate.getStatus(), rate.getRequestedByUsername(), rate.getRequestedAt(),
                rate.getReviewedByUsername(), rate.getReviewedAt(), rate.getRejectionReason()
        );
    }
}
