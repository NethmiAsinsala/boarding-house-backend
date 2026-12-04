package com.bhms.dto;

import com.bhms.enums.UtilityType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record CreateUtilityReadingRequest(
        @NotNull(message = "Room ID is required.") Long roomId,
        @NotNull(message = "Utility type is required.") UtilityType utilityType,
        @NotNull(message = "Billing month is required.")
        @Pattern(regexp = "[0-9]{4}-(0[1-9]|1[0-2])", message = "Billing month must use YYYY-MM format.")
        String billingMonth,
        @NotNull(message = "Meter reading is required.")
        @DecimalMin(value = "0.000", message = "Meter reading cannot be negative.")
        BigDecimal meterReading
) {
}
