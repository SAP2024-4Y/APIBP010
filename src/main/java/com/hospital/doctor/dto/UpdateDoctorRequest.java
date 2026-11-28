package com.hospital.doctor.dto;

import com.hospital.doctor.entity.DoctorStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Request body for updating a doctor. Null fields are ignored — only non-null fields are applied.")
public record UpdateDoctorRequest(
        @Schema(description = "Full name", example = "Dr. Priya Sharma")
        String name,

        @Schema(description = "Medical specialization", example = "Neurology")
        String specialization,

        @Schema(description = "Consultation fee in INR (must be >= 0)", example = "1200.00")
        @DecimalMin("0.00") BigDecimal consultationFee,

        @Schema(description = "Status: ACTIVE, ON_LEAVE, or INACTIVE", example = "ON_LEAVE")
        DoctorStatus status,

        @Schema(description = "Department the doctor belongs to")
        UUID departmentId,

        @Schema(description = "Latitude (-90 to 90)", example = "12.9716")
        Double latitude,

        @Schema(description = "Longitude (-180 to 180)", example = "77.5946")
        Double longitude
) {}
