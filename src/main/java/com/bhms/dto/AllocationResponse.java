package com.bhms.dto;

import com.bhms.entity.RoomAllocation;
import com.bhms.enums.AllocationStatus;
import java.time.LocalDateTime;

public record AllocationResponse(
        Long id,
        Long applicationId,
        Long tenantProfileId,
        String tenantName,
        Long roomId,
        String roomNumber,
        Long bedId,
        String bedNumber,
        AllocationStatus status,
        String confirmedByUsername,
        LocalDateTime reservedAt
) {
    public static AllocationResponse from(RoomAllocation allocation) {
        return new AllocationResponse(
                allocation.getId(),
                allocation.getApplication().getId(),
                allocation.getApplication().getTenantProfile().getId(),
                allocation.getApplication().getTenantProfile().getUserAccount().getFullName(),
                allocation.getBed().getRoom().getId(),
                allocation.getBed().getRoom().getRoomNumber(),
                allocation.getBed().getId(),
                allocation.getBed().getBedNumber(),
                allocation.getStatus(),
                allocation.getConfirmedByUsername(),
                allocation.getReservedAt()
        );
    }
}
