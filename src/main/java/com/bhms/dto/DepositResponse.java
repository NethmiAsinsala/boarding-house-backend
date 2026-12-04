package com.bhms.dto;

import com.bhms.entity.Deposit;
import com.bhms.enums.DepositStatus;
import com.bhms.enums.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DepositResponse(
        Long id,
        BigDecimal depositAmount,
        BigDecimal firstRentAmount,
        PaymentMethod paymentMethod,
        String paymentReference,
        DepositStatus status,
        String collectedByUsername,
        LocalDateTime collectedAt
) {
    public static DepositResponse from(Deposit deposit) {
        return new DepositResponse(
                deposit.getId(), deposit.getDepositAmount(), deposit.getFirstRentAmount(),
                deposit.getPaymentMethod(), deposit.getPaymentReference(), deposit.getStatus(),
                deposit.getCollectedByUsername(), deposit.getCollectedAt()
        );
    }
}
