package com.bhms.dto;

import com.bhms.entity.UtilityReading;
import com.bhms.enums.UtilityType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UtilityReadingResponse(
        Long id,
        Long roomId,
        String roomNumber,
        UtilityType utilityType,
        String billingMonth,
        BigDecimal previousReading,
        BigDecimal currentReading,
        BigDecimal unitsConsumed,
        String recordedByUsername,
        LocalDateTime recordedAt
) {
    public static UtilityReadingResponse from(UtilityReading reading) {
        return new UtilityReadingResponse(
                reading.getId(), reading.getRoom().getId(), reading.getRoom().getRoomNumber(),
                reading.getUtilityType(), reading.getBillingMonth(), reading.getPreviousReading(),
                reading.getCurrentReading(), reading.getUnitsConsumed(),
                reading.getRecordedByUsername(), reading.getRecordedAt()
        );
    }
}
