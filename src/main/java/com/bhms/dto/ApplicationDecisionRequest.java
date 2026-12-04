package com.bhms.dto;

import com.bhms.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApplicationDecisionRequest(
        @NotNull(message = "Decision is required.")
        ApplicationStatus decision,

        @Size(max = 500, message = "Review note must not exceed 500 characters.")
        String reviewNote
) {
}
