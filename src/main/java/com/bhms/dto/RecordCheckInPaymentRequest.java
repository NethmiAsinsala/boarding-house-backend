package com.bhms.dto;

import com.bhms.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record RecordCheckInPaymentRequest(
        @NotNull(message = "Deposit amount is required.")
        @DecimalMin(value = "0.00", message = "Deposit amount cannot be negative.")
        BigDecimal depositAmount,
        @NotNull(message = "First rent amount is required.")
        @DecimalMin(value = "0.00", message = "First rent amount cannot be negative.")
        BigDecimal firstRentAmount,
        @NotNull(message = "Payment method is required.")
        PaymentMethod paymentMethod,
        @Size(max = 100, message = "Payment reference must not exceed 100 characters.")
        String paymentReference
) {
}
