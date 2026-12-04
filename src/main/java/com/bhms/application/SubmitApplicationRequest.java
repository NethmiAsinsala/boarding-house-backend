package com.bhms.application;

import com.bhms.room.RoomType;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record SubmitApplicationRequest(
        @NotNull(message = "Preferred room type is required.")
        RoomType preferredRoomType,

        @Min(value = 0, message = "Preferred floor cannot be negative.")
        Integer preferredFloor,

        @NotNull(message = "Intended check-in date is required.")
        @FutureOrPresent(message = "Intended check-in date cannot be in the past.")
        LocalDate intendedCheckInDate,

        @Size(max = 500, message = "Notes must not exceed 500 characters.")
        String notes
) {
}
