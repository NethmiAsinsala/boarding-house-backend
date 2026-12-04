package com.bhms.allocation;

import com.bhms.room.GenderDesignation;
import com.bhms.room.RoomType;

public record BedSuggestionResponse(
        Long applicationId,
        Long bedId,
        String bedNumber,
        Long roomId,
        String roomNumber,
        int floor,
        GenderDesignation genderDesignation,
        RoomType roomType,
        boolean preferredFloorMatched,
        int currentOccupants,
        String selectionReason
) {
}
