package com.hospital.appointment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

@Schema(description = "Request body for booking a new appointment")
public record BookAppointmentRequest(
        @Schema(description = "Doctor to book with",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        @NotNull UUID doctorId,
        @Schema(description = "Patient being booked",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa7")
        @NotNull UUID patientId,
        @Schema(description = "Start time (ISO 8601)",
                example = "2024-02-15T09:00:00+05:30")
        @NotNull OffsetDateTime startsAt,
        @Schema(description = "End time (ISO 8601)",
                example = "2024-02-15T09:30:00+05:30")
        @NotNull OffsetDateTime endsAt,
        @Schema(description = "Appointment type. Defaults to CONSULTATION when omitted.",
                example = "CONSULTATION")
        String type,
        @Schema(description = "Optional free-text notes for the doctor") String notes
) {}
