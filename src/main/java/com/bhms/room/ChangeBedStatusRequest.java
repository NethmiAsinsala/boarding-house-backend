package com.bhms.room;

import jakarta.validation.constraints.NotNull;

public record ChangeBedStatusRequest(
        @NotNull(message = "Bed status is required.")
        BedStatus status
) {
}
