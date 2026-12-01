package com.bhms.room;

public record BedResponse(
        Long id,
        String bedNumber,
        BedStatus status
) {
    public static BedResponse from(Bed bed) {
        return new BedResponse(bed.getId(), bed.getBedNumber(), bed.getStatus());
    }
}
