package com.bhms.dto;

import com.bhms.enums.GenderDesignation;
import com.bhms.enums.RoomType;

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
