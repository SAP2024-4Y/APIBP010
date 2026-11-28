package com.hospital.appointment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

@Schema(description = "Request body for rescheduling an existing appointment")
public record RescheduleAppointmentRequest(
        @Schema(description = "New start time (ISO 8601)",
                example = "2024-02-16T10:00:00+05:30")
        @NotNull OffsetDateTime startsAt,
        @Schema(description = "New end time (ISO 8601)",
                example = "2024-02-16T10:30:00+05:30")
        @NotNull OffsetDateTime endsAt
) {}
