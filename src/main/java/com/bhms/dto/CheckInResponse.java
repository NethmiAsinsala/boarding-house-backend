package com.bhms.dto;

import com.bhms.entity.CheckIn;
import com.bhms.entity.Deposit;
import com.bhms.enums.CheckInStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CheckInResponse(
        Long id,
        Long allocationId,
        String tenantName,
        String roomNumber,
        String bedNumber,
        LocalDate checkInDate,
        CheckInStatus status,
        String recordedByUsername,
        LocalDateTime activatedAt,
        DepositResponse deposit
) {
    public static CheckInResponse from(CheckIn checkIn, Deposit deposit) {
        return new CheckInResponse(
                checkIn.getId(),
                checkIn.getAllocation().getId(),
                checkIn.getAllocation().getApplication().getTenantProfile().getUserAccount().getFullName(),
                checkIn.getAllocation().getBed().getRoom().getRoomNumber(),
                checkIn.getAllocation().getBed().getBedNumber(),
                checkIn.getCheckInDate(), checkIn.getStatus(), checkIn.getRecordedByUsername(),
                checkIn.getActivatedAt(), deposit == null ? null : DepositResponse.from(deposit)
        );
    }
}
