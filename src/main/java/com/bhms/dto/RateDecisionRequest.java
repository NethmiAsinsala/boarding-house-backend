package com.bhms.dto;

import com.bhms.enums.RateStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RateDecisionRequest(
        @NotNull(message = "Decision is required.") RateStatus decision,
        @Size(max = 300, message = "Reason must not exceed 300 characters.") String reason
) {
}
