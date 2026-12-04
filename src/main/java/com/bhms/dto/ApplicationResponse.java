package com.bhms.dto;

import com.bhms.entity.AccommodationApplication;
import com.bhms.enums.ApplicationStatus;
import com.bhms.enums.Gender;
import com.bhms.enums.RoomType;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ApplicationResponse(
        Long id,
        Long tenantProfileId,
        String tenantName,
        Gender tenantGender,
        RoomType preferredRoomType,
        Integer preferredFloor,
        LocalDate intendedCheckInDate,
        String notes,
        ApplicationStatus status,
        String reviewNote,
        String reviewedByUsername,
        LocalDateTime reviewedAt,
        LocalDateTime submittedAt
) {
    public static ApplicationResponse from(AccommodationApplication application) {
        return new ApplicationResponse(
                application.getId(),
                application.getTenantProfile().getId(),
                application.getTenantProfile().getUserAccount().getFullName(),
                application.getTenantProfile().getGender(),
                application.getPreferredRoomType(),
                application.getPreferredFloor(),
                application.getIntendedCheckInDate(),
                application.getNotes(),
                application.getStatus(),
                application.getReviewNote(),
                application.getReviewedByUsername(),
                application.getReviewedAt(),
                application.getSubmittedAt()
        );
    }
}
