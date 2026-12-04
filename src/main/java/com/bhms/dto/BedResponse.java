package com.bhms.dto;

import com.bhms.entity.Bed;
import com.bhms.enums.BedStatus;

public record BedResponse(
        Long id,
        String bedNumber,
        BedStatus status
) {
    public static BedResponse from(Bed bed) {
        return new BedResponse(bed.getId(), bed.getBedNumber(), bed.getStatus());
    }
}
