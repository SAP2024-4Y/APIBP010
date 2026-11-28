package com.hospital.timeslot.dto;

import com.hospital.timeslot.entity.TimeSlot;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Schema(description = "A bookable timeslot for a doctor")
public record TimeSlotDto(
        @Schema(description = "Timeslot ID") UUID id,
        @Schema(description = "Doctor this slot belongs to") UUID doctorId,
        @Schema(description = "Date of the slot", example = "2024-02-15") LocalDate slotDate,
        @Schema(description = "Slot start time", example = "09:00:00") LocalTime startTime,
        @Schema(description = "Slot end time", example = "09:30:00") LocalTime endTime,
        @Schema(description = "False when the slot has already been booked") boolean isAvailable
) {
    public static TimeSlotDto from(TimeSlot ts) {
        return new TimeSlotDto(
                ts.getId(),
                ts.getDoctorId(),
                ts.getSlotDate(),
                ts.getStartTime(),
                ts.getEndTime(),
                ts.isAvailable()
        );
    }
}
