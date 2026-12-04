package com.bhms.allocation;

import jakarta.validation.constraints.NotNull;

public record ConfirmAllocationRequest(
        @NotNull(message = "Bed ID is required.")
        Long bedId
) {
}
