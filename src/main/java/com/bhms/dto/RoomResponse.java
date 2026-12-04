package com.bhms.dto;

import com.bhms.entity.Bed;
import com.bhms.entity.Room;
import com.bhms.enums.BedStatus;
import com.bhms.enums.GenderDesignation;
import com.bhms.enums.RoomType;
import java.math.BigDecimal;
import java.util.List;

public record RoomResponse(
        Long id,
        String roomNumber,
        int floor,
        GenderDesignation genderDesignation,
        RoomType roomType,
        BigDecimal monthlyRent,
        boolean active,
        int totalBeds,
        int availableBeds,
        List<BedResponse> beds
) {
    public static RoomResponse from(Room room, List<Bed> beds) {
        List<BedResponse> bedResponses = beds.stream()
                .map(BedResponse::from)
                .toList();

        int availableBeds = (int) beds.stream()
                .filter(bed -> bed.getStatus() == BedStatus.AVAILABLE)
                .count();

        return new RoomResponse(
                room.getId(),
                room.getRoomNumber(),
                room.getFloor(),
                room.getGenderDesignation(),
                room.getRoomType(),
                room.getMonthlyRent(),
                room.isActive(),
                beds.size(),
                availableBeds,
                bedResponses
        );
    }
}
