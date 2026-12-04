package com.bhms.dto;

import com.bhms.entity.Room;
import com.bhms.enums.Gender;
import com.bhms.enums.GenderDesignation;
import com.bhms.enums.RoomType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record SaveRoomRequest(
        @NotBlank(message = "Room number is required.")
        @Size(max = 20, message = "Room number must not exceed 20 characters.")
        String roomNumber,

        @Min(value = 0, message = "Floor cannot be negative.")
        int floor,

        @NotNull(message = "Gender designation is required.")
        GenderDesignation genderDesignation,

        @NotNull(message = "Room type is required.")
        RoomType roomType,

        @NotNull(message = "Monthly rent is required.")
        @DecimalMin(value = "0.00", message = "Monthly rent cannot be negative.")
        BigDecimal monthlyRent
) {
}
