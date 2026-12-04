package com.bhms.dto;

import com.bhms.entity.Bed;
import com.bhms.enums.BedStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeBedStatusRequest(
        @NotNull(message = "Bed status is required.")
        BedStatus status
) {
}
