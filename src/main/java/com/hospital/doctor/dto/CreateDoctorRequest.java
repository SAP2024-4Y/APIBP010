package com.hospital.doctor.dto;

import com.hospital.doctor.entity.DoctorStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Request body for creating a new doctor")
public record CreateDoctorRequest(
        @Schema(description = "Full name", example = "Dr. Priya Sharma")
        @NotBlank String name,

        @Schema(description = "Medical specialization", example = "Cardiology")
        @NotBlank String specialization,

        @Schema(description = "Consultation fee in INR (must be >= 0)", example = "800.00")
        @NotNull @DecimalMin("0.00") BigDecimal consultationFee,

        @Schema(description = "Initial status: ACTIVE, ON_LEAVE, or INACTIVE", example = "ACTIVE")
        @NotNull DoctorStatus status,

        @Schema(description = "Department the doctor belongs to")
        UUID departmentId,

        @Schema(description = "Latitude (-90 to 90)", example = "12.9716")
        Double latitude,

        @Schema(description = "Longitude (-180 to 180)", example = "77.5946")
        Double longitude
) {}
