package com.bhms.dto;

import com.bhms.enums.RateType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateRateRequest(
        @NotNull(message = "Rate type is required.") RateType rateType,
        @NotNull(message = "Amount is required.")
        @DecimalMin(value = "0.00", message = "Amount cannot be negative.") BigDecimal amount,
        @NotNull(message = "Effective date is required.") LocalDate effectiveFrom
) {
}
