package com.bhms.dto;

import com.bhms.entity.Bed;
import jakarta.validation.constraints.NotNull;

public record ConfirmAllocationRequest(
        @NotNull(message = "Bed ID is required.")
        Long bedId
) {
}
