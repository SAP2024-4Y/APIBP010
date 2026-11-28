package com.hospital.appointment.dto;

import com.hospital.appointment.entity.Appointment;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

@Schema(description = "Appointment details")
public record AppointmentDto(
        @Schema(description = "Appointment ID") UUID id,
        @Schema(description = "Doctor ID") UUID doctorId,
        @Schema(description = "Patient ID") UUID patientId,
        @Schema(description = "Appointment start time (ISO 8601)",
                example = "2024-02-15T09:00:00+05:30")
        OffsetDateTime startsAt,
        @Schema(description = "Appointment end time (ISO 8601)",
                example = "2024-02-15T09:30:00+05:30")
        OffsetDateTime endsAt,
        @Schema(description = "Current status",
                allowableValues = {"CONFIRMED", "CANCELLED"}, example = "CONFIRMED")
        String status,
        @Schema(description = "Appointment type",
                allowableValues = {"CONSULTATION"}, example = "CONSULTATION")
        String type,
        @Schema(description = "Optional notes") String notes
) {
    public static AppointmentDto from(Appointment a) {
        return new AppointmentDto(
                a.getId(),
                a.getDoctorId(),
                a.getPatientId(),
                a.getStartsAt(),
                a.getEndsAt(),
                a.getStatus(),
                a.getType(),
                a.getNotes()
        );
    }
}
